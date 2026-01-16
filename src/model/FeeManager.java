package model;

import java.util.*;

public class FeeManager {
    // LinkedList for fee records (main data structure)
    private LinkedList<FeeRecord> feeRecords;
    
    // HashMap for quick student fee lookup
    private HashMap<String, FeeRecord> studentFeeMap;
    
    // Stack for fee payment history (LIFO)
    private Deque<FeeRecord> paymentHistory;
    
    // Queue for pending payment notifications (FIFO)
    private ArrayDeque<FeeRecord> paymentQueue;
    
    // ArrayList for various fee lists
    private ArrayList<FeeRecord> paidFeesCache;
    private ArrayList<FeeRecord> pendingFeesCache;
    private ArrayList<FeeRecord> overdueFeesCache;
    
    public FeeManager() {
        feeRecords = new LinkedList<>();
        studentFeeMap = new HashMap<>();
        paymentHistory = new ArrayDeque<>(50);
        paymentQueue = new ArrayDeque<>(100);
        paidFeesCache = new ArrayList<>();
        pendingFeesCache = new ArrayList<>();
        overdueFeesCache = new ArrayList<>();
    }
    
    public FeeManager(LinkedList<FeeRecord> feeRecords) {
        this();
        for (FeeRecord fee : feeRecords) {
            addFeeRecord(fee);
        }
    }
    
    // ========== CRUD OPERATIONS ==========
    
    // Add a fee record
    public boolean addFeeRecord(FeeRecord feeRecord) {
        if (feeRecord != null && feeRecord.isValid()) {
            // Check if student already has a pending fee
            FeeRecord existing = studentFeeMap.get(feeRecord.getStudentId());
            if (existing != null && (existing.isPending() || existing.isOverdue())) {
                return false; // Student already has pending/overdue fee
            }
            
            // Add to data structures
            feeRecords.add(feeRecord);
            studentFeeMap.put(feeRecord.getStudentId(), feeRecord);
            
            // Add to appropriate cache
            updateCaches(feeRecord);
            
            // Add to payment queue if pending
            if (feeRecord.isPending()) {
                paymentQueue.offer(feeRecord);
            }
            
            return true;
        }
        return false;
    }
    
    // Remove a fee record
    public boolean removeFeeRecord(String studentId) {
        FeeRecord feeToRemove = studentFeeMap.remove(studentId);
        if (feeToRemove != null) {
            feeRecords.remove(feeToRemove);
            
            // Remove from caches
            removeFromCaches(feeToRemove);
            
            // Remove from payment queue
            paymentQueue.remove(feeToRemove);
            
            return true;
        }
        return false;
    }
    
    // Update a fee record
    public boolean updateFeeRecord(FeeRecord updatedFee) {
        if (updatedFee == null || !updatedFee.isValid()) {
            return false;
        }
        
        FeeRecord existingFee = studentFeeMap.get(updatedFee.getStudentId());
        if (existingFee == null) {
            return false;
        }
        
        // Remove old from caches
        removeFromCaches(existingFee);
        
        // Update the record
        existingFee.setStudentName(updatedFee.getStudentName());
        existingFee.setRoomId(updatedFee.getRoomId());
        existingFee.setAmount(updatedFee.getAmount());
        existingFee.setStatus(updatedFee.getStatus());
        
        // Add to updated caches
        updateCaches(existingFee);
        
        return true;
    }
    
    // ========== PAYMENT OPERATIONS ==========
    
    // Mark fee as paid
    public boolean markAsPaid(String studentId) {
        FeeRecord fee = studentFeeMap.get(studentId);
        if (fee != null && (fee.isPending() || fee.isOverdue())) {
            // Add to payment history stack
            paymentHistory.push(fee.copy());
            
            // Update status
            fee.markAsPaid();
            
            // Update caches
            removeFromCaches(fee);
            updateCaches(fee);
            
            // Remove from payment queue
            paymentQueue.remove(fee);
            
            return true;
        }
        return false;
    }
    
    // Mark fee as overdue
    public boolean markAsOverdue(String studentId) {
        FeeRecord fee = studentFeeMap.get(studentId);
        if (fee != null && fee.isPending()) {
            fee.markAsOverdue();
            
            // Update caches
            removeFromCaches(fee);
            updateCaches(fee);
            
            return true;
        }
        return false;
    }
    
    // Undo last payment (pop from stack)
    public boolean undoLastPayment() {
        if (paymentHistory.isEmpty()) {
            return false;
        }
        
        FeeRecord lastPayment = paymentHistory.pop();
        FeeRecord currentFee = studentFeeMap.get(lastPayment.getStudentId());
        
        if (currentFee != null) {
            // Restore previous status
            currentFee.setStatus(lastPayment.getStatus());
            
            // Update caches
            removeFromCaches(currentFee);
            updateCaches(currentFee);
            
            // Add back to payment queue if now pending
            if (currentFee.isPending() || currentFee.isOverdue()) {
                paymentQueue.offer(currentFee);
            }
            
            return true;
        }
        return false;
    }
    
    // Process next payment from queue
    public FeeRecord processNextPayment() {
        if (paymentQueue.isEmpty()) {
            return null;
        }
        
        return paymentQueue.poll();
    }
    
    // Dequeue payment (alias for processNextPayment)
    public FeeRecord dequeuePayment() {
        return processNextPayment();
    }
    
    // ========== QUERY METHODS ==========
    
    // Get fee record by student ID
    public FeeRecord getFeeRecord(String studentId) {
        return studentFeeMap.get(studentId);
    }
    
    // Get all fee records for a student
    public List<FeeRecord> getStudentFeeRecords(String studentId) {
        List<FeeRecord> result = new ArrayList<>();
        FeeRecord fee = studentFeeMap.get(studentId);
        if (fee != null) {
            result.add(fee);
        }
        return result;
    }
    
    // Get all pending fees
    public List<FeeRecord> getPendingFees() {
        // Return cached list if available
        if (!pendingFeesCache.isEmpty()) {
            return new ArrayList<>(pendingFeesCache);
        }
        
        // Rebuild cache if empty
        refreshCaches();
        return new ArrayList<>(pendingFeesCache);
    }
    
    // Get all paid fees
    public List<FeeRecord> getPaidFees() {
        if (!paidFeesCache.isEmpty()) {
            return new ArrayList<>(paidFeesCache);
        }
        
        refreshCaches();
        return new ArrayList<>(paidFeesCache);
    }
    
    // Get all overdue fees
    public List<FeeRecord> getOverdueFees() {
        if (!overdueFeesCache.isEmpty()) {
            return new ArrayList<>(overdueFeesCache);
        }
        
        refreshCaches();
        return new ArrayList<>(overdueFeesCache);
    }
    
    // Get all fee records
    public List<FeeRecord> getAllFeeRecords() {
        return new ArrayList<>(feeRecords);
    }
    
    // Search fees by student name
    public List<FeeRecord> searchByStudentName(String name) {
        List<FeeRecord> result = new ArrayList<>();
        String searchTerm = name.toLowerCase();
        
        for (FeeRecord fee : feeRecords) {
            if (fee.getStudentName().toLowerCase().contains(searchTerm)) {
                result.add(fee);
            }
        }
        return result;
    }
    
    // Search fees by room ID
    public List<FeeRecord> searchByRoomId(String roomId) {
        List<FeeRecord> result = new ArrayList<>();
        
        for (FeeRecord fee : feeRecords) {
            if (fee.getRoomId().equals(roomId)) {
                result.add(fee);
            }
        }
        return result;
    }
    
    // ========== CALCULATION METHODS ==========
    
    // Calculate total revenue (sum of paid fees)
    public double calculateTotalRevenue() {
        double total = 0;
        for (FeeRecord fee : feeRecords) {
            if (fee.isPaid()) {
                total += fee.getAmount();
            }
        }
        return total;
    }
    
    // Calculate total pending amount
    public double calculateTotalPending() {
        double total = 0;
        for (FeeRecord fee : feeRecords) {
            if (fee.isPending() || fee.isOverdue()) {
                total += fee.getAmount();
            }
        }
        return total;
    }
    
    // Calculate total overdue amount with penalty
    public double calculateTotalOverdueWithPenalty(double penaltyRate) {
        double total = 0;
        for (FeeRecord fee : feeRecords) {
            if (fee.isOverdue()) {
                total += fee.getAmount() * (1 + penaltyRate);
            }
        }
        return total;
    }
    
    // ========== SORTING METHODS ==========
    
    // Sort fees by student name
    public void sortByStudentName() {
        Collections.sort(feeRecords, new Comparator<FeeRecord>() {
            @Override
            public int compare(FeeRecord f1, FeeRecord f2) {
                return f1.getStudentName().compareToIgnoreCase(f2.getStudentName());
            }
        });
        refreshCaches();
    }
    
    // Sort fees by amount
    public void sortByAmount() {
        Collections.sort(feeRecords, new Comparator<FeeRecord>() {
            @Override
            public int compare(FeeRecord f1, FeeRecord f2) {
                return Double.compare(f1.getAmount(), f2.getAmount());
            }
        });
        refreshCaches();
    }
    
    // Sort fees by status
    public void sortByStatus() {
        Collections.sort(feeRecords, new Comparator<FeeRecord>() {
            @Override
            public int compare(FeeRecord f1, FeeRecord f2) {
                // Custom order: Paid, Pending, Over Due
                int order1 = getStatusOrder(f1.getStatus());
                int order2 = getStatusOrder(f2.getStatus());
                return Integer.compare(order1, order2);
            }
            
            private int getStatusOrder(String status) {
                if ("Paid".equals(status)) return 1;
                if ("Pending".equals(status)) return 2;
                if ("Over Due".equals(status)) return 3;
                return 4;
            }
        });
        refreshCaches();
    }
    
    // Sort fees by room ID
    public void sortByRoomId() {
        Collections.sort(feeRecords, new Comparator<FeeRecord>() {
            @Override
            public int compare(FeeRecord f1, FeeRecord f2) {
                return f1.getRoomId().compareTo(f2.getRoomId());
            }
        });
        refreshCaches();
    }
    
    // Sort fees by payment date (most recent first)
    public void sortByPaymentDate() {
        Collections.sort(feeRecords, new Comparator<FeeRecord>() {
            @Override
            public int compare(FeeRecord f1, FeeRecord f2) {
                return f2.getPaymentDate().compareTo(f1.getPaymentDate());
            }
        });
        refreshCaches();
    }
    
    // ========== DATA STRUCTURE INFORMATION ==========
    
    public int getQueueSize() {
        return paymentQueue.size();
    }
    
    public int getHistorySize() {
        return paymentHistory.size();
    }
    
    public int getMapSize() {
        return studentFeeMap.size();
    }
    
    public int getListSize() {
        return feeRecords.size();
    }
    
    public String getDataStructureInfo() {
        return String.format(
            "LinkedList: %d | HashMap: %d | Stack: %d | Queue: %d",
            feeRecords.size(),
            studentFeeMap.size(),
            paymentHistory.size(),
            paymentQueue.size()
        );
    }
    
    // ========== CACHE MANAGEMENT ==========
    
    private void updateCaches(FeeRecord fee) {
        if (fee.isPaid()) {
            paidFeesCache.add(fee);
        } else if (fee.isPending()) {
            pendingFeesCache.add(fee);
        } else if (fee.isOverdue()) {
            overdueFeesCache.add(fee);
        }
    }
    
    private void removeFromCaches(FeeRecord fee) {
        if (fee.isPaid()) {
            paidFeesCache.remove(fee);
        } else if (fee.isPending()) {
            pendingFeesCache.remove(fee);
        } else if (fee.isOverdue()) {
            overdueFeesCache.remove(fee);
        }
    }
    
    private void refreshCaches() {
        paidFeesCache.clear();
        pendingFeesCache.clear();
        overdueFeesCache.clear();
        
        for (FeeRecord fee : feeRecords) {
            updateCaches(fee);
        }
    }
    
    // ========== IMPORT/EXPORT METHODS ==========
    
    // Export to CSV string
    public String exportToCSV() {
        StringBuilder csv = new StringBuilder();
        csv.append("StudentID,StudentName,RoomID,Amount,Status,PaymentDate,DueDate\n");
        
        for (FeeRecord fee : feeRecords) {
            csv.append(fee.toCSV()).append("\n");
        }
        
        return csv.toString();
    }
    
    // Import from CSV string
    public boolean importFromCSV(String csvData) {
        try {
            String[] lines = csvData.split("\n");
            if (lines.length < 2) return false;
            
            // Clear existing data
            clear();
            
            // Skip header line
            for (int i = 1; i < lines.length; i++) {
                FeeRecord fee = FeeRecord.fromCSV(lines[i]);
                if (fee != null && fee.isValid()) {
                    addFeeRecord(fee);
                }
            }
            
            refreshCaches();
            return true;
        } catch (Exception e) {
            System.err.println("Error importing CSV: " + e.getMessage());
            return false;
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    // Get number of fee records
    public int getCount() {
        return feeRecords.size();
    }
    
    // Clear all fee records
    public void clear() {
        feeRecords.clear();
        studentFeeMap.clear();
        paymentHistory.clear();
        paymentQueue.clear();
        paidFeesCache.clear();
        pendingFeesCache.clear();
        overdueFeesCache.clear();
    }
    
    // Check if student has pending fee
    public boolean hasPendingFee(String studentId) {
        FeeRecord fee = studentFeeMap.get(studentId);
        return fee != null && (fee.isPending() || fee.isOverdue());
    }
    
    // Check if student has paid fee
    public boolean hasPaidFee(String studentId) {
        FeeRecord fee = studentFeeMap.get(studentId);
        return fee != null && fee.isPaid();
    }
    
    // Get student's fee amount
    public double getStudentFeeAmount(String studentId) {
        FeeRecord fee = studentFeeMap.get(studentId);
        return fee != null ? fee.getAmount() : 0.0;
    }
    
    // Get student's fee status
    public String getStudentFeeStatus(String studentId) {
        FeeRecord fee = studentFeeMap.get(studentId);
        return fee != null ? fee.getStatus() : "No Fee Record";
    }
    
    // ========== REPORT GENERATION ==========
    
    // Generate summary report
    public String generateSummaryReport() {
        StringBuilder report = new StringBuilder();
        report.append("FEE MANAGEMENT SUMMARY REPORT\n");
        report.append("===============================\n");
        report.append("Total Records: ").append(getCount()).append("\n");
        report.append("Paid Fees: ").append(getPaidFees().size()).append("\n");
        report.append("Pending Fees: ").append(getPendingFees().size()).append("\n");
        report.append("Overdue Fees: ").append(getOverdueFees().size()).append("\n");
        report.append("Total Revenue: Rs. ").append(String.format("%.2f", calculateTotalRevenue())).append("\n");
        report.append("Total Pending: Rs. ").append(String.format("%.2f", calculateTotalPending())).append("\n");
        report.append("Payment Queue Size: ").append(getQueueSize()).append("\n");
        report.append("Payment History Size: ").append(getHistorySize()).append("\n");
        report.append("===============================\n");
        
        return report.toString();
    }
    
    // Generate detailed report for a student
    public String generateStudentReport(String studentId) {
        FeeRecord fee = studentFeeMap.get(studentId);
        if (fee == null) {
            return "No fee record found for student ID: " + studentId;
        }
        
        StringBuilder report = new StringBuilder();
        report.append("STUDENT FEE DETAILS\n");
        report.append("===================\n");
        report.append("Student ID: ").append(fee.getStudentId()).append("\n");
        report.append("Student Name: ").append(fee.getStudentName()).append("\n");
        report.append("Room ID: ").append(fee.getRoomId()).append("\n");
        report.append("Fee Amount: Rs. ").append(String.format("%.2f", fee.getAmount())).append("\n");
        report.append("Status: ").append(fee.getStatus()).append("\n");
        report.append("Due Date: ").append(fee.getDueDate()).append("\n");
        
        if (fee.isPaid()) {
            report.append("Payment Date: ").append(fee.getPaymentDate()).append("\n");
        }
        
        report.append("===================\n");
        
        return report.toString();
    }
    
    // ========== VALIDATION METHODS ==========
    
    public boolean isValidFeeRecord(FeeRecord fee) {
        return fee != null && 
               fee.getStudentId() != null && !fee.getStudentId().isEmpty() &&
               fee.getStudentName() != null && !fee.getStudentName().isEmpty() &&
               fee.getAmount() > 0 &&
               fee.getStatus() != null && !fee.getStatus().isEmpty();
    }
}
