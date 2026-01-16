package model;

import java.util.*;

public class Hostel {
    private List<Student> students = new ArrayList<>();
    
    public void addStudent(Student student) {
        students.add(student);
    }
    
    public boolean removeStudent(String studentId) {
        Student student = getStudentById(studentId);
        if (student != null) {
            return students.remove(student);
        }
        return false;
    }
    
    public boolean updateStudent(String id, String name, String contact, String address, String roomNumber) {
        Student student = getStudentById(id);
        if (student != null) {
            student.setName(name);
            student.setContact(contact);
            student.setAddress(address);
            student.setRoomNumber(roomNumber);
            return true;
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
    
    public List<Student> getStudents() {
        return new ArrayList<>(students);
    }
    
    public int getStudentCount() {
        return students.size();
    }
}