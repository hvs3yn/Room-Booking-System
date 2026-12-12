package com.roombooking.dto;

/** Request body for creating a room. */
public record CreateRoomRequest(String name, Integer capacity) {
}
