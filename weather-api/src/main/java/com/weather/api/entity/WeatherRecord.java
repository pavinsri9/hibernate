package com.weather.api.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * JPA entity representing a single hourly weather observation for Delhi.
 * Maps to the "weather_records" table in H2.
 */
@Entity
@Table(
    name = "weather_records",
    indexes = {
        @Index(name = "idx_record_date",  columnList = "record_date"),
        @Index(name = "idx_year_month",   columnList = "year, month"),
        @Index(name = "idx_month_day",    columnList = "month, day")
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Full observation date (e.g. 1996-11-01) */
    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;

    /** Observation time (e.g. 11:00) */
    @Column(name = "record_time")
    private LocalTime recordTime;

    /** Derived year for fast filtering */
    @Column(name = "year", nullable = false)
    private int year;

    /** Derived month (1–12) for fast filtering */
    @Column(name = "month", nullable = false)
    private int month;

    /** Derived day of month (1–31) for fast filtering */
    @Column(name = "day", nullable = false)
    private int day;

    /** Weather condition description (e.g. "Clear", "Fog") */
    @Column(name = "condition_desc")
    private String conditionDesc;

    /** Temperature in °C */
    @Column(name = "temperature")
    private Double temperature;

    /** Relative humidity (%) */
    @Column(name = "humidity")
    private Double humidity;

    /** Atmospheric pressure (hPa). -9999 sentinel values are stored as null. */
    @Column(name = "pressure")
    private Double pressure;

    /** Heat index in °C */
    @Column(name = "heat_index")
    private Double heatIndex;

    /** Dew point in °C */
    @Column(name = "dew_point")
    private Double dewPoint;

    /** Wind speed (km/h) */
    @Column(name = "wind_speed")
    private Double windSpeed;

    /** Wind direction (degrees) */
    @Column(name = "wind_direction")
    private Double windDirection;

    /** Wind direction label (e.g. "North") */
    @Column(name = "wind_direction_label")
    private String windDirectionLabel;

    /** Visibility (km) */
    @Column(name = "visibility")
    private Double visibility;

    /** Precipitation (mm) */
    @Column(name = "precipitation")
    private Double precipitation;

    /** Wind chill in °C */
    @Column(name = "wind_chill")
    private Double windChill;

    /** Wind gust (km/h) */
    @Column(name = "wind_gust")
    private Double windGust;

    /** Fog indicator (0/1) */
    @Column(name = "fog")
    private Integer fog;

    /** Rain indicator (0/1) */
    @Column(name = "rain")
    private Integer rain;

    /** Snow indicator (0/1) */
    @Column(name = "snow")
    private Integer snow;

    /** Hail indicator (0/1) */
    @Column(name = "hail")
    private Integer hail;

    /** Thunder indicator (0/1) */
    @Column(name = "thunder")
    private Integer thunder;

    /** Tornado indicator (0/1) */
    @Column(name = "tornado")
    private Integer tornado;
}
