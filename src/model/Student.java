package model;

/**
 * Represents a student living in the hostel.
 * Stores personal and room allocation details.
 */
public class Student {

    // ---------------------- Fields ----------------------

    private String studentId;
    private String name;
    private String contact;
    private String address;
    private String roomNumber;

    // ---------------------- Constructor ----------------------

    public Student(String studentId, String name, String contact, String address, String roomNumber) {
        this.studentId = studentId;
        this.name = name;
        this.contact = contact;
        this.address = address;
        this.roomNumber = roomNumber;
    }

    // ---------------------- Getters ----------------------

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

    // ---------------------- Setters ----------------------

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

    // ---------------------- Utility Methods ----------------------

    @Override
    public String toString() {
        return studentId + " - " + name + " (Room: " + roomNumber + ")";
    }
}
