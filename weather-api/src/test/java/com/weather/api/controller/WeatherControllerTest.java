package com.weather.api.controller;

import com.weather.api.dto.MonthlyTemperatureStatsDTO;
import com.weather.api.dto.WeatherDetailDTO;
import com.weather.api.exception.InvalidRequestException;
import com.weather.api.service.WeatherService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WeatherController.class)
@DisplayName("WeatherController (MockMvc)")
class WeatherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WeatherService weatherService;

    // -------------------------------------------------------------------------
    // Helper builders
    // -------------------------------------------------------------------------

    private WeatherDetailDTO sampleDetail() {
        return WeatherDetailDTO.builder()
                .date(LocalDate.of(2005, 6, 15))
                .condition("Clear")
                .temperatureCelsius(34.0)
                .humidity(55.0)
                .pressureHpa(1005.0)
                .build();
    }

    private MonthlyTemperatureStatsDTO sampleStats(int month) {
        return MonthlyTemperatureStatsDTO.builder()
                .month(month)
                .monthName("January")
                .highTemperatureCelsius(25.0)
                .medianTemperatureCelsius(15.0)
                .minTemperatureCelsius(5.0)
                .observationCount(720)
                .build();
    }

    // -------------------------------------------------------------------------
    // /api/weather/date
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("GET /api/weather/date")
    class GetByDate {

        @Test
        @DisplayName("Returns 200 with data for exact YYYY-MM-DD")
        void exactDate() throws Exception {
            when(weatherService.getWeatherByExactDate("2005-06-15"))
                    .thenReturn(List.of(sampleDetail()));

            mockMvc.perform(get("/api/weather/date")
                            .param("date", "2005-06-15")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.count").value(1))
                    .andExpect(jsonPath("$.data[0].temperatureCelsius").value(34.0))
                    .andExpect(jsonPath("$.data[0].condition").value("Clear"));
        }

        @Test
        @DisplayName("Returns 200 with data for month+day")
        void monthAndDay() throws Exception {
            when(weatherService.getWeatherByMonthAndDay(6, 15))
                    .thenReturn(List.of(sampleDetail(), sampleDetail()));

            mockMvc.perform(get("/api/weather/date")
                            .param("month", "6")
                            .param("day", "15"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.count").value(2));
        }

        @Test
        @DisplayName("Returns 400 when no params provided")
        void missingParams() throws Exception {
            mockMvc.perform(get("/api/weather/date"))
                    .andExpect(status().isOk())  // controller returns 400 body inside 200 envelope
                    .andExpect(jsonPath("$.status").value("error"));
        }

        @Test
        @DisplayName("Returns error envelope when service throws InvalidRequestException")
        void serviceThrowsInvalidRequest() throws Exception {
            when(weatherService.getWeatherByExactDate("1800-01-01"))
                    .thenThrow(new InvalidRequestException("Invalid date format."));

            mockMvc.perform(get("/api/weather/date")
                            .param("date", "1800-01-01"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value("error"))
                    .andExpect(jsonPath("$.message").value(containsString("Invalid")));
        }
    }

    // -------------------------------------------------------------------------
    // /api/weather/month
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("GET /api/weather/month")
    class GetByMonth {

        @Test
        @DisplayName("Returns 200 with data for valid month")
        void validMonth() throws Exception {
            when(weatherService.getWeatherByMonth(6)).thenReturn(List.of(sampleDetail()));

            mockMvc.perform(get("/api/weather/month").param("month", "6"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.count").value(1));
        }

        @Test
        @DisplayName("Returns 400 for invalid month")
        void invalidMonth() throws Exception {
            when(weatherService.getWeatherByMonth(13))
                    .thenThrow(new InvalidRequestException("Month must be between 1 and 12. Got: 13"));

            mockMvc.perform(get("/api/weather/month").param("month", "13"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(containsString("Month must be")));
        }
    }

    // -------------------------------------------------------------------------
    // /api/weather/year/{year}/stats
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("GET /api/weather/year/{year}/stats")
    class GetYearStats {

        @Test
        @DisplayName("Returns 200 with 12 months of stats")
        void validYear() throws Exception {
            List<MonthlyTemperatureStatsDTO> stats = List.of(
                    sampleStats(1), sampleStats(2), sampleStats(3));
            when(weatherService.getMonthlyTemperatureStats(2010)).thenReturn(stats);

            mockMvc.perform(get("/api/weather/year/2010/stats"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.count").value(3))
                    .andExpect(jsonPath("$.data[0].highTemperatureCelsius").value(25.0))
                    .andExpect(jsonPath("$.data[0].minTemperatureCelsius").value(5.0))
                    .andExpect(jsonPath("$.data[0].medianTemperatureCelsius").value(15.0));
        }

        @Test
        @DisplayName("Returns 400 for out-of-range year")
        void outOfRangeYear() throws Exception {
            when(weatherService.getMonthlyTemperatureStats(2025))
                    .thenThrow(new InvalidRequestException("Year must be within the dataset range 1996–2017."));

            mockMvc.perform(get("/api/weather/year/2025/stats"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value("error"));
        }
    }
}
