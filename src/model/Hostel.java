package model;

import java.util.*;

public class Hostel {
    private final List<Student> students = new ArrayList<>();
    private final List<String> availableRooms = new ArrayList<>();
    
    public Hostel() {
        // Initialize with some available rooms
        initializeRooms();
    }
    
    private void initializeRooms() {
        // Add some default rooms
        for (int floor = 1; floor <= 3; floor++) {
            for (int room = 1; room <= 20; room++) {
                String roomNumber = floor + String.format("%02d", room);
                availableRooms.add(roomNumber);
            }
        }
    }
    
    public List<Student> getStudents() {
        return Collections.unmodifiableList(students); // Return unmodifiable list
    }
    
    public void setStudents(List<Student> students) {
        this.students.clear();
        this.students.addAll(students);
    }
    
    public void addStudent(Student s) {
        if (s == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        
        // Check for duplicate ID
        if (getStudentById(s.getStudentId()) != null) {
            throw new IllegalArgumentException("Student with ID " + s.getStudentId() + " already exists");
        }
        
        // Check if room is already occupied
        if (isRoomOccupied(s.getRoomNumber())) {
            throw new IllegalArgumentException("Room " + s.getRoomNumber() + " is already occupied");
        }
        
        students.add(s);
        availableRooms.remove(s.getRoomNumber()); // Remove room from available rooms
    }
    
    public boolean removeStudent(String id) {
        Student student = getStudentById(id);
        if (student != null) {
            boolean removed = students.remove(student);
            if (removed) {
                availableRooms.add(student.getRoomNumber()); // Add room back to available rooms
            }
            return removed;
        }
        return false;
    }
    
    public Student getStudentById(String id) {
        for (Student s : students) {
            if (s.getStudentId().equals(id)) {
                return s;
            }
        }
        return null;
    }
    
    public List<Student> getStudentsByName(String name) {
        List<Student> result = new ArrayList<>();
        for (Student s : students) {
            if (s.getName().toLowerCase().contains(name.toLowerCase())) {
                result.add(s);
            }
        }
        return result;
    }
    
    public List<Student> getStudentsByRoom(String roomNumber) {
        List<Student> result = new ArrayList<>();
        for (Student s : students) {
            if (s.getRoomNumber().equals(roomNumber)) {
                result.add(s);
            }
        }
        return result;
    }
    
    public boolean isRoomOccupied(String roomNumber) {
        for (Student s : students) {
            if (s.getRoomNumber().equals(roomNumber)) {
                return true;
            }
        }
        return false;
    }
    
    public List<String> getAvailableRooms() {
        return new ArrayList<>(availableRooms);
    }
    
    public int getStudentCount() {
        return students.size();
    }
    
    public boolean updateStudent(String id, String name, String contact, String address, String roomNumber) {
        Student student = getStudentById(id);
        if (student != null) {
            // If room is being changed, check if new room is available
            if (!student.getRoomNumber().equals(roomNumber)) {
                if (isRoomOccupied(roomNumber)) {
                    return false; // New room is already occupied
                }
                // Free old room and occupy new room
                availableRooms.add(student.getRoomNumber());
                availableRooms.remove(roomNumber);
            }
            
            student.setName(name);
            student.setContact(contact);
            student.setAddress(address);
            student.setRoomNumber(roomNumber);
            return true;
        }
        return false;
    }
    
    public void clearAllStudents() {
        // Add all rooms back to available rooms
        for (Student student : students) {
            availableRooms.add(student.getRoomNumber());
        }
        students.clear();
    }
    
    public boolean studentExists(String studentId) {
        return getStudentById(studentId) != null;
    }
}