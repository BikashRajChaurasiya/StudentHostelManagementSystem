package view;

import controller.Controller;
import model.BubbleSort;
import model.Student;
import model.Room;
import model.FeeRecord;
import model.FeeManager;
import java.util.List; 
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Collections;
import java.util.Comparator;
import javax.swing.JOptionPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.event.ActionEvent;
import javax.swing.JTextField;

public class AdminDashboard extends javax.swing.JFrame {
    // LinkedList for student storage
    LinkedList<Student> studentList = new LinkedList<>();
    
    // ArrayList for room management
    ArrayList<Room> roomList = new ArrayList<>();
    
    // HashMap for quick student lookup by ID
    HashMap<String, Student> studentMap = new HashMap<>();
    
    // Stack for undo delete operations (LIFO)
    private final Deque<Student> undoStack = new ArrayDeque<>(10);
    
    // Queue for student registration requests (FIFO)
    private final ArrayDeque<Student> registrationQueue = new ArrayDeque<>(20);
    
    // Deque for priority students (can add/remove from both ends)
    private final ArrayDeque<Student> priorityDeque = new ArrayDeque<>(10);
    
    // Fee Manager
    private final FeeManager feeManager = new FeeManager();
    
    // Status label
    private JLabel statusLabel;
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminDashboard.class.getName());
    private final Controller controller;

    /**
     * Creates new form AdminDashboard
     */
    public AdminDashboard() {
        initComponents();
        controller = new Controller();
        
        // Create status panel
        createStatusPanel();
        
        // Add action listeners
        setupActionListeners();
        
        // Add initial data
        prepareInitialData();
        
        // Refresh tables
        refreshStudentTable();
        refreshRoomTable();
        refreshFeeTable();
        
        // Initialize status
        updateDataStructureInfo();
        
        // Initialize home panel statistics
        initializeHomePanel();
    }

    // Create status panel at bottom
    private void createStatusPanel() {
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusLabel = new JLabel("Queue: 0 | Stack: 0 | Deque: 0 | Total Students: 0");
        statusPanel.add(statusLabel);
        
        // Add status panel to main panel
        jPanel4.add(statusPanel, BorderLayout.SOUTH);
    }
    
    // Initialize home panel with statistics
    private void initializeHomePanel() {
        jPanel5.removeAll();
        jPanel5.setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("DASHBOARD OVERVIEW", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI Black", Font.BOLD, 24));
        titleLabel.setForeground(new Color(102, 0, 0));
        
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        statsPanel.setBackground(new Color(255, 204, 255));
        
        String[] statTitles = {
            "Total Students", "Total Rooms", "Available Rooms", 
            "Occupied Rooms", "Total Revenue", "Pending Fees"
        };
        
        for (String title : statTitles) {
            JPanel statCard = new JPanel(new BorderLayout());
            statCard.setBackground(Color.WHITE);
            statCard.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(102, 0, 0), 2));
            
            JLabel titleLabel1 = new JLabel(title, SwingConstants.CENTER); // Renamed to avoid conflict
            titleLabel1.setFont(new Font("Segoe UI", Font.BOLD, 14));
            titleLabel1.setForeground(new Color(102, 0, 0));
            
            JLabel valueLabel = new JLabel("0", SwingConstants.CENTER);
            valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
            valueLabel.setForeground(new Color(0, 102, 0));
            
            statCard.add(titleLabel1, BorderLayout.NORTH);
            statCard.add(valueLabel, BorderLayout.CENTER);
            statsPanel.add(statCard);
        }
        
        jPanel5.add(titleLabel, BorderLayout.NORTH);
        jPanel5.add(statsPanel, BorderLayout.CENTER);
        jPanel5.revalidate();
        jPanel5.repaint();
        
        updateHomeStatistics();
    }
    
    // Update home panel statistics
    void updateHomeStatistics() {
        if (jPanel5.getComponentCount() > 0 && jPanel5.getLayout() instanceof BorderLayout) {
            Component centerComponent = ((BorderLayout) jPanel5.getLayout()).getLayoutComponent(BorderLayout.CENTER);
            
            if (centerComponent instanceof JPanel) {
                JPanel statsPanel = (JPanel) centerComponent;
                Component[] cards = statsPanel.getComponents();
                
                // Calculate statistics
                int totalStudents = studentList.size();
                int totalRooms = roomList.size();
                int availableRooms = 0;
                int occupiedRooms = 0;
                
                for (Room room : roomList) {
                    if ("Available".equals(room.getStatus())) {
                        availableRooms++;
                    } else if ("Occupied".equals(room.getStatus())) {
                        occupiedRooms++;
                    }
                }
                
                double totalRevenue = feeManager.calculateTotalRevenue();
                double pendingFees = feeManager.calculateTotalPending();
                
                // Update labels if we have the right number of cards
                if (cards.length >= 6) {
                    for (int i = 0; i < 6 && i < cards.length; i++) {
                        if (cards[i] instanceof JPanel) {
                            JPanel card = (JPanel) cards[i];
                            if (card.getComponentCount() >= 2 && card.getComponent(1) instanceof JLabel) {
                                JLabel valueLabel = (JLabel) card.getComponent(1);
                                switch (i) {
                                    case 0: valueLabel.setText(String.valueOf(totalStudents)); break;
                                    case 1: valueLabel.setText(String.valueOf(totalRooms)); break;
                                    case 2: valueLabel.setText(String.valueOf(availableRooms)); break;
                                    case 3: valueLabel.setText(String.valueOf(occupiedRooms)); break;
                                    case 4: valueLabel.setText(String.format("Rs. %.2f", totalRevenue)); break;
                                    case 5: valueLabel.setText(String.format("Rs. %.2f", pendingFees)); break;
                                }
                            }
                        }
                    }
                }
                
                statsPanel.revalidate();
                statsPanel.repaint();
            }
        }
    }
    
    // Setup all action listeners
    private void setupActionListeners() {
        // Student Management
        jButton4.addActionListener(e -> addStudentActionPerformed());
        jButton5.addActionListener(e -> updateStudentActionPerformed());
        jButton7.addActionListener(e -> deleteStudentActionPerformed());
        jButton6.addActionListener(e -> searchStudent());
        jButton8.addActionListener(e -> sortByStudentId());
        jButton9.addActionListener(e -> sortByRoomNumber());
        jButton10.addActionListener(e -> undoButtonActionPerformed());
        
        // Room Management
        jButton19.addActionListener(e -> addRoomActionPerformed());
        jButton20.addActionListener(e -> updateRoomActionPerformed());
        jButton21.addActionListener(e -> removeRoomActionPerformed());
        jButton13.addActionListener(e -> allocateRoomActionPerformed());
        jButton14.addActionListener(e -> markMaintenanceActionPerformed());
        jButton15.addActionListener(e -> searchRoomActionPerformed());
        jButton17.addActionListener(e -> sortRoomsById());
        jButton18.addActionListener(e -> sortRoomsByType());
        
        // Fee Management
        jButton22.addActionListener(e -> recordPaymentActionPerformed());
        jButton23.addActionListener(e -> showTotalPaidAmount());
        jButton24.addActionListener(e -> showPendingAmount());
        jButton25.addActionListener(e -> searchFeeActionPerformed());
        jButton27.addActionListener(e -> sortFeesByRoomId());
        jButton28.addActionListener(e -> sortFeesByStatus());
        jButton26.addActionListener(e -> processQueueButtonActionPerformed());
    }
    
    // Initialize with sample data
    public void prepareInitialData() {
        // Clear existing data first
        studentList.clear();
        roomList.clear();
        studentMap.clear();
        registrationQueue.clear();
        undoStack.clear();
        priorityDeque.clear();
        
        // Add initial students to studentList
        addStudentWithValidation("1001", "Bikash Raj", "9802497438", "Kathmandu", "101");
        addStudentWithValidation("1002", "Chris Bian", "9845116181", "Gorkha", "102");
        addStudentWithValidation("1003", "John Doe", "9876543210", "Chitwan", "103");
        addStudentWithValidation("1004", "Jane Smith", "9876543211", "Nepalgunj", "201");
        addStudentWithValidation("1005", "Alice Johnson", "9841234567", "Pokhara", "104");
        
        // Add some students to registration queue
        addToRegistrationQueue("1006", "Robert Brown", "9812345678", "Biratnagar", "202");
        addToRegistrationQueue("1007", "Emily Davis", "9823456789", "Dharan", "203");
        
        // Add initial rooms
        addRoomWithValidation("101", "Single Room", "A", 18000);
        addRoomWithValidation("102", "Double Room", "A", 15000);
        addRoomWithValidation("103", "Triple Room", "A", 12000);
        addRoomWithValidation("201", "Single Room", "B", 18000);
        addRoomWithValidation("202", "Double Room", "B", 15000);
        
        // Add initial fee records
        feeManager.addFeeRecord(new FeeRecord("1001", "Bikash Raj", "101", 18000, "Paid"));
        feeManager.addFeeRecord(new FeeRecord("1002", "Chris Bian", "102", 15000, "Pending"));
        feeManager.addFeeRecord(new FeeRecord("1003", "John Doe", "103", 12000, "Over Due"));
        
        // Update home statistics
        updateHomeStatistics();
    }
    
    private boolean addStudentWithValidation(String id, String name, String contact, String address, String room) {
        if (studentMap.containsKey(id)) {
            logger.warning("Duplicate student ID: " + id);
            return false;
        }
        
        Student student = new Student(id, name, contact, address, room);
        studentList.add(student);
        studentMap.put(id, student);
        return true;
    }
    
    private boolean addRoomWithValidation(String roomNo, String roomName, String block, double fees) {
        for (Room room : roomList) {
            if (room.getRoomNumber().equals(roomNo)) {
                logger.warning("Duplicate room number: " + roomNo);
                return false;
            }
        }
        
        Room room = new Room(roomNo, roomName, block, fees);
        roomList.add(room);
        return true;
    }
    
    private void addToRegistrationQueue(String id, String name, String contact, String address, String room) {
        try {
            Student student = new Student(id, name, contact, address, room);
            if (registrationQueue.size() < 20) {
                registrationQueue.offer(student);
                updateDataStructureInfo();
            } else {
                logger.warning("Registration queue is full!");
            }
        } catch (Exception e) {
            logger.severe("Error adding to registration queue: " + e.getMessage());
        }
    }

    // ========== STUDENT MANAGEMENT METHODS ==========
    
    private void addStudentActionPerformed() {
        try {
            String id = JOptionPane.showInputDialog(this, "Enter Student ID:");
            if (id == null || id.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Student ID is required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Check for duplicate ID
            if (studentMap.containsKey(id)) {
                JOptionPane.showMessageDialog(this, "Student ID already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String name = JOptionPane.showInputDialog(this, "Enter Student Name:");
            if (name == null || name.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Student name is required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String contact = JOptionPane.showInputDialog(this, "Enter Contact Number:");
            if (contact == null || contact.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Contact number is required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Validate contact number
            if (!contact.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this, "Contact number must be 10 digits!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String address = JOptionPane.showInputDialog(this, "Enter Address:");
            if (address == null || address.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Address is required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String room = JOptionPane.showInputDialog(this, "Enter Room Number:");
            if (room == null || room.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Room number is required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Create and add student
            Student student = new Student(id, name, contact, address, room);
            studentList.add(student);
            studentMap.put(id, student);
            
            // Add fee record for student
            double roomFee = getRoomFee(room);
            feeManager.addFeeRecord(new FeeRecord(id, name, room, roomFee, "Pending"));
            
            // Refresh tables and statistics
            refreshStudentTable();
            refreshFeeTable();
            updateHomeStatistics();
            
            JOptionPane.showMessageDialog(this, 
                "Student added successfully!\n" +
                "ID: " + id + "\n" +
                "Name: " + name + "\n" +
                "Room: " + room,
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);                
        } catch (Exception e) {
            logger.severe("Error adding student: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error adding student: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private double getRoomFee(String roomNo) {
        for (Room room : roomList) {
            if (room.getRoomNumber().equals(roomNo)) {
                return room.getFees();
            }
        }
        return 15000.0; // Default fee
    }
    
    private void updateStudentActionPerformed() {
        try {
            int selectedRow = jTable1.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a student from the table!", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String studentId = jTable1.getValueAt(selectedRow, 0).toString();
            Student student = studentMap.get(studentId);
            
            if (student == null) {
                JOptionPane.showMessageDialog(this, "Student not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Create update dialog
            JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
            JTextField nameField = new JTextField(student.getName());
            JTextField contactField = new JTextField(student.getContact());
            JTextField addressField = new JTextField(student.getAddress());
            JTextField roomField = new JTextField(student.getRoomNumber());
            
            panel.add(new JLabel("Name:"));
            panel.add(nameField);
            panel.add(new JLabel("Contact:"));
            panel.add(contactField);
            panel.add(new JLabel("Address:"));
            panel.add(addressField);
            panel.add(new JLabel("Room:"));
            panel.add(roomField);
            
            int result = JOptionPane.showConfirmDialog(this, panel, 
                "Update Student ID: " + studentId, 
                JOptionPane.OK_CANCEL_OPTION, 
                JOptionPane.PLAIN_MESSAGE);
            
            if (result == JOptionPane.OK_OPTION) {
                // Validation
                if (nameField.getText().trim().isEmpty() || 
                    contactField.getText().trim().isEmpty() || 
                    addressField.getText().trim().isEmpty() || 
                    roomField.getText().trim().isEmpty()) {
                    
                    JOptionPane.showMessageDialog(this, "All fields are required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Update student
                student.setName(nameField.getText().trim());
                student.setContact(contactField.getText().trim());
                student.setAddress(addressField.getText().trim());
                student.setRoomNumber(roomField.getText().trim());
                
                // Update fee record room if changed
                if (!student.getRoomNumber().equals(roomField.getText().trim())) {
                    FeeRecord fee = feeManager.getStudentFeeRecords(studentId).get(0);
                    if (fee != null) {
                        fee.setRoomId(roomField.getText().trim());
                        fee.setAmount(getRoomFee(roomField.getText().trim()));
                    }
                }
                
                refreshStudentTable();
                refreshFeeTable();
                
                JOptionPane.showMessageDialog(this, 
                    "Student updated successfully!\n" +
                    "ID: " + studentId,
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception e) {
            logger.severe("Error updating student: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error updating student: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteStudentActionPerformed() {
        try {
            int selectedRow = jTable1.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a student to delete!", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String studentId = jTable1.getValueAt(selectedRow, 0).toString();
            String studentName = jTable1.getValueAt(selectedRow, 1).toString();
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete student?\n" +
                "ID: " + studentId + "\n" +
                "Name: " + studentName,
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                Student student = studentMap.remove(studentId);
                if (student != null) {
                    studentList.remove(student);
                    
                    // Add to undo stack
                    pushToUndoStack(student);
                    
                    // Remove fee record
                    feeManager.removeFeeRecord(studentId);
                    
                    // Refresh tables
                    refreshStudentTable();
                    refreshFeeTable();
                    updateHomeStatistics();
                    
                    JOptionPane.showMessageDialog(this,
                        "Student deleted successfully!\n" +
                        "Undo available (" + undoStack.size() + " operations)",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
            
        } catch (Exception e) {
            logger.severe("Error deleting student: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error deleting student: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchStudent() {
        try {
            String searchText = jTextField1.getText().trim();
            if (searchText.isEmpty()) {
                refreshStudentTable(); // Show all if search is empty
                return;
            }

            DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
            model.setRowCount(0); // Clear table
            
            int foundCount = 0;
            
            for (Student student : studentList) {
                // Search in ID, Name, Contact, or Room
                if (student.getStudentId().toLowerCase().contains(searchText.toLowerCase()) ||
                    student.getName().toLowerCase().contains(searchText.toLowerCase()) ||
                    student.getContact().contains(searchText) ||
                    student.getRoomNumber().contains(searchText)) {
                    
                    Object[] row = {
                        student.getStudentId(),
                        student.getName(),
                        student.getContact(),
                        student.getAddress(),
                        student.getRoomNumber()
                    };
                    model.addRow(row);
                    foundCount++;
                }
            }
            
            if (foundCount == 0) {
                JOptionPane.showMessageDialog(this, 
                    "No students found matching: " + searchText,
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Found " + foundCount + " student(s)",
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error during search: " + e.getMessage(),
                "Search Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Search error: " + e.getMessage());
        }
    }
    
    // ========== ROOM MANAGEMENT METHODS ==========
    
    private void addRoomActionPerformed() {
        try {
            String roomNumber = jTextField2.getText().trim();
            String roomName = jTextField3.getText().trim();
            String block = jComboBox1.getSelectedItem().toString();
            String feesStr = jComboBox2.getSelectedItem().toString();
            
            if (roomNumber.isEmpty() || roomName.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please fill in all required fields!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Check for duplicate room number
            for (Room room : roomList) {
                if (room.getRoomNumber().equals(roomNumber)) {
                    JOptionPane.showMessageDialog(this,
                        "Room number already exists!",
                        "Duplicate Room",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            try {
                double fees = Double.parseDouble(feesStr);
                Room room = new Room(roomNumber, roomName, block, fees);
                roomList.add(room);
                
                JOptionPane.showMessageDialog(this,
                    "Room added successfully!\n" +
                    "Room: " + roomNumber + "\n" +
                    "Name: " + roomName + "\n" +
                    "Block: " + block + "\n" +
                    "Fees: Rs. " + String.format("%.2f", fees),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                refreshRoomTable();
                updateHomeStatistics();
                clearRoomForm();
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Invalid fee amount! Please enter a valid number.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error adding room: " + e.getMessage(),
                "Add Room Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Add room error: " + e.getMessage());
        }
    }
    
    private void updateRoomActionPerformed() {
        try {
            String roomNumber = jTextField2.getText().trim();
            
            if (roomNumber.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please enter room number to update!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Room roomToUpdate = null;
            for (Room room : roomList) {
                if (room.getRoomNumber().equals(roomNumber)) {
                    roomToUpdate = room;
                    break;
                }
            }
            
            if (roomToUpdate == null) {
                JOptionPane.showMessageDialog(this,
                    "Room not found: " + roomNumber,
                    "Not Found",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            try {
                double fees = Double.parseDouble(jComboBox2.getSelectedItem().toString());
                roomToUpdate.setRoomName(jTextField3.getText().trim());
                roomToUpdate.setBlock(jComboBox1.getSelectedItem().toString());
                roomToUpdate.setFees(fees);
                
                JOptionPane.showMessageDialog(this,
                    "Room updated successfully!\n" +
                    "Room: " + roomNumber + "\n" +
                    "Name: " + roomToUpdate.getRoomName() + "\n" +
                    "Block: " + roomToUpdate.getBlock() + "\n" +
                    "Fees: Rs. " + String.format("%.2f", fees),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                refreshRoomTable();
                updateHomeStatistics();
                clearRoomForm();
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Invalid fee amount! Please enter a valid number.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error updating room: " + e.getMessage(),
                "Update Room Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Update room error: " + e.getMessage());
        }
    }
    
    private void removeRoomActionPerformed() {
        try {
            String roomNumber = jTextField2.getText().trim();
            
            if (roomNumber.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please enter room number to remove!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to remove room " + roomNumber + "?",
                "Confirm Remove",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                Room roomToRemove = null;
                for (Room room : roomList) {
                    if (room.getRoomNumber().equals(roomNumber)) {
                        roomToRemove = room;
                        break;
                    }
                }
                
                if (roomToRemove != null) {
                    // Check if room is occupied
                    if ("Occupied".equals(roomToRemove.getStatus())) {
                        JOptionPane.showMessageDialog(this,
                            "Cannot remove occupied room!\n" +
                            "Please vacate the room first.",
                            "Room Occupied",
                            JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    roomList.remove(roomToRemove);
                    
                    JOptionPane.showMessageDialog(this,
                        "Room removed successfully!\n" +
                        "Room: " + roomNumber,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    refreshRoomTable();
                    updateHomeStatistics();
                    clearRoomForm();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Room not found: " + roomNumber,
                        "Not Found",
                        JOptionPane.WARNING_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error removing room: " + e.getMessage(),
                "Remove Room Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Remove room error: " + e.getMessage());
        }
    }
    
    private void allocateRoomActionPerformed() {
        try {
            String roomNumber = jTextField2.getText().trim();
            String studentId = jTextField4.getText().trim();
            
            if (roomNumber.isEmpty() || studentId.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please enter both room number and student ID!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Find room
            Room room = null;
            for (Room r : roomList) {
                if (r.getRoomNumber().equals(roomNumber)) {
                    room = r;
                    break;
                }
            }
            
            if (room == null) {
                JOptionPane.showMessageDialog(this,
                    "Room not found: " + roomNumber,
                    "Not Found",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (room.isOccupied()) {
                JOptionPane.showMessageDialog(this,
                    "Room " + roomNumber + " is already occupied!",
                    "Room Occupied",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Find student
            Student student = studentMap.get(studentId);
            if (student == null) {
                JOptionPane.showMessageDialog(this,
                    "Student not found with ID: " + studentId,
                    "Student Not Found",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Allocate room
            room.setStudentId(studentId);
            room.setStatus("Occupied");
            student.setRoomNumber(roomNumber);
            
            // Update fee record
            List<FeeRecord> studentFees = feeManager.getStudentFeeRecords(studentId);
            if (!studentFees.isEmpty()) {
                FeeRecord fee = studentFees.get(0);
                fee.setRoomId(roomNumber);
                fee.setAmount(room.getFees());
            }
            
            JOptionPane.showMessageDialog(this,
                "Room allocated successfully!\n" +
                "Room: " + roomNumber + "\n" +
                "Student: " + student.getName() + " (ID: " + studentId + ")",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            refreshRoomTable();
            refreshStudentTable();
            refreshFeeTable();
            updateHomeStatistics();
            clearRoomForm();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error allocating room: " + e.getMessage(),
                "Allocation Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Allocate room error: " + e.getMessage());
        }
    }
    
    private void markMaintenanceActionPerformed() {
        try {
            String roomNumber = jTextField2.getText().trim();
            
            if (roomNumber.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please enter room number for maintenance!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Room room = null;
            for (Room r : roomList) {
                if (r.getRoomNumber().equals(roomNumber)) {
                    room = r;
                    break;
                }
            }
            
            if (room == null) {
                JOptionPane.showMessageDialog(this,
                    "Room not found: " + roomNumber,
                    "Not Found",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Mark room " + roomNumber + " for maintenance?\n" +
                "This will vacate the room if occupied.",
                "Confirm Maintenance",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                // Vacate room if occupied
                if (room.isOccupied()) {
                    String studentId = room.getStudentId();
                    Student student = studentMap.get(studentId);
                    if (student != null) {
                        student.setRoomNumber("");
                    }
                    room.setStudentId(null);
                }
                
                room.setStatus("Maintenance");
                
                JOptionPane.showMessageDialog(this,
                    "Room marked for maintenance: " + roomNumber,
                    "Maintenance",
                    JOptionPane.INFORMATION_MESSAGE);
                
                refreshRoomTable();
                refreshStudentTable();
                updateHomeStatistics();
                clearRoomForm();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error marking maintenance: " + e.getMessage(),
                "Maintenance Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Maintenance error: " + e.getMessage());
        }
    }
    
    private void searchRoomActionPerformed() {
        try {
            String searchText = jTextField5.getText().trim();
            if (searchText.isEmpty()) {
                refreshRoomTable();
                return;
            }
            
            List<Room> searchResults = new ArrayList<>();
            for (Room room : roomList) {
                if (room.getRoomNumber().contains(searchText) ||
                    room.getRoomName().toLowerCase().contains(searchText.toLowerCase()) ||
                    room.getBlock().toLowerCase().contains(searchText.toLowerCase()) ||
                    room.getStatus().toLowerCase().contains(searchText.toLowerCase())) {
                    searchResults.add(room);
                }
            }
            
            DefaultTableModel model = (DefaultTableModel) jTable2.getModel();
            model.setRowCount(0); // Clear table
            
            for (Room room : searchResults) {
                Object[] row = {
                    room.getRoomNumber(),
                    room.getRoomName(),
                    room.getBlock(),
                    room.getStudentId() != null ? room.getStudentId() : "N/A",
                    String.format("Rs. %.2f", room.getFees()),
                    room.getStatus()
                };
                model.addRow(row);
            }
            
            JOptionPane.showMessageDialog(this,
                "Found " + searchResults.size() + " room(s) matching: " + searchText,
                "Search Results",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error searching rooms: " + e.getMessage(),
                "Search Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Room search error: " + e.getMessage());
        }
    }
    
    // ========== FEE MANAGEMENT METHODS ==========
    
    private void recordPaymentActionPerformed() {
        try {
            String studentId = jTextField6.getText().trim();
            String studentName = jTextField7.getText().trim();
            String roomId = jTextField8.getText().trim();
            String amountStr = jTextField9.getText().trim();
            String status = jComboBox6.getSelectedItem().toString();
            
            if (studentId.isEmpty() || studentName.isEmpty() || roomId.isEmpty() || amountStr.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please fill in all required fields!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                double amount = Double.parseDouble(amountStr);
                FeeRecord feeRecord = new FeeRecord(studentId, studentName, roomId, amount, status);
                
                boolean success = feeManager.addFeeRecord(feeRecord);
                
                if (success) {
                    JOptionPane.showMessageDialog(this,
                        "Payment recorded successfully!\n" +
                        "Student: " + studentName + " (ID: " + studentId + ")\n" +
                        "Amount: Rs. " + String.format("%.2f", amount) + "\n" +
                        "Status: " + status,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    refreshFeeTable();
                    updateHomeStatistics();
                    clearFeeForm();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Failed to record payment. Student may have a pending fee!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Invalid amount! Please enter a valid number.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error recording payment: " + e.getMessage(),
                "Payment Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Payment error: " + e.getMessage());
        }
    }
    
    private void showTotalPaidAmount() {
        double totalRevenue = feeManager.calculateTotalRevenue();
        double totalPending = feeManager.calculateTotalPending();
        
        StringBuilder report = new StringBuilder();
        report.append("FEE SUMMARY REPORT\n");
        report.append("===================\n");
        report.append("Total Revenue: Rs. ").append(String.format("%.2f", totalRevenue)).append("\n");
        report.append("Total Pending: Rs. ").append(String.format("%.2f", totalPending)).append("\n");
        report.append("===================\n");
        report.append("Paid Fees: ").append(feeManager.getPaidFees().size()).append("\n");
        report.append("Pending Fees: ").append(feeManager.getPendingFees().size()).append("\n");
        report.append("Overdue Fees: ").append(feeManager.getOverdueFees().size()).append("\n");
        
        JOptionPane.showMessageDialog(this,
            report.toString(),
            "Fee Summary",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showPendingAmount() {
        List<FeeRecord> pendingFees = feeManager.getPendingFees();
        List<FeeRecord> overdueFees = feeManager.getOverdueFees();
        
        if (pendingFees.isEmpty() && overdueFees.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No pending or overdue fees!",
                "All Paid",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        StringBuilder report = new StringBuilder();
        report.append("PENDING AND OVERDUE FEES\n");
        report.append("========================\n");
        
        if (!pendingFees.isEmpty()) {
            report.append("\nPENDING FEES:\n");
            double pendingTotal = 0;
            for (FeeRecord fee : pendingFees) {
                report.append("- ").append(fee.getStudentName())
                      .append(" (ID: ").append(fee.getStudentId())
                      .append("): Rs. ").append(String.format("%.2f", fee.getAmount())).append("\n");
                pendingTotal += fee.getAmount();
            }
            report.append("Total Pending: Rs. ").append(String.format("%.2f", pendingTotal)).append("\n");
        }
        
        if (!overdueFees.isEmpty()) {
            report.append("\nOVERDUE FEES:\n");
            double overdueTotal = 0;
            for (FeeRecord fee : overdueFees) {
                double lateFee = fee.getAmount() * 0.1; // 10% late fee
                report.append("- ").append(fee.getStudentName())
                      .append(" (ID: ").append(fee.getStudentId())
                      .append("): Rs. ").append(String.format("%.2f", fee.getAmount()))
                      .append(" (Late fee: Rs. ").append(String.format("%.2f", lateFee)).append(")\n");
                overdueTotal += fee.getAmount() + lateFee;
            }
            report.append("Total Overdue (incl. late fee): Rs. ").append(String.format("%.2f", overdueTotal)).append("\n");
        }
        
        JOptionPane.showMessageDialog(this,
            report.toString(),
            "Pending Fees Report",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void searchFeeActionPerformed() {
        try {
            String searchText = jTextField10.getText().trim();
            if (searchText.isEmpty()) {
                refreshFeeTable();
                return;
            }
            
            List<FeeRecord> searchResults = feeManager.searchByStudentName(searchText);
            
            DefaultTableModel model = (DefaultTableModel) jTable3.getModel();
            model.setRowCount(0); // Clear table
            
            for (FeeRecord fee : searchResults) {
                Object[] row = {
                    fee.getStudentId(),
                    fee.getStudentName(),
                    fee.getRoomId(),
                    String.format("Rs. %.2f", fee.getAmount()),
                    fee.getStatus()
                };
                model.addRow(row);
            }
            
            JOptionPane.showMessageDialog(this,
                "Found " + searchResults.size() + " fee record(s) matching: " + searchText,
                "Search Results",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error searching fees: " + e.getMessage(),
                "Search Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Fee search error: " + e.getMessage());
        }
    }
    
    // ========== DATA STRUCTURE OPERATIONS ==========
    
    // STACK OPERATIONS - Push to undo stack
    private void pushToUndoStack(Student student) {
        try {
            if (undoStack.size() >= 10) {
                undoStack.pollFirst(); // Remove oldest if stack is full
            }
            undoStack.offerLast(student);
            updateDataStructureInfo();
        } catch (Exception e) {
            logger.severe("Error pushing to undo stack: " + e.getMessage());
        }
    }
    
    // Method for Undo button
    private void undoButtonActionPerformed() {
        try {
            if (undoStack.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No operations to undo!",
                    "Undo Stack Empty",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            Student student = undoStack.pollLast();
            if (student != null) {
                // Check if student already exists
                if (!studentMap.containsKey(student.getStudentId())) {
                    studentList.add(student);
                    studentMap.put(student.getStudentId(), student);
                    
                    // Restore fee record
                    double roomFee = getRoomFee(student.getRoomNumber());
                    feeManager.addFeeRecord(new FeeRecord(
                        student.getStudentId(),
                        student.getName(),
                        student.getRoomNumber(),
                        roomFee,
                        "Pending"
                    ));
                    
                    refreshStudentTable();
                    refreshFeeTable();
                    updateHomeStatistics();
                    
                    JOptionPane.showMessageDialog(this,
                        "Undo successful!\nRestored: " + student.getName() + 
                        "\nID: " + student.getStudentId(),
                        "Undo",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Student already exists in the system!\n" +
                        "Name: " + student.getName() + "\n" +
                        "ID: " + student.getStudentId(),
                        "Cannot Undo",
                        JOptionPane.WARNING_MESSAGE);
                }
            }
            updateDataStructureInfo();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error during undo operation: " + e.getMessage(),
                "Undo Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Undo error: " + e.getMessage());
        }
    }
    
    // Method for Process Queue button
    private void processQueueButtonActionPerformed() {
        try {
            if (registrationQueue.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Registration queue is empty!\n" +
                    "No pending registrations to process.",
                    "Queue Empty",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            Student student = registrationQueue.pollFirst();

            // Check for duplicate ID
            if (studentMap.containsKey(student.getStudentId())) {
                JOptionPane.showMessageDialog(this,
                    "Cannot process student: Duplicate ID found!\n" +
                    "ID: " + student.getStudentId() + " already exists.",
                    "Duplicate ID",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            studentList.add(student);
            studentMap.put(student.getStudentId(), student);
            
            // Add fee record
            double roomFee = getRoomFee(student.getRoomNumber());
            feeManager.addFeeRecord(new FeeRecord(
                student.getStudentId(),
                student.getName(),
                student.getRoomNumber(),
                roomFee,
                "Pending"
            ));
            
            JOptionPane.showMessageDialog(this, 
                "Student processed from queue:\n" +
                "Name: " + student.getName() + "\n" +
                "ID: " + student.getStudentId() + "\n" +
                "Room: " + student.getRoomNumber() + "\n" +
                "\nRemaining in queue: " + registrationQueue.size(),
                "Queue Processed",
                JOptionPane.INFORMATION_MESSAGE);
            
            refreshStudentTable();
            refreshFeeTable();
            updateHomeStatistics();
            updateDataStructureInfo();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error processing queue: " + e.getMessage(),
                "Queue Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Queue processing error: " + e.getMessage());
        }
    }
    
    // Update data structure information
    private void updateDataStructureInfo() {
        try {
            int totalStudents = studentList.size();
            int totalRooms = roomList.size();
            int availableRooms = 0;
            int occupiedRooms = 0;
            
            for (Room room : roomList) {
                if ("Available".equals(room.getStatus())) {
                    availableRooms++;
                } else if ("Occupied".equals(room.getStatus())) {
                    occupiedRooms++;
                }
            }
            
            String status = "Queue: " + registrationQueue.size() + 
                           " | Undo Stack: " + undoStack.size() + 
                           " | Priority Deque: " + priorityDeque.size() +
                           " | Students: " + totalStudents +
                           " | Rooms: " + totalRooms + " (A: " + availableRooms + ", O: " + occupiedRooms + ")";
            
            if (statusLabel != null) {
                statusLabel.setText(status);
            }
            
            // Update button texts with counts
            jButton10.setText("Undo (" + undoStack.size() + ")");
            
        } catch (Exception e) {
            logger.severe(() -> "Error updating data structure info: " + e.getMessage());
        }
    }
    
    // ========== TABLE REFRESH METHODS ==========
    
    // Refresh student table
    public void refreshStudentTable() {
        try {
            DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
            model.setRowCount(0); // Clear table
            
            // Add each student to table from studentList
            for (Student student : studentList) {
                Object[] row = {
                    student.getStudentId(),
                    student.getName(),
                    student.getContact(),
                    student.getAddress(),
                    student.getRoomNumber()
                };
                model.addRow(row);
            }
            
            // Update data structure info
            updateDataStructureInfo();
            updateHomeStatistics();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error refreshing table: " + e.getMessage(),
                "Refresh Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Table refresh error: " + e.getMessage());
        }
    }
    
    // Refresh room table
    public void refreshRoomTable() {
        try {
            DefaultTableModel model = (DefaultTableModel) jTable2.getModel();
            model.setRowCount(0); // Clear table
            
            for (Room room : roomList) {
                Object[] row = {
                    room.getRoomNumber(),
                    room.getRoomName(),
                    room.getBlock(),
                    room.getStudentId() != null ? room.getStudentId() : "N/A",
                    String.format("Rs. %.2f", room.getFees()),
                    room.getStatus()
                };
                model.addRow(row);
            }
            
            // Update room statistics
            updateDataStructureInfo();
            updateHomeStatistics();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error refreshing room table: " + e.getMessage(),
                "Refresh Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Room table refresh error: " + e.getMessage());
        }
    }
    
    // Refresh fee table
    public void refreshFeeTable() {
        try {
            DefaultTableModel model = (DefaultTableModel) jTable3.getModel();
            model.setRowCount(0); // Clear table
            
            List<FeeRecord> feeRecords = feeManager.getAllFeeRecords();
            for (FeeRecord fee : feeRecords) {
                Object[] row = {
                    fee.getStudentId(),
                    fee.getStudentName(),
                    fee.getRoomId(),
                    String.format("Rs. %.2f", fee.getAmount()),
                    fee.getStatus()
                };
                model.addRow(row);
            }
            
            updateHomeStatistics();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error refreshing fee table: " + e.getMessage(),
                "Refresh Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe(() -> "Fee table refresh error: " + e.getMessage());
        }
    }
    
    // ========== SORTING METHODS ==========
    
    // Sort by Student ID
    private void sortByStudentId() {
        try {
            if (studentList.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No students to sort!",
                    "Empty List",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Convert to ArrayList for sorting
            List<Student> students = new ArrayList<>(studentList);
            
            // Use BubbleSort class
            BubbleSort.bubbleSortByStudentId(students);
            
            // Update the LinkedList
            studentList.clear();
            studentList.addAll(students);
            
            refreshStudentTable();
            
            JOptionPane.showMessageDialog(this,
                "Students sorted by Student ID!\nTotal: " + studentList.size(),
                "Sort Complete",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error during sorting: " + e.getMessage(),
                "Sort Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Sort error: " + e.getMessage());
        }
    }
    
    // Sort by Room Number
    private void sortByRoomNumber() {
        try {
            if (studentList.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No students to sort!",
                    "Empty List",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Convert to ArrayList for sorting
            List<Student> students = new ArrayList<>(studentList);
            
            // Use BubbleSort class
            BubbleSort.bubbleSortByRoomNumber(students);
            
            // Update the LinkedList
            studentList.clear();
            studentList.addAll(students);
            
            refreshStudentTable();
            
            JOptionPane.showMessageDialog(this,
                "Students sorted by Room Number!\nTotal: " + studentList.size(),
                "Sort Complete",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error during sorting: " + e.getMessage(),
                "Sort Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Sort error: " + e.getMessage());
        }
    }
    
    private void sortRoomsById() {
        try {
            Collections.sort(roomList, new Comparator<Room>() {
                @Override
                public int compare(Room r1, Room r2) {
                    return r1.getRoomNumber().compareTo(r2.getRoomNumber());
                }
            });
            
            refreshRoomTable();
            
            JOptionPane.showMessageDialog(this,
                "Rooms sorted by Room ID!",
                "Sort Complete",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error sorting rooms: " + e.getMessage(),
                "Sort Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Sort rooms error: " + e.getMessage());
        }
    }
    
    private void sortRoomsByType() {
        try {
            Collections.sort(roomList, new Comparator<Room>() {
                @Override
                public int compare(Room r1, Room r2) {
                    return r1.getRoomName().compareTo(r2.getRoomName());
                }
            });
            
            refreshRoomTable();
            
            JOptionPane.showMessageDialog(this,
                "Rooms sorted by Room Type!",
                "Sort Complete",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error sorting rooms: " + e.getMessage(),
                "Sort Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Sort rooms error: " + e.getMessage());
        }
    }
    
    private void sortFeesByRoomId() {
        try {
            feeManager.sortByRoomId();
            refreshFeeTable();
            
            JOptionPane.showMessageDialog(this,
                "Fees sorted by Room ID!",
                "Sort Complete",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error sorting fees: " + e.getMessage(),
                "Sort Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Sort fees error: " + e.getMessage());
        }
    }
    
    private void sortFeesByStatus() {
        try {
            feeManager.sortByStatus();
            refreshFeeTable();
            
            JOptionPane.showMessageDialog(this,
                "Fees sorted by Status!",
                "Sort Complete",
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error sorting fees: " + e.getMessage(),
                "Sort Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Sort fees error: " + e.getMessage());
        }
    }
    
    // ========== UTILITY METHODS ==========
    
    private void clearRoomForm() {
        jTextField2.setText("");
        jTextField3.setText("");
        jTextField4.setText("");
        jComboBox1.setSelectedIndex(0);
        jComboBox2.setSelectedIndex(0);
        jComboBox3.setSelectedIndex(0);
    }
    
    private void clearFeeForm() {
        jTextField6.setText("");
        jTextField7.setText("");
        jTextField8.setText("");
        jTextField9.setText("");
        jComboBox6.setSelectedIndex(0);
    }
    
    // ========== GETTER METHODS ==========
    
    public List<Room> getRooms() {
        return roomList;
    }
    
    public List<Student> getStudents() {
        return studentList;
    }
    
    public FeeManager getFeeManager() {
        return feeManager;
    }
    
    public HashMap<String, Student> getStudentMap() {
        return studentMap;
    }
   
    
   @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        popupMenu1 = new java.awt.PopupMenu();
        jPanel1 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jButton11 = new javax.swing.JButton();
        jButton12 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jButton6 = new javax.swing.JButton();
        jTextField1 = new javax.swing.JTextField();
        jButton8 = new javax.swing.JButton();
        jButton9 = new javax.swing.JButton();
        jButton10 = new javax.swing.JButton();
        jLabel16 = new javax.swing.JLabel();
        jComboBox5 = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jButton13 = new javax.swing.JButton();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        jTextField4 = new javax.swing.JTextField();
        jComboBox2 = new javax.swing.JComboBox<>();
        jComboBox3 = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        jButton14 = new javax.swing.JButton();
        jButton15 = new javax.swing.JButton();
        jTextField5 = new javax.swing.JTextField();
        jButton16 = new javax.swing.JButton();
        jButton17 = new javax.swing.JButton();
        jButton18 = new javax.swing.JButton();
        jLabel15 = new javax.swing.JLabel();
        jComboBox4 = new javax.swing.JComboBox<>();
        jButton19 = new javax.swing.JButton();
        jButton20 = new javax.swing.JButton();
        jButton21 = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jTextField6 = new javax.swing.JTextField();
        jTextField7 = new javax.swing.JTextField();
        jTextField8 = new javax.swing.JTextField();
        jComboBox6 = new javax.swing.JComboBox<>();
        jLabel21 = new javax.swing.JLabel();
        jTextField9 = new javax.swing.JTextField();
        jButton22 = new javax.swing.JButton();
        jButton23 = new javax.swing.JButton();
        jButton24 = new javax.swing.JButton();
        jLabel22 = new javax.swing.JLabel();
        jButton25 = new javax.swing.JButton();
        jTextField10 = new javax.swing.JTextField();
        jButton26 = new javax.swing.JButton();
        jButton27 = new javax.swing.JButton();
        jButton28 = new javax.swing.JButton();

        popupMenu1.setLabel("popupMenu1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(102, 0, 0));

        jButton1.setBackground(new java.awt.Color(0, 51, 51));
        jButton1.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("STUDENT MANAGEMENT");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(0, 51, 51));
        jButton2.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("ROOM MANAGEMENT");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setBackground(new java.awt.Color(0, 51, 51));
        jButton3.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Log Out");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Admin Dashboard");

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/1-removebg-preview.png"))); // NOI18N

        jButton11.setBackground(new java.awt.Color(0, 51, 51));
        jButton11.setFont(new java.awt.Font("Segoe UI Black", 0, 14)); // NOI18N
        jButton11.setForeground(new java.awt.Color(255, 255, 255));
        jButton11.setText("HOME");
        jButton11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton11ActionPerformed(evt);
            }
        });

        jButton12.setBackground(new java.awt.Color(0, 51, 51));
        jButton12.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jButton12.setForeground(new java.awt.Color(255, 255, 255));
        jButton12.setText("FEE MANAGEMENT");
        jButton12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton12ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(140, 140, 140))
                            .addComponent(jButton11, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton12, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(62, 62, 62)
                        .addComponent(jLabel3)))
                .addGap(39, 39, 39)
                .addComponent(jButton11, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton12, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton3)
                .addContainerGap())
        );

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));
        jPanel2.setLayout(new java.awt.CardLayout());

        jPanel5.setBackground(new java.awt.Color(255, 204, 255));

        jLabel6.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel6.setText("DASHBOARD OVERVIEW");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(234, 234, 234)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(523, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addContainerGap(714, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel5, "card4");

        jPanel4.setBackground(new java.awt.Color(255, 204, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel1.setText("STUDENT MANAGEMENT DASHBOARD");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Student ID", "Name", "Contact", "Address", "Room Number"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jButton4.setBackground(new java.awt.Color(255, 153, 153));
        jButton4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton4.setText("Add Student Details");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton5.setBackground(new java.awt.Color(255, 153, 153));
        jButton5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton5.setText("Update Student Details");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jButton7.setBackground(new java.awt.Color(255, 153, 153));
        jButton7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton7.setText("Delete ");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Student Information");

        jButton6.setBackground(new java.awt.Color(255, 153, 153));
        jButton6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton6.setText("Search");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });

        jButton8.setBackground(new java.awt.Color(255, 153, 153));
        jButton8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton8.setText("Sort By StudentID");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        jButton9.setBackground(new java.awt.Color(255, 153, 153));
        jButton9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton9.setText("Bubble Sort By Room No.");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        jButton10.setText("Undo");
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton10ActionPerformed(evt);
            }
        });

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel16.setText("Room List:");

        jComboBox5.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "101", "102", "103", "104", "105", "106", "107", "108", "109", "110", "201", "202", "203", "204", "205" }));
        jComboBox5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox5ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(189, 189, 189)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 371, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton6)
                .addGap(14, 14, 14))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jButton5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 194, Short.MAX_VALUE)
                            .addComponent(jButton7, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jButton10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(292, 292, 292))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 560, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(51, 51, 51)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(39, 39, 39))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(47, 47, 47)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton6)
                            .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton9))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton4)
                            .addComponent(jButton10))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton5)
                            .addComponent(jLabel16)
                            .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton7)
                .addContainerGap(376, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel4, "card3");

        jPanel3.setBackground(new java.awt.Color(255, 204, 255));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("ROOM MANAGEMENT DASHBOARD");

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Room ID", "Room Name", "Room Type", "Student ID", "Room Charge", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane2.setViewportView(jTable2);
        if (jTable2.getColumnModel().getColumnCount() > 0) {
            jTable2.getColumnModel().getColumn(0).setResizable(false);
            jTable2.getColumnModel().getColumn(1).setResizable(false);
            jTable2.getColumnModel().getColumn(2).setResizable(false);
            jTable2.getColumnModel().getColumn(3).setResizable(false);
        }

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel8.setText("Room ID:");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel9.setText("Room Name:");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel10.setText("Room Type:");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel11.setText("Student ID:");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel12.setText("Room Charge:");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel13.setText("Status:");

        jButton13.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton13.setText(" Allocate Room");
        jButton13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton13ActionPerformed(evt);
            }
        });

        jTextField3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField3ActionPerformed(evt);
            }
        });

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Single Bed Room", "Double Bed Room", "Triple Bed Room", "Premius Stay" }));

        jTextField4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField4ActionPerformed(evt);
            }
        });

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "18000", "15000", "12000", "20000" }));

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Occupied", "Available", "Under Maintenance", "Full Furnished" }));

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel14.setText("Room Allocation Details");

        jButton14.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton14.setText("Mark Maintenance");
        jButton14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton14ActionPerformed(evt);
            }
        });

        jButton15.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton15.setText("Search");
        jButton15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton15ActionPerformed(evt);
            }
        });

        jButton16.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton16.setText("Sort By:");

        jButton17.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton17.setText("Room ID");

        jButton18.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton18.setText("Room Type");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel15.setText("Room List:");

        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "101", "102", "103", "104", "105", "106", "107", "108", "109", "110", "201", "202", "203", "204", "205" }));

        jButton19.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton19.setText("Add Room");

        jButton20.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton20.setText("Update Room");

        jButton21.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton21.setText("Remove Room");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
                        .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(35, 35, 35)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jTextField3)
                    .addComponent(jTextField2)
                    .addComponent(jTextField4)
                    .addComponent(jComboBox2, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jComboBox3, 0, 143, Short.MAX_VALUE)
                    .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(32, 32, 32)
                .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(75, 75, 75)
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 342, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jButton16)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton17)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton18)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, Short.MAX_VALUE)
                        .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton15)
                        .addGap(97, 97, 97))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton21)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 692, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(jPanel3Layout.createSequentialGroup()
                                    .addComponent(jButton14)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jButton20, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(jPanel3Layout.createSequentialGroup()
                                    .addComponent(jButton13, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jButton19, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton15, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel14))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton16)
                            .addComponent(jButton17)
                            .addComponent(jButton18))))
                .addGap(7, 7, 7)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel15)
                    .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(13, 13, 13)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel13)
                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton13)
                    .addComponent(jButton19, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton14)
                    .addComponent(jButton20))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton21)
                .addContainerGap(196, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel3, "card2");

        jPanel6.setBackground(new java.awt.Color(255, 204, 255));

        jLabel7.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel7.setText("FEE STRUCTURE MANAGEMENT");

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Student ID", "Name", "Room ID", "Amount", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.Object.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                true, true, false, true, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(jTable3);

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel17.setText("Student ID:");

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel18.setText("Name:");

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel19.setText("Room ID:");

        jLabel20.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel20.setText("Status:");

        jTextField6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField6ActionPerformed(evt);
            }
        });

        jComboBox6.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Paid", "Pending", "Over Due" }));

        jLabel21.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel21.setText("Amount:");

        jTextField9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField9ActionPerformed(evt);
            }
        });

        jButton22.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton22.setText("Record Payment");
        jButton22.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton22ActionPerformed(evt);
            }
        });

        jButton23.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton23.setText("Total Paid Amount");

        jButton24.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton24.setText("Pending Amount");

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel22.setText("Fee Records");

        jButton25.setText("Search");

        jTextField10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField10ActionPerformed(evt);
            }
        });

        jButton26.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton26.setText("Sort By:");

        jButton27.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton27.setText("Room ID");
        jButton27.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton27ActionPerformed(evt);
            }
        });

        jButton28.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton28.setText("Status");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(266, 266, 266)
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(40, 40, 40)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 676, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel6Layout.createSequentialGroup()
                                    .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel6Layout.createSequentialGroup()
                                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(jLabel19, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 63, Short.MAX_VALUE)
                                        .addComponent(jLabel18, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel20, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addGap(18, 18, 18)
                                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jTextField7)
                                        .addComponent(jTextField8)
                                        .addComponent(jComboBox6, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jTextField9))))
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addComponent(jButton26)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton27)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jButton28))))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(74, 74, 74)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jButton23, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton22, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton24, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(240, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton25)
                .addGap(164, 164, 164))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addGap(4, 4, 4)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton25)
                    .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25)
                .addComponent(jLabel22)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton26)
                    .addComponent(jButton27)
                    .addComponent(jButton28))
                .addGap(3, 3, 3)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17)
                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel21)
                    .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(jComboBox6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jButton22)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton23)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton24)
                .addContainerGap(153, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel6, "card5");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
          int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to log out?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            HomePage j = new HomePage();
            j.setVisible(true);
            dispose();
        }
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
       jPanel2.removeAll();
        jPanel2.add(jPanel4);
        jPanel2.repaint();
        jPanel2.revalidate();
        refreshStudentTable();
        updateDataStructureInfo();
      
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        jPanel2.removeAll();
        jPanel2.add(jPanel3);
        jPanel2.repaint();
        jPanel2.revalidate();
        refreshRoomTable();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
     try {
            // Get selected row from table
            int selectedRow = jTable1.getSelectedRow();
            
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                    "Please select a student from the table to update!",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Get current values
            String studentId = jTable1.getValueAt(selectedRow, 0).toString();
            String currentName = (String) jTable1.getValueAt(selectedRow, 1);
            String currentContact = (String) jTable1.getValueAt(selectedRow, 2);
            String currentAddress = (String) jTable1.getValueAt(selectedRow, 3);
            String currentRoom = jTable1.getValueAt(selectedRow, 4).toString();
            // Create update form
            javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.GridLayout(5, 2, 5, 5));
            javax.swing.JTextField nameField = new javax.swing.JTextField(currentName);
            javax.swing.JTextField contactField = new javax.swing.JTextField(currentContact);
            javax.swing.JTextField addressField = new javax.swing.JTextField(currentAddress);
            javax.swing.JTextField roomField = new javax.swing.JTextField(currentRoom);
            panel.add(new javax.swing.JLabel("Name:"));
            panel.add(nameField);
            panel.add(new javax.swing.JLabel("Contact:"));
            panel.add(contactField);
            panel.add(new javax.swing.JLabel("Address:"));
            panel.add(addressField);
            panel.add(new javax.swing.JLabel("Room Number:"));
            panel.add(roomField);
            
            int result = JOptionPane.showConfirmDialog(this, panel,
                "Update Student ID: " + studentId,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                String newName = nameField.getText().trim();
                String newContact = contactField.getText().trim();
              String newAddress = addressField.getText().trim();
                String newRoom = roomField.getText().trim();
                
                // Validation
                if (newName.isEmpty() || newContact.isEmpty() || newAddress.isEmpty() || newRoom.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                        "All fields must be filled!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                // Find and update student in LinkedList
                for (Student student : studentList) {
                    if (student.getStudentId().equals(studentId)) {
                        student.setName(newName);
                        student.setContact(newContact);
                        student.setAddress(newAddress);
                        student.setRoomNumber(newRoom);
                        break;
                    }
                }
                 // Update in controller
                boolean success = controller.updateStudent(studentId, newName, newContact, newAddress, newRoom);
                
                if (success) {
                    JOptionPane.showMessageDialog(this,
                        "Student updated successfully!\n" +
                        "ID: " + studentId + "\n" +
                        "Name: " + newName + "\n" +
                        "Room: " + newRoom,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    refreshStudentTable();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Failed to update student!",
                        "Error",

JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error updating student: " + e.getMessage(),
                "Update Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Update error: " + e.getMessage());
        }                                              
           
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
         StudentDetailsForm form = new StudentDetailsForm(this);
        form.setVisible(true);
        
        // Add window listener to refresh table when form closes
        form.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                // Refresh the table when StudentDetailsForm closes
                refreshStudentTable();
            }
        });                                           
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
try {
            // Create a dialog for student ID input
            String studentIdStr = JOptionPane.showInputDialog(this,
                "Enter Student ID to delete:",
                "Delete Student",
                JOptionPane.QUESTION_MESSAGE);
            
            if (studentIdStr != null && !studentIdStr.trim().isEmpty()) {
                // Find student in LinkedList
                Student studentToDelete = null;
                for (Student student : studentList) {
                    if (student.getStudentId().equals(studentIdStr)) {
                        studentToDelete = student;
                        break;

}
                }
                
                if (studentToDelete == null) {
                    JOptionPane.showMessageDialog(this,
                        "Student ID " + studentIdStr + " not found!",
                        "Not Found",
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete student?\n" +
                    "ID: " + studentToDelete.getStudentId() + "\n" +
                    "Name: " + studentToDelete.getName(),

"Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                    
                if (confirm == JOptionPane.YES_OPTION) {
                    // Push to undo stack before deleting
                    pushToUndoStack(studentToDelete);
                    
                    // Remove from LinkedList
                    studentList.remove(studentToDelete);
                    
                    // Delete from controller
                    boolean success = controller.deleteStudent(studentIdStr);
                    if (success) {

                        JOptionPane.showMessageDialog(this,


                            "Student deleted successfully!\n" +
                            "Name: " + studentToDelete.getName() + "\n" +
                            "Undo available (" + undoStack.size() + " operations in stack)",

 "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                        refreshStudentTable();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Failed to delete student from controller!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }

}
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error deleting student: " + e.getMessage(),
                "Delete Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Delete error: " + e.getMessage());
        }
                              
            
            
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
                searchStudent();
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        sortByStudentId();
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed

           sortByRoomNumber();
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
        undoButtonActionPerformed(evt);    
    }//GEN-LAST:event_jButton10ActionPerformed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
      jPanel2.removeAll();
        jPanel2.add(jPanel5);
        jPanel2.repaint();
        jPanel2.revalidate();
        updateHomeStatistics();
    }//GEN-LAST:event_jButton11ActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
      jPanel2.removeAll();
        jPanel2.add(jPanel6);
        jPanel2.repaint();
        jPanel2.revalidate();
        refreshFeeTable();    //TODO add your handling code here:
    }//GEN-LAST:event_jButton12ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jTextField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField4ActionPerformed

    private void jButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton14ActionPerformed
        jPanel2.removeAll();
        jPanel2.add(jPanel4);
        jPanel2.repaint();
        jPanel2.revalidate();
        refreshStudentTable();
        updateDataStructureInfo();
// TODO add your handling code here:
    }//GEN-LAST:event_jButton14ActionPerformed

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
        // TODO add your handling code here:
        jPanel2.removeAll();
        jPanel2.add(jPanel3);
        jPanel2.repaint();
        jPanel2.revalidate();
        refreshRoomTable();
    }//GEN-LAST:event_jButton13ActionPerformed

    private void jButton15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton15ActionPerformed
       int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to log out?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            HomePage j = new HomePage();
            j.setVisible(true);
            dispose();
        }        
    }//GEN-LAST:event_jButton15ActionPerformed

    private void jTextField6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField6ActionPerformed

    private void jTextField9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField9ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField9ActionPerformed

    private void jButton22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton22ActionPerformed
        markMaintenanceActionPerformed(evt);
    }//GEN-LAST:event_jButton22ActionPerformed

    private void jTextField10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField10ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField10ActionPerformed

    private void jButton27ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton27ActionPerformed
        allocateRoomActionPerformed(evt);
    }//GEN-LAST:event_jButton27ActionPerformed

    private void jComboBox5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton6ActionPerformed
 /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            try {
                new AdminDashboard().setVisible(true);
            } catch (Exception e) {
                logger.severe("Error starting application: " + e.getMessage());
                JOptionPane.showMessageDialog(null,
                    "Error starting application: " + e.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton14;
    private javax.swing.JButton jButton15;
    private javax.swing.JButton jButton16;
    private javax.swing.JButton jButton17;
    private javax.swing.JButton jButton18;
    private javax.swing.JButton jButton19;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton20;
    private javax.swing.JButton jButton21;
    private javax.swing.JButton jButton22;
    private javax.swing.JButton jButton23;
    private javax.swing.JButton jButton24;
    private javax.swing.JButton jButton25;
    private javax.swing.JButton jButton26;
    private javax.swing.JButton jButton27;
    private javax.swing.JButton jButton28;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JComboBox<String> jComboBox4;
    private javax.swing.JComboBox<String> jComboBox5;
    private javax.swing.JComboBox<String> jComboBox6;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField7;
    private javax.swing.JTextField jTextField8;
    private javax.swing.JTextField jTextField9;
    private java.awt.PopupMenu popupMenu1;
    // End of variables declaration//GEN-END:variables

    private void undoButtonActionPerformed(ActionEvent evt) {
        throw new UnsupportedOperationException("Not supported yet."); 
    }

    private void markMaintenanceActionPerformed(ActionEvent evt) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    private void allocateRoomActionPerformed(ActionEvent evt) {
        throw new UnsupportedOperationException("Not supported yet."); 
    }
}
