package view;

import controller.Controller;
import model.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import java.util.Stack;
import java.util.LinkedList;

public class AdminDashboard extends javax.swing.JFrame {
    private Controller controller;
    private Stack<Student> deletedStudentsStack;
    private LinkedList<PaymentRequest> paymentQueue;
    private LinkedList<Student> studentUpdateQueue;
    private LinkedList<Room> roomUpdateQueue;
    
    public AdminDashboard() {
        try {
            initComponents();
            controller = new Controller();
            deletedStudentsStack = new Stack<>();
            paymentQueue = new LinkedList<>();
            studentUpdateQueue = new LinkedList<>();
            roomUpdateQueue = new LinkedList<>();
            initializeData();
            setupActionListeners();
            showHomePanel();
            jButton10.setEnabled(false);
            jLabel30.setText("Recent Room Updates");
            jLabel31.setText("Recent Student Updates");
            System.out.println("AdminDashboard initialized successfully");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error initializing Admin Dashboard: " + e.getMessage(), 
                "Initialization Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void initializeData() {
        System.out.println("Initializing sample data...");
        try {
            // Add sample rooms
            if (controller != null) {
                controller.addRoom("101", "Single Room", "A", 18000);
                controller.addRoom("102", "Double Room", "A", 15000);
                controller.addRoom("103", "Triple Room", "A", 12000);
                controller.addRoom("104", "Single Room", "B", 18000);
                controller.addRoom("105", "Double Room", "B", 15000);
                
                // Add sample students
                controller.addStudent("1001", "Bikash Raj", "9802497438", "Kathmandu", "101");
                controller.addStudent("1002", "Chris Bian", "9845116181", "Gorkha", "102");
                controller.addStudent("1003", "John Doe", "9876543210", "Pokhara", "103");
                controller.addStudent("1004", "Jane Smith", "9812345678", "Lalitpur", "104");
                controller.addStudent("1005", "Robert Johnson", "9823456789", "Bhaktapur", "105");
                
                // Initialize fee records
                if (controller.getFeeManager() != null) {
                    controller.getFeeManager().addFeeRecord(new FeeRecord("1001", "Bikash Raj", "101", 18000, "Paid"));
                    controller.getFeeManager().addFeeRecord(new FeeRecord("1002", "Chris Bian", "102", 15000, "Pending"));
                    controller.getFeeManager().addFeeRecord(new FeeRecord("1003", "John Doe", "103", 12000, "Pending"));
                }
                System.out.println("Sample data initialized successfully");
            } else {
                System.err.println("Controller is null during initialization");
            }
        } catch (Exception e) {
            System.err.println("Error initializing data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ====================== ACTION LISTENER SETUP ======================
    
    private void setupActionListeners() {
        System.out.println("Setting up action listeners...");
        
        // Use ActionListener classes for better organization
        setupNavigationListeners();
        setupStudentListeners();
        setupRoomListeners();
        setupFeeListeners();
        
        System.out.println("Action listeners setup complete");
    }
    
    private void setupNavigationListeners() {
        jButton11.addActionListener(new NavigationAction("HOME", this::showHomePanel));
        jButton1.addActionListener(new NavigationAction("STUDENT", this::showStudentManagementPanel));
        jButton2.addActionListener(new NavigationAction("ROOM", this::showRoomManagementPanel));
        jButton12.addActionListener(new NavigationAction("FEE", this::showFeeManagementPanel));
        jButton3.addActionListener(new NavigationAction("LOGOUT", this::logout));
    }
    
    private void setupStudentListeners() {
        jButton4.addActionListener(new StudentAction("ADD", this::addStudentActionPerformed));
        jButton5.addActionListener(new StudentAction("UPDATE", this::updateStudentActionPerformed));
        jButton7.addActionListener(new StudentAction("DELETE", this::deleteStudentActionPerformed));
        jButton6.addActionListener(new StudentAction("SEARCH", this::searchStudent));
        jButton8.addActionListener(new StudentAction("SORT_ID", this::sortByStudentId));
        jButton9.addActionListener(new StudentAction("SORT_ROOM", this::sortByRoomNumber));
        jButton10.addActionListener(new StudentAction("UNDO", this::undoButtonActionPerformed));
    }
    
    private void setupRoomListeners() {
        jButton19.addActionListener(new RoomAction("ADD_ROOM", this::addRoomActionPerformed));
        jButton20.addActionListener(new RoomAction("UPDATE_ROOM", this::updateRoomActionPerformed)); 
        jButton21.addActionListener(new RoomAction("REMOVE_ROOM", this::removeRoomActionPerformed));
        jButton13.addActionListener(new RoomAction("ALLOCATE", this::allocateRoomActionPerformed));
        jButton14.addActionListener(new RoomAction("MAINTENANCE", this::markMaintenanceActionPerformed));
        jButton15.addActionListener(new RoomAction("SEARCH_ROOM", this::searchRoomActionPerformed));
        jButton17.addActionListener(new RoomAction("SORT_ID", this::sortRoomsById));
        jButton18.addActionListener(new RoomAction("SORT_TYPE", this::sortRoomsByType));
    }
    
    private void setupFeeListeners() {
        jButton22.addActionListener(new FeeAction("RECORD_PAYMENT", this::recordPaymentActionPerformed));
        jButton23.addActionListener(new FeeAction("TOTAL_PAID", this::showTotalPaidAmount));
        jButton24.addActionListener(new FeeAction("PENDING", this::showPendingAmount));
        jButton25.addActionListener(new FeeAction("SEARCH_FEE", this::searchFeeActionPerformed));
        jButton27.addActionListener(new FeeAction("SORT_ROOM", this::sortFeesByRoomId));
        jButton28.addActionListener(new FeeAction("SORT_STATUS", this::sortFeesByStatus));
        jButton26.addActionListener(new FeeAction("PROCESS_QUEUE", this::processQueueButtonActionPerformed));
    }
    
    // ====================== ACTION LISTENER CLASSES ======================
    
    // Abstract base action listener class
    private abstract class LoggedActionListener implements java.awt.event.ActionListener {
        protected final String actionName;
        
        public LoggedActionListener(String actionName) {
            this.actionName = actionName;
        }
        
        @Override
        public void actionPerformed(java.awt.event.ActionEvent e) {
            System.out.println("Action performed: " + actionName);
            try {
                performAction(e);
            } catch (Exception ex) {
                System.err.println("Error in action " + actionName + ": " + ex.getMessage());
                ex.printStackTrace();
                showError("Error performing action: " + ex.getMessage());
            }
        }
        
        protected abstract void performAction(java.awt.event.ActionEvent e);
    }
    
    private class NavigationAction extends LoggedActionListener {
        private final Runnable action;
        
        public NavigationAction(String name, Runnable action) {
            super("NAV_" + name);
            this.action = action;
        }
        
        @Override
        protected void performAction(java.awt.event.ActionEvent e) {
            action.run();
        }
    }
    
    private class StudentAction extends LoggedActionListener {
        private final Runnable action;
        
        public StudentAction(String name, Runnable action) {
            super("STUDENT_" + name);
            this.action = action;
        }
        
        @Override
        protected void performAction(java.awt.event.ActionEvent e) {
            action.run();
        }
    }
    
    private class RoomAction extends LoggedActionListener {
        private final Runnable action;
        
        public RoomAction(String name, Runnable action) {
            super("ROOM_" + name);
            this.action = action;
        }
        
        @Override
        protected void performAction(java.awt.event.ActionEvent e) {
            action.run();
        }
    }
    
    private class FeeAction extends LoggedActionListener {
        private final Runnable action;
        
        public FeeAction(String name, Runnable action) {
            super("FEE_" + name);
            this.action = action;
        }
        
        @Override
        protected void performAction(java.awt.event.ActionEvent e) {
            action.run();
        }
    }
    
    // ====================== PANEL MANAGEMENT ======================
    
    private void showHomePanel() {
        System.out.println("Showing home panel");
        switchPanel(jPanel5);
        updateHomeStatistics();
        safeRefreshAllTables();
    }
    
    private void showStudentManagementPanel() {
        System.out.println("Showing student management panel");
        switchPanel(jPanel4);
        safeRefreshStudentTable();
    }
    
    private void showRoomManagementPanel() {
        System.out.println("Showing room management panel");
        switchPanel(jPanel3);
        safeRefreshRoomTable();
    }
    
    private void showFeeManagementPanel() {
        System.out.println("Showing fee management panel");
        switchPanel(jPanel6);
        safeRefreshFeeTable();
    }
    
    private void switchPanel(JPanel panel) {
        try {
            jPanel2.removeAll();
            jPanel2.add(panel);
            jPanel2.repaint();
            jPanel2.revalidate();
        } catch (Exception e) {
            System.err.println("Error switching panel: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ====================== SAFE REFRESH METHODS ======================
    
    private void safeRefreshAllTables() {
        SwingUtilities.invokeLater(() -> {
            try {
                refreshStudentTable();
                refreshRoomTable();
                refreshFeeTable();
                refreshHomeTables();
                updateHomeStatistics();
            } catch (Exception e) {
                System.err.println("Error refreshing tables: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    private void safeRefreshStudentTable() {
        SwingUtilities.invokeLater(() -> {
            try {
                refreshStudentTable();
            } catch (Exception e) {
                System.err.println("Error refreshing student table: " + e.getMessage());
            }
        });
    }
    
    private void safeRefreshRoomTable() {
        SwingUtilities.invokeLater(() -> {
            try {
                refreshRoomTable();
            } catch (Exception e) {
                System.err.println("Error refreshing room table: " + e.getMessage());
            }
        });
    }
    
    private void safeRefreshFeeTable() {
        SwingUtilities.invokeLater(() -> {
            try {
                refreshFeeTable();
            } catch (Exception e) {
                System.err.println("Error refreshing fee table: " + e.getMessage());
            }
        });
    }
    
    void refreshAllTables() {
        refreshStudentTable();
        refreshRoomTable();
        refreshFeeTable();
        refreshHomeTables();
        updateHomeStatistics();
    }
    
    void refreshStudentTable() {
        updateTable(jTable1, getStudentTableData());
    }
    
    void refreshRoomTable() {
        updateTable(jTable2, getRoomTableData());
    }
    
    void refreshFeeTable() {
        updateTable(jTable3, getFeeTableData());
    }
    
    void refreshHomeTables() {
        updateTable(jTable5, getStudentTableData());
        updateTable(jTable4, getRoomTableData());
    }
    
    private Object[][] getStudentTableData() {
        if (controller == null) {
            System.err.println("Controller is null in getStudentTableData");
            return new Object[0][5];
        }
        
        List<Student> students = controller.getAllStudents();
        if (students == null || students.isEmpty()) {
            return new Object[0][5];
        }
        
        Object[][] data = new Object[students.size()][5];
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            if (s != null) {
                data[i] = new Object[]{
                    s.getStudentId() != null ? s.getStudentId() : "",
                    s.getName() != null ? s.getName() : "",
                    s.getContact() != null ? s.getContact() : "",
                    s.getAddress() != null ? s.getAddress() : "",
                    s.getRoomNumber() != null ? s.getRoomNumber() : ""
                };
            }
        }
        return data;
    }
    
    private Object[][] getRoomTableData() {
        if (controller == null) {
            System.err.println("Controller is null in getRoomTableData");
            return new Object[0][6];
        }
        
        List<Room> rooms = controller.getAllRooms();
        if (rooms == null || rooms.isEmpty()) {
            return new Object[0][6];
        }
        
        Object[][] data = new Object[rooms.size()][6];
        for (int i = 0; i < rooms.size(); i++) {
            Room r = rooms.get(i);
            if (r != null) {
                data[i] = new Object[]{
                    r.getRoomNumber() != null ? r.getRoomNumber() : "",
                    r.getRoomName() != null ? r.getRoomName() : "",
                    r.getBlock() != null ? r.getBlock() : "",
                    r.getStudentId() != null ? r.getStudentId() : "N/A",
                    String.format("Rs. %.2f", r.getFees()),
                    r.getStatus() != null ? r.getStatus() : "Unknown"
                };
            }
        }
        return data;
    }
    
    private Object[][] getFeeTableData() {
        if (controller == null || controller.getFeeManager() == null) {
            System.err.println("Controller or FeeManager is null in getFeeTableData");
            return new Object[0][5];
        }
        
        List<FeeRecord> fees = controller.getAllFeeRecords();
        if (fees == null || fees.isEmpty()) {
            return new Object[0][5];
        }
        
        Object[][] data = new Object[fees.size()][5];
        for (int i = 0; i < fees.size(); i++) {
            FeeRecord f = fees.get(i);
            if (f != null) {
                data[i] = new Object[]{
                    f.getStudentId() != null ? f.getStudentId() : "",
                    f.getStudentName() != null ? f.getStudentName() : "",
                    f.getRoomId() != null ? f.getRoomId() : "",
                    String.format("Rs. %.2f", f.getAmount()),
                    f.getStatus() != null ? f.getStatus() : "Unknown"
                };
            }
        }
        return data;
    }
    
    private void updateTable(JTable table, Object[][] data) {
        try {
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
            
            for (Object[] row : data) {
                model.addRow(row);
            }
        } catch (Exception e) {
            System.err.println("Error updating table: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    void updateHomeStatistics() {
        try {
            if (controller == null) {
                System.err.println("Controller is null in updateHomeStatistics");
                return;
            }
            
            // Update student count
            if (controller.getHostel() != null) {
                jTextField11.setText(String.valueOf(controller.getHostel().getStudentCount()));
            } else {
                jTextField11.setText("0");
            }
            
            // Update room statistics
            if (controller.getRoomManager() != null) {
                jTextField12.setText(String.valueOf(controller.getRoomManager().getTotalRooms()));
                jTextField13.setText(String.valueOf(controller.getRoomManager().getAvailableRoomsCount()));
                jTextField14.setText(String.valueOf(controller.getRoomManager().getOccupiedRoomsCount()));
            } else {
                jTextField12.setText("0");
                jTextField13.setText("0");
                jTextField14.setText("0");
            }
            
            // Update financial statistics
            jTextField15.setText(String.format("Rs. %.2f", controller.getTotalRevenue()));
            jTextField17.setText(String.format("Rs. %.2f", controller.getTotalPending()));
            
            // Update status label
            int studentCount = (controller.getHostel() != null) ? controller.getHostel().getStudentCount() : 0;
            int roomCount = (controller.getRoomManager() != null) ? controller.getRoomManager().getTotalRooms() : 0;
            jLabel29.setText(String.format("Students: %d | Rooms: %d", studentCount, roomCount));
            
        } catch (Exception e) {
            System.err.println("Error updating home statistics: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ====================== STUDENT MANAGEMENT ======================
    
    private void addStudentActionPerformed() {
        try {
            System.out.println("Opening student add form...");
            StudentDetailsForm studentForm = new StudentDetailsForm(this);
            studentForm.setVisible(true);
            studentForm.setLocationRelativeTo(this);
            
            // Add listener for when form is closed
            studentForm.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    System.out.println("Student add form closed - refreshing tables");
                    SwingUtilities.invokeLater(() -> {
                        safeRefreshAllTables();
                        updateHomeStatistics();
                    });
                }
                
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.out.println("Student add form closing - refreshing tables");
                    SwingUtilities.invokeLater(() -> {
                        safeRefreshAllTables();
                        updateHomeStatistics();
                    });
                }
            });
        } catch (Exception e) {
            System.err.println("Error opening add student form: " + e.getMessage());
            e.printStackTrace();
            showError("Error opening student form: " + e.getMessage());
        }
    }
    
    private void updateStudentActionPerformed() {
        try {
            int selectedRow = jTable1.getSelectedRow();
            if (selectedRow == -1) {
                showWarning("Please select a student to update!");
                return;
            }
            
            // Validate row index
            if (selectedRow >= jTable1.getRowCount()) {
                showWarning("Invalid row selected. Please refresh the table.");
                safeRefreshStudentTable();
                return;
            }
            
            Object studentIdObj = jTable1.getValueAt(selectedRow, 0);
            if (studentIdObj == null) {
                showError("Invalid student data selected!");
                return;
            }
            
            String studentId = studentIdObj.toString();
            System.out.println("Updating student with ID: " + studentId);
            
            if (controller == null) {
                showError("Controller not initialized!");
                return;
            }
            
            Student student = controller.getStudentById(studentId);
            if (student == null) {
                showError("Student not found!");
                return;
            }
            
            StudentDetailsForm studentForm = new StudentDetailsForm(this, student);
            studentForm.setVisible(true);
            studentForm.setLocationRelativeTo(this);
            
            studentForm.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    System.out.println("Student update form closed - refreshing tables");
                    SwingUtilities.invokeLater(() -> {
                        safeRefreshAllTables();
                        updateHomeStatistics();
                    });
                }
                
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.out.println("Student update form closing - refreshing tables");
                    SwingUtilities.invokeLater(() -> {
                        safeRefreshAllTables();
                        updateHomeStatistics();
                    });
                }
            });
        } catch (Exception e) {
            System.err.println("Error updating student: " + e.getMessage());
            e.printStackTrace();
            showError("Error updating student: " + e.getMessage());
        }
    }
    
    private void deleteStudentActionPerformed() {
        try {
            int selectedRow = jTable1.getSelectedRow();
            if (selectedRow == -1) {
                showWarning("Please select a student to delete!");
                return;
            }
            
            // Validate row index before accessing data
            if (selectedRow >= jTable1.getRowCount()) {
                showWarning("Invalid row selected. Please refresh the table and try again.");
                safeRefreshStudentTable();
                return;
            }
            
            // Check if the row has data (not null)
            Object studentIdObj = jTable1.getValueAt(selectedRow, 0);
            Object studentNameObj = jTable1.getValueAt(selectedRow, 1);
            Object roomNumberObj = jTable1.getValueAt(selectedRow, 4);
            
            if (studentIdObj == null || studentNameObj == null || roomNumberObj == null) {
                showWarning("Invalid student data selected. Please select a valid student.");
                return;
            }
            
            String studentId = studentIdObj.toString();
            String studentName = studentNameObj.toString();
            String roomNumber = roomNumberObj.toString();
            
            // Get other data with null checks
            String contact = "";
            String address = "";
            Object contactObj = jTable1.getValueAt(selectedRow, 2);
            Object addressObj = jTable1.getValueAt(selectedRow, 3);
            if (contactObj != null) contact = contactObj.toString();
            if (addressObj != null) address = addressObj.toString();
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete student:\n" +
                "Name: " + studentName + "\n" +
                "ID: " + studentId + "\n" +
                "Room: " + roomNumber + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                // Create a copy of the student for potential undo
                Student deletedStudent = new Student(studentId, 
                    studentName,
                    contact,
                    address,
                    roomNumber);
                
                // Store in undo stack
                deletedStudentsStack.push(deletedStudent);
                
                if (controller.deleteStudent(studentId)) {
                    // Update room status
                    Room room = controller.getRoom(roomNumber);
                    if (room != null) {
                        room.vacateRoom();
                    }
                    
                    // Remove fee record
                    if (controller.getFeeManager() != null) {
                        controller.getFeeManager().removeFeeRecord(studentId);
                    }
                    
                    showSuccess("Student deleted successfully!\n(Can be undone using Undo button)");
                    safeRefreshAllTables();
                    jButton10.setEnabled(true);
                } else {
                    showError("Failed to delete student.");
                }
            }
        } catch (Exception e) {
            System.err.println("Error deleting student: " + e.getMessage());
            e.printStackTrace();
            showError("Error deleting student: " + e.getMessage());
        }
    }
    
    private void undoButtonActionPerformed() {
        try {
            if (deletedStudentsStack.isEmpty()) {
                showInfo("No students to undo!");
                jButton10.setEnabled(false);
                return;
            }
            
            Student studentToRestore = deletedStudentsStack.peek();
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Restore student:\n" +
                "Name: " + studentToRestore.getName() + "\n" +
                "ID: " + studentToRestore.getStudentId() + "\n" +
                "Room: " + studentToRestore.getRoomNumber() + "?",
                "Confirm Restore",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                studentToRestore = deletedStudentsStack.pop();
                
                // Check if student already exists
                Student existingStudent = controller.getStudentById(studentToRestore.getStudentId());
                if (existingStudent != null) {
                    showError("Cannot restore student. A student with ID " + studentToRestore.getStudentId() + " already exists!");
                    return;
                }
                
                if (controller.addStudent(studentToRestore.getStudentId(),
                    studentToRestore.getName(),
                    studentToRestore.getContact(),
                    studentToRestore.getAddress(),
                    studentToRestore.getRoomNumber())) {
                    
                    Room room = controller.getRoom(studentToRestore.getRoomNumber());
                    if (room != null) {
                        room.occupyRoom(studentToRestore.getStudentId(), studentToRestore.getName());
                        
                        if (controller.getFeeManager() != null) {
                            controller.getFeeManager().addFeeRecord(
                                new FeeRecord(studentToRestore.getStudentId(),
                                    studentToRestore.getName(),
                                    studentToRestore.getRoomNumber(),
                                    room.getFees(),
                                    "Pending"));
                        }
                    }
                    
                    showSuccess("Student restored successfully!");
                    safeRefreshAllTables();
                    
                    if (deletedStudentsStack.isEmpty()) {
                        jButton10.setEnabled(false);
                    }
                } else {
                    showError("Failed to restore student!");
                }
            }
        } catch (Exception e) {
            System.err.println("Error undoing student deletion: " + e.getMessage());
            e.printStackTrace();
            showError("Error restoring student: " + e.getMessage());
        }
    }
    
    private void searchStudent() {
        try {
            String searchText = jTextField1.getText().trim();
            if (searchText.isEmpty()) {
                refreshStudentTable();
                return;
            }
            
            DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
            model.setRowCount(0);
            
            int foundCount = 0;
            List<Student> students = controller.getAllStudents();
            if (students != null) {
                for (Student student : students) {
                    if (student == null) continue;
                    
                    boolean matches = false;
                    if (student.getStudentId() != null && student.getStudentId().toLowerCase().contains(searchText.toLowerCase())) {
                        matches = true;
                    } else if (student.getName() != null && student.getName().toLowerCase().contains(searchText.toLowerCase())) {
                        matches = true;
                    } else if (student.getContact() != null && student.getContact().contains(searchText)) {
                        matches = true;
                    } else if (student.getAddress() != null && student.getAddress().toLowerCase().contains(searchText.toLowerCase())) {
                        matches = true;
                    } else if (student.getRoomNumber() != null && student.getRoomNumber().contains(searchText)) {
                        matches = true;
                    }
                    
                    if (matches) {
                        model.addRow(new Object[]{
                            student.getStudentId(),
                            student.getName(),
                            student.getContact(),
                            student.getAddress(),
                            student.getRoomNumber()
                        });
                        foundCount++;
                    }
                }
            }
            
            if (foundCount == 0) {
                showInfo("No students found matching: " + searchText);
            }
        } catch (Exception e) {
            System.err.println("Error searching students: " + e.getMessage());
            e.printStackTrace();
            showError("Error searching students: " + e.getMessage());
        }
    }
    
    private void sortByStudentId() {
        try {
            List<Student> students = controller.getAllStudents();
            if (students == null || students.size() <= 1) return;
            
            // Bubble sort by student ID
            for (int i = 0; i < students.size() - 1; i++) {
                for (int j = 0; j < students.size() - i - 1; j++) {
                    String id1 = students.get(j).getStudentId();
                    String id2 = students.get(j + 1).getStudentId();
                    
                    if (id1 != null && id2 != null && id1.compareTo(id2) > 0) {
                        Student temp = students.get(j);
                        students.set(j, students.get(j + 1));
                        students.set(j + 1, temp);
                    }
                }
            }
            refreshStudentTable();
            showInfo("Students sorted by ID ");
        } catch (Exception e) {
            System.err.println("Error sorting by student ID: " + e.getMessage());
            e.printStackTrace();
            showError("Error sorting students: " + e.getMessage());
        }
    }
    
    private void sortByRoomNumber() {
        try {
            List<Student> students = controller.getAllStudents();
            if (students == null || students.size() <= 1) return;
            
            // Bubble sort by room number
            for (int i = 0; i < students.size() - 1; i++) {
                for (int j = 0; j < students.size() - i - 1; j++) {
                    String room1 = students.get(j).getRoomNumber();
                    String room2 = students.get(j + 1).getRoomNumber();
                    
                    if (room1 != null && room2 != null && room1.compareTo(room2) > 0) {
                        Student temp = students.get(j);
                        students.set(j, students.get(j + 1));
                        students.set(j + 1, temp);
                    }
                }
            }
            refreshStudentTable();
            showInfo("Students sorted by room number (Bubble Sort)!");
        } catch (Exception e) {
            System.err.println("Error sorting by room number: " + e.getMessage());
            e.printStackTrace();
            showError("Error sorting students: " + e.getMessage());
        }
    }
    
    // ====================== ROOM MANAGEMENT ======================
    
    private void addRoomActionPerformed() {
        try {
            String roomNumber = jTextField2.getText().trim();
            String roomName = jTextField3.getText().trim();
            String block = jComboBox1.getSelectedItem().toString();
            String feesStr = jComboBox2.getSelectedItem().toString();
            
            if (roomNumber.isEmpty() || roomName.isEmpty()) {
                showError("Please fill Room ID and Room Name fields!");
                return;
            }
            
            try {
                double fees = Double.parseDouble(feesStr);
                if (controller.addRoom(roomNumber, roomName, block, fees)) {
                    showSuccess("Room added successfully!");
                    
                    Room newRoom = controller.getRoom(roomNumber);
                    if (newRoom != null) {
                        addToRoomQueue(newRoom, "ADDED");
                    }
                    
                    safeRefreshAllTables();
                    clearRoomForm();
                } else {
                    showError("Room number already exists!");
                }
            } catch (NumberFormatException e) {
                showError("Invalid fee amount! Please enter a valid number.");
            }
        } catch (Exception e) {
            System.err.println("Error adding room: " + e.getMessage());
            e.printStackTrace();
            showError("Error adding room: " + e.getMessage());
        }
    }
    
    private void updateRoomActionPerformed() {
        try {
            String roomNumber = jTextField2.getText().trim();
            if (roomNumber.isEmpty()) {
                showError("Enter room number to update!");
                return;
            }
            
            Room room = controller.getRoom(roomNumber);
            if (room == null) {
                showError("Room not found!");
                return;
            }
            
            String roomName = jTextField3.getText().trim();
            String block = jComboBox1.getSelectedItem().toString();
            String feesStr = jComboBox2.getSelectedItem().toString();
            
            try {
                double fees = Double.parseDouble(feesStr);
                room.setRoomName(roomName);
                room.setBlock(block);
                room.setFees(fees);
                
                showSuccess("Room updated successfully!");
                safeRefreshAllTables();
                clearRoomForm();
            } catch (NumberFormatException e) {
                showError("Invalid fee amount! Please enter a valid number.");
            }
        } catch (Exception e) {
            System.err.println("Error updating room: " + e.getMessage());
            e.printStackTrace();
            showError("Error updating room: " + e.getMessage());
        }
    }
    
    private void removeRoomActionPerformed() {
        try {
            String roomNumber = jTextField2.getText().trim();
            if (roomNumber.isEmpty()) {
                showError("Enter room number to remove!");
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Remove room " + roomNumber + "?\n" +
                "This action cannot be undone!",
                "Confirm Remove",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                Room roomToRemove = controller.getRoom(roomNumber);
                
                if (controller.removeRoom(roomNumber)) {
                    showSuccess("Room removed successfully!");
                    safeRefreshAllTables();
                    clearRoomForm();
                } else {
                    showError("Cannot remove occupied room or room not found!");
                }
            }
        } catch (Exception e) {
            System.err.println("Error removing room: " + e.getMessage());
            e.printStackTrace();
            showError("Error removing room: " + e.getMessage());
        }
    }
    
    private void allocateRoomActionPerformed() {
        try {
            String roomNumber = jTextField2.getText().trim();
            String studentId = jTextField4.getText().trim();
            
            if (roomNumber.isEmpty() || studentId.isEmpty()) {
                showError("Enter room number and student ID!");
                return;
            }
            
            Room room = controller.getRoom(roomNumber);
            if (room == null) {
                showError("Room not found!");
                return;
            }
            
            if (room.isOccupied()) {
                showError("Room is already occupied!");
                return;
            }
            
            Student student = controller.getStudentById(studentId);
            if (student == null) {
                showError("Student not found!");
                return;
            }
            
            if (room.occupyRoom(studentId, student.getName())) {
                student.setRoomNumber(roomNumber);
                
                showSuccess("Room allocated successfully!");
                safeRefreshAllTables();
                
                if (controller.getFeeManager() != null && controller.getFeeRecord(studentId) == null) {
                    controller.getFeeManager().addFeeRecord(
                        new FeeRecord(studentId, student.getName(), roomNumber, room.getFees(), "Pending"));
                }
                
                clearRoomForm();
            } else {
                showError("Failed to allocate room!");
            }
        } catch (Exception e) {
            System.err.println("Error allocating room: " + e.getMessage());
            e.printStackTrace();
            showError("Error allocating room: " + e.getMessage());
        }
    }
    
    private void markMaintenanceActionPerformed() {
        try {
            String roomNumber = jTextField2.getText().trim();
            if (roomNumber.isEmpty()) {
                showError("Enter room number!");
                return;
            }
            
            Room room = controller.getRoom(roomNumber);
            if (room == null) {
                showError("Room not found!");
                return;
            }
            
            if (room.isOccupied()) {
                showError("Cannot mark occupied room for maintenance!");
                return;
            }
            
            room.setStatus("Maintenance");
            showSuccess("Room marked for maintenance!");
            safeRefreshAllTables();
            clearRoomForm();
        } catch (Exception e) {
            System.err.println("Error marking room for maintenance: " + e.getMessage());
            e.printStackTrace();
            showError("Error marking room for maintenance: " + e.getMessage());
        }
    }
    
    private void searchRoomActionPerformed() {
        try {
            String searchText = jTextField5.getText().trim();
            if (searchText.isEmpty()) {
                refreshRoomTable();
                return;
            }
            
            DefaultTableModel model = (DefaultTableModel) jTable2.getModel();
            model.setRowCount(0);
            
            int foundCount = 0;
            List<Room> rooms = controller.getAllRooms();
            if (rooms != null) {
                for (Room room : rooms) {
                    if (room == null) continue;
                    
                    boolean matches = false;
                    if (room.getRoomNumber() != null && room.getRoomNumber().toLowerCase().contains(searchText.toLowerCase())) {
                        matches = true;
                    } else if (room.getRoomName() != null && room.getRoomName().toLowerCase().contains(searchText.toLowerCase())) {
                        matches = true;
                    } else if (room.getBlock() != null && room.getBlock().toLowerCase().contains(searchText.toLowerCase())) {
                        matches = true;
                    } else if (room.getStatus() != null && room.getStatus().toLowerCase().contains(searchText.toLowerCase())) {
                        matches = true;
                    } else if (room.getStudentId() != null && !room.getStudentId().equals("N/A") && 
                               room.getStudentId().toLowerCase().contains(searchText.toLowerCase())) {
                        matches = true;
                    }
                    
                    if (matches) {
                        model.addRow(new Object[]{
                            room.getRoomNumber(),
                            room.getRoomName(),
                            room.getBlock(),
                            room.getStudentId() != null ? room.getStudentId() : "N/A",
                            String.format("Rs. %.2f", room.getFees()),
                            room.getStatus()
                        });
                        foundCount++;
                    }
                }
            }
            
            if (foundCount == 0) {
                showInfo("No rooms found matching: " + searchText);
            }
        } catch (Exception e) {
            System.err.println("Error searching rooms: " + e.getMessage());
            e.printStackTrace();
            showError("Error searching rooms: " + e.getMessage());
        }
    }
    
    private void sortRoomsById() {
        try {
            List<Room> rooms = controller.getAllRooms();
            if (rooms == null || rooms.size() <= 1) return;
            
            // Bubble sort by room ID
            for (int i = 0; i < rooms.size() - 1; i++) {
                for (int j = 0; j < rooms.size() - i - 1; j++) {
                    String id1 = rooms.get(j).getRoomNumber();
                    String id2 = rooms.get(j + 1).getRoomNumber();
                    
                    if (id1 != null && id2 != null && id1.compareTo(id2) > 0) {
                        Room temp = rooms.get(j);
                        rooms.set(j, rooms.get(j + 1));
                        rooms.set(j + 1, temp);
                    }
                }
            }
            refreshRoomTable();
            showInfo("Rooms sorted by ID");
        } catch (Exception e) {
            System.err.println("Error sorting rooms by ID: " + e.getMessage());
            e.printStackTrace();
            showError("Error sorting rooms: " + e.getMessage());
        }
    }
    
    private void sortRoomsByType() {
        try {
            List<Room> rooms = controller.getAllRooms();
            if (rooms == null || rooms.size() <= 1) return;
            
            // Bubble sort by room name/type
            for (int i = 0; i < rooms.size() - 1; i++) {
                for (int j = 0; j < rooms.size() - i - 1; j++) {
                    String type1 = rooms.get(j).getRoomName();
                    String type2 = rooms.get(j + 1).getRoomName();
                    
                    if (type1 != null && type2 != null && type1.compareTo(type2) > 0) {
                        Room temp = rooms.get(j);
                        rooms.set(j, rooms.get(j + 1));
                        rooms.set(j + 1, temp);
                    }
                }
            }
            refreshRoomTable();
            showInfo("Rooms sorted by type");
        } catch (Exception e) {
            System.err.println("Error sorting rooms by type: " + e.getMessage());
            e.printStackTrace();
            showError("Error sorting rooms: " + e.getMessage());
        }
    }
    
    private void clearRoomForm() {
        jTextField2.setText("");
        jTextField3.setText("");
        jTextField4.setText("");
        jTextField5.setText("");
        jComboBox1.setSelectedIndex(0);
        jComboBox2.setSelectedIndex(0);
    }
    
    // ====================== FEE MANAGEMENT ======================
    
    private void recordPaymentActionPerformed() {
        try {
            String studentId = jTextField6.getText().trim();
            
            if (studentId.isEmpty()) {
                showError("Please enter Student ID!");
                return;
            }
            
            FeeRecord feeRecord = controller.getFeeRecord(studentId);
            if (feeRecord == null) {
                showError("No fee record found for student ID: " + studentId);
                return;
            }
            
            if (feeRecord.isPaid()) {
                showInfo("Payment already recorded for this student!");
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Record payment for:\n" +
                "Student: " + feeRecord.getStudentName() + "\n" +
                "Amount: Rs. " + String.format("%.2f", feeRecord.getAmount()) + "\n" +
                "Room: " + feeRecord.getRoomId(),
                "Confirm Payment",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                paymentQueue.add(new PaymentRequest(studentId, feeRecord.getStudentName(), 
                    feeRecord.getAmount(), feeRecord.getRoomId()));
                
                showInfo("Payment added to processing queue!\n" +
                    "Queue size: " + paymentQueue.size() + "\n" +
                    "Click 'Process Queue' to complete payment.");
                
                jTextField6.setText("");
            }
        } catch (Exception e) {
            System.err.println("Error recording payment: " + e.getMessage());
            e.printStackTrace();
            showError("Error recording payment: " + e.getMessage());
        }
    }
    
    private void processQueueButtonActionPerformed() {
        try {
            if (paymentQueue.isEmpty()) {
                showInfo("Payment queue is empty!");
                return;
            }
            
            PaymentRequest nextPayment = paymentQueue.peek();
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Process payment for:\n" +
                "Student: " + nextPayment.getStudentName() + "\n" +
                "Amount: Rs. " + String.format("%.2f", nextPayment.getAmount()) + "\n" +
                "Room: " + nextPayment.getRoomId(),
                "Processing Payment",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                nextPayment = paymentQueue.poll();
                
                if (controller.recordPayment(nextPayment.getStudentId())) {
                    showSuccess("Payment processed successfully!\n" +
                        "Student: " + nextPayment.getStudentName() + "\n" +
                        "Amount: Rs. " + String.format("%.2f", nextPayment.getAmount()));
                    safeRefreshAllTables();
                } else {
                    showError("Failed to process payment!");
                }
            }
        } catch (Exception e) {
            System.err.println("Error processing payment queue: " + e.getMessage());
            e.printStackTrace();
            showError("Error processing payment: " + e.getMessage());
        }
    }
    
    private void showTotalPaidAmount() {
        try {
            double totalRevenue = controller.getTotalRevenue();
            double totalPending = controller.getTotalPending();
            
            String message = String.format(
                "Total Revenue (Paid): Rs. %.2f\n" +
                "Total Pending: Rs. %.2f\n" +
                "Total Expected: Rs. %.2f",
                totalRevenue, totalPending, totalRevenue + totalPending
            );
            
            showInfo(message, "Fee Summary");
        } catch (Exception e) {
            System.err.println("Error showing total paid amount: " + e.getMessage());
            e.printStackTrace();
            showError("Error calculating fee summary: " + e.getMessage());
        }
    }
    
    private void showPendingAmount() {
        try {
            if (controller.getFeeManager() == null) {
                showError("Fee manager not initialized!");
                return;
            }
            
            List<FeeRecord> pendingFees = controller.getFeeManager().getPendingFees();
            
            if (pendingFees == null || pendingFees.isEmpty()) {
                showInfo("No pending fees!");
                return;
            }
            
            StringBuilder message = new StringBuilder("PENDING FEES:\n\n");
            double total = 0;
            int count = 1;
            for (FeeRecord fee : pendingFees) {
                message.append(String.format("%d. %s (ID: %s)\n", count++, fee.getStudentName(), fee.getStudentId()));
                message.append(String.format("   Room: %s, Amount: Rs. %.2f\n", fee.getRoomId(), fee.getAmount()));
                total += fee.getAmount();
            }
            message.append(String.format("\nTotal Pending: Rs. %.2f", total));
            
            showInfo(message.toString(), "Pending Fees");
        } catch (Exception e) {
            System.err.println("Error showing pending amount: " + e.getMessage());
            e.printStackTrace();
            showError("Error calculating pending fees: " + e.getMessage());
        }
    }
    
    private void searchFeeActionPerformed() {
        try {
            String searchText = jTextField10.getText().trim();
            if (searchText.isEmpty()) {
                refreshFeeTable();
                return;
            }
            
            DefaultTableModel model = (DefaultTableModel) jTable3.getModel();
            model.setRowCount(0);
            
            int foundCount = 0;
            List<FeeRecord> fees = controller.getAllFeeRecords();
            if (fees != null) {
                for (FeeRecord fee : fees) {
                    if (fee == null) continue;
                    
                    boolean matches = false;
                    if (fee.getStudentId() != null && fee.getStudentId().toLowerCase().contains(searchText.toLowerCase())) {
                        matches = true;
                    } else if (fee.getStudentName() != null && fee.getStudentName().toLowerCase().contains(searchText.toLowerCase())) {
                        matches = true;
                    } else if (fee.getRoomId() != null && fee.getRoomId().toLowerCase().contains(searchText.toLowerCase())) {
                        matches = true;
                    } else if (fee.getStatus() != null && fee.getStatus().toLowerCase().contains(searchText.toLowerCase())) {
                        matches = true;
                    }
                    
                    if (matches) {
                        model.addRow(new Object[]{
                            fee.getStudentId(),
                            fee.getStudentName(),
                            fee.getRoomId(),
                            String.format("Rs. %.2f", fee.getAmount()),
                            fee.getStatus()
                        });
                        foundCount++;
                    }
                }
            }
            
            if (foundCount == 0) {
                showInfo("No fee records found matching: " + searchText);
            }
        } catch (Exception e) {
            System.err.println("Error searching fees: " + e.getMessage());
            e.printStackTrace();
            showError("Error searching fee records: " + e.getMessage());
        }
    }
    
    private void sortFeesByRoomId() {
        try {
            List<FeeRecord> fees = controller.getAllFeeRecords();
            if (fees == null || fees.size() <= 1) return;
            
            // Bubble sort by room ID
            for (int i = 0; i < fees.size() - 1; i++) {
                for (int j = 0; j < fees.size() - i - 1; j++) {
                    String room1 = fees.get(j).getRoomId();
                    String room2 = fees.get(j + 1).getRoomId();
                    
                    if (room1 != null && room2 != null && room1.compareTo(room2) > 0) {
                        FeeRecord temp = fees.get(j);
                        fees.set(j, fees.get(j + 1));
                        fees.set(j + 1, temp);
                    }
                }
            }
            refreshFeeTable();
            showInfo("Fees sorted by room ID");
        } catch (Exception e) {
            System.err.println("Error sorting fees by room ID: " + e.getMessage());
            e.printStackTrace();
            showError("Error sorting fees: " + e.getMessage());
        }
    }
    
    private void sortFeesByStatus() {
        try {
            List<FeeRecord> fees = controller.getAllFeeRecords();
            if (fees == null || fees.size() <= 1) return;
            
            // Bubble sort by status
            for (int i = 0; i < fees.size() - 1; i++) {
                for (int j = 0; j < fees.size() - i - 1; j++) {
                    String status1 = fees.get(j).getStatus();
                    String status2 = fees.get(j + 1).getStatus();
                    
                    if (status1 != null && status2 != null && status1.compareTo(status2) > 0) {
                        FeeRecord temp = fees.get(j);
                        fees.set(j, fees.get(j + 1));
                        fees.set(j + 1, temp);
                    }
                }
            }
            refreshFeeTable();
            showInfo("Fees sorted by status");
        } catch (Exception e) {
            System.err.println("Error sorting fees by status: " + e.getMessage());
            e.printStackTrace();
            showError("Error sorting fees: " + e.getMessage());
        }
    }
    
    // ====================== UTILITY METHODS ======================
    
    private void logout() {
        try {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new HomePage().setVisible(true);
            }
        } catch (Exception e) {
            System.err.println("Error during logout: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }
    
    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showInfo(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    // ====================== QUEUE METHODS ======================
    
    private void addToStudentQueue(Student student, String action) {
        if (student == null) return;
        
        if (studentUpdateQueue.size() >= 5) {
            studentUpdateQueue.removeFirst();
        }
        studentUpdateQueue.add(student);
        
        System.out.println("Student added to queue: " + student.getName() + " - Action: " + action);
    }

    private void addToRoomQueue(Room room, String action) {
        if (room == null) return;
        
        if (roomUpdateQueue.size() >= 5) {
            roomUpdateQueue.removeFirst();
        }
        roomUpdateQueue.add(room);
        
        System.out.println("Room added to queue: " + room.getRoomNumber() + " - Action: " + action);
    }
    
    // ====================== INNER CLASSES ======================
    
    private class PaymentRequest {
        private String studentId;
        private String studentName;
        private double amount;
        private String roomId;
        
        public PaymentRequest(String studentId, String studentName, double amount, String roomId) {
            this.studentId = studentId;
            this.studentName = studentName;
            this.amount = amount;
            this.roomId = roomId;
        }
        
        public String getStudentId() { return studentId; }
        public String getStudentName() { return studentName; }
        public double getAmount() { return amount; }
        public String getRoomId() { return roomId; }
    }
    
    public Controller getController() {
        return controller;
    }
    
    // Debug method to check controller state
    private void debugControllerState() {
        System.out.println("\n=== DEBUG CONTROLLER STATE ===");
        System.out.println("Controller: " + (controller != null ? "Initialized" : "NULL"));
        
        if (controller != null) {
            List<Student> students = controller.getAllStudents();
            System.out.println("Total Students: " + (students != null ? students.size() : 0));
            
            List<Room> rooms = controller.getAllRooms();
            System.out.println("Total Rooms: " + (rooms != null ? rooms.size() : 0));
            
            if (controller.getFeeManager() != null) {
                List<FeeRecord> fees = controller.getAllFeeRecords();
                System.out.println("Total Fee Records: " + (fees != null ? fees.size() : 0));
            } else {
                System.out.println("Fee Manager: NULL");
            }
        }
        System.out.println("=============================\n");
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
        jPanel5 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jTextField11 = new javax.swing.JTextField();
        jTextField12 = new javax.swing.JTextField();
        jTextField13 = new javax.swing.JTextField();
        jTextField14 = new javax.swing.JTextField();
        jTextField15 = new javax.swing.JTextField();
        jTextField17 = new javax.swing.JTextField();
        jLabel29 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel30 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable4 = new javax.swing.JTable();
        jLabel31 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTable5 = new javax.swing.JTable();
        jSeparator2 = new javax.swing.JSeparator();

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
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jButton11, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jButton1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jButton2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jButton12, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                .addGap(125, 125, 125))
        );

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));
        jPanel2.setLayout(new java.awt.CardLayout());

        jPanel4.setBackground(new java.awt.Color(255, 204, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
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
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                            .addComponent(jButton5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 249, Short.MAX_VALUE)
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
                .addContainerGap(527, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel4, "card3");

        jPanel3.setBackground(new java.awt.Color(255, 204, 255));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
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
        jButton17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton17ActionPerformed(evt);
            }
        });

        jButton18.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton18.setText("Room Type");
        jButton18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton18ActionPerformed(evt);
            }
        });

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel15.setText("Room List:");

        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "101", "102", "103", "104", "105", "106", "107", "108", "109", "110", "201", "202", "203", "204", "205" }));

        jButton19.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton19.setText("Add Room");
        jButton19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton19ActionPerformed(evt);
            }
        });

        jButton20.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton20.setText("Update Room");
        jButton20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton20ActionPerformed(evt);
            }
        });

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
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 69, Short.MAX_VALUE)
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
                .addContainerGap(347, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel3, "card2");

        jPanel6.setBackground(new java.awt.Color(255, 204, 255));

        jLabel7.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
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
        jButton23.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton23ActionPerformed(evt);
            }
        });

        jButton24.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton24.setText("Pending Amount");
        jButton24.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton24ActionPerformed(evt);
            }
        });

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel22.setText("Fee Records");

        jButton25.setText("Search");
        jButton25.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton25ActionPerformed(evt);
            }
        });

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
        jButton28.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton28ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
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
                            .addComponent(jButton24, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(266, 266, 266)
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 324, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(293, Short.MAX_VALUE))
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
                .addContainerGap(299, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel6, "card5");

        jPanel5.setBackground(new java.awt.Color(255, 204, 255));

        jLabel6.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel6.setText("DASHBOARD OVERVIEW");

        jLabel23.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel23.setText("Total Rooms");

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel24.setText("Total Rooms");

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel25.setText("Available Rooms");

        jLabel26.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel26.setText("Occupied Rooms");

        jLabel27.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel27.setText("Total Revenue");

        jLabel28.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel28.setText("Pending Fees");

        jTextField11.setBackground(new java.awt.Color(204, 255, 255));
        jTextField11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField11ActionPerformed(evt);
            }
        });

        jTextField12.setBackground(new java.awt.Color(204, 204, 255));
        jTextField12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField12ActionPerformed(evt);
            }
        });

        jTextField13.setBackground(new java.awt.Color(204, 255, 255));

        jTextField14.setBackground(new java.awt.Color(255, 255, 204));
        jTextField14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField14ActionPerformed(evt);
            }
        });

        jTextField15.setBackground(new java.awt.Color(204, 204, 255));
        jTextField15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField15ActionPerformed(evt);
            }
        });

        jTextField17.setBackground(new java.awt.Color(255, 255, 204));

        jLabel29.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(0, 102, 102));
        jLabel29.setText("Welcome Administrator !!!");

        jSeparator1.setForeground(new java.awt.Color(0, 0, 0));

        jLabel30.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel30.setText("ROOMS INFORMATION");

        jTable4.setModel(new javax.swing.table.DefaultTableModel(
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
        jTable4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable4MouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(jTable4);
        if (jTable4.getColumnModel().getColumnCount() > 0) {
            jTable4.getColumnModel().getColumn(0).setResizable(false);
            jTable4.getColumnModel().getColumn(1).setResizable(false);
            jTable4.getColumnModel().getColumn(2).setResizable(false);
            jTable4.getColumnModel().getColumn(3).setResizable(false);
        }

        jLabel31.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel31.setText("STUDENTS INFORMATIONS");

        jTable5.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane5.setViewportView(jTable5);

        jSeparator2.setBackground(new java.awt.Color(0, 0, 0));
        jSeparator2.setForeground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTextField11, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(26, 26, 26)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel24)
                            .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(25, 25, 25)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField14, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 303, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)))
                .addGap(28, 28, 28)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField15, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField17, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(34, 34, 34))
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 979, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 692, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel30, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 228, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 694, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jSeparator2)
                .addContainerGap())
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(349, 349, 349)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(jLabel29)
                .addGap(37, 37, 37)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel23)
                    .addComponent(jLabel24)
                    .addComponent(jLabel25)
                    .addComponent(jLabel26)
                    .addComponent(jLabel27)
                    .addComponent(jLabel28))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField11, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField14, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField15, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField17, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel31)
                .addGap(12, 12, 12)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(jLabel30)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel5, "card4");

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
           logout();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
       showStudentManagementPanel();
      
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
      showRoomManagementPanel();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
       updateStudentActionPerformed();     
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
 addStudentActionPerformed();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        deleteStudentActionPerformed();     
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
        undoButtonActionPerformed();    }//GEN-LAST:event_jButton10ActionPerformed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
        showHomePanel();
    }//GEN-LAST:event_jButton11ActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
     showFeeManagementPanel();
    }//GEN-LAST:event_jButton12ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jTextField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField4ActionPerformed

    private void jButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton14ActionPerformed
       markMaintenanceActionPerformed();
    }//GEN-LAST:event_jButton14ActionPerformed

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
               allocateRoomActionPerformed();

    }//GEN-LAST:event_jButton13ActionPerformed

    private void jButton15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton15ActionPerformed
       searchRoomActionPerformed();
    }//GEN-LAST:event_jButton15ActionPerformed

    private void jTextField6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField6ActionPerformed

    private void jTextField9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField9ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField9ActionPerformed

    private void jButton22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton22ActionPerformed
        recordPaymentActionPerformed();    }//GEN-LAST:event_jButton22ActionPerformed

    private void jTextField10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField10ActionPerformed
        searchFeeActionPerformed();
    }//GEN-LAST:event_jTextField10ActionPerformed

    private void jButton27ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton27ActionPerformed
        sortFeesByRoomId();
    }//GEN-LAST:event_jButton27ActionPerformed

    private void jComboBox5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        searchStudent();
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jTextField11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField11ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField11ActionPerformed

    private void jTextField12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField12ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField12ActionPerformed

    private void jTextField15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField15ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField15ActionPerformed

    private void jButton23ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton23ActionPerformed
showTotalPaidAmount();
    }//GEN-LAST:event_jButton23ActionPerformed

    private void jButton24ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton24ActionPerformed
showPendingAmount();
    }//GEN-LAST:event_jButton24ActionPerformed

    private void jButton28ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton28ActionPerformed
sortFeesByStatus();
    }//GEN-LAST:event_jButton28ActionPerformed

    private void jButton25ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton25ActionPerformed
        searchFeeActionPerformed();
    }//GEN-LAST:event_jButton25ActionPerformed

    private void jButton17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton17ActionPerformed
        sortRoomsById();
    }//GEN-LAST:event_jButton17ActionPerformed

    private void jButton18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton18ActionPerformed
        sortRoomsByType();
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton18ActionPerformed

    private void jButton19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton19ActionPerformed
        addRoomActionPerformed();
    }//GEN-LAST:event_jButton19ActionPerformed

    private void jButton20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton20ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton20ActionPerformed

    private void jTable4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable4MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jTable4MouseClicked

    private void jTextField14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField14ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField14ActionPerformed
 // ====================== MAIN METHOD ======================
    
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        java.awt.EventQueue.invokeLater(() -> {
            new AdminDashboard().setVisible(true);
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
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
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
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTable4;
    private javax.swing.JTable jTable5;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField11;
    private javax.swing.JTextField jTextField12;
    private javax.swing.JTextField jTextField13;
    private javax.swing.JTextField jTextField14;
    private javax.swing.JTextField jTextField15;
    private javax.swing.JTextField jTextField17;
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
}
