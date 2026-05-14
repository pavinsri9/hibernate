package com.weather.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

/**
 * Response DTO carrying high / median / minimum temperature statistics
 * for a single month within a given year.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MonthlyTemperatureStatsDTO {

    /** Calendar month number (1 = January … 12 = December) */
    private int month;

    /** Human-readable month name */
    private String monthName;

    /** Highest recorded temperature (°C) for the month */
    private Double highTemperatureCelsius;

    /** Median temperature (°C) for the month */
    private Double medianTemperatureCelsius;

    /** Lowest recorded temperature (°C) for the month */
    private Double minTemperatureCelsius;

    /** Number of observations used to compute the stats */
    private long observationCount;
}
