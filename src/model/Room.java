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
    private String status;      // Additional status field for more states
    
    // Constructor 1: Basic room details
    public Room(String roomNumber, String roomName, String block, double fees) {
        this.roomNumber = roomNumber;
        this.roomName = roomName;
        this.block = block;
        this.fees = fees;
        this.occupied = false; // initially vacant
        this.studentId = null;
        this.studentName = null;
        this.status = "Available"; // Default status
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
        this.status = occupied ? "Occupied" : "Available";
    }
    
    // Constructor 3: For backward compatibility with int room number
    public Room(int roomNumber, String roomName, String block, double fees) {
        this(String.valueOf(roomNumber), roomName, block, fees);
    }
    
    // Constructor 4: With status
    public Room(String roomNumber, String roomName, String block, double fees, String status) {
        this.roomNumber = roomNumber;
        this.roomName = roomName;
        this.block = block;
        this.fees = fees;
        this.status = status;
        this.occupied = "Occupied".equals(status);
    }
    
    // ========== GETTERS AND SETTERS ==========
    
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
        return occupied || "Occupied".equals(status);
    }
    
    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
        if (!occupied) {
            this.studentId = null;
            this.studentName = null;
            this.status = "Available";
        } else {
            this.status = "Occupied";
        }
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
        if (studentId != null && !studentId.trim().isEmpty()) {
            this.occupied = true;
            this.status = "Occupied";
        } else {
            this.occupied = false;
            this.status = "Available";
        }
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
        if ("Occupied".equals(status)) {
            this.occupied = true;
        } else if ("Available".equals(status)) {
            this.occupied = false;
            this.studentId = null;
            this.studentName = null;
        } else if ("Maintenance".equals(status)) {
            this.occupied = false;
            this.studentId = null;
            this.studentName = null;
        }
    }
    
    // For backward compatibility with GUI components
    public String getRoomCharge() {
        return String.format("Rs. %.2f", fees);
    }
    
    // ========== OCCUPANCY MANAGEMENT METHODS ==========
    
    public boolean occupyRoom(String studentId, String studentName) {
        if (this.occupied || "Occupied".equals(this.status)) {
            return false; // Room already occupied
        }
        
        if ("Maintenance".equals(this.status)) {
            return false; // Room under maintenance
        }
        
        this.studentId = studentId;
        this.studentName = studentName;
        this.occupied = true;
        this.status = "Occupied";
        return true;
    }
    
    public boolean vacateRoom() {
        if (!this.occupied && !"Occupied".equals(this.status)) {
            return false; // Room already vacant
        }
        
        this.studentId = null;
        this.studentName = null;
        this.occupied = false;
        this.status = "Available";
        return true;
    }
    
    public boolean isAvailable() {
        return !occupied && "Available".equals(status);
    }
    
    public boolean isUnderMaintenance() {
        return "Maintenance".equals(status);
    }
    
    // ========== ROOM INFORMATION METHODS ==========
    
    public String getOccupantInfo() {
        if (("Occupied".equals(status) || occupied) && studentId != null) {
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
               ", Fees: Rs. " + String.format("%.2f", fees) + 
               ", Status: " + status + ")";
    }
    
    @Override
    public String toString() {
        return "Room{" +
                "roomNumber='" + roomNumber + '\'' +
                ", roomName='" + roomName + '\'' +
                ", block='" + block + '\'' +
                ", fees=" + fees +
                ", occupied=" + occupied +
                ", status='" + status + '\'' +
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
    
    // ========== STATIC UTILITY METHODS ==========
    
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
    
    public static boolean isValidStatus(String status) {
        return status != null && 
               (status.equals("Available") || 
                status.equals("Occupied") || 
                status.equals("Maintenance"));
    }
    
    // ========== OTHER METHODS ==========
    
    // Create a deep copy of the room
    public Room copy() {
        Room copy = new Room(roomNumber, roomName, block, fees, occupied, studentId, studentName);
        copy.setStatus(status);
        return copy;
    }
    
    // Mark room for maintenance
    public boolean markForMaintenance() {
        if ("Occupied".equals(status) || occupied) {
            return false; // Cannot put occupied room under maintenance
        }
        this.status = "Maintenance";
        this.occupied = false;
        this.studentId = null;
        this.studentName = null;
        return true;
    }
    
    // Complete maintenance
    public boolean completeMaintenance() {
        if (!"Maintenance".equals(status)) {
            return false; // Room not under maintenance
        }
        this.status = "Available";
        return true;
    }
    
    // Get room information for table display
    public Object[] toTableRow() {
        return new Object[] {
            roomNumber,
            roomName,
            block,
            studentId != null ? studentId : "N/A",
            String.format("Rs. %.2f", fees),
            status
        };
    }
    
    // Check if room is suitable for a student
    public boolean isSuitableForStudent(double maxBudget) {
        if (!isAvailable()) return false;
        return fees <= maxBudget;
    }
}