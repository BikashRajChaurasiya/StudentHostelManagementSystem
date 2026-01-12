/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.Serializable;

public class FeeRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String studentId;
    private String studentName;
    private String roomId;
    private double amount;
    private String status;
    private String paymentDate;
    private String dueDate;
    
    // Default constructor
    public FeeRecord() {
        this.studentId = "";
        this.studentName = "";
        this.roomId = "";
        this.amount = 0.0;
        this.status = "Pending";
        this.paymentDate = "";
        this.dueDate = "";
    }
    
    // Constructor with basic parameters
    public FeeRecord(String studentId, String studentName, String roomId, double amount, String status) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.roomId = roomId;
        this.amount = amount;
        this.status = status;
        this.paymentDate = "";
        this.dueDate = "";
    }
    
    // Full constructor
    public FeeRecord(String studentId, String studentName, String roomId, double amount, 
                     String status, String paymentDate, String dueDate) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.roomId = roomId;
        this.amount = amount;
        this.status = status;
        this.paymentDate = paymentDate;
        this.dueDate = dueDate;
    }
    
    // Getters
    public String getStudentId() {
        return studentId;
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public String getRoomId() {
        return roomId;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public String getStatus() {
        return status;
    }
    
    public String getPaymentDate() {
        return paymentDate;
    }
    
    public String getDueDate() {
        return dueDate;
    }
    
    // Setters
    public void setStudentId(String studentId) {
        if (studentId != null && !studentId.trim().isEmpty()) {
            this.studentId = studentId.trim();
        }
    }
    
    public void setStudentName(String studentName) {
        if (studentName != null && !studentName.trim().isEmpty()) {
            this.studentName = studentName.trim();
        }
    }
    
    public void setRoomId(String roomId) {
        if (roomId != null && !roomId.trim().isEmpty()) {
            this.roomId = roomId.trim();
        }
    }
    
    public void setAmount(double amount) {
        if (amount >= 0) {
            this.amount = amount;
        }
    }
    
    public void setStatus(String status) {
        if (status != null && !status.trim().isEmpty()) {
            String validStatus = status.trim();
            // Validate status
            if (validStatus.equals("Paid") || validStatus.equals("Pending") || 
                validStatus.equals("Overdue") || validStatus.equals("Partial")) {
                this.status = validStatus;
            }
        }
    }
    
    public void setPaymentDate(String paymentDate) {
        if (paymentDate != null) {
            this.paymentDate = paymentDate.trim();
        }
    }
    
    public void setDueDate(String dueDate) {
        if (dueDate != null) {
            this.dueDate = dueDate.trim();
        }
    }
    
    // Business logic methods
    
    public boolean isPaid() {
        return "Paid".equalsIgnoreCase(this.status);
    }
    
    public boolean isOverdue() {
        return "Overdue".equalsIgnoreCase(this.status);
    }
    
    public boolean isPending() {
        return "Pending".equalsIgnoreCase(this.status);
    }
    
    // Method to mark as paid with current date
    public void markAsPaid() {
        this.status = "Paid";
        this.paymentDate = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                            .format(new java.util.Date());
    }
    
    // Method to mark as overdue
    public void markAsOverdue() {
        this.status = "Overdue";
    }
    
    // Method to mark as pending
    public void markAsPending() {
        this.status = "Pending";
    }
    
    // Method to calculate late fee (10% of amount if overdue)
    public double calculateLateFee() {
        if (isOverdue()) {
            return this.amount * 0.10;
        }
        return 0.0;
    }
    
    // Method to get total amount including late fee
    public double getTotalAmount() {
        return this.amount + calculateLateFee();
    }
    
    // Method to record partial payment
    public boolean recordPartialPayment(double paymentAmount) {
        if (paymentAmount <= 0 || paymentAmount > this.amount) {
            return false;
        }
        
        this.amount -= paymentAmount;
        if (this.amount <= 0) {
            markAsPaid();
        } else {
            this.status = "Partial";
        }
        return true;
    }
    
    // Validation method
    public boolean isValid() {
        return studentId != null && !studentId.isEmpty() &&
               studentName != null && !studentName.isEmpty() &&
               roomId != null && !roomId.isEmpty() &&
               amount > 0 &&
               status != null && !status.isEmpty();
    }
    
    // Method to get formatted amount string
    public String getFormattedAmount() {
        return String.format("Rs. %.2f", this.amount);
    }
    
    // Method to get detailed status
    public String getDetailedStatus() {
        if (isPaid()) {
            return "Paid on " + (paymentDate.isEmpty() ? "Unknown date" : paymentDate);
        } else if (isOverdue()) {
            return "Overdue - Due: " + (dueDate.isEmpty() ? "Unknown" : dueDate);
        } else if (isPending()) {
            return "Pending - Due: " + (dueDate.isEmpty() ? "Unknown" : dueDate);
        } else if ("Partial".equalsIgnoreCase(status)) {
            return "Partially Paid";
        }
        return status;
    }
    
    // Clone method
    public FeeRecord clone() {
        return new FeeRecord(this.studentId, this.studentName, this.roomId, 
                            this.amount, this.status, this.paymentDate, this.dueDate);
    }
    
    // Equals method
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        FeeRecord feeRecord = (FeeRecord) obj;
        return Double.compare(feeRecord.amount, amount) == 0 &&
               studentId.equals(feeRecord.studentId) &&
               studentName.equals(feeRecord.studentName) &&
               roomId.equals(feeRecord.roomId) &&
               status.equals(feeRecord.status);
    }
    
    // HashCode method
    @Override
    public int hashCode() {
        int result;
        long temp;
        result = studentId.hashCode();
        result = 31 * result + studentName.hashCode();
        result = 31 * result + roomId.hashCode();
        temp = Double.doubleToLongBits(amount);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        result = 31 * result + status.hashCode();
        return result;
    }
    
    // toString method for display
    @Override
    public String toString() {
        return "FeeRecord{" +
               "studentId='" + studentId + '\'' +
               ", studentName='" + studentName + '\'' +
               ", roomId='" + roomId + '\'' +
               ", amount=" + amount +
               ", status='" + status + '\'' +
               ", paymentDate='" + paymentDate + '\'' +
               ", dueDate='" + dueDate + '\'' +
               '}';
    }
    
    // Method to get CSV format (for file export)
    public String toCSV() {
        return studentId + "," +
               studentName + "," +
               roomId + "," +
               amount + "," +
               status + "," +
               paymentDate + "," +
               dueDate;
    }
    
    // Method to get display format for UI
    public String getDisplayString() {
        return String.format("%s - %s | Room: %s | Amount: Rs. %.2f | Status: %s",
               studentId, studentName, roomId, amount, status);
    }
    
    // Static method to create FeeRecord from CSV string
    public static FeeRecord fromCSV(String csvLine) {
        try {
            String[] parts = csvLine.split(",");
            if (parts.length >= 5) {
                String studentId = parts[0].trim();
                String studentName = parts[1].trim();
                String roomId = parts[2].trim();
                double amount = Double.parseDouble(parts[3].trim());
                String status = parts[4].trim();
                
                String paymentDate = parts.length > 5 ? parts[5].trim() : "";
                String dueDate = parts.length > 6 ? parts[6].trim() : "";
                
                return new FeeRecord(studentId, studentName, roomId, amount, 
                                    status, paymentDate, dueDate);
            }
        } catch (Exception e) {
            System.err.println("Error parsing CSV line: " + csvLine);
        }
        return null;
    }
    
    // Static method to validate status
    public static boolean isValidStatus(String status) {
        if (status == null) return false;
        String s = status.trim().toLowerCase();
        return s.equals("paid") || s.equals("pending") || 
               s.equals("overdue") || s.equals("partial");
    }
    
    // Method to generate payment receipt
    public String generateReceipt() {
        StringBuilder receipt = new StringBuilder();
        receipt.append("================================\n");
        receipt.append("        PAYMENT RECEIPT         \n");
        receipt.append("================================\n");
        receipt.append("Student ID:    ").append(studentId).append("\n");
        receipt.append("Student Name:  ").append(studentName).append("\n");
        receipt.append("Room No:       ").append(roomId).append("\n");
        receipt.append("Amount:        Rs. ").append(String.format("%.2f", amount)).append("\n");
        
        if (isOverdue()) {
            receipt.append("Late Fee:      Rs. ").append(String.format("%.2f", calculateLateFee())).append("\n");
            receipt.append("Total:         Rs. ").append(String.format("%.2f", getTotalAmount())).append("\n");
        }
        
        receipt.append("Status:        ").append(status).append("\n");
        if (!paymentDate.isEmpty()) {
            receipt.append("Payment Date:  ").append(paymentDate).append("\n");
        }
        if (!dueDate.isEmpty()) {
            receipt.append("Due Date:      ").append(dueDate).append("\n");
        }
        receipt.append("================================\n");
        receipt.append("Thank you for your payment!\n");
        receipt.append("================================\n");
        
        return receipt.toString();
    }

    FeeRecord copy() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}