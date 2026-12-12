package com.roombooking.controller;

import com.roombooking.dto.BookingResponse;
import com.roombooking.dto.CreateBookingRequest;
import com.roombooking.model.Booking;
import com.roombooking.service.BookingService;
import com.roombooking.service.RoomService;
import com.roombooking.service.params.NewBooking;
import com.roombooking.service.params.TimeSlot;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for bookings. */
@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Bookings", description = "Booking management")
public class BookingController {

    private final BookingService bookingService;
    private final RoomService roomService;

    /** Creates the controller with the services it needs. */
    public BookingController(BookingService bookingService, RoomService roomService) {
        this.bookingService = bookingService;
        this.roomService = roomService;
    }

    /** Creates a new booking. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new booking")
    public BookingResponse createBooking(@RequestBody CreateBookingRequest request) {
        NewBooking newBooking = new NewBooking(
                request.roomId(),
                request.bookedBy(),
                request.purpose(),
                new TimeSlot(request.date(), request.startTime(), request.endTime()));
        Booking booking = bookingService.createBooking(newBooking);
        return BookingResponse.from(booking, roomNameFor(booking.getRoomId()));
    }

    /** Returns bookings, optionally filtered by room and/or date. */
    @GetMapping
    @Operation(summary = "List bookings")
    public List<BookingResponse> listBookings(@RequestParam(required = false) Long roomId,
                                              @RequestParam(required = false) String date) {
        Map<Long, String> roomNames = roomNames();
        return bookingService.listBookings(roomId, date).stream()
                .map(booking -> BookingResponse.from(booking, roomNames.get(booking.getRoomId())))
                .toList();
    }

    /** Returns one booking by its id. */
    @GetMapping("/{id}")
    @Operation(summary = "Get a booking by id")
    public BookingResponse getBooking(@PathVariable Long id) {
        Booking booking = bookingService.getBooking(id);
        return BookingResponse.from(booking, roomNameFor(booking.getRoomId()));
    }

    /** Cancels (deletes) a booking. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cancel a booking")
    public void cancelBooking(@PathVariable Long id) {
        bookingService.cancelBooking(id);
    }

    private String roomNameFor(Long roomId) {
        return roomService.getRoom(roomId).getName();
    }

    private Map<Long, String> roomNames() {
        return roomService.listRooms().stream()
                .collect(Collectors.toMap(room -> room.getId(), room -> room.getName()));
    }
}
