package model;

import java.util.Date;
import java.text.SimpleDateFormat;

public class FeeRecord {
    private String studentId;
    private String studentName;
    private String roomId;
    private double amount;
    private String status; // "Paid", "Pending", "Over Due"
    private Date paymentDate;
    private Date dueDate;
    
    // Constructors
    public FeeRecord(String studentId, String studentName, String roomId, double amount, String status) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.roomId = roomId;
        this.amount = amount;
        this.status = status;
        this.dueDate = new Date(); // Set current date as default
        if ("Paid".equals(status)) {
            this.paymentDate = new Date();
        }
    }
    
    // Add these missing methods to your existing FeeRecord class:
    
    // Validation method
    public boolean isValid() {
        return studentId != null && !studentId.isEmpty() 
            && studentName != null && !studentName.isEmpty()
            && roomId != null && !roomId.isEmpty()
            && amount > 0
            && status != null && !status.isEmpty();
    }
    
    // Status check methods
    public boolean isPaid() {
        return "Paid".equalsIgnoreCase(status);
    }
    
    public boolean isPending() {
        return "Pending".equalsIgnoreCase(status);
    }
    
    public boolean isOverdue() {
        return "Over Due".equalsIgnoreCase(status) || "OverDue".equalsIgnoreCase(status);
    }
    
    // Copy method
    public FeeRecord copy() {
        FeeRecord copy = new FeeRecord(studentId, studentName, roomId, amount, status);
        copy.setPaymentDate(paymentDate);
        copy.setDueDate(dueDate);
        return copy;
    }
    
    // Mark as paid
    public void markAsPaid() {
        this.status = "Paid";
        this.paymentDate = new Date();
    }
    
    // Mark as overdue
    public void markAsOverdue() {
        this.status = "Over Due";
    }
    
    // CSV conversion
    public String toCSV() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return String.format("%s,%s,%s,%.2f,%s,%s,%s",
            studentId,
            studentName,
            roomId,
            amount,
            status,
            paymentDate != null ? sdf.format(paymentDate) : "",
            dueDate != null ? sdf.format(dueDate) : "");
    }
    
    // Static method to create from CSV
    public static FeeRecord fromCSV(String csvLine) {
        try {
            String[] parts = csvLine.split(",");
            if (parts.length < 5) return null;
            
            FeeRecord fee = new FeeRecord(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                Double.parseDouble(parts[3].trim()),
                parts[4].trim()
            );
            
            // Parse dates if available
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            if (parts.length > 5 && !parts[5].trim().isEmpty()) {
                fee.setPaymentDate(sdf.parse(parts[5].trim()));
            }
            if (parts.length > 6 && !parts[6].trim().isEmpty()) {
                fee.setDueDate(sdf.parse(parts[6].trim()));
            }
            
            return fee;
        } catch (Exception e) {
            System.err.println("Error parsing CSV line: " + e.getMessage());
            return null;
        }
    }
    
    // Getters and Setters (ensure you have these)
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Date getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }
    
    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }
}