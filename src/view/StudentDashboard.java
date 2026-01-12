package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import controller.Controller;
import model.Student;
import model.Room;
import model.FeeRecord;
import model.FeeManager;
import java.util.List;
import java.util.ArrayList;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class StudentDashboard extends javax.swing.JFrame {
    private String studentId;
    private Student currentStudent;
    private List<Room> hostelRooms;
    private FeeManager feeManager;
    private Controller controller;
    
    private static final java.util.logging.Logger logger = 
        java.util.logging.Logger.getLogger(StudentDashboard.class.getName());

    /**
     * Creates new form StudentDashboard
     */
    public StudentDashboard(String studentId, List<Room> rooms, FeeManager feeManager, List<Student> allStudents) {
        initComponents();
        this.studentId = studentId;
        this.hostelRooms = rooms;
        this.feeManager = feeManager;
        this.controller = new Controller();
        
        // Find current student from all students
        for (Student student : allStudents) {
            if (student.getStudentId().equals(studentId)) {
                this.currentStudent = student;
                break;
            }
        }
        
        if (this.currentStudent == null) {
            JOptionPane.showMessageDialog(this, "Student not found!", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }
        
        initializeDashboard();
        loadStudentInfo();
        loadFeeInfo();
        loadHostelInfo();
    }
    
    private void initializeDashboard() {
        setTitle("Student Dashboard - " + currentStudent.getName());
        setLocationRelativeTo(null);
    }
    
    private void loadStudentInfo() {
        jPanel5.removeAll();
        jPanel5.setLayout(new BorderLayout());
        
        JPanel infoPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        infoPanel.setBackground(new Color(255, 204, 255));
        
        // Student Information Labels
        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Font valueFont = new Font("Segoe UI", Font.PLAIN, 14);
        
        JLabel idLabel = new JLabel("Student ID:");
        idLabel.setFont(labelFont);
        JLabel idValue = new JLabel(currentStudent.getStudentId());
        idValue.setFont(valueFont);
        
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(labelFont);
        JLabel nameValue = new JLabel(currentStudent.getName());
        nameValue.setFont(valueFont);
        
        JLabel contactLabel = new JLabel("Contact:");
        contactLabel.setFont(labelFont);
        JLabel contactValue = new JLabel(currentStudent.getContact());
        contactValue.setFont(valueFont);
        
        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setFont(labelFont);
        JLabel addressValue = new JLabel(currentStudent.getAddress());
        addressValue.setFont(valueFont);
        
        JLabel roomLabel = new JLabel("Room Number:");
        roomLabel.setFont(labelFont);
        JLabel roomValue = new JLabel(currentStudent.getRoomNumber());
        roomValue.setFont(valueFont);
        
        // Add to panel
        infoPanel.add(idLabel);
        infoPanel.add(idValue);
        infoPanel.add(nameLabel);
        infoPanel.add(nameValue);
        infoPanel.add(contactLabel);
        infoPanel.add(contactValue);
        infoPanel.add(addressLabel);
        infoPanel.add(addressValue);
        infoPanel.add(roomLabel);
        infoPanel.add(roomValue);
        
        // Title
        JLabel titleLabel = new JLabel("STUDENT INFORMATION", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI Black", Font.BOLD, 18));
        titleLabel.setForeground(new Color(102, 0, 0));
        
        jPanel5.add(titleLabel, BorderLayout.NORTH);
        jPanel5.add(infoPanel, BorderLayout.CENTER);
        
        jPanel5.revalidate();
        jPanel5.repaint();
    }
    
    private void loadHostelInfo() {
        jPanel3.removeAll();
        jPanel3.setLayout(new BorderLayout());
        
        // Calculate hostel statistics
        int totalRooms = hostelRooms.size();
        int availableRooms = 0;
        int occupiedRooms = 0;
        int maintenanceRooms = 0;
        
        for (Room room : hostelRooms) {
            if ("Available".equals(room.getStatus())) {
                availableRooms++;
            } else if ("Occupied".equals(room.getStatus())) {
                occupiedRooms++;
            } else if ("Maintenance".equals(room.getStatus())) {
                maintenanceRooms++;
            }
        }
        
        // Create statistics panel
        JPanel statsPanel = new JPanel(new GridLayout(7, 2, 15, 15));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        statsPanel.setBackground(new Color(255, 204, 255));
        
        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Font valueFont = new Font("Segoe UI", Font.PLAIN, 14);
        
        // Add statistics
        addStatRow(statsPanel, "Total Rooms:", String.valueOf(totalRooms), labelFont, valueFont);
        addStatRow(statsPanel, "Available Rooms:", String.valueOf(availableRooms), labelFont, valueFont);
        addStatRow(statsPanel, "Occupied Rooms:", String.valueOf(occupiedRooms), labelFont, valueFont);
        addStatRow(statsPanel, "Under Maintenance:", String.valueOf(maintenanceRooms), labelFont, valueFont);
        addStatRow(statsPanel, "Facility 1:", "High Speed WiFi", labelFont, valueFont);
        addStatRow(statsPanel, "Facility 2:", "24/7 Security", labelFont, valueFont);
        addStatRow(statsPanel, "Facility 3:", "Laundry Service", labelFont, valueFont);
        
        // Title
        JLabel titleLabel = new JLabel("HOSTEL INFORMATION", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI Black", Font.BOLD, 18));
        titleLabel.setForeground(new Color(102, 0, 0));
        
        jPanel3.add(titleLabel, BorderLayout.NORTH);
        jPanel3.add(statsPanel, BorderLayout.CENTER);
        
        jPanel3.revalidate();
        jPanel3.repaint();
    }
    
    private void addStatRow(JPanel panel, String label, String value, Font labelFont, Font valueFont) {
        JLabel statLabel = new JLabel(label);
        statLabel.setFont(labelFont);
        JLabel statValue = new JLabel(value);
        statValue.setFont(valueFont);
        
        panel.add(statLabel);
        panel.add(statValue);
    }
    
    private void loadFeeInfo() {
        jPanel4.removeAll();
        jPanel4.setLayout(new BorderLayout());
        
        // Get student's fee records
        List<FeeRecord> studentFees = feeManager.getStudentFeeRecords(studentId);
        
        if (studentFees.isEmpty()) {
            // Create a default fee record
            FeeRecord defaultFee = new FeeRecord(
                studentId,
                currentStudent.getName(),
                currentStudent.getRoomNumber(),
                getRoomFee(currentStudent.getRoomNumber()),
                "Pending"
            );
            feeManager.addFeeRecord(defaultFee);
            studentFees = feeManager.getStudentFeeRecords(studentId);
        }
        
        // Create fee table
        String[] columnNames = {"Student ID", "Amount", "Status", "Due Date", "Payment Date"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String currentDate = dateFormat.format(new Date());
        
        for (FeeRecord fee : studentFees) {
            Object[] row = {
                fee.getStudentId(),
                String.format("Rs. %.2f", fee.getAmount()),
                fee.getStatus(),
                getNextDueDate(), // Due date is next month
                "Paid".equals(fee.getStatus()) ? currentDate : "Not Paid"
            };
            model.addRow(row);
        }
        
        JTable feeTable = new JTable(model);
        feeTable.setRowHeight(30);
        feeTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        feeTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JScrollPane scrollPane = new JScrollPane(feeTable);
        
        // Create payment button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(255, 204, 255));
        
        JButton payButton = new JButton("Pay Fee Now");
        payButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        payButton.setBackground(new Color(0, 51, 51));
        payButton.setForeground(Color.WHITE);
        payButton.addActionListener(e -> makePayment());
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshButton.setBackground(new Color(102, 0, 0));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> loadFeeInfo());
        
        buttonPanel.add(payButton);
        buttonPanel.add(refreshButton);
        
        // Title
        JLabel titleLabel = new JLabel("FEE PAYMENT HISTORY", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI Black", Font.BOLD, 18));
        titleLabel.setForeground(new Color(102, 0, 0));
        
        jPanel4.add(titleLabel, BorderLayout.NORTH);
        jPanel4.add(scrollPane, BorderLayout.CENTER);
        jPanel4.add(buttonPanel, BorderLayout.SOUTH);
        
        jPanel4.revalidate();
        jPanel4.repaint();
    }
    
    private String getNextDueDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = new Date();
        // Add 30 days for next due date
        long nextMonth = date.getTime() + (30L * 24 * 60 * 60 * 1000);
        return dateFormat.format(new Date(nextMonth));
    }
    
    private double getRoomFee(String roomNumber) {
        for (Room room : hostelRooms) {
            if (room.getRoomNumber().equals(roomNumber)) {
                return room.getFees();
            }
        }
        return 15000.0; // Default fee
    }
    
    private void makePayment() {
        try {
            List<FeeRecord> studentFees = feeManager.getStudentFeeRecords(studentId);
            if (studentFees.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No fee records found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            FeeRecord feeToPay = studentFees.get(0);
            
            if ("Paid".equals(feeToPay.getStatus())) {
                JOptionPane.showMessageDialog(this, "Fee already paid!", "Information", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            String[] paymentMethods = {"Esewa", "Khalti", "Bank Transfer", "Cash"};
            int choice = JOptionPane.showOptionDialog(this,
                "Pay Rs. " + String.format("%.2f", feeToPay.getAmount()) + "?\n\n" +
                "Select payment method:",
                "Confirm Payment",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                paymentMethods,
                paymentMethods[0]);
            
            if (choice >= 0 && choice < paymentMethods.length) {
                boolean success = feeManager.markAsPaid(studentId);
                if (success) {
                    JOptionPane.showMessageDialog(this,
                        "Payment successful!\n" +
                        "Amount: Rs. " + String.format("%.2f", feeToPay.getAmount()) + "\n" +
                        "Method: " + paymentMethods[choice] + "\n" +
                        "Status: Paid\n\n" +
                        "Thank you for your payment!",
                        "Payment Confirmed",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    loadFeeInfo();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Payment failed! Please try again.",
                        "Payment Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error making payment: " + e.getMessage(),
                "System Error",
                JOptionPane.ERROR_MESSAGE);
            logger.severe("Payment error: " + e.getMessage());
        }
    }
   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel2.setBackground(new java.awt.Color(102, 0, 0));

        jButton1.setBackground(new java.awt.Color(0, 51, 51));
        jButton1.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("HOSTEL DETAILS");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(0, 51, 51));
        jButton2.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("FEE PAYMENT");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setBackground(new java.awt.Color(0, 51, 51));
        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Logout");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel3.setBackground(new java.awt.Color(0, 51, 51));
        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Student Dashboard");

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/cropped_150x110-removebg-preview.png"))); // NOI18N

        jButton4.setBackground(new java.awt.Color(0, 51, 51));
        jButton4.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jButton4.setForeground(new java.awt.Color(255, 255, 255));
        jButton4.setText("HOME");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(110, 110, 110)
                .addComponent(jButton3)
                .addGap(38, 38, 38))
        );

        jPanel1.setLayout(new java.awt.CardLayout());

        jPanel5.setBackground(new java.awt.Color(255, 204, 255));

        jLabel5.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel5.setText("STUDENT OVERVIEW");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(178, 178, 178)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(262, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel5)
                .addContainerGap(494, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel5, "card4");

        jPanel4.setBackground(new java.awt.Color(255, 204, 255));

        jLabel2.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel2.setText("FEE PAYMENT HISTORY");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(188, 188, 188)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(218, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(488, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel4, "card3");

        jPanel3.setBackground(new java.awt.Color(255, 204, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel1.setText("HOSTEL INFORMATION");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(235, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(182, 182, 182))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(481, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel3, "card2");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
         jPanel1.removeAll();
        jPanel1.add(jPanel3);
        jPanel1.repaint();
        jPanel1.revalidate();
        loadHostelInfo();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        jPanel1.removeAll();
        jPanel1.add(jPanel4);
        jPanel1.repaint();
        jPanel1.revalidate();
        loadFeeInfo();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
       int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            JOptionPane.showMessageDialog(null, 
                "Logged out successfully!",
                "Logout",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        jPanel1.removeAll();
        jPanel1.add(jPanel5);
        jPanel1.repaint();
        jPanel1.revalidate();
        loadStudentInfo();       // TODO add your handling code here:
    }//GEN-LAST:event_jButton4ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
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
            // For testing only - in real use, pass actual data
            List<Room> testRooms = new ArrayList<>();
            testRooms.add(new Room("101", "Single Room", "A", 18000));
            testRooms.add(new Room("102", "Double Room", "A", 15000));
            
            List<Student> testStudents = new ArrayList<>();
            testStudents.add(new Student("1001", "Test Student", "9800000000", "Test Address", "101"));
            
            FeeManager testFeeManager = new FeeManager();
            testFeeManager.addFeeRecord(new FeeRecord("1001", "Test Student", "101", 18000, "Pending"));
            
            new StudentDashboard("1001", testRooms, testFeeManager, testStudents).setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    // End of variables declaration//GEN-END:variables

}

