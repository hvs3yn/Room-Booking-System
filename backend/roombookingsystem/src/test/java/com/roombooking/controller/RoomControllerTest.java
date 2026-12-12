package com.roombooking.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.roombooking.exception.DuplicateRoomNameException;
import com.roombooking.exception.InvalidInputException;
import com.roombooking.exception.RoomInUseException;
import com.roombooking.exception.RoomNotFoundException;
import com.roombooking.model.Room;
import com.roombooking.service.RoomService;
import com.roombooking.service.params.TimeSlot;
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

@WebMvcTest(RoomController.class)
@Import(GlobalExceptionHandler.class)
class RoomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoomService roomService;

    @Test
    @DisplayName("POST /api/rooms returns 201 and the created room")
    void createRoom_returnsCreatedRoom() throws Exception {
        when(roomService.createRoom("Lab 101", 30)).thenReturn(room(1L, "Lab 101", 30));

        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lab 101\",\"capacity\":30}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Lab 101"))
                .andExpect(jsonPath("$.capacity").value(30));
    }

    @Test
    @DisplayName("POST /api/rooms returns 409 for a duplicate room name")
    void createRoom_duplicateName_returnsConflict() throws Exception {
        when(roomService.createRoom("Lab 101", 30)).thenThrow(new DuplicateRoomNameException("Lab 101"));

        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lab 101\",\"capacity\":30}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("DUPLICATE_ROOM_NAME"))
                .andExpect(jsonPath("$.error.message").value("A room named 'Lab 101' already exists."));
    }

    @Test
    @DisplayName("POST /api/rooms returns 400 for invalid input")
    void createRoom_invalidInput_returnsBadRequest() throws Exception {
        when(roomService.createRoom("", 30)).thenThrow(new InvalidInputException("Room name must not be empty."));

        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"capacity\":30}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.error.message").value("Room name must not be empty."));
    }

    @Test
    @DisplayName("POST /api/rooms returns 400 for broken JSON")
    void createRoom_brokenJson_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lab 101\",\"capacity\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.error.message").value("Request body is invalid or has wrong types."));
    }

    @Test
    @DisplayName("POST /api/rooms returns 400 for wrong field type")
    void createRoom_wrongType_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lab 101\",\"capacity\":\"abc\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.error.message").value("Request body is invalid or has wrong types."));
    }

    @Test
    @DisplayName("GET /api/rooms/free returns 200 and passes parameters to the service")
    void findFreeRooms_returnsRooms() throws Exception {
        when(roomService.findFreeRooms(new TimeSlot("2030-12-01", "10:00", "11:00"), 20))
                .thenReturn(List.of(room(2L, "B-201", 40)));

        mockMvc.perform(get("/api/rooms/free")
                        .param("date", "2030-12-01")
                        .param("startTime", "10:00")
                        .param("endTime", "11:00")
                        .param("minCapacity", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].name").value("B-201"))
                .andExpect(jsonPath("$[0].capacity").value(40));

        verify(roomService).findFreeRooms(new TimeSlot("2030-12-01", "10:00", "11:00"), 20);
    }

    @Test
    @DisplayName("GET /api/rooms/free without date returns 400")
    void findFreeRooms_missingDate_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/rooms/free")
                        .param("startTime", "10:00")
                        .param("endTime", "11:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.error.message").value("Parameter 'date' is required."));
    }

    @Test
    @DisplayName("GET /api/rooms/abc returns 400 for an invalid id type")
    void getRoom_invalidIdType_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/rooms/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.error.message").value("Parameter 'id' has an invalid value."));
    }

    @Test
    @DisplayName("GET /api/rooms/99 returns 404 when the room is missing")
    void getRoom_missing_returnsNotFound() throws Exception {
        when(roomService.getRoom(99L)).thenThrow(new RoomNotFoundException(99L));

        mockMvc.perform(get("/api/rooms/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("ROOM_NOT_FOUND"))
                .andExpect(jsonPath("$.error.message").value("Room with id 99 was not found."));
    }

    @Test
    @DisplayName("DELETE /api/rooms/1 returns 204")
    void deleteRoom_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/rooms/1"))
                .andExpect(status().isNoContent());

        verify(roomService).deleteRoom(1L);
    }

    @Test
    @DisplayName("DELETE /api/rooms/1 returns 409 when the room has bookings")
    void deleteRoom_roomInUse_returnsConflict() throws Exception {
        doThrow(new RoomInUseException("Lab 101")).when(roomService).deleteRoom(1L);

        mockMvc.perform(delete("/api/rooms/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("ROOM_IN_USE"))
                .andExpect(jsonPath("$.error.message").value("Room 'Lab 101' has bookings and cannot be deleted."));
    }

    private Room room(Long id, String name, int capacity) {
        Room room = new Room(name, capacity);
        ReflectionTestUtils.setField(room, "id", id);
        return room;
    }
}

