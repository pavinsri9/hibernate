package com.weather.api.repository;

import com.weather.api.entity.WeatherRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Data access layer for WeatherRecord entities.
 * Custom JPQL queries support the two primary API use-cases:
 *   1. Retrieve observations for a specific date or month across all years.
 *   2. Retrieve temperature data per month for a given year (stats computed in service).
 */
@Repository
public interface WeatherRepository extends JpaRepository<WeatherRecord, Long> {

    // -----------------------------------------------------------------------
    // Use-case 1a: All observations for a specific calendar date (MM-DD)
    //              across every year in the dataset.
    // -----------------------------------------------------------------------
    @Query("SELECT w FROM WeatherRecord w WHERE w.month = :month AND w.day = :day ORDER BY w.recordDate, w.recordTime")
    List<WeatherRecord> findByMonthAndDay(@Param("month") int month, @Param("day") int day);

    // -----------------------------------------------------------------------
    // Use-case 1b: All observations for a specific month (1–12)
    //              across every year in the dataset.
    // -----------------------------------------------------------------------
    @Query("SELECT w FROM WeatherRecord w WHERE w.month = :month ORDER BY w.recordDate, w.recordTime")
    List<WeatherRecord> findByMonth(@Param("month") int month);

    // -----------------------------------------------------------------------
    // Use-case 2: Temperature observations per month for a given year.
    //             Returns only records that have a non-null temperature,
    //             ordered so the service can compute high / median / min easily.
    // -----------------------------------------------------------------------
    @Query("""
           SELECT w FROM WeatherRecord w
           WHERE w.year = :year
             AND w.temperature IS NOT NULL
           ORDER BY w.month, w.temperature
           """)
    List<WeatherRecord> findTemperaturesByYear(@Param("year") int year);

    // -----------------------------------------------------------------------
    // Convenience: exact date lookup (single day, all hours)
    // -----------------------------------------------------------------------
    List<WeatherRecord> findByRecordDateOrderByRecordTime(LocalDate recordDate);

    // -----------------------------------------------------------------------
    // Existence check: used by CsvDataLoader to skip re-import on restart
    // -----------------------------------------------------------------------
    boolean existsByRecordDate(LocalDate recordDate);

    // -----------------------------------------------------------------------
    // Total record count (used for import diagnostics)
    // -----------------------------------------------------------------------
    @Query("SELECT COUNT(w) FROM WeatherRecord w WHERE w.year = :year")
    long countByYear(@Param("year") int year);
}
