package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.logging.Logger;

public class HomePage extends javax.swing.JFrame {
    
    private final Color HEADER_BG = new Color(102, 0, 0);
    private final Color BUTTON_BG = new Color(0, 51, 51);
    private CardLayout cardLayout;
    private static final Logger logger = Logger.getLogger(HomePage.class.getName());

    public HomePage() {
        initComponents();
        customizeComponents();
        setupCardLayout();
        populateContent();
    }
    
    private void customizeComponents() {
        // Get screen dimensions
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;
        
        // Set window size to screen size
        setSize(screenWidth, screenHeight);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setTitle("Student Hostel Management System");
        setLocationRelativeTo(null);
    }
    
    private void setupCardLayout() {
        cardLayout = (CardLayout) jPanel4.getLayout();
    }
    
    private void populateContent() {
        // Get current screen size
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;
        
        // Calculate appropriate font sizes based on screen size
        int titleFontSize = Math.max(24, screenWidth / 50);
        int contentFontSize = Math.max(14, screenWidth / 80);
        int featureFontSize = Math.max(16, screenWidth / 75);
        
        // ==================== HOME PANEL ====================
        JPanel homePanel = createBackgroundPanel("/Images/about.png", jPanel8.getBackground());
        
        JLabel welcomeLabel = new JLabel("WELCOME TO STUDENT HOSTEL MANAGEMENT SYSTEM", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, titleFontSize));
        welcomeLabel.setForeground(new Color(102, 0, 0));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(screenHeight/20, 10, screenHeight/40, 10));
        
        JPanel featuresPanel = new JPanel(new GridLayout(2, 2, 40, 40));
        featuresPanel.setBackground(new Color(240, 248, 255, 220));
        featuresPanel.setBorder(BorderFactory.createEmptyBorder(
            screenHeight/25, screenWidth/15, screenHeight/12, screenWidth/15));
        
        featuresPanel.add(createFeaturePanel("Easy Room Management", 
            "Allocate rooms, track availability, and manage student accommodation efficiently.", featureFontSize));
        featuresPanel.add(createFeaturePanel("Fee Management", 
            "Track payments, generate receipts, and manage financial records seamlessly.", featureFontSize));
        featuresPanel.add(createFeaturePanel("Student Portal", 
            "Students can view their details, make complaints, and check payment status.", featureFontSize));
        featuresPanel.add(createFeaturePanel("Admin Dashboard", 
            "Complete control over hostel operations with detailed reports and analytics.", featureFontSize));
        
        homePanel.setLayout(new BorderLayout());
        homePanel.add(welcomeLabel, BorderLayout.NORTH);
        homePanel.add(featuresPanel, BorderLayout.CENTER);
        
        jPanel8.removeAll();
        jPanel8.setLayout(new BorderLayout());
        jPanel8.add(homePanel);
        
        // ==================== ABOUT PANEL ====================
        JPanel aboutPanel = createBackgroundPanel("/Images/home.jpeg", jPanel5.getBackground());
        
        JLabel aboutTitle = new JLabel("ABOUT THE SYSTEM", JLabel.CENTER);
        aboutTitle.setFont(new Font("Segoe UI", Font.BOLD, titleFontSize));
        aboutTitle.setForeground(new Color(102, 0, 0));
        aboutTitle.setBorder(BorderFactory.createEmptyBorder(screenHeight/20, 10, screenHeight/40, 10));
        
        JTextArea aboutText = new JTextArea();
        aboutText.setEditable(false);
        aboutText.setLineWrap(true);
        aboutText.setWrapStyleWord(true);
        aboutText.setFont(new Font("Segoe UI", Font.PLAIN, contentFontSize));
        aboutText.setBackground(new Color(255, 250, 245, 220));
        aboutText.setText("\nThe Student Hostel Management System is a comprehensive solution designed to streamline "
                + "all hostel operations for educational institutions. \n\n"
                + "Our system provides:\n"
                + "• Complete student accommodation management\n"
                + "• Automated fee collection and receipt generation\n"
                + "• Real-time room availability tracking\n"
                + "• Maintenance request handling\n"
                + "• Secure login for both students and administrators\n"
                + "• Detailed reporting and analytics\n\n"
                + "This system eliminates manual paperwork, reduces errors, and provides instant access to information "
                + "for both students and hostel administrators.");
        
        JScrollPane scrollPane = new JScrollPane(aboutText);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(
            screenHeight/25, screenWidth/15, screenHeight/12, screenWidth/15));
        scrollPane.setBackground(new Color(255, 250, 245, 220));
        
        aboutPanel.setLayout(new BorderLayout());
        aboutPanel.add(aboutTitle, BorderLayout.NORTH);
        aboutPanel.add(scrollPane, BorderLayout.CENTER);
        
        jPanel5.removeAll();
        jPanel5.setLayout(new BorderLayout());
        jPanel5.add(aboutPanel);
        
        // ==================== FAQS PANEL ====================
        JPanel faqPanel = createBackgroundPanel("/Images/faq.jpg", jPanel7.getBackground());
        
        JLabel faqTitle = new JLabel("FREQUENTLY ASKED QUESTIONS", JLabel.CENTER);
        faqTitle.setFont(new Font("Segoe UI", Font.BOLD, titleFontSize));
        faqTitle.setForeground(new Color(102, 0, 0));
        faqTitle.setBorder(BorderFactory.createEmptyBorder(screenHeight/20, 10, screenHeight/40, 10));
        
        JPanel faqContent = new JPanel();
        faqContent.setLayout(new BoxLayout(faqContent, BoxLayout.Y_AXIS));
        faqContent.setBackground(new Color(255, 250, 240, 220));
        faqContent.setBorder(BorderFactory.createEmptyBorder(
            screenHeight/25, screenWidth/15, screenHeight/12, screenWidth/15));
        
        addFAQItem(faqContent, "Q: How do I apply for hostel accommodation?", 
            "A: Contact your college administration office for application forms and procedures.", contentFontSize);
        addFAQItem(faqContent, "Q: What is the fee structure?", 
            "A: Fees vary based on room type. Check the 'Fee Details' section after login.", contentFontSize);
        addFAQItem(faqContent, "Q: How can I make fee payments?", 
            "A: Payments can be made online through the portal or at the hostel office.", contentFontSize);
        addFAQItem(faqContent, "Q: What if I face issues with my room?", 
            "A: Submit a maintenance request through the student portal.", contentFontSize);
        addFAQItem(faqContent, "Q: How do I reset my password?", 
            "A: Contact the hostel administrator for password reset assistance.", contentFontSize);
        addFAQItem(faqContent, "Q: Are there any hostel rules I should know?", 
            "A: Yes, hostel rules are provided during admission and available in the student handbook.", contentFontSize);
        
        JScrollPane faqScrollPane = new JScrollPane(faqContent);
        faqScrollPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        
        faqPanel.setLayout(new BorderLayout());
        faqPanel.add(faqTitle, BorderLayout.NORTH);
        faqPanel.add(faqScrollPane, BorderLayout.CENTER);
        
        jPanel7.removeAll();
        jPanel7.setLayout(new BorderLayout());
        jPanel7.add(faqPanel);
        
        // ==================== CONTACT PANEL ====================
        jPanel6.removeAll();
        jPanel6.setLayout(new BorderLayout());
        
        // Create contact panel with background image
        JPanel contactPanel = new JPanel(new BorderLayout());
        contactPanel.setBackground(new Color(204, 204, 255));
        
        // Add background image
        JLabel backgroundLabel = new JLabel();
        try {
            ImageIcon bgImage = new ImageIcon(getClass().getResource("/Images/Screenshot 2026-01-15 223710.png"));
            // Scale the image to fit the screen
            Image scaledImage = bgImage.getImage().getScaledInstance(
                screenWidth,
                screenHeight,
                Image.SCALE_SMOOTH
            );
            backgroundLabel.setIcon(new ImageIcon(scaledImage));
        } catch (Exception e) {
            System.out.println("Contact background image not found");
        }
        backgroundLabel.setLayout(new BorderLayout());
        
        // Create contact content panel
        JPanel contactContent = new JPanel();
        contactContent.setOpaque(false); // Transparent to show background
        contactContent.setLayout(new BorderLayout());
        
        JLabel contactTitle = new JLabel("CONTACT DETAILS", JLabel.CENTER);
        contactTitle.setFont(new Font("Segoe UI", Font.BOLD, titleFontSize));
        contactTitle.setForeground(Color.WHITE);
        contactTitle.setBorder(BorderFactory.createEmptyBorder(screenHeight/20, 0, screenHeight/25, 0));
        
        // Main content panel with GridLayout
        JPanel mainContactPanel = new JPanel(new GridLayout(2, 2, 50, 50));
        mainContactPanel.setOpaque(false);
        mainContactPanel.setBorder(BorderFactory.createEmptyBorder(
            screenHeight/20, screenWidth/10, screenHeight/10, screenWidth/10));
        
        // Address Panel
        JPanel addressPanel = createContactSection("Address", 
            "Madhyapur Thimi Municipality,\nBhaktapur District,\nBagmati Zone, Nepal", featureFontSize);
        
        // Email Panel
        JPanel emailPanel = createContactSection("Email & Website", 
            "hostel.admin@org.np\nwww.hostelmanagement.edu.np", featureFontSize);
        
        // Phone Panel
        JPanel phonePanel = createContactSection("Contact Numbers", 
            "+977 9804297438 (Admin)\n+977 9841234567 (Office)\n+977 9812345678 (Emergency)", featureFontSize);
        
        // Opening Hours Panel with Table
        JPanel hoursPanel = createOpeningHoursPanel(screenWidth);
        
        mainContactPanel.add(addressPanel);
        mainContactPanel.add(emailPanel);
        mainContactPanel.add(phonePanel);
        mainContactPanel.add(hoursPanel);
        
        contactContent.add(contactTitle, BorderLayout.NORTH);
        contactContent.add(mainContactPanel, BorderLayout.CENTER);
        
        backgroundLabel.add(contactContent, BorderLayout.CENTER);
        contactPanel.add(backgroundLabel, BorderLayout.CENTER);
        
        jPanel6.setLayout(new BorderLayout());
        jPanel6.add(contactPanel, BorderLayout.CENTER);
        
        // Refresh all panels
        jPanel8.revalidate();
        jPanel8.repaint();
        jPanel5.revalidate();
        jPanel5.repaint();
        jPanel7.revalidate();
        jPanel7.repaint();
        jPanel6.revalidate();
        jPanel6.repaint();
        
        // Force layout update
        revalidate();
        repaint();
    }
    
    // Method to create opening hours panel with table
    private JPanel createOpeningHoursPanel(int screenWidth) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 255, 255, 220)); // Semi-transparent white
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 180)),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        
        JLabel titleLabel = new JLabel("Opening Hours", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 51, 51));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Create table data
        String[] columnNames = {"Day", "Opening Time", "Closing Time", "Notes"};
        Object[][] data = {
            {"Monday", "9:00 AM", "6:00 PM", ""},
            {"Tuesday", "9:00 AM", "6:00 PM", ""},
            {"Wednesday", "9:00 AM", "6:00 PM", ""},
            {"Thursday", "9:00 AM", "8:00 PM", "Extended hours"},
            {"Friday", "9:00 AM", "6:00 PM", ""},
            {"Saturday", "10:00 AM", "4:00 PM", ""},
            {"Sunday", "Closed", "Closed", "Except by appointment"}
        };
        
        // Create JTable
        JTable hoursTable = new JTable(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        // Style the table
        int tableFontSize = Math.max(14, screenWidth / 100);
        hoursTable.setFont(new Font("Segoe UI", Font.PLAIN, tableFontSize));
        hoursTable.setRowHeight(35);
        hoursTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, tableFontSize));
        hoursTable.getTableHeader().setBackground(new Color(0, 51, 51));
        hoursTable.getTableHeader().setForeground(Color.WHITE);
        hoursTable.setBackground(new Color(255, 255, 255, 240));
        hoursTable.setForeground(new Color(0, 51, 51));
        hoursTable.setGridColor(new Color(200, 200, 200));
        hoursTable.setShowGrid(true);
        
        // Set column widths based on screen size
        int colWidth = screenWidth / 20;
        hoursTable.getColumnModel().getColumn(0).setPreferredWidth(colWidth); // Day
        hoursTable.getColumnModel().getColumn(1).setPreferredWidth(colWidth);  // Opening
        hoursTable.getColumnModel().getColumn(2).setPreferredWidth(colWidth);  // Closing
        hoursTable.getColumnModel().getColumn(3).setPreferredWidth((int)(colWidth * 1.5)); // Notes
        
        // Put table in scroll pane
        JScrollPane scrollPane = new JScrollPane(hoursTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setPreferredSize(new Dimension(colWidth * 6, 250));
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    // Method to create a panel with background image capability
    private JPanel createBackgroundPanel(String imagePath, Color fallbackColor) {
        return new JPanel(new BorderLayout()) {
            private Image backgroundImage;
            
            {
                try {
                    // Try to load the image
                    ImageIcon icon = new ImageIcon(getClass().getResource(imagePath));
                    if (icon != null) {
                        // Scale image to screen size
                        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                        backgroundImage = icon.getImage().getScaledInstance(
                            screenSize.width,
                            screenSize.height,
                            Image.SCALE_SMOOTH
                        );
                    }
                } catch (Exception e) {
                    System.out.println("Image not found: " + imagePath);
                    backgroundImage = null;
                }
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    // Draw image scaled to panel size
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // Use fallback color if image not found
                    g.setColor(fallbackColor);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
    }
    
    private JPanel createFeaturePanel(String title, String description, int fontSize) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));
        
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        titleLabel.setForeground(new Color(0, 51, 51));
        
        JTextArea descArea = new JTextArea(description);
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, fontSize - 2));
        descArea.setBackground(Color.WHITE);
        descArea.setMargin(new Insets(15, 15, 15, 15));
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(descArea), BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createContactSection(String title, String content, int fontSize) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 255, 255, 220)); // Semi-transparent white
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 180)),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        titleLabel.setForeground(new Color(0, 51, 51));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JTextArea contentArea = new JTextArea(content);
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, fontSize - 2));
        contentArea.setBackground(new Color(255, 255, 255, 0)); // Transparent
        contentArea.setForeground(new Color(0, 51, 51));
        contentArea.setMargin(new Insets(15, 15, 15, 15));
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(contentArea), BorderLayout.CENTER);
        
        return panel;
    }
    
    private void addFAQItem(JPanel parent, String question, String answer, int fontSize) {
        JPanel faqItem = new JPanel(new BorderLayout());
        faqItem.setBackground(new Color(255, 250, 240, 240));
        faqItem.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel questionLabel = new JLabel(question);
        questionLabel.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        questionLabel.setForeground(new Color(102, 0, 0));
        
        JTextArea answerArea = new JTextArea(answer);
        answerArea.setEditable(false);
        answerArea.setLineWrap(true);
        answerArea.setWrapStyleWord(true);
        answerArea.setFont(new Font("Segoe UI", Font.PLAIN, fontSize - 2));
        answerArea.setBackground(new Color(255, 250, 240, 0));
        answerArea.setForeground(new Color(0, 51, 51));
        answerArea.setMargin(new Insets(15, 25, 15, 15));
        
        faqItem.add(questionLabel, BorderLayout.NORTH);
        faqItem.add(new JScrollPane(answerArea), BorderLayout.CENTER);
        
        parent.add(faqItem);
        parent.add(Box.createRigidArea(new Dimension(0, 25)));
    }
    
    
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(102, 0, 0));

        jButton1.setBackground(new java.awt.Color(0, 51, 51));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Student Login");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(0, 51, 51));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Admin Login");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Stencil", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Student Hostel Management System");

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/1-removebg-preview.png"))); // NOI18N

        jButton3.setBackground(new java.awt.Color(0, 51, 51));
        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Home");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setBackground(new java.awt.Color(0, 51, 51));
        jButton4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton4.setForeground(new java.awt.Color(255, 255, 255));
        jButton4.setText("About");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton5.setBackground(new java.awt.Color(0, 51, 51));
        jButton5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton5.setForeground(new java.awt.Color(255, 255, 255));
        jButton5.setText("Contact");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jButton6.setBackground(new java.awt.Color(0, 51, 51));
        jButton6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton6.setForeground(new java.awt.Color(255, 255, 255));
        jButton6.setText("FAQs");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(50, 50, 50)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 18, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addContainerGap())
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jButton3)
                                    .addComponent(jButton4)
                                    .addComponent(jButton5)
                                    .addComponent(jButton6)))))))
        );

        jPanel4.setLayout(new java.awt.CardLayout());

        jPanel8.setBackground(new java.awt.Color(255, 153, 153));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Welcome to Our Hostel !!");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(313, 313, 313)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(454, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addContainerGap(404, Short.MAX_VALUE))
        );

        jPanel4.add(jPanel8, "card5");

        jPanel7.setBackground(new java.awt.Color(204, 255, 204));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Frequently Asked Questions");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(312, 312, 312)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 241, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(417, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(386, Short.MAX_VALUE))
        );

        jPanel4.add(jPanel7, "card4");

        jPanel6.setBackground(new java.awt.Color(204, 204, 255));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("CONTACT DETAILS");
        jPanel6.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(331, 18, 141, -1));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Address");
        jPanel6.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(21, 56, 156, -1));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Contact Number");
        jPanel6.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(21, 289, -1, -1));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Email and Official Sites");
        jPanel6.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(21, 180, -1, -1));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Opening Hours");
        jPanel6.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 60, 179, 20));

        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });
        jPanel6.add(jTextField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 80, 411, 350));

        jTextField2.setText("hostel.admin@org.np");
        jTextField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField2ActionPerformed(evt);
            }
        });
        jPanel6.add(jTextField2, new org.netbeans.lib.awtextra.AbsoluteConstraints(21, 208, 226, 69));

        jTextField3.setText("+977 9804297438, ");
        jTextField3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField3ActionPerformed(evt);
            }
        });
        jPanel6.add(jTextField3, new org.netbeans.lib.awtextra.AbsoluteConstraints(21, 323, 226, 64));

        jTextField4.setText("Madhyapur Thimi Municipality, Bhaktapur District, Bagmati Zone, Nepal");
        jTextField4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField4ActionPerformed(evt);
            }
        });
        jPanel6.add(jTextField4, new org.netbeans.lib.awtextra.AbsoluteConstraints(21, 90, 226, 61));

        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/Screenshot 2026-01-15 223710.png"))); // NOI18N
        jPanel6.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 970, 430));

        jPanel4.add(jPanel6, "card3");

        jPanel5.setBackground(new java.awt.Color(255, 204, 204));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("About Student Hostel Management System");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(321, Short.MAX_VALUE)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 371, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(278, 278, 278))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(393, Short.MAX_VALUE))
        );

        jPanel4.add(jPanel5, "card2");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        Login loginForm = new Login();
        loginForm.setVisible(true);

    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
       JOptionPane.showMessageDialog(this,
        "Note: Student login requires admin registration first.\n" +
        "Ask admin to add you as a student, then login with:\n" +
        "Username: Your Full Name\n" +
        "Password: Your Student ID",
        "Student Login Information",
        JOptionPane.INFORMATION_MESSAGE);
    
        StudentLogin studentLogin = new StudentLogin();
        studentLogin.setVisible(true);

    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // Show Home panel
        cardLayout.show(jPanel4, "card5");
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
         // Show About panel
        cardLayout.show(jPanel4, "card2");
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // Show Contact panel
        cardLayout.show(jPanel4, "card3");
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
         // Show FAQs panel
        cardLayout.show(jPanel4, "card4");
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jTextField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField4ActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
     //initializeOpeningHours();
    }//GEN-LAST:event_jTextField1ActionPerformed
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

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new HomePage().setVisible(true);
            }
        });
    }
    
    
   
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    // End of variables declaration//GEN-END:variables
}
