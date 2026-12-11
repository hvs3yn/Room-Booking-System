package com.roombooking.controller;

import com.roombooking.dto.CreateRoomRequest;
import com.roombooking.dto.RoomResponse;
import com.roombooking.model.Room;
import com.roombooking.service.RoomService;
import com.roombooking.service.params.TimeSlot;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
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

/** REST endpoints for rooms. */
@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Rooms", description = "Room management and free-room search")
public class RoomController {

    private final RoomService roomService;

    /** Creates the controller with the room service. */
    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /** Creates a new room. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new room")
    public RoomResponse createRoom(@RequestBody CreateRoomRequest request) {
        Room room = roomService.createRoom(request.name(), request.capacity());
        return RoomResponse.from(room);
    }

    /** Returns all rooms sorted by name. */
    @GetMapping
    @Operation(summary = "List all rooms")
    public List<RoomResponse> listRooms() {
        return roomService.listRooms().stream()
                .map(RoomResponse::from)
                .toList();
    }

    /** Returns rooms that are free during the given time slot. */
    @GetMapping("/free")
    @Operation(summary = "Find free rooms for a time slot")
    public List<RoomResponse> findFreeRooms(@RequestParam String date,
                                            @RequestParam String startTime,
                                            @RequestParam String endTime,
                                            @RequestParam(required = false) Integer minCapacity) {
        List<Room> rooms = roomService.findFreeRooms(new TimeSlot(date, startTime, endTime), minCapacity);
        return rooms.stream()
                .map(RoomResponse::from)
                .toList();
    }

    /** Returns one room by its id. */
    @GetMapping("/{id}")
    @Operation(summary = "Get a room by id")
    public RoomResponse getRoom(@PathVariable Long id) {
        return RoomResponse.from(roomService.getRoom(id));
    }

    /** Deletes a room that has no bookings. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a room")
    public void deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
    }
}
