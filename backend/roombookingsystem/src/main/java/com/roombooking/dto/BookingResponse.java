package com.roombooking.dto;

import com.roombooking.model.Booking;
import com.roombooking.service.TimeRules;

/** JSON response for a booking. */
public record BookingResponse(Long id, Long roomId, String roomName, String bookedBy,
                              String purpose, String date, String startTime, String endTime) {

    /** Builds a response from a booking entity and its room name. */
    public static BookingResponse from(Booking booking, String roomName) {
        return new BookingResponse(
                booking.getId(),
                booking.getRoomId(),
                roomName,
                booking.getBookedBy(),
                booking.getPurpose(),
                booking.getBookingDate().toString(),
                TimeRules.formatTime(booking.getStartTime()),
                TimeRules.formatTime(booking.getEndTime()));
    }
}
