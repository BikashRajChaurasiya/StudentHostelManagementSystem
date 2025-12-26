package model;

/**
 *
 * @author Acer
 */
public class Room {
    private String roomNumber;  // Changed from int to String for consistency
    private String roomName;
    private String block;
    private double fees;
    private boolean occupied;
    private String studentId;   // Track which student occupies this room
    private String studentName; // Optional: for quick reference
    
    // Constructor 1: Basic room details
    public Room(String roomNumber, String roomName, String block, double fees) {
        this.roomNumber = roomNumber;
        this.roomName = roomName;
        this.block = block;
        this.fees = fees;
        this.occupied = false; // initially vacant
        this.studentId = null;
        this.studentName = null;
    }
    
    // Constructor 2: With occupancy information
    public Room(String roomNumber, String roomName, String block, double fees, 
                boolean occupied, String studentId, String studentName) {
        this.roomNumber = roomNumber;
        this.roomName = roomName;
        this.block = block;
        this.fees = fees;
        this.occupied = occupied;
        this.studentId = studentId;
        this.studentName = studentName;
    }
    
    // Constructor 3: For backward compatibility with int room number
    public Room(int roomNumber, String roomName, String block, double fees) {
        this(String.valueOf(roomNumber), roomName, block, fees);
    }
    
    // Getters and Setters
    public String getRoomNumber() {
        return roomNumber;
    }
    
    public int getRoomNumberAsInt() {
        try {
            return Integer.parseInt(roomNumber);
        } catch (NumberFormatException e) {
            return 0; // Or throw exception based on your requirement
        }
    }
    
    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
    
    public void setRoomNumber(int roomNumber) {
        this.roomNumber = String.valueOf(roomNumber);
    }
    
    public String getRoomName() {
        return roomName;
    }
    
    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }
    
    public String getBlock() {
        return block;
    }
    
    public void setBlock(String block) {
        this.block = block;
    }
    
    public double getFees() {
        return fees;
    }
    
    public void setFees(double fees) {
        this.fees = fees;
    }
    
    public boolean isOccupied() {
        return occupied;
    }
    
    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
        if (!occupied) {
            this.studentId = null;
            this.studentName = null;
        }
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
        this.occupied = (studentId != null && !studentId.trim().isEmpty());
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    // Occupancy management methods
    public boolean occupyRoom(String studentId, String studentName) {
        if (this.occupied) {
            return false; // Room already occupied
        }
        
        this.studentId = studentId;
        this.studentName = studentName;
        this.occupied = true;
        return true;
    }
    
    public boolean vacateRoom() {
        if (!this.occupied) {
            return false; // Room already vacant
        }
        
        this.studentId = null;
        this.studentName = null;
        this.occupied = false;
        return true;
    }
    
    public boolean isAvailable() {
        return !occupied;
    }
    
    // Room status information
    public String getStatus() {
        return occupied ? "Occupied" : "Available";
    }
    
    public String getOccupantInfo() {
        if (occupied && studentId != null) {
            return "Student ID: " + studentId + 
                   (studentName != null ? " (" + studentName + ")" : "");
        }
        return "Vacant";
    }
    
    // Room details summary
    public String getRoomDetails() {
        return "Room " + roomNumber + 
               " - " + roomName + 
               " (Block: " + block + 
               ", Fees: $" + String.format("%.2f", fees) + 
               ", Status: " + getStatus() + ")";
    }
    
    @Override
    public String toString() {
        return "Room{" +
                "roomNumber='" + roomNumber + '\'' +
                ", roomName='" + roomName + '\'' +
                ", block='" + block + '\'' +
                ", fees=" + fees +
                ", occupied=" + occupied +
                ", studentId='" + studentId + '\'' +
                ", studentName='" + studentName + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Room room = (Room) obj;
        return roomNumber.equals(room.roomNumber);
    }
    
    @Override
    public int hashCode() {
        return roomNumber.hashCode();
    }
    
    // Static utility methods
    public static boolean isValidRoomNumber(String roomNumber) {
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            return false;
        }
        // Room number should be alphanumeric and 1-5 characters long
        return roomNumber.matches("^[A-Za-z0-9]{1,5}$");
    }
    
    public static String formatRoomNumber(String roomNumber) {
        if (roomNumber == null) return "";
        return roomNumber.trim().toUpperCase();
    }
    
    // Create a deep copy of the room
    public Room copy() {
        return new Room(roomNumber, roomName, block, fees, occupied, studentId, studentName);
    }
}