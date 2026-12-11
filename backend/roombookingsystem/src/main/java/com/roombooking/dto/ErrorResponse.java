package com.roombooking.dto;

/** JSON error response with a stable code and a human-readable message. */
public record ErrorResponse(ErrorBody error) {

    /** Inner object that holds the error code and message. */
    public record ErrorBody(String code, String message) {
    }

    /** Builds an error response from a code and message. */
    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(new ErrorBody(code, message));
    }
}
