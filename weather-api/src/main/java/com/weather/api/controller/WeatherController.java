package com.weather.api.controller;

import com.weather.api.dto.ApiResponse;
import com.weather.api.dto.MonthlyTemperatureStatsDTO;
import com.weather.api.dto.WeatherDetailDTO;
import com.weather.api.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing all weather query endpoints under /api/weather.
 *
 * <pre>
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │ Endpoint                                    Description                 │
 * ├─────────────────────────────────────────────────────────────────────────┤
 * │ GET /api/weather/date?date=YYYY-MM-DD       Exact date (all hours)      │
 * │ GET /api/weather/date?month=MM&day=DD       MM-DD across all years      │
 * │ GET /api/weather/month?month=MM             Full month across all years  │
 * │ GET /api/weather/year/{year}/stats          Monthly temp stats for year  │
 * └─────────────────────────────────────────────────────────────────────────┘
 * </pre>
 */
@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
@Tag(name = "Weather", description = "Query Delhi weather observations (1996–2017)")
public class WeatherController {

    private final WeatherService weatherService;

    // =========================================================================
    // 1a. Weather for a specific date — supports two query formats:
    //     • YYYY-MM-DD  →  exact single day, all hourly observations
    //     • MM-DD       →  that month-day pair across every year
    // =========================================================================

    /**
     * Retrieve weather details for a specific date.
     *
     * <p>Accepts two formats via query parameters:
     * <ul>
     *   <li>{@code ?date=YYYY-MM-DD} — all hourly observations on that exact calendar day.</li>
     *   <li>{@code ?month=MM&day=DD} — all observations matching that month-day across every year
     *       in the dataset (e.g. every 15 June from 1996 to 2017).</li>
     * </ul>
     *
     * <p>Examples:
     * <pre>
     * GET /api/weather/date?date=2005-06-15
     * GET /api/weather/date?month=6&day=15
     * </pre>
     */
    @GetMapping("/date")
    @Operation(
        summary = "Weather by date",
        description = "Use `?date=YYYY-MM-DD` for a specific day, or `?month=MM&day=DD` for that calendar date across all years."
    )
    public ResponseEntity<ApiResponse<List<WeatherDetailDTO>>> getWeatherByDate(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer day) {

        List<WeatherDetailDTO> results;
        String message;

        if (date != null) {
            // Exact YYYY-MM-DD lookup
            results = weatherService.getWeatherByExactDate(date);
            message = "Weather observations for " + date;
        } else if (month != null && day != null) {
            // MM-DD across all years
            results = weatherService.getWeatherByMonthAndDay(month, day);
            message = String.format("Weather observations for month=%d day=%d across all years", month, day);
        } else {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Provide either ?date=YYYY-MM-DD or both ?month=MM&day=DD"));
        }

        return ResponseEntity.ok(ApiResponse.success(results, results.size(), message));
    }

    // =========================================================================
    // 1b. Weather for an entire month across the full dataset
    // =========================================================================

    /**
     * Retrieve all weather observations for a given month (1–12) across every
     * year in the dataset.
     *
     * <p>Example:
     * <pre>
     * GET /api/weather/month?month=6
     * </pre>
     */
    @GetMapping("/month")
    @Operation(summary = "Weather by month", description = "All observations for a given month (1–12) across every year.")
    public ResponseEntity<ApiResponse<List<WeatherDetailDTO>>> getWeatherByMonth(
            @RequestParam int month) {

        List<WeatherDetailDTO> results = weatherService.getWeatherByMonth(month);
        String message = String.format("All weather observations for month=%d across all years", month);
        return ResponseEntity.ok(ApiResponse.success(results, results.size(), message));
    }

    // =========================================================================
    // 2. Monthly temperature statistics (high / median / min) for a year
    // =========================================================================

    /**
     * Retrieve high, median, and minimum temperature for each month of the
     * specified year.
     *
     * <p>Example:
     * <pre>
     * GET /api/weather/year/2010/stats
     * </pre>
     */
    @GetMapping("/year/{year}/stats")
    @Operation(summary = "Monthly temperature stats", description = "High, median, and minimum temperature per month for the given year (1996–2017).")
    public ResponseEntity<ApiResponse<List<MonthlyTemperatureStatsDTO>>> getMonthlyStats(
            @Parameter(description = "Calendar year between 1996 and 2017", example = "2010")
            @PathVariable int year) {

        List<MonthlyTemperatureStatsDTO> stats = weatherService.getMonthlyTemperatureStats(year);
        String message = String.format("Monthly temperature statistics for year %d", year);
        return ResponseEntity.ok(ApiResponse.success(stats, stats.size(), message));
    }
}
