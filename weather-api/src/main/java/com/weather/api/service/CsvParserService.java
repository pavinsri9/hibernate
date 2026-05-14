package com.weather.api.service;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import com.weather.api.entity.WeatherRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsible solely for reading and parsing the raw CSV file into
 * {@link WeatherRecord} domain objects. No database interaction here.
 *
 * <p>CSV column order (0-indexed):
 * <pre>
 *  0  datetime_utc   e.g. "19961101-11:00"
 *  1  _conds
 *  2  _dewptm
 *  3  _fog
 *  4  _hail
 *  5  _heatindexm
 *  6  _hum
 *  7  _precipm
 *  8  _pressurem
 *  9  _rain
 * 10  _snow
 * 11  _tempm
 * 12  _thunder
 * 13  _tornado
 * 14  _vism
 * 15  _wdird
 * 16  _wdire
 * 17  _wgustm
 * 18  _windchillm
 * 19  _wspdm
 * </pre>
 */
@Slf4j
@Service
public class CsvParserService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    /** Sentinel used in the dataset for missing pressure readings */
    private static final double INVALID_SENTINEL = -9999.0;

    /**
     * Parses the CSV at the given file path and returns a list of WeatherRecord entities.
     * Rows that cannot be parsed are skipped and logged as warnings.
     *
     * @param filePath absolute or relative path to the CSV file
     * @return list of parsed WeatherRecord objects (not yet persisted)
     */
    public List<WeatherRecord> parseCsv(String filePath) throws IOException, CsvValidationException {
        List<WeatherRecord> records = new ArrayList<>();
        int skipped = 0;

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            reader.readNext(); // skip header row
            String[] row;

            while ((row = reader.readNext()) != null) {
                try {
                    WeatherRecord record = parseRow(row);
                    if (record != null) {
                        records.add(record);
                    }
                } catch (Exception e) {
                    skipped++;
                    log.warn("Skipping malformed CSV row: {} — {}", row[0], e.getMessage());
                }
            }
        }

        log.info("CSV parsing complete: {} records loaded, {} rows skipped.", records.size(), skipped);
        return records;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private WeatherRecord parseRow(String[] cols) {
        if (cols.length < 20) return null;

        String datetimeRaw = cols[0].trim();
        if (datetimeRaw.isBlank()) return null;

        // Format: "19961101-11:00"
        String[] parts = datetimeRaw.split("-");
        if (parts.length < 2) return null;

        LocalDate date = LocalDate.parse(parts[0], DATE_FMT);
        LocalTime time = parseTime(parts[1]);

        Double pressure = parseDouble(cols[8]);
        if (pressure != null && pressure == INVALID_SENTINEL) {
            pressure = null;
        }

        return WeatherRecord.builder()
                .recordDate(date)
                .recordTime(time)
                .year(date.getYear())
                .month(date.getMonthValue())
                .day(date.getDayOfMonth())
                .conditionDesc(blankToNull(cols[1]))
                .dewPoint(parseDouble(cols[2]))
                .fog(parseInt(cols[3]))
                .hail(parseInt(cols[4]))
                .heatIndex(parseDouble(cols[5]))
                .humidity(parseDouble(cols[6]))
                .precipitation(parseDouble(cols[7]))
                .pressure(pressure)
                .rain(parseInt(cols[9]))
                .snow(parseInt(cols[10]))
                .temperature(parseDouble(cols[11]))
                .thunder(parseInt(cols[12]))
                .tornado(parseInt(cols[13]))
                .visibility(parseDouble(cols[14]))
                .windDirection(parseDouble(cols[15]))
                .windDirectionLabel(blankToNull(cols[16]))
                .windGust(parseDouble(cols[17]))
                .windChill(parseDouble(cols[18]))
                .windSpeed(parseDouble(cols[19]))
                .build();
    }

    private LocalTime parseTime(String raw) {
        try {
            return LocalTime.parse(raw.trim(), TIME_FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private Double parseDouble(String raw) {
        try {
            String trimmed = raw.trim();
            return trimmed.isEmpty() ? null : Double.parseDouble(trimmed);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInt(String raw) {
        try {
            String trimmed = raw.trim();
            return trimmed.isEmpty() ? null : Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String blankToNull(String raw) {
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
