package model;

/**
 * Represents a hostel room with allocation and vacancy management.
 * A room can be either Available or Occupied by a student.
 */
public class Room {

    // ---------------------- Fields ----------------------

    private String roomNumber;
    private String roomName;
    private String block;
    private double fees;
    private String status;
    private String studentId;
    private String studentName;

    // ---------------------- Constructor ----------------------

    public Room(String roomNumber, String roomName, String block, double fees) {
        this.roomNumber = roomNumber;
        this.roomName = roomName;
        this.block = block;
        this.fees = fees;
        this.status = "Available";
        this.studentId = null;
        this.studentName = null;
    }

    // ---------------------- Getters ----------------------

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getBlock() {
        return block;
    }

    public double getFees() {
        return fees;
    }

    public String getStatus() {
        return status;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    // ---------------------- Setters ----------------------

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public void setBlock(String block) {
        this.block = block;
    }

    public void setFees(double fees) {
        this.fees = fees;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // ---------------------- Room State Checks ----------------------

    /**
     * Checks whether the room is available.
     *
     * @return true if the room is available
     */
    public boolean isAvailable() {
        return "Available".equalsIgnoreCase(status);
    }

    /**
     * Checks whether the room is occupied.
     *
     * @return true if the room is occupied
     */
    public boolean isOccupied() {
        return "Occupied".equalsIgnoreCase(status);
    }

    // ---------------------- Room Operations ----------------------

    /**
     * Allocates the room to a student if it is available.
     *
     * @param studentId   the student's ID
     * @param studentName the student's name
     * @return true if allocation was successful
     */
    public boolean occupyRoom(String studentId, String studentName) {
        if (isAvailable()) {
            this.studentId = studentId;
            this.studentName = studentName;
            this.status = "Occupied";
            return true;
        }
        return false;
    }

    /**
     * Vacates the room if it is currently occupied.
     *
     * @return true if vacated successfully
     */
    public boolean vacateRoom() {
        if (isOccupied()) {
            this.studentId = null;
            this.studentName = null;
            this.status = "Available";
            return true;
        }
        return false;
    }
}
