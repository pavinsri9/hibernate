package com.weather.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/**
 * Generic envelope wrapping every API response.
 *
 * <pre>
 * {
 *   "status": "success",
 *   "message": "...",
 *   "count": 42,
 *   "data": [ ... ],
 *   "timestamp": "2024-01-01T00:00:00Z"
 * }
 * </pre>
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private String status;
    private String message;
    private Integer count;
    private T data;

    @Builder.Default
    private Instant timestamp = Instant.now();

    public static <T> ApiResponse<T> success(T data, int count, String message) {
        return ApiResponse.<T>builder()
                .status("success")
                .message(message)
                .count(count)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .status("error")
                .message(message)
                .build();
    }
}
