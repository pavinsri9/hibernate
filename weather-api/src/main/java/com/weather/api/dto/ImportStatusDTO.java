package com.weather.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

/**
 * Reports the current state of the CSV data import and
 * a basic breakdown of records per year in the database.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ImportStatusDTO {

    /** Total number of records stored in the database */
    private long totalRecords;

    /** Year of the earliest record */
    private Integer earliestYear;

    /** Year of the most recent record */
    private Integer latestYear;

    /** Whether the database has been populated */
    private boolean dataLoaded;

    /** Human-readable summary */
    private String summary;
}
