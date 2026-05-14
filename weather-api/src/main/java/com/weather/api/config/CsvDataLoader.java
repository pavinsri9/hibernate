package com.weather.api.config;

import com.weather.api.entity.WeatherRecord;
import com.weather.api.repository.WeatherRepository;
import com.weather.api.service.CsvParserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Runs once at application startup to load the CSV dataset into H2.
 *
 * <p>Import is skipped if data already exists in the database (idempotent).
 * Records are saved in configurable batches to avoid memory pressure.
 *
 * <p>The CSV file path can be overridden at runtime:
 * <pre>
 *   java -jar weather-api.jar --weather.csv.path=/data/testset.csv
 * </pre>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CsvDataLoader implements ApplicationRunner {

    @Value("${weather.csv.path}")
    private String csvFilePath;

    @Value("${weather.csv.batch-size:500}")
    private int batchSize;

    private final CsvParserService csvParserService;
    private final WeatherRepository weatherRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        long existingCount = weatherRepository.count();

        if (existingCount > 0) {
            log.info("Database already contains {} records — skipping CSV import.", existingCount);
            return;
        }

        File csvFile = new File(csvFilePath);
        if (!csvFile.exists()) {
            log.error("CSV file not found at: {}. Set 'weather.csv.path' in application.properties.", csvFilePath);
            return;
        }

        log.info("Starting CSV import from: {}", csvFile.getAbsolutePath());
        Instant start = Instant.now();

        List<WeatherRecord> allRecords = csvParserService.parseCsv(csvFilePath);
        savInBatches(allRecords);

        Duration elapsed = Duration.between(start, Instant.now());
        log.info("CSV import complete: {} records persisted in {}s.",
                allRecords.size(), elapsed.toSeconds());
    }

    @Transactional
    public void savInBatches(List<WeatherRecord> records) {
        int total = records.size();
        for (int i = 0; i < total; i += batchSize) {
            int end = Math.min(i + batchSize, total);
            weatherRepository.saveAll(records.subList(i, end));
            log.debug("Saved batch {}/{}", end, total);
        }
    }
}
