package view;

import controller.Controller;
import model.BubbleSort;
import model.Student;
import java.util.List; 
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.swing.JOptionPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Acer
 */
public class AdminDashboard extends javax.swing.JFrame {
    // LinkedList for student storage
    LinkedList<Student> studentList = new LinkedList<>();
    
    // Stack for undo delete operations (LIFO)
    private final Deque<Student> undoStack = new ArrayDeque<>(10);
    
    // Queue for student registration requests (FIFO)
    private final ArrayDeque<Student> registrationQueue = new ArrayDeque<>(20);
     // Deque for priority students (can add/remove from both ends)
    private final ArrayDeque<Student> priorityDeque = new ArrayDeque<>(10);
    
    // Status label
    private JLabel statusLabel;
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminDashboard.class.getName());
    private final Controller Controller;

    /**
     * Creates new form AdminDashboard
     */
public AdminDashboard() {
        initComponents();
        Controller = new controller.Controller();
        
        // Create status panel
        createStatusPanel();
        
        // Add action listeners
        setupActionListeners();
        
        // Add initial data
        prepareInitialData();
        
        // Refresh table
        refreshStudentTable();
        
        // Initialize status
        updateDataStructureInfo();
    }

// Create status panel at bottom
    private void createStatusPanel() {
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusLabel = new JLabel("Queue: 0 | Stack: 0 | Deque: 0 | Total Students: 0");
        statusPanel.add(statusLabel);
        
        // Add status panel to main panel
        jPanel4.add(statusPanel, java.awt.BorderLayout.SOUTH);
    }
    
    // Setup all action listeners
    private void setupActionListeners() {

 // Add action listener to Delete button
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });
        
        // Add action listener to Search button
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchStudent();
            }
        });
 // Sort By StudentID button
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sortByStudentId();
            }
        });
        
        // Bubble Sort By Room No. button
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sortByRoomNumber();
            }
        });

 // Undo button
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                undoButtonActionPerformed(evt);
            }
        });
    }
    
    // Initialize with sample data
    public void prepareInitialData() {
        // Clear existing data first
        studentList.clear();
 // Add initial students to studentList
        studentList.add(new Student("1001", "Bikash Raj", "9802497438", "Kathmandu", "101"));
        studentList.add(new Student("1002", "Chris Bian", "9845116181", "Gorkha", "102"));
        studentList.add(new Student("1003", "John Doe", "9876543210", "Chitwan", "103"));
        studentList.add(new Student("1004", "Jane Smith", "9876543211", "Nepalgunj", "201"));
        studentList.add(new Student("1005", "Alice Johnson", "9841234567", "Pokhara", "104"));
        
        // Add some students to registration queue
        addToRegistrationQueue("1006", "Robert Brown", "9812345678", "Biratnagar", "202");
        addToRegistrationQueue("1007", "Emily Davis", "9823456789", "Dharan", "203");
        
  // Update controller with initial data
        if (Controller != null) {
            Controller.getHostel().setStudents(studentList);
        }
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

// ========== UI ACTION METHODS ==========
    
    // Method for Undo button
    private void undoButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            Student student = popFromUndoStack();
            if (student != null) {
                // Check if student already exists
                boolean studentExists = false;
                for (Student s : studentList) {
                    if (s.getStudentId().equals(student.getStudentId())) {
                        studentExists = true;
                        break;
                    }
                }
                if (!studentExists) {
                    studentList.add(student);
                    Controller.getHostel().addStudent(student);
                    refreshStudentTable();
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
            } else {
 JOptionPane.showMessageDialog(this,
                    "No operations to undo!",
                    "Undo Stack Empty",
                    JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error during undo operation: " + e.getMessage(),
                "Undo Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Undo error: " + e.getMessage());
        }
    }
// Method for Process Queue button (Add this button to your UI if needed)
    private void processQueueButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            if (registrationQueue.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Registration queue is empty!\n" +
                    "No pending registrations to process.",
                    "Queue Empty",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            Student student = registrationQueue.poll();

// Check for duplicate ID
            boolean duplicateId = false;
            for (Student s : studentList) {
                if (s.getStudentId().equals(student.getStudentId())) {
                    duplicateId = true;
                    break;
                }
            }
            
            if (duplicateId) {
                JOptionPane.showMessageDialog(this,
                    "Cannot process student: Duplicate ID found!\n" +
                    "ID: " + student.getStudentId() + " already exists.",
                    "Duplicate ID",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

studentList.add(student);
            Controller.getHostel().addStudent(student);
            
            JOptionPane.showMessageDialog(this, 
                "Student processed from queue:\n" +
                "Name: " + student.getName() + "\n" +
                "ID: " + student.getStudentId() + "\n" +
                "Room: " + student.getRoomNumber() + "\n" +
                "\nRemaining in queue: " + registrationQueue.size(),
                "Queue Processed",
                JOptionPane.INFORMATION_MESSAGE);
            
            refreshStudentTable();
            updateDataStructureInfo();
 } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error processing queue: " + e.getMessage(),
                "Queue Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Queue processing error: " + e.getMessage());
        }
    }
 // Method for Add to Priority button (Add this button to your UI if needed)
    private void addPriorityButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            int selectedRow = jTable1.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Please select a student from the table first!\n" +
                    "Click on a row to select a student.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

  String id = jTable1.getValueAt(selectedRow, 0).toString();
            String name = jTable1.getValueAt(selectedRow, 1).toString();
            String contact = jTable1.getValueAt(selectedRow, 2).toString();
            String address = jTable1.getValueAt(selectedRow, 3).toString();
            String room = jTable1.getValueAt(selectedRow, 4).toString();
            
            Student student = new Student(id, name, contact, address, room);
 // Check if already in priority deque
            boolean alreadyInPriority = false;
            for (Student s : priorityDeque) {
                if (s.getStudentId().equals(id)) {
                    alreadyInPriority = true;
                    break;
                }
            }
            
            if (!alreadyInPriority) {
                if (priorityDeque.size() < 10) {
                    priorityDeque.offerFirst(student);
                    JOptionPane.showMessageDialog(this, 
                        "Student added to priority deque (front):\n" +
                        "Name: " + name + "\n" +
                        "ID: " + id + "\n" +
                        "Priority position: 1\n" +
                        "Total in priority: " + priorityDeque.size(),
                        "Added to Priority",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    updateDataStructureInfo();
                    
                    // Option to view priority deque
                    int viewOption = JOptionPane.showConfirmDialog(this,
                        "Student added to priority.\n" +
                        "Would you like to view the priority list?",
                        "View Priority List",
                        JOptionPane.YES_NO_OPTION);
                    
                    if (viewOption == JOptionPane.YES_OPTION) {
                        showPriorityDeque();
                    }
} else {
                    JOptionPane.showMessageDialog(this,
                        "Priority deque is full (max 10)!\n" +
                        "Cannot add more priority students.",
                        "Deque Full",
                        JOptionPane.WARNING_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Student is already in priority deque!\n" +
                    "Name: " + name + "\n" +
                    "ID: " + id,
                    "Already in Priority",
                    JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error adding to priority: " + e.getMessage(),
                  "Priority Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Priority deque error: " + e.getMessage());
        }
    }
    // Show contents of priority deque
    private void showPriorityDeque() {
        if (priorityDeque.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Priority deque is empty!",
                "No Priority Students",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Priority Students (Front to Back):\n\n");
        int count = 1;
                for (Student student : priorityDeque) {
            sb.append(count++).append(". ").append(student.getName())
              .append(" (ID: ").append(student.getStudentId())
              .append(", Room: ").append(student.getRoomNumber()).append(")\n");
        }
        
        sb.append("\nTotal: ").append(priorityDeque.size()).append(" student(s)");
        
        JOptionPane.showMessageDialog(this,
            sb.toString(),
            "Priority Deque Contents",
            JOptionPane.INFORMATION_MESSAGE);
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

// STACK OPERATIONS - Pop from undo stack
    private Student popFromUndoStack() {
        try {
            if (undoStack.isEmpty()) {
                return null;
            }
            Student student = undoStack.pollLast();
            updateDataStructureInfo();
            return student;
        } catch (Exception e) {
            logger.severe("Error popping from undo stack: " + e.getMessage());
            return null;
        }
    }
// Update data structure information
    private void updateDataStructureInfo() {
        try {
            int totalStudents = studentList.size();
            
            String status = "Queue: " + registrationQueue.size() + 
                           " | Undo Stack: " + undoStack.size() + 
                           " | Priority Deque: " + priorityDeque.size() +
                           " | Total Students: " + totalStudents;
            
            if (statusLabel != null) {
                statusLabel.setText(status);
            }
// Update button texts with counts
            jButton10.setText("Undo (" + undoStack.size() + ")");
            
        } catch (Exception e) {
            logger.severe("Error updating data structure info: " + e.getMessage());
        }
    }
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
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error refreshing table: " + e.getMessage(),
                "Refresh Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Table refresh error: " + e.getMessage());
        }
    }

// Search student method with Binary Search
    private void searchStudent() {
        try {
            String searchText = jTextField1.getText().trim();
            if (searchText.isEmpty()) {
                refreshStudentTable(); // Show all if search is empty
                return;
            }

// Try to parse as integer for binary search
            try {
                int searchId = Integer.parseInt(searchText);
                Student foundStudent = binarySearchById(searchId);
                
                if (foundStudent != null) {
                    DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
                    model.setRowCount(0); // Clear table
                    
                    Object[] row = {
                        foundStudent.getStudentId(),
                        foundStudent.getName(),
                        foundStudent.getContact(),
                        foundStudent.getAddress(),
                        foundStudent.getRoomNumber()
                    };
                    model.addRow(row);
                     JOptionPane.showMessageDialog(this,
                        "Student found using Binary Search!\n" +
                        "ID: " + foundStudent.getStudentId() + "\n" +
                        "Name: " + foundStudent.getName(),
                        "Binary Search Result",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    // Fall back to linear search if binary search fails
                    linearSearch(searchText);
                }
            } catch (NumberFormatException e) {
 // If not a number, do linear search
                linearSearch(searchText);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error during search: " + e.getMessage(),
                "Search Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Search error: " + e.getMessage());
        }
    }
    // Binary Search by Student ID
    private Student binarySearchById(int id) {
        // Convert LinkedList to ArrayList for sorting
        List<Student> sortedList = new ArrayList<>(studentList);
        
        // Sort by ID first (required for binary search)
        sortedList.sort(new java.util.Comparator<Student>() {
            @Override
            public int compare(Student s1, Student s2) {
                int id1 = Integer.parseInt(s1.getStudentId());
                int id2 = Integer.parseInt(s2.getStudentId());
                return Integer.compare(id1, id2);
            }
        });
int left = 0;
        int right = sortedList.size() - 1;
        
        while (left <= right) {
            int mid = left + (right - left) / 2;
            Student midStudent = sortedList.get(mid);
            int midId = Integer.parseInt(midStudent.getStudentId());
            
            if (midId == id) {
                return midStudent;
            } else if (midId < id) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return null;
    }
// Linear search for names, partial IDs, etc.
    private void linearSearch(String searchText) {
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
            // Update search count in status
            if (statusLabel != null) {
                String currentStatus = statusLabel.getText();
                statusLabel.setText(currentStatus + " | Search Results: " + foundCount);
            }
        }
    }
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
// Get controller method
    public controller.Controller getController() {
        return Controller;
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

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
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();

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
                .addContainerGap(484, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addContainerGap(579, Short.MAX_VALUE))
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
                            .addComponent(jButton5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton7, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addComponent(jButton10)
                        .addGap(357, 357, 357))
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
                        .addComponent(jButton5)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton7)
                .addContainerGap(241, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel4, "card3");

        jPanel3.setBackground(new java.awt.Color(255, 204, 255));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("ROOM MANAGEMENT DASHBOARD");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(265, 265, 265)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 342, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(310, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 570, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel3, "card2");

        jPanel6.setBackground(new java.awt.Color(255, 204, 255));

        jLabel7.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel7.setText("FEE STRUCTURE MANAGEMENT");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(266, 266, 266)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(392, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addContainerGap(579, Short.MAX_VALUE))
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
        updateDataStructureInfo();
      
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
      jPanel2.removeAll();
        jPanel2.add(jPanel3);
        jPanel2.repaint();
        jPanel2.revalidate();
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
                boolean success = Controller.updateStudent(studentId, newName, newContact, newAddress, newRoom);
                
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
                    boolean success = Controller.deleteStudent(studentIdStr);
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
    }//GEN-LAST:event_jButton11ActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
 jPanel2.removeAll();
        jPanel2.add(jPanel6);
        jPanel2.repaint();
        jPanel2.revalidate();        // TODO add your handling code here:
    }//GEN-LAST:event_jButton12ActionPerformed

    // Public method to add student from StudentDetailsForm
public boolean addStudentFromForm(Student student) {
    try {
        // Check for duplicate ID
        for (Student s : studentList) {
            if (s.getStudentId().equals(student.getStudentId())) {
                return false;
            }
        }
        
        // Add to LinkedList
        studentList.add(student);
        
        // Add to controller
        boolean success = Controller.addStudent(
            student.getStudentId(),
            student.getName(),
            student.getContact(),
            student.getAddress(),
            student.getRoomNumber()
        );
        
        if (success) {
            // Refresh table immediately
            refreshStudentTable();
            return true;
        }
    } catch (Exception e) {
        logger.severe("Error adding student from form: " + e.getMessage());
    }
    return false;
}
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
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
