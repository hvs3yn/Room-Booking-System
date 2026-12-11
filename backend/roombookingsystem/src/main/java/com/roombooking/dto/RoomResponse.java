package com.roombooking.dto;

import com.roombooking.model.Room;

/** JSON response for a room. */
public record RoomResponse(Long id, String name, int capacity) {

    /** Builds a response from a room entity. */
    public static RoomResponse from(Room room) {
        return new RoomResponse(room.getId(), room.getName(), room.getCapacity());
    }
}
