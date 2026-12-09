package com.roombooking.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.roombooking.exception.BookingConflictException;
import com.roombooking.exception.BookingNotFoundException;
import com.roombooking.model.Booking;
import com.roombooking.model.Room;
import com.roombooking.service.BookingService;
import com.roombooking.service.RoomService;
import com.roombooking.service.params.NewBooking;
import com.roombooking.service.params.TimeSlot;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookingController.class)
@Import(GlobalExceptionHandler.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService bookingService;

    @MockitoBean
    private RoomService roomService;

    @Test
    @DisplayName("POST /api/bookings returns 201 with room name and HH:mm times")
    void createBooking_returnsCreatedBooking() throws Exception {
        when(bookingService.createBooking(new NewBooking(1L, "Aydan", "Study", new TimeSlot("2030-12-01", "10:00", "11:30"))))
                .thenReturn(booking(7L, 1L, "Aydan", "Study", "2030-12-01", "10:00", "11:30"));
        when(roomService.getRoom(1L)).thenReturn(room(1L, "Lab 101", 30));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"roomId":1,"bookedBy":"Aydan","purpose":"Study","date":"2030-12-01","startTime":"10:00","endTime":"11:30"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.roomId").value(1))
                .andExpect(jsonPath("$.roomName").value("Lab 101"))
                .andExpect(jsonPath("$.bookedBy").value("Aydan"))
                .andExpect(jsonPath("$.purpose").value("Study"))
                .andExpect(jsonPath("$.date").value("2030-12-01"))
                .andExpect(jsonPath("$.startTime").value("10:00"))
                .andExpect(jsonPath("$.endTime").value("11:30"));
    }

    @Test
    @DisplayName("POST /api/bookings returns 409 for a booking conflict")
    void createBooking_conflict_returnsConflict() throws Exception {
        when(bookingService.createBooking(any(NewBooking.class)))
                .thenThrow(new BookingConflictException("Room 'Lab 101' is already booked from 10:00 to 11:30 on 2030-12-01."));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"roomId":1,"bookedBy":"Onur","purpose":null,"date":"2030-12-01","startTime":"11:00","endTime":"12:00"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("BOOKING_CONFLICT"))
                .andExpect(jsonPath("$.error.message").value("Room 'Lab 101' is already booked from 10:00 to 11:30 on 2030-12-01."));
    }

    @Test
    @DisplayName("GET /api/bookings passes both filters to the service")
    void listBookings_passesFilters() throws Exception {
        when(roomService.listRooms()).thenReturn(List.of(room(1L, "Lab 101", 30)));
        when(bookingService.listBookings(1L, "2030-12-01"))
                .thenReturn(List.of(booking(5L, 1L, "Aydan", "Study", "2030-12-01", "10:00", "11:00")));

        mockMvc.perform(get("/api/bookings").param("roomId", "1").param("date", "2030-12-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].roomName").value("Lab 101"));

        verify(bookingService).listBookings(1L, "2030-12-01");
    }

    @Test
    @DisplayName("GET /api/bookings/5 returns 404 when booking is missing")
    void getBooking_missing_returnsNotFound() throws Exception {
        when(bookingService.getBooking(5L)).thenThrow(new BookingNotFoundException(5L));

        mockMvc.perform(get("/api/bookings/5"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("BOOKING_NOT_FOUND"))
                .andExpect(jsonPath("$.error.message").value("Booking with id 5 was not found."));
    }

    @Test
    @DisplayName("DELETE /api/bookings/5 returns 204")
    void cancelBooking_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/bookings/5"))
                .andExpect(status().isNoContent());

        verify(bookingService).cancelBooking(5L);
    }

    @Test
    @DisplayName("Unexpected exception returns 500 INTERNAL_ERROR")
    void unexpectedError_returnsInternalError() throws Exception {
        when(roomService.listRooms()).thenThrow(new RuntimeException("boom"));

        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.error.message").value("An unexpected error occurred."));
    }

    private Booking booking(Long id, Long roomId, String bookedBy, String purpose,
                            String date, String start, String end) {
        Booking booking = new Booking(roomId, bookedBy, purpose,
                LocalDate.parse(date), LocalTime.parse(start), LocalTime.parse(end));
        ReflectionTestUtils.setField(booking, "id", id);
        return booking;
    }

    private Room room(Long id, String name, int capacity) {
        Room room = new Room(name, capacity);
        ReflectionTestUtils.setField(room, "id", id);
        return room;
    }
}
