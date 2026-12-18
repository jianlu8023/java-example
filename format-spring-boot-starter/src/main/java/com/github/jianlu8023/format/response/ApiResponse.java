package com.github.jianlu8023.format.response;

import lombok.*;

import java.io.*;
import java.util.*;


/**
 * Unified API response wrapper
 * @param <T> Data type
 */
@Getter
@Setter
public class ApiResponse<T> implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * Response status code
     */
    private Integer code;

    /**
     * Response message
     */
    private String message;

    /**
     * Response data
     */
    private T data;

    /**
     * Success flag
     */
    private Boolean success;

    private ApiResponse() {
    }

    private ApiResponse(ResponseStatus status, T data, Boolean success) {
        this.code = status.getCode();
        this.message = status.getMessage();
        this.data = data;
        this.success = success;
    }


    private ApiResponse(Integer code, String message, T data, Boolean success) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.success = success;
    }

    private ApiResponse(Integer code, String message, Boolean success) {
        this.code = code;
        this.message = message;
        this.success = success;
    }

    /**
     * Create a success response with default status
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>(ResponseStatus.SUCCESS.getCode(), ResponseStatus.SUCCESS.getMessage(), true);
    }

    /**
     * Create a success response with data
     * @param data Response data
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(ResponseStatus.SUCCESS.getCode(), ResponseStatus.SUCCESS.getMessage(), data, true);
    }

    /**
     * Create a success response with custom status and data
     * @param status Response status
     * @param data Response data
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> success(ResponseStatus status, T data) {
        return new ApiResponse<>(status, data, true);
    }

    /**
     * Create a success response with custom message and data
     * @param message Custom message
     * @param data Response data
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(ResponseStatus.SUCCESS.getCode(), message, data, true);
    }

    /**
     * Create a success response with custom code, message and data
     * @param code Custom code
     * @param message Custom message
     * @param data Response data
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> success(Integer code, String message, T data) {
        return new ApiResponse<>(code, message, data, true);
    }

    /**
     * Create an error response with custom message
     * @param message Error message
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(ResponseStatus.BUSINESS_ERROR.getCode(), message, false);
    }

    /**
     * Create an error response with custom code and message
     * @param code Error code
     * @param message Error message
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> error(Integer code, String message) {
        return new ApiResponse<>(code, message, false);
    }

    /**
     * Create an error response with default internal server error status
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> error() {
        return new ApiResponse<>(ResponseStatus.INTERNAL_SERVER_ERROR.getCode(),
                ResponseStatus.INTERNAL_SERVER_ERROR.getMessage(), false);
    }

    /**
     * Create an error response with custom status
     * @param responseStatus Response status
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> error(ResponseStatus responseStatus) {
        return new ApiResponse<>(responseStatus.getCode(), responseStatus.getMessage(), false);
    }

    /**
     * Create an error response with custom status and data
     * @param responseStatus Response status
     * @param data Response data
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> error(ResponseStatus responseStatus, T data) {
        return new ApiResponse<>(responseStatus.getCode(), responseStatus.getMessage(), data, false);
    }

    /**
     * Create an error response with custom message and data
     * @param message Error message
     * @param data Response data
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> error(String message, T data) {
        return new ApiResponse<>(ResponseStatus.BUSINESS_ERROR.getCode(), message, data, false);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ApiResponse<?> that = (ApiResponse<?>) o;
        return Objects.equals(code, that.code) && Objects.equals(message, that.message) && Objects.equals(data, that.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, message, data);
    }

    @Override
    public String toString() {
        return "ApiResponse{" +
                       "code=" + code +
                       ", message='" + message + '\'' +
                       ", data=" + data +
                       ", success=" + success +
                       '}';
    }
}