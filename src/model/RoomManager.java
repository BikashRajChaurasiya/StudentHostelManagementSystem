package model;

import java.util.*;

public class RoomManager {
    private List<Room> rooms = new ArrayList<>();
    
    public RoomManager() {
        initializeDefaultRooms();
    }
    
    private void initializeDefaultRooms() {
        String[] blocks = {"A", "B", "C"};
        for (String block : blocks) {
            for (int i = 1; i <= 10; i++) {
                String roomNumber = block + String.format("%02d", i);
                String roomName = (i <= 3) ? "Single Room" : (i <= 6) ? "Double Room" : "Triple Room";
                double fee = (i <= 3) ? 18000 : (i <= 6) ? 15000 : 12000;
                rooms.add(new Room(roomNumber, roomName, block, fee));
            }
        }
    }
    
    public boolean addRoom(Room room) {
        if (getRoom(room.getRoomNumber()) == null) {
            rooms.add(room);
            return true;
        }
        return false;
    }
    
    public boolean removeRoom(String roomNumber) {
        Room room = getRoom(roomNumber);
        if (room != null && !room.isOccupied()) {
            return rooms.remove(room);
        }
        return false;
    }
    
    public Room getRoom(String roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber().equals(roomNumber)) {
                return room;
            }
        }
        return null;
    }
    
    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms);
    }
    
    public List<Room> getAvailableRooms() {
        List<Room> available = new ArrayList<>();
        for (Room room : rooms) {
            if (room.isAvailable()) {
                available.add(room);
            }
        }
        return available;
    }
    
    public List<Room> getOccupiedRooms() {
        List<Room> occupied = new ArrayList<>();
        for (Room room : rooms) {
            if (room.isOccupied()) {
                occupied.add(room);
            }
        }
        return occupied;
    }
    
    public boolean assignStudentToRoom(String roomNumber, String studentId, String studentName) {
        Room room = getRoom(roomNumber);
        if (room != null && room.isAvailable()) {
            return room.occupyRoom(studentId, studentName);
        }
        return false;
    }
    
    public boolean vacateRoom(String roomNumber) {
        Room room = getRoom(roomNumber);
        if (room != null && room.isOccupied()) {
            return room.vacateRoom();
        }
        return false;
    }
    
    public int getTotalRooms() {
        return rooms.size();
    }
    
    public int getAvailableRoomsCount() {
        return getAvailableRooms().size();
    }
    
    public int getOccupiedRoomsCount() {
        return getOccupiedRooms().size();
    }
    
    public double getTotalMonthlyRevenue() {
        double total = 0;
        for (Room room : rooms) {
            if (room.isOccupied()) {
                total += room.getFees();
            }
        }
        return total;
    }
}