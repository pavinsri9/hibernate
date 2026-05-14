package com.weather.api.service;

import com.weather.api.dto.MonthlyTemperatureStatsDTO;
import com.weather.api.dto.WeatherDetailDTO;
import com.weather.api.entity.WeatherRecord;
import com.weather.api.exception.InvalidRequestException;
import com.weather.api.repository.WeatherRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Core business logic for querying and aggregating weather data.
 * All public methods translate domain objects into DTOs.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WeatherService {

    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final WeatherRepository weatherRepository;

    // =========================================================================
    // Use-case 1a: Weather for a specific calendar date (MM-DD) across all years
    // =========================================================================

    /**
     * Returns weather details (condition, temperature, humidity, pressure) for
     * a given month-day pair across the entire dataset.
     *
     * @param month 1–12
     * @param day   1–31
     */
    public List<WeatherDetailDTO> getWeatherByMonthAndDay(int month, int day) {
        validateMonth(month);
        validateDay(day);
        List<WeatherRecord> records = weatherRepository.findByMonthAndDay(month, day);
        log.info("Found {} records for month={} day={}", records.size(), month, day);
        return records.stream().map(WeatherDetailDTO::from).toList();
    }

    /**
     * Convenience overload: parses an "MM-DD" string and delegates.
     */
    public List<WeatherDetailDTO> getWeatherByDate(String mmddString) {
        String[] parts = mmddString.split("-");
        if (parts.length != 2) {
            throw new InvalidRequestException(
                    "Date must be in MM-DD format (e.g. 06-15) or YYYY-MM-DD format.");
        }
        try {
            int month = Integer.parseInt(parts[0]);
            int day   = Integer.parseInt(parts[1]);
            return getWeatherByMonthAndDay(month, day);
        } catch (NumberFormatException e) {
            throw new InvalidRequestException("Could not parse date: " + mmddString);
        }
    }

    /**
     * Returns weather details for a full calendar date (exact date, all hours).
     */
    public List<WeatherDetailDTO> getWeatherByExactDate(String isoDate) {
        LocalDate date;
        try {
            date = LocalDate.parse(isoDate, ISO_DATE);
        } catch (DateTimeParseException e) {
            throw new InvalidRequestException("Invalid date format. Use YYYY-MM-DD (e.g. 2005-06-15).");
        }
        List<WeatherRecord> records = weatherRepository.findByRecordDateOrderByRecordTime(date);
        log.info("Found {} records for exact date {}", records.size(), isoDate);
        return records.stream().map(WeatherDetailDTO::from).toList();
    }

    // =========================================================================
    // Use-case 1b: Weather for a specific month across all years
    // =========================================================================

    /**
     * Returns all weather observations for a given month number (1–12)
     * across the full 20-year span of the dataset.
     */
    public List<WeatherDetailDTO> getWeatherByMonth(int month) {
        validateMonth(month);
        List<WeatherRecord> records = weatherRepository.findByMonth(month);
        log.info("Found {} records for month={}", records.size(), month);
        return records.stream().map(WeatherDetailDTO::from).toList();
    }

    // =========================================================================
    // Use-case 2: Monthly temperature stats (high / median / min) for a year
    // =========================================================================

    /**
     * Returns high, median, and minimum temperature for each month of the
     * given year. Months with no temperature data are excluded.
     *
     * @param year the calendar year to analyse
     */
    public List<MonthlyTemperatureStatsDTO> getMonthlyTemperatureStats(int year) {
        validateYear(year);

        List<WeatherRecord> records = weatherRepository.findTemperaturesByYear(year);
        if (records.isEmpty()) {
            throw new InvalidRequestException("No temperature data found for year: " + year);
        }

        // Group records by month; the repository returns them ordered by temperature
        Map<Integer, List<Double>> tempsByMonth = records.stream()
                .collect(Collectors.groupingBy(
                        WeatherRecord::getMonth,
                        Collectors.mapping(WeatherRecord::getTemperature, Collectors.toList())
                ));

        List<MonthlyTemperatureStatsDTO> stats = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            List<Double> temps = tempsByMonth.get(m);
            if (temps == null || temps.isEmpty()) continue;

            // Temps are already sorted ascending by the repository query
            java.util.Collections.sort(temps); // ensure sorted after grouping
            double high   = temps.getLast();
            double min    = temps.getFirst();
            double median = computeMedian(temps);

            stats.add(MonthlyTemperatureStatsDTO.builder()
                    .month(m)
                    .monthName(Month.of(m).getDisplayName(TextStyle.FULL, Locale.ENGLISH))
                    .highTemperatureCelsius(round2(high))
                    .medianTemperatureCelsius(round2(median))
                    .minTemperatureCelsius(round2(min))
                    .observationCount(temps.size())
                    .build());
        }

        log.info("Computed monthly temperature stats for year={}: {} months", year, stats.size());
        return stats;
    }

    // =========================================================================
    // Private helpers
    // =========================================================================

    private double computeMedian(List<Double> sortedValues) {
        int size = sortedValues.size();
        if (size % 2 == 1) {
            return sortedValues.get(size / 2);
        } else {
            return (sortedValues.get(size / 2 - 1) + sortedValues.get(size / 2)) / 2.0;
        }
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private void validateMonth(int month) {
        if (month < 1 || month > 12) {
            throw new InvalidRequestException("Month must be between 1 and 12. Got: " + month);
        }
    }

    private void validateDay(int day) {
        if (day < 1 || day > 31) {
            throw new InvalidRequestException("Day must be between 1 and 31. Got: " + day);
        }
    }

    private void validateYear(int year) {
        if (year < 1996 || year > 2017) {
            throw new InvalidRequestException(
                    "Year must be within the dataset range 1996–2017. Got: " + year);
        }
    }
}
