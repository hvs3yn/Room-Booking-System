package com.roombooking.dto;

/** Request body for creating a booking. */
public record CreateBookingRequest(Long roomId, String bookedBy, String purpose,
                                   String date, String startTime, String endTime) {
}
