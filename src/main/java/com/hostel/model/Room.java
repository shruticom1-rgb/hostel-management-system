package com.hostel.model;

public class Room {
    private final long roomId;
    private final long hostelId;
    private final String roomNumber;
    private final String roomType;
    private final int capacity;
    private final int occupiedBeds;
    private final String roomStatus;
    private boolean occupied;
    private String bookedBy;

    public Room(long roomId, long hostelId, String roomNumber, String roomType, int capacity,
                int occupiedBeds, String roomStatus, boolean occupied, String bookedBy) {
        this.roomId = roomId;
        this.hostelId = hostelId;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.capacity = capacity;
        this.occupiedBeds = occupiedBeds;
        this.roomStatus = roomStatus;
        this.occupied = occupied;
        this.bookedBy = bookedBy;
    }

    public long getRoomId() { return roomId; }

    public long getHostelId() { return hostelId; }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getRoomType() {
        return roomType;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getOccupiedBeds() { return occupiedBeds; }

    public String getRoomStatus() { return roomStatus; }

    public boolean isOccupied() {
        return occupied;
    }

    public String getBookedBy() {
        return bookedBy;
    }

    public void book(String username) {
        occupied = true;
        bookedBy = username;
    }
}
