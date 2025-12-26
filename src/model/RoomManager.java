package model;

import java.util.*;
import java.util.stream.Collectors;

public class RoomManager {
    private final List<Room> rooms;
    private final Map<String, Room> roomMap; // For quick lookup by room number
    
    public RoomManager() {
        this.rooms = new ArrayList<>();
        this.roomMap = new HashMap<>();
        initializeDefaultRooms();
    }
    
    private void initializeDefaultRooms() {
        // Initialize with some default rooms
        String[] blocks = {"A", "B", "C", "D"};
        String[] roomTypes = {"Single", "Double", "Triple", "Suite"};
        double[] fees = {500.0, 800.0, 1200.0, 2000.0};
        
        int roomCounter = 100;
        for (String block : blocks) {
            for (int i = 1; i <= 10; i++) {
                String roomNumber = block + String.format("%03d", roomCounter % 1000);
                String roomName = roomTypes[i % 4] + " Room";
                double fee = fees[i % 4];
                
                Room room = new Room(roomNumber, roomName, block, fee);
                addRoom(room);
                roomCounter++;
            }
        }
    }
    
    public boolean addRoom(Room room) {
        if (room == null || roomMap.containsKey(room.getRoomNumber())) {
            return false;
        }
        
        rooms.add(room);
        roomMap.put(room.getRoomNumber(), room);
        return true;
    }
    
    public boolean removeRoom(String roomNumber) {
        Room room = roomMap.get(roomNumber);
        if (room != null && !room.isOccupied()) {
            rooms.remove(room);
            roomMap.remove(roomNumber);
            return true;
        }
        return false;
    }
    
    public Room getRoom(String roomNumber) {
        return roomMap.get(roomNumber);
    }
    
    public List<Room> getAllRooms() {
        return Collections.unmodifiableList(rooms);
    }
    
    public List<Room> getAvailableRooms() {
        return rooms.stream()
                .filter(Room::isAvailable)
                .collect(Collectors.toList());
    }
    
    public List<Room> getOccupiedRooms() {
        return rooms.stream()
                .filter(Room::isOccupied)
                .collect(Collectors.toList());
    }
    
    public List<Room> getRoomsByBlock(String block) {
        return rooms.stream()
                .filter(r -> r.getBlock().equalsIgnoreCase(block))
                .collect(Collectors.toList());
    }
    
    public List<Room> getRoomsByStatus(boolean occupied) {
        return rooms.stream()
                .filter(r -> r.isOccupied() == occupied)
                .collect(Collectors.toList());
    }
    
    public List<Room> searchRooms(String searchTerm) {
        return rooms.stream()
                .filter(r -> r.getRoomNumber().toLowerCase().contains(searchTerm.toLowerCase()) ||
                            r.getRoomName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                            r.getBlock().toLowerCase().contains(searchTerm.toLowerCase()) ||
                            (r.getStudentId() != null && r.getStudentId().toLowerCase().contains(searchTerm.toLowerCase())) ||
                            (r.getStudentName() != null && r.getStudentName().toLowerCase().contains(searchTerm.toLowerCase())))
                .collect(Collectors.toList());
    }
    
    public boolean assignStudentToRoom(String roomNumber, String studentId, String studentName) {
        Room room = roomMap.get(roomNumber);
        if (room != null && room.isAvailable()) {
            return room.occupyRoom(studentId, studentName);
        }
        return false;
    }
    
    public boolean vacateRoom(String roomNumber) {
        Room room = roomMap.get(roomNumber);
        if (room != null && room.isOccupied()) {
            return room.vacateRoom();
        }
        return false;
    }
    
    public boolean updateRoom(String roomNumber, String roomName, String block, Double fees) {
        Room room = roomMap.get(roomNumber);
        if (room != null) {
            if (roomName != null) room.setRoomName(roomName);
            if (block != null) room.setBlock(block);
            if (fees != null) room.setFees(fees);
            return true;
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
        return rooms.stream()
                .filter(Room::isOccupied)
                .mapToDouble(Room::getFees)
                .sum();
    }
    
    public List<Room> sortRoomsByNumber() {
        List<Room> sorted = new ArrayList<>(rooms);
        sorted.sort((r1, r2) -> {
            try {
                int num1 = Integer.parseInt(r1.getRoomNumber().replaceAll("[^0-9]", ""));
                int num2 = Integer.parseInt(r2.getRoomNumber().replaceAll("[^0-9]", ""));
                return Integer.compare(num1, num2);
            } catch (NumberFormatException e) {
                return r1.getRoomNumber().compareTo(r2.getRoomNumber());
            }
        });
        return sorted;
    }
    
    public List<Room> sortRoomsByFees() {
        List<Room> sorted = new ArrayList<>(rooms);
        sorted.sort((r1, r2) -> Double.compare(r1.getFees(), r2.getFees()));
        return sorted;
    }
    
    public void clearAllRooms() {
        rooms.clear();
        roomMap.clear();
    }
    
    public boolean roomExists(String roomNumber) {
        return roomMap.containsKey(roomNumber);
    }
}