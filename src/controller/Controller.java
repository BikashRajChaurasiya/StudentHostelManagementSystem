package controller;

import model.*;
import java.util.List;

public class Controller {
    private Hostel hostel = new Hostel();
    private RoomManager roomManager = new RoomManager();
    private FeeManager feeManager = new FeeManager();
    private Student lastAddedStudent;
    // Student Management
    public boolean addStudent(String id, String name, String contact, String address, String room) {
        try {
            Room studentRoom = roomManager.getRoom(room);
            if (studentRoom == null || !studentRoom.isAvailable()) {
                return false;
            }
            
            Student student = new Student(id, name, contact, address, room);
            hostel.addStudent(student);
            
            roomManager.assignStudentToRoom(room, id, name);
            
            // Add fee record
            double roomFee = studentRoom.getFees();
            FeeRecord feeRecord = new FeeRecord(id, name, room, roomFee, "Pending");
            feeManager.addFeeRecord(feeRecord);
            
            return true;
        } catch (Exception e) {
            System.err.println("Error adding student: " + e.getMessage());
            return false;
        }
    }
    
    public boolean deleteStudent(String id) {
        Student student = hostel.getStudentById(id);
        if (student != null) {
            roomManager.vacateRoom(student.getRoomNumber());
            feeManager.removeFeeRecord(id);
            return hostel.removeStudent(id);
        }
        return false;
    }
    
    public boolean updateStudent(String id, String name, String contact, String address, String newRoom) {
        Student student = hostel.getStudentById(id);
        if (student != null) {
            String oldRoom = student.getRoomNumber();
            
            if (!oldRoom.equals(newRoom)) {
                Room newRoomObj = roomManager.getRoom(newRoom);
                if (newRoomObj == null || !newRoomObj.isAvailable()) {
                    return false;
                }
                
                roomManager.vacateRoom(oldRoom);
                roomManager.assignStudentToRoom(newRoom, id, name);
            }
            
            boolean updated = hostel.updateStudent(id, name, contact, address, newRoom);
            
            // Update fee record
            FeeRecord fee = feeManager.getFeeRecord(id);
            if (fee != null) {
                fee.setStudentName(name);
                fee.setRoomId(newRoom);
                fee.setAmount(roomManager.getRoom(newRoom).getFees());
            }
            
            return updated;
        }
        return false;
    }
    
    // Room Management
    public boolean addRoom(String roomNumber, String roomName, String block, double fees) {
        Room room = new Room(roomNumber, roomName, block, fees);
        return roomManager.addRoom(room);
    }
    
    public boolean removeRoom(String roomNumber) {
        return roomManager.removeRoom(roomNumber);
    }
    
    // Fee Management
    public boolean recordPayment(String studentId) {
        return feeManager.markAsPaid(studentId);
    }
    
    public double getTotalRevenue() {
        return feeManager.calculateTotalRevenue();
    }
    
    public double getTotalPending() {
        return feeManager.calculateTotalPending();
    }
    
    // Getters
    public Hostel getHostel() {
        return hostel;
    }
    
    public RoomManager getRoomManager() {
        return roomManager;
    }
    
    public FeeManager getFeeManager() {
        return feeManager;
    }
    
    public List<Student> getAllStudents() {
        return hostel.getStudents();
    }
    
    public List<Room> getAllRooms() {
        return roomManager.getAllRooms();
    }
    
    public List<FeeRecord> getAllFeeRecords() {
        return feeManager.getAllFeeRecords();
    }
    
    public Student getStudentById(String id) {
        return hostel.getStudentById(id);
    }
    
    public Room getRoom(String roomNumber) {
        return roomManager.getRoom(roomNumber);
    }
    
    public FeeRecord getFeeRecord(String studentId) {
        return feeManager.getFeeRecord(studentId);
    }

    public Student getLastAddedStudent() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}