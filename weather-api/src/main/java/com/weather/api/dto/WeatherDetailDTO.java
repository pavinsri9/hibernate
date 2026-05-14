package com.weather.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.weather.api.entity.WeatherRecord;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Response DTO for a single weather observation.
 * Null fields are omitted from the JSON response.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeatherDetailDTO {

    private LocalDate date;
    private LocalTime time;

    private String condition;
    private Double temperatureCelsius;
    private Double humidity;
    private Double pressureHpa;
    private Double heatIndexCelsius;

    /** Factory method to map from entity to DTO. */
    public static WeatherDetailDTO from(WeatherRecord record) {
        return WeatherDetailDTO.builder()
                .date(record.getRecordDate())
                .time(record.getRecordTime())
                .condition(record.getConditionDesc())
                .temperatureCelsius(record.getTemperature())
                .humidity(record.getHumidity())
                .pressureHpa(record.getPressure())
                .heatIndexCelsius(record.getHeatIndex())
                .build();
    }
}
