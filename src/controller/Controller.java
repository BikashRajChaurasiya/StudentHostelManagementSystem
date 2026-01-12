package controller;

import model.Student;
import model.Hostel;
import model.Room;
import model.RoomManager;
import java.util.List;

public class Controller {
    private Hostel hostel = new Hostel();
    private RoomManager roomManager = new RoomManager();
    
    // Hostel/Student related methods (previous methods remain)
    public Hostel getHostel() {
        return hostel;
    }
    
    public boolean addStudent(String id, String name, String contact, String address, String room) {
        try {
            // Check if room exists and is available
            Room studentRoom = roomManager.getRoom(room);
            if (studentRoom == null || !studentRoom.isAvailable()) {
                return false;
            }
            
            Student student = new Student(id, name, contact, address, room);
            hostel.addStudent(student);
            
            // Assign student to room
            roomManager.assignStudentToRoom(room, id, name);
            return true;
        } catch (Exception e) {
            System.err.println("Error adding student: " + e.getMessage());
            return false;
        }
    }
    
    public boolean deleteStudent(String id) {
        Student student = hostel.getStudentById(id);
        if (student != null) {
            // Vacate the room first
            roomManager.vacateRoom(student.getRoomNumber());
            // Then remove student
            return hostel.removeStudent(id);
        }
        return false;
    }
    
    public boolean updateStudent(String id, String name, String contact, String address, String newRoom) {
        Student student = hostel.getStudentById(id);
        if (student != null) {
            String oldRoom = student.getRoomNumber();
            
            // If changing rooms
            if (!oldRoom.equals(newRoom)) {
                Room newRoomObj = roomManager.getRoom(newRoom);
                if (newRoomObj == null || !newRoomObj.isAvailable()) {
                    return false; // New room not available
                }
                
                // Vacate old room
                roomManager.vacateRoom(oldRoom);
                // Occupy new room
                roomManager.assignStudentToRoom(newRoom, id, name);
            }
            
            return hostel.updateStudent(id, name, contact, address, newRoom);
        }
        return false;
    }
    
    // Room Management methods
    public RoomManager getRoomManager() {
        return roomManager;
    }
    
    public boolean addRoom(String roomNumber, String roomName, String block, double fees) {
        Room room = new Room(roomNumber, roomName, block, fees);
        return roomManager.addRoom(room);
    }
    
    public boolean removeRoom(String roomNumber) {
        return roomManager.removeRoom(roomNumber);
    }
    
    public Room getRoom(String roomNumber) {
        return roomManager.getRoom(roomNumber);
    }
    
    public List<Room> getAllRooms() {
        return roomManager.getAllRooms();
    }
    
    public List<Room> getAvailableRooms() {
        return roomManager.getAvailableRooms();
    }
    
    public List<Room> getOccupiedRooms() {
        return roomManager.getOccupiedRooms();
    }
    
    public boolean updateRoom(String roomNumber, String roomName, String block, Double fees) {
        return roomManager.updateRoom(roomNumber, roomName, block, fees);
    }
    
    public List<Room> searchRooms(String searchTerm) {
        return roomManager.searchRooms(searchTerm);
    }
    
    public int getTotalRooms() {
        return roomManager.getTotalRooms();
    }
    
    public int getAvailableRoomsCount() {
        return roomManager.getAvailableRoomsCount();
    }
    
    public int getOccupiedRoomsCount() {
        return roomManager.getOccupiedRoomsCount();
    }
    
    public double getTotalMonthlyRevenue() {
        return roomManager.getTotalMonthlyRevenue();
    }
    
    // Rest of the previous methods remain...
    public List<Student> getAllStudents() {
        return hostel.getStudents();
    }
    
    public Student getStudentById(String id) {
        return hostel.getStudentById(id);
    }
    
    public List<Student> searchStudentsByName(String name) {
        return hostel.getStudentsByName(name);
    }
    
    public List<Student> getStudentsByRoom(String roomNumber) {
        return hostel.getStudentsByRoom(roomNumber);
    }
    
    public boolean isRoomOccupied(String roomNumber) {
        return hostel.isRoomOccupied(roomNumber);
    }
    
    public int getStudentCount() {
        return hostel.getStudentCount();
    }
    
    public void clearAllStudents() {
        hostel.clearAllStudents();
    }
    
    public boolean studentExists(String studentId) {
        return hostel.studentExists(studentId);
    }
    
    public List<Student> sortStudentsById() {
        return hostel.getStudents().stream()
                .sorted((s1, s2) -> s1.getStudentId().compareTo(s2.getStudentId()))
                .collect(java.util.stream.Collectors.toList());
    }
    
    public List<Student> sortStudentsByName() {
        return hostel.getStudents().stream()
                .sorted((s1, s2) -> s1.getName().compareToIgnoreCase(s2.getName()))
                .collect(java.util.stream.Collectors.toList());
    }
    
    public List<Student> sortStudentsByRoom() {
        return hostel.getStudents().stream()
                .sorted((s1, s2) -> s1.getRoomNumber().compareTo(s2.getRoomNumber()))
                .collect(java.util.stream.Collectors.toList());
    }

    public void vacateRoom(String roomNumber) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public boolean assignStudentToRoom(String roomNumber, String studentId, String name) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}