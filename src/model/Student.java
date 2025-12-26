package model;

public class Student {
    private String studentId;  // Changed from int to String
    private String name;
    private String contact;
    private String address;
    private String roomNumber; // Changed from int to String
    
    // Constructor with String parameters (matching your AdminDashboard usage)
    public Student(String studentId, String name, String contact, String address, String roomNumber) {
        this.studentId = studentId;
        this.name = name;
        this.contact = contact;
        this.address = address;
        this.roomNumber = roomNumber;
    }
    
    // Getter methods
    public String getStudentId() { 
        return studentId; 
    }
    
    public String getName() { 
        return name; 
    }
    
    public String getContact() { 
        return contact; 
    }
    
    public String getAddress() { 
        return address; 
    }
    
    public String getRoomNumber() { 
        return roomNumber; 
    }
    
    // Setter methods
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    
    public void setName(String name) { 
        this.name = name; 
    }
    
    public void setContact(String contact) { 
        this.contact = contact; 
    }
    
    public void setAddress(String address) { 
        this.address = address; 
    }
    
    public void setRoomNumber(String roomNumber) { 
        this.roomNumber = roomNumber; 
    }
    
    // Additional useful methods
    public boolean hasId(String id) {
        return this.studentId.equals(id);
    }
    
    public boolean hasName(String name) {
        return this.name.toLowerCase().contains(name.toLowerCase());
    }
    
    @Override
    public String toString() {
        return "Student{" +
                "studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", contact='" + contact + '\'' +
                ", address='" + address + '\'' +
                ", roomNumber='" + roomNumber + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Student student = (Student) obj;
        return studentId.equals(student.studentId);
    }
    
    @Override
    public int hashCode() {
        return studentId.hashCode();
    }
}