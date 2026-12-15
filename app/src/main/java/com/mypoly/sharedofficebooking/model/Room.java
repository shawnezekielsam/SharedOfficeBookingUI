package com.mypoly.sharedofficebooking.model;

public class Room {
    private final int roomId;
    private final String roomName;
    private final String roomType;
    private final int capacity;
    private final boolean booked;
    private final String occupiedByName;
    private final String occupiedStatus;

    public Room(int roomId, String roomName, String roomType, int capacity,
                boolean booked, String occupiedByName, String occupiedStatus) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.roomType = roomType;
        this.capacity = capacity;
        this.booked = booked;
        this.occupiedByName = occupiedByName;
        this.occupiedStatus = occupiedStatus;
    }

    public int getRoomId() {
        return roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getRoomType() {
        return roomType;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isBooked() {
        return booked;
    }

    public String getOccupiedByName() {
        return occupiedByName;
    }

    public String getOccupiedStatus() {
        return occupiedStatus;
    }
}