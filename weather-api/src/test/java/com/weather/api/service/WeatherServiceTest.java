package com.weather.api.service;

import com.weather.api.dto.MonthlyTemperatureStatsDTO;
import com.weather.api.dto.WeatherDetailDTO;
import com.weather.api.entity.WeatherRecord;
import com.weather.api.exception.InvalidRequestException;
import com.weather.api.repository.WeatherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WeatherService")
class WeatherServiceTest {

    @Mock
    private WeatherRepository weatherRepository;

    @InjectMocks
    private WeatherService weatherService;

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private WeatherRecord record(int year, int month, double temp) {
        return WeatherRecord.builder()
                .recordDate(LocalDate.of(year, month, 15))
                .recordTime(LocalTime.of(12, 0))
                .year(year)
                .month(month)
                .day(15)
                .conditionDesc("Clear")
                .temperature(temp)
                .humidity(50.0)
                .pressure(1010.0)
                .heatIndex(null)
                .build();
    }

    // -------------------------------------------------------------------------
    // getWeatherByMonth
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getWeatherByMonth")
    class GetWeatherByMonth {

        @Test
        @DisplayName("Returns DTOs for valid month")
        void returnsRecordsForValidMonth() {
            when(weatherRepository.findByMonth(6))
                    .thenReturn(List.of(record(2005, 6, 34.0), record(2006, 6, 36.0)));

            List<WeatherDetailDTO> result = weatherService.getWeatherByMonth(6);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getTemperatureCelsius()).isEqualTo(34.0);
            verify(weatherRepository).findByMonth(6);
        }

        @Test
        @DisplayName("Throws on month < 1")
        void throwsForMonthZero() {
            assertThatThrownBy(() -> weatherService.getWeatherByMonth(0))
                    .isInstanceOf(InvalidRequestException.class)
                    .hasMessageContaining("Month must be between 1 and 12");
        }

        @Test
        @DisplayName("Throws on month > 12")
        void throwsForMonth13() {
            assertThatThrownBy(() -> weatherService.getWeatherByMonth(13))
                    .isInstanceOf(InvalidRequestException.class)
                    .hasMessageContaining("Month must be between 1 and 12");
        }
    }

    // -------------------------------------------------------------------------
    // getWeatherByMonthAndDay
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getWeatherByMonthAndDay")
    class GetWeatherByMonthAndDay {

        @Test
        @DisplayName("Returns DTOs for valid month/day")
        void returnsRecords() {
            when(weatherRepository.findByMonthAndDay(6, 15))
                    .thenReturn(List.of(record(2000, 6, 32.0)));

            List<WeatherDetailDTO> result = weatherService.getWeatherByMonthAndDay(6, 15);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getCondition()).isEqualTo("Clear");
        }

        @Test
        @DisplayName("Throws on invalid day")
        void throwsForDay32() {
            assertThatThrownBy(() -> weatherService.getWeatherByMonthAndDay(1, 32))
                    .isInstanceOf(InvalidRequestException.class)
                    .hasMessageContaining("Day must be between 1 and 31");
        }
    }

    // -------------------------------------------------------------------------
    // getWeatherByExactDate
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getWeatherByExactDate")
    class GetWeatherByExactDate {

        @Test
        @DisplayName("Returns DTOs for a valid ISO date")
        void returnsRecordsForValidDate() {
            LocalDate date = LocalDate.of(2005, 6, 15);
            when(weatherRepository.findByRecordDateOrderByRecordTime(date))
                    .thenReturn(List.of(record(2005, 6, 35.0)));

            List<WeatherDetailDTO> result = weatherService.getWeatherByExactDate("2005-06-15");

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getDate()).isEqualTo(date);
        }

        @Test
        @DisplayName("Throws for an unparseable date string")
        void throwsForBadDate() {
            assertThatThrownBy(() -> weatherService.getWeatherByExactDate("15-06-2005"))
                    .isInstanceOf(InvalidRequestException.class)
                    .hasMessageContaining("Invalid date format");
        }
    }

    // -------------------------------------------------------------------------
    // getMonthlyTemperatureStats
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("getMonthlyTemperatureStats")
    class GetMonthlyTemperatureStats {

        @Test
        @DisplayName("Computes correct high, median, min for a single month")
        void computesStatsCorrectly() {
            // Five temperature readings for January 2010
            List<WeatherRecord> records = List.of(
                    record(2010, 1, 10.0),
                    record(2010, 1, 14.0),
                    record(2010, 1, 16.0),   // median
                    record(2010, 1, 20.0),
                    record(2010, 1, 25.0)
            );
            when(weatherRepository.findTemperaturesByYear(2010)).thenReturn(records);

            List<MonthlyTemperatureStatsDTO> stats = weatherService.getMonthlyTemperatureStats(2010);

            assertThat(stats).hasSize(1);
            MonthlyTemperatureStatsDTO jan = stats.get(0);
            assertThat(jan.getMonth()).isEqualTo(1);
            assertThat(jan.getMonthName()).isEqualTo("January");
            assertThat(jan.getHighTemperatureCelsius()).isEqualTo(25.0);
            assertThat(jan.getMedianTemperatureCelsius()).isEqualTo(16.0);
            assertThat(jan.getMinTemperatureCelsius()).isEqualTo(10.0);
            assertThat(jan.getObservationCount()).isEqualTo(5);
        }

        @Test
        @DisplayName("Computes even-list median as average of two middle values")
        void computesEvenMedian() {
            List<WeatherRecord> records = List.of(
                    record(2010, 6, 30.0),
                    record(2010, 6, 34.0),
                    record(2010, 6, 36.0),
                    record(2010, 6, 40.0)
            );
            when(weatherRepository.findTemperaturesByYear(2010)).thenReturn(records);

            List<MonthlyTemperatureStatsDTO> stats = weatherService.getMonthlyTemperatureStats(2010);

            assertThat(stats.get(0).getMedianTemperatureCelsius()).isEqualTo(35.0);
        }

        @Test
        @DisplayName("Throws for out-of-range year")
        void throwsForYearOutOfRange() {
            assertThatThrownBy(() -> weatherService.getMonthlyTemperatureStats(2025))
                    .isInstanceOf(InvalidRequestException.class)
                    .hasMessageContaining("1996–2017");
        }

        @Test
        @DisplayName("Throws when no data found for the year")
        void throwsWhenNoData() {
            when(weatherRepository.findTemperaturesByYear(2001)).thenReturn(List.of());

            assertThatThrownBy(() -> weatherService.getMonthlyTemperatureStats(2001))
                    .isInstanceOf(InvalidRequestException.class)
                    .hasMessageContaining("No temperature data");
        }

        @Test
        @DisplayName("Stats span multiple months correctly")
        void handlesMultipleMonths() {
            List<WeatherRecord> records = List.of(
                    record(2010, 1, 10.0),
                    record(2010, 1, 20.0),
                    record(2010, 3, 25.0),
                    record(2010, 3, 35.0)
            );
            when(weatherRepository.findTemperaturesByYear(2010)).thenReturn(records);

            List<MonthlyTemperatureStatsDTO> stats = weatherService.getMonthlyTemperatureStats(2010);

            assertThat(stats).hasSize(2);
            assertThat(stats.get(0).getMonth()).isEqualTo(1);
            assertThat(stats.get(1).getMonth()).isEqualTo(3);
        }
    }
}
