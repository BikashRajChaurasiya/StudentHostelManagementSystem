package view;

import controller.Controller;
import model.Student;
import model.Room;
import model.FeeRecord;
import javax.swing.*;
import java.util.List;
import java.util.logging.Logger;

/**
 *
 * @author Acer
 */
public class StudentDetailsForm extends javax.swing.JFrame {
    
    private static final Logger logger = Logger.getLogger(StudentDetailsForm.class.getName());
    private Controller controller;
    private AdminDashboard parentDashboard;
    private boolean isEditing = false;
    private String originalStudentId = "";
    
    /**
     * Creates new form StudentDetailsForm with parent dashboard
     */
    public StudentDetailsForm(AdminDashboard parent) {
        initComponents();
        this.parentDashboard = parent;
        this.controller = parent != null ? parent.getController() : new Controller();
        
        setupForm(false);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
    
    /**
     * Creates form for editing existing student
     */
    public StudentDetailsForm(AdminDashboard parent, Student student) {
        this(parent);
        if (student != null) {
            setFormForEditing(student);
        }
    }
    
    private void setupForm(boolean forEditing) {
        if (forEditing) {
            setTitle("Edit Student Details");
            jLabel1.setText("Edit Student Information");
            jButton1.setText("Update Student");
            jTextField1.setEditable(false);
            isEditing = true;
        } else {
            setTitle("Add New Student");
            jLabel1.setText("Add New Student");
            jButton1.setText("Submit");
            jTextField1.setEditable(true);
            isEditing = false;
        }
    }
    
    private void setFormForEditing(Student student) {
        if (student != null) {
            originalStudentId = student.getStudentId();
            jTextField1.setText(student.getStudentId());
            jTextField2.setText(student.getName());
            jTextField3.setText(student.getContact());
            jTextField5.setText(student.getAddress());
            jTextField4.setText(student.getRoomNumber());
            
            setupForm(true);
        }
    }
    
    private void submitStudent() {
        try {
            String studentId = jTextField1.getText().trim();
            String name = jTextField2.getText().trim();
            String contact = jTextField3.getText().trim();
            String address = jTextField5.getText().trim();
            String roomNumber = jTextField4.getText().trim();
            
            // Validation
            if (studentId.isEmpty() || name.isEmpty() || contact.isEmpty() || 
                address.isEmpty() || roomNumber.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "All fields are required!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Validate contact number
            if (!contact.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this,
                    "Contact number must be 10 digits!",
                    "Invalid Contact",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (isEditing) {
                // Update existing student
                if (controller != null) {
                    if (controller.updateStudent(originalStudentId, name, contact, address, roomNumber)) {
                        
                        // Update fee record if room changed
                        FeeRecord fee = controller.getFeeRecord(originalStudentId);
                        if (fee != null && !fee.getRoomId().equals(roomNumber)) {
                            fee.setRoomId(roomNumber);
                            // Update fee amount if room fee is different
                            Room room = controller.getRoom(roomNumber);
                            if (room != null) {
                                fee.setAmount(room.getFees());
                            }
                        }
                        
                        JOptionPane.showMessageDialog(this,
                            "Student updated successfully!\n" +
                            "ID: " + studentId + "\n" +
                            "Name: " + name,
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                        
                        // Refresh parent dashboard if available
                        if (parentDashboard != null) {
                            parentDashboard.refreshStudentTable();
                            parentDashboard.refreshFeeTable();
                        }
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Failed to update student!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                // Add new student
                if (controller != null) {
                    // Check for duplicate ID
                    Student existingStudent = controller.getStudentById(studentId);
                    if (existingStudent != null) {
                        JOptionPane.showMessageDialog(this,
                            "Student ID already exists!",
                            "Duplicate ID",
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    // Check if room exists
                    Room room = controller.getRoom(roomNumber);
                    if (room == null) {
                        JOptionPane.showMessageDialog(this,
                            "Room " + roomNumber + " does not exist!",
                            "Invalid Room",
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    // Check if room is available
                    if (room.isOccupied()) {
                        int confirm = JOptionPane.showConfirmDialog(this,
                            "Room " + roomNumber + " is already occupied!\n" +
                            "Do you still want to assign this student?",
                            "Room Occupied",
                            JOptionPane.YES_NO_OPTION);
                        
                        if (confirm != JOptionPane.YES_OPTION) {
                            return;
                        }
                    }
                    
                    // Add student to controller
                    if (controller.addStudent(studentId, name, contact, address, roomNumber)) {
                        // Update room status
                        room.occupyRoom(studentId, name);
                        
                        // Create fee record
                        double roomFee = room.getFees();
                        controller.getFeeManager().addFeeRecord(
                            new FeeRecord(studentId, name, roomNumber, roomFee, "Pending")
                        );
                        
                        JOptionPane.showMessageDialog(this,
                            "Student added successfully!\n" +
                            "ID: " + studentId + "\n" +
                            "Name: " + name + "\n" +
                            "Room: " + roomNumber,
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                        
                        clearForm();
                        
                        // Refresh parent dashboard if available
                        if (parentDashboard != null) {
                            parentDashboard.refreshStudentTable();
                            parentDashboard.refreshRoomTable();
                            parentDashboard.refreshFeeTable();
                            parentDashboard.updateHomeStatistics();
                        }
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Failed to add student!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Cannot add student. Controller not available!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
            
        } catch (Exception e) {
            logger.severe("Error submitting student: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                "Error: " + e.getMessage(),
                "System Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearForm() {
        jTextField1.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
        jTextField4.setText("");
        jTextField5.setText("");
        jTextField1.requestFocus();
        setupForm(false);
    }
    
    // Helper method to refresh the form
    public void refreshData() {
        if (parentDashboard != null) {
            controller = parentDashboard.getController();
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jOptionPane1 = new javax.swing.JOptionPane();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setBackground(new java.awt.Color(0, 0, 0));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 3, 18)); // NOI18N
        jLabel1.setText("Student Information");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(167, 43, 188, 32));

        jLabel2.setBackground(new java.awt.Color(0, 51, 51));
        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Student ID");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(45, 112, 99, -1));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Name");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(45, 140, 99, 30));

        jLabel4.setText("jLabel4");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(318, 307, 37, 0));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Contact No.");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(45, 180, 99, 22));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Address");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(45, 215, 99, 26));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Room Number");
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(45, 245, -1, 30));

        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });
        getContentPane().add(jTextField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(194, 112, 159, -1));

        jTextField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField2ActionPerformed(evt);
            }
        });
        getContentPane().add(jTextField2, new org.netbeans.lib.awtextra.AbsoluteConstraints(194, 145, 159, -1));

        jTextField3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField3ActionPerformed(evt);
            }
        });
        getContentPane().add(jTextField3, new org.netbeans.lib.awtextra.AbsoluteConstraints(194, 181, 159, -1));

        jTextField4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField4ActionPerformed(evt);
            }
        });
        getContentPane().add(jTextField4, new org.netbeans.lib.awtextra.AbsoluteConstraints(194, 250, 159, -1));

        jTextField5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField5ActionPerformed(evt);
            }
        });
        getContentPane().add(jTextField5, new org.netbeans.lib.awtextra.AbsoluteConstraints(194, 215, 159, -1));

        jButton1.setBackground(new java.awt.Color(204, 204, 204));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton1.setText("Submit");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(133, 307, 179, -1));

        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/200+picsArt new post best backrond _(2022).jpg"))); // NOI18N
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 520, 490));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        submitStudent();

    }//GEN-LAST:event_jButton1ActionPerformed

    private void jTextField5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField5ActionPerformed
        jTextField4.requestFocus();
    }//GEN-LAST:event_jTextField5ActionPerformed

    private void jTextField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField4ActionPerformed
        if (evt.getActionCommand() != null && !evt.getActionCommand().isEmpty()) {
            submitStudent();
        }
    }//GEN-LAST:event_jTextField4ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        jTextField5.requestFocus();        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        jTextField3.requestFocus();
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        jTextField2.requestFocus();        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed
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
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(StudentDetailsForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            // For testing only - create with null parent
            new StudentDetailsForm(null).setVisible(true);
        });
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JOptionPane jOptionPane1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    // End of variables declaration//GEN-END:variables
}
