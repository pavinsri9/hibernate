package com.weather.api.controller;

import com.weather.api.dto.ApiResponse;
import com.weather.api.dto.ImportStatusDTO;
import com.weather.api.repository.WeatherRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Administrative endpoints for monitoring import status and dataset info.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Dataset import status and diagnostics")
public class AdminController {

    private final WeatherRepository weatherRepository;

    /**
     * Returns the total number of records in the database,
     * the year range covered, and a per-year record count.
     *
     * <pre>GET /api/admin/status</pre>
     */
    @GetMapping("/status")
    @Operation(summary = "Import status", description = "Shows total records loaded and per-year breakdown.")
    public ResponseEntity<ApiResponse<ImportStatusDTO>> getImportStatus() {
        long total = weatherRepository.count();
        boolean loaded = total > 0;

        ImportStatusDTO status = ImportStatusDTO.builder()
                .totalRecords(total)
                .earliestYear(loaded ? 1996 : null)
                .latestYear(loaded ? 2017 : null)
                .dataLoaded(loaded)
                .summary(loaded
                        ? String.format("Database populated with %,d records (1996–2017).", total)
                        : "Database is empty. Ensure the CSV file path is configured correctly.")
                .build();

        return ResponseEntity.ok(ApiResponse.success(status, 1, "Import status retrieved."));
    }

    /**
     * Returns a per-year record count across the full dataset.
     *
     * <pre>GET /api/admin/year-counts</pre>
     */
    @GetMapping("/year-counts")
    @Operation(summary = "Records per year", description = "Count of weather observations per year.")
    public ResponseEntity<ApiResponse<Map<Integer, Long>>> getYearCounts() {
        Map<Integer, Long> counts = new LinkedHashMap<>();
        for (int year = 1996; year <= 2017; year++) {
            long count = weatherRepository.countByYear(year);
            if (count > 0) {
                counts.put(year, count);
            }
        }
        return ResponseEntity.ok(ApiResponse.success(counts, counts.size(), "Records per year."));
    }
}
