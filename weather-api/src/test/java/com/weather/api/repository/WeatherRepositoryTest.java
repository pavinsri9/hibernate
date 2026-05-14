package com.weather.api.repository;

import com.weather.api.entity.WeatherRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Slice test for WeatherRepository using an H2 in-memory database.
 * Validates custom JPQL queries without starting the full application context.
 */
@DataJpaTest
@DisplayName("WeatherRepository")
class WeatherRepositoryTest {

    @Autowired
    private WeatherRepository repository;

    @BeforeEach
    void seed() {
        repository.deleteAll();
        repository.saveAll(List.of(
                record(2005, 6, 15, 34.0),
                record(2006, 6, 15, 36.0),
                record(2005, 6, 20, 33.0),
                record(2005, 12, 15, 15.0),
                record(2006, 12, 15, 17.0)
        ));
    }

    private WeatherRecord record(int year, int month, int day, double temp) {
        return WeatherRecord.builder()
                .recordDate(LocalDate.of(year, month, day))
                .recordTime(LocalTime.of(12, 0))
                .year(year).month(month).day(day)
                .conditionDesc("Clear")
                .temperature(temp)
                .humidity(50.0)
                .pressure(1010.0)
                .build();
    }

    @Test
    @DisplayName("findByMonth returns all records for that month across years")
    void findByMonth() {
        List<WeatherRecord> results = repository.findByMonth(6);
        assertThat(results).hasSize(3);
        assertThat(results).allMatch(r -> r.getMonth() == 6);
    }

    @Test
    @DisplayName("findByMonthAndDay returns records matching month+day across years")
    void findByMonthAndDay() {
        List<WeatherRecord> results = repository.findByMonthAndDay(6, 15);
        assertThat(results).hasSize(2);
        assertThat(results).allMatch(r -> r.getMonth() == 6 && r.getDay() == 15);
    }

    @Test
    @DisplayName("findByRecordDateOrderByRecordTime returns correct single day")
    void findByExactDate() {
        List<WeatherRecord> results = repository.findByRecordDateOrderByRecordTime(
                LocalDate.of(2005, 6, 15));
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTemperature()).isEqualTo(34.0);
    }

    @Test
    @DisplayName("findTemperaturesByYear returns only records with non-null temperature")
    void findTemperaturesByYear() {
        // Add a record with null temperature — should be excluded
        repository.save(WeatherRecord.builder()
                .recordDate(LocalDate.of(2005, 8, 1))
                .recordTime(LocalTime.of(12, 0))
                .year(2005).month(8).day(1)
                .temperature(null)
                .build());

        List<WeatherRecord> results = repository.findTemperaturesByYear(2005);
        assertThat(results).isNotEmpty();
        assertThat(results).allMatch(r -> r.getTemperature() != null);
        assertThat(results).allMatch(r -> r.getYear() == 2005);
    }

    @Test
    @DisplayName("countByYear returns correct count for a given year")
    void countByYear() {
        assertThat(repository.countByYear(2005)).isEqualTo(3);
        assertThat(repository.countByYear(2006)).isEqualTo(2);
        assertThat(repository.countByYear(1990)).isEqualTo(0);
    }

    @Test
    @DisplayName("existsByRecordDate returns true for existing date")
    void existsByRecordDate() {
        assertThat(repository.existsByRecordDate(LocalDate.of(2005, 6, 15))).isTrue();
        assertThat(repository.existsByRecordDate(LocalDate.of(1900, 1, 1))).isFalse();
    }
}
