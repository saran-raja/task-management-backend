package com.example.taskmanagement.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * A generic response wrapper for API responses.
 *
 * @param <T> The type of the payload data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomResponse<T> {
    private boolean success;
    private int status;
    private String message;
    private T data;
    private ErrorResponse error;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ErrorResponse {
        private Integer code;
        private String errorCode;
        private String[] details;
    }

    /**
     * Creates a successful response with data
     *
     * @param <T>    The type of the payload data
     * @param data   The response data
     * @param status The HTTP status
     * @return A successful CustomResponse
     */
    public static <T> CustomResponse<T> success(T data, HttpStatus status) {
        return CustomResponse.<T>builder()
                .success(true)
                .status(status.value())
                .message("Operation completed successfully")
                .data(data)
                .build();
    }

    /**
     * Creates a successful response with data and custom message
     *
     * @param <T>     The type of the payload data
     * @param data    The response data
     * @param message The success message
     * @param status  The HTTP status
     * @return A successful CustomResponse
     */
    public static <T> CustomResponse<T> success(T data, String message, HttpStatus status) {
        return CustomResponse.<T>builder()
                .success(true)
                .status(status.value())
                .message(message)
                .data(data)
                .build();
    }
    
    public static <T> CustomResponse<T> success(T data, String message, HttpStatus status, String errorCode) {
        return CustomResponse.<T>builder()
                .success(true)
                .status(status.value())
                .message(message)
                .data(data)
                .error(ErrorResponse.builder()
                        .errorCode(errorCode)
                        .build())
                .build();
    }

    /**
     * Creates an error response
     *
     * @param <T>     The type of the payload data (can be Void)
     * @param message The error message
     * @param status  The HTTP status
     * @param errors  Optional error details
     * @return An error CustomResponse
     */
    public static <T> CustomResponse<T> error(String message, HttpStatus status, String... errors) {
        return error(message, status, null, errors);
    }
    
    public static <T> CustomResponse<T> error(String message, HttpStatus status, String errorCode, String... errors) {
        return CustomResponse.<T>builder()
                .success(false)
                .status(status.value())
                .message(message)
                .error(ErrorResponse.builder()
                        .code(status.value())
                        .errorCode(errorCode)
                        .details(errors.length > 0 ? errors : null)
                        .build())
                .build();
    }

    /**
     * Converts the response to a ResponseEntity for use in controllers
     *
     * @return ResponseEntity containing this response
     */
    public ResponseEntity<CustomResponse<T>> toResponseEntity() {
        return ResponseEntity.status(this.status).body(this);
    }


}
