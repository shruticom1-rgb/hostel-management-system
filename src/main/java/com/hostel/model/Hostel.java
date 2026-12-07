package com.hostel.model;

public record Hostel(
        long hostelId,
        String hostelName,
        String hostelType,
        Integer totalRooms,
        String address) {
}
