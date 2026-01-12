/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.logging.Logger;

/**
 *
 * @author YourName
 */
public class HomePage extends javax.swing.JFrame {
    
    // Colors matching your original design
    private final Color HEADER_BG = new Color(102, 0, 0);      // Dark Red
    private final Color BUTTON_BG = new Color(0, 51, 51);      // Dark Green/Black
    private final Color BUTTON_TEXT = Color.WHITE;
    private final Color CONTENT_BG = new Color(240, 240, 240); // Light gray background
    private final Color CARD_BG = Color.WHITE;
    private final Color TEXT_COLOR = new Color(50, 50, 50);    // Dark gray for text
    private final Color ACCENT_COLOR = new Color(255, 153, 153); // Light red accent
    
    // CardLayout for switching content
    private CardLayout cardLayout;
    
    private static final Logger logger = Logger.getLogger(HomePage.class.getName());

    /**
     * Creates new form HomePage
     */
    public HomePage() {
        initComponents();
        customizeComponents();
        setupCardLayout();
        createContentPanels();
    }
  
    
    private void customizeComponents() {
        // Set window size and title
        setSize(1200, 700);
        setTitle("Student Hostel Management System");
        
        // Change panel colors for better visibility
        jPanel8.setBackground(CONTENT_BG);
        jPanel7.setBackground(CONTENT_BG);
        jPanel6.setBackground(CONTENT_BG);
        jPanel5.setBackground(CONTENT_BG);
        
        // Add hover effects to buttons (keep original colors but add effects)
        //addHoverEffects();
    }
   /** 
    private void addHoverEffects() {
        // Add hover effects to navigation buttons
        addButtonHoverEffect(jButton3);
        addButtonHoverEffect(jButton4);
        addButtonHoverEffect(jButton5);
        addButtonHoverEffect(jButton6);
        
        // Add hover effects to login buttons
        addButtonHoverEffect(jButton1);
        addButtonHoverEffect(jButton2);
    }
    */
    private void addButtonHoverEffect(JButton button) {
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(30, 80, 80)); // Slightly lighter on hover
                button.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 2));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(BUTTON_BG); // Original color
                button.setBorder(BorderFactory.createLineBorder(BUTTON_BG, 1));
            }
        });
    }
    
    private void setupCardLayout() {
        // Get the CardLayout from jPanel4
        cardLayout = (CardLayout) jPanel4.getLayout();
    }
    
    private void createContentPanels() {
        // Create content for each panel
        createHomeContent();
        createAboutContent();
        createContactContent();
        createFAQContent();
        
        // Show home content by default
        cardLayout.show(jPanel4, "card5"); // jPanel8 is home
        highlightActiveButton(jButton3);
    }
    
    private void createHomeContent() {
        jPanel8.removeAll();
        jPanel8.setLayout(new BorderLayout());
        
        // Main content panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(CONTENT_BG);
        
        // Welcome panel
        JPanel welcomePanel = new JPanel();
        welcomePanel.setLayout(new BorderLayout());
        welcomePanel.setBackground(HEADER_BG);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));
        
        JLabel welcomeLabel = new JLabel("Welcome to Student Hostel Management System", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeLabel.setForeground(Color.WHITE);
        welcomePanel.add(welcomeLabel, BorderLayout.CENTER);
        
        // Features panel
        JPanel featuresPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        featuresPanel.setBackground(CONTENT_BG);
        featuresPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        String[] features = {"Room Allocation", "Fee Management", "Complaint System", 
                            "Notice Board", "Student Records", "Digital Services"};
       String[] icons = {"🏠", "💰", "📋", "📢", "📊", "💻"};
        String[] descriptions = {
            "Automated room assignment using queue system",
            "Track fees and payment history online",
            "Submit and track complaints digitally",
            "Priority-based notice distribution",
            "Secure student data management",
            "24/7 accessible online services"
        };
        
        for (int i = 0; i < features.length; i++) {
            JPanel featureCard = createFeatureCard(icons[i], features[i], descriptions[i]);
            featuresPanel.add(featureCard);
        }
        
        // Statistics panel
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
        statsPanel.setBackground(CARD_BG);
        statsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 1, 0, HEADER_BG),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        String[] stats = {"500+", "150+", "95%", "24/7"};
        String[] statLabels = {"Students", "Rooms", "Satisfaction", "Support"};
        
        for (int i = 0; i < stats.length; i++) {
            JPanel statCard = new JPanel(new BorderLayout());
            statCard.setBackground(CARD_BG);
            statCard.setPreferredSize(new Dimension(150, 80));
            
            JLabel statValue = new JLabel(stats[i], SwingConstants.CENTER);
            statValue.setFont(new Font("Segoe UI", Font.BOLD, 32));
            statValue.setForeground(HEADER_BG);
            
            JLabel statText = new JLabel(statLabels[i], SwingConstants.CENTER);
            statText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            statText.setForeground(TEXT_COLOR);
            
            statCard.add(statValue, BorderLayout.CENTER);
            statCard.add(statText, BorderLayout.SOUTH);
            
            statsPanel.add(statCard);
        }
        
        // Add all panels to main panel
        mainPanel.add(welcomePanel);
        mainPanel.add(featuresPanel);
        mainPanel.add(statsPanel);
        
        // Add scroll pane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        
        jPanel8.add(scrollPane, BorderLayout.CENTER);
        jPanel8.revalidate();
        jPanel8.repaint();
    }
    
    private JPanel createFeatureCard(String icon, String title, String description) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(HEADER_BG, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 36));
        iconLabel.setForeground(HEADER_BG);
        
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(HEADER_BG);
        
        JLabel descLabel = new JLabel("<html><center>" + description + "</center></html>", SwingConstants.CENTER);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(TEXT_COLOR);
        
        card.add(iconLabel, BorderLayout.NORTH);
        card.add(titleLabel, BorderLayout.CENTER);
        card.add(descLabel, BorderLayout.SOUTH);
        
        // Add hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(new Color(250, 250, 250));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_COLOR, 2),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(CARD_BG);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(HEADER_BG, 1),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
        });
        
        return card;
    }
    
    private void createAboutContent() {
        jPanel5.removeAll();
        jPanel5.setLayout(new BorderLayout());
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(CARD_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        
        // Title
        JLabel titleLabel = new JLabel("About Student Hostel Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(HEADER_BG);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Description
        JTextArea aboutText = new JTextArea();
        aboutText.setText("The Student Hostel Management System is a comprehensive digital platform designed " +
                        "to revolutionize hostel administration in educational institutions. Our system replaces " +
                        "traditional paper-based methods with an efficient, automated solution that handles all " +
                        "aspects of hostel management.\n\n" +
                        "Key Features:\n" +
                        "• Automated room allocation using queue-based system\n" +
                        "• Real-time student record management\n" +
                        "• Digital complaint submission and tracking\n" +
                        "• Online fee payment and tracking\n" +
                        "• Priority-based notice distribution\n" +
                        "• Secure role-based access control\n\n");
        aboutText.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        aboutText.setEditable(false);
        aboutText.setLineWrap(true);
        aboutText.setWrapStyleWord(true);
        aboutText.setBackground(CARD_BG);
        aboutText.setForeground(TEXT_COLOR);
        
        JScrollPane scrollPane = new JScrollPane(aboutText);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(scrollPane);
        
        jPanel5.add(contentPanel, BorderLayout.CENTER);
        jPanel5.revalidate();
        jPanel5.repaint();
    }
    
    private void createContactContent() {
        jPanel6.removeAll();
        jPanel6.setLayout(new BorderLayout());
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(CARD_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        
        // Title
        JLabel titleLabel = new JLabel("Contact Information", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(HEADER_BG);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Contact cards panel
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsPanel.setBackground(CARD_BG);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));
        
        String[][] contactInfo = {
            {"📍", "Address", "Islington College\nHostel Administration Office\nkathmandu, Nepal"},
            {"📞", "Phone", "+977 9804297438\n+977 9767998335"},
            {"✉️", "Email", "hostel.admin@chrisbian.ac.np\nsupport.hostel@chrisbian0.ac.np"},
            {"🕒", "Office Hours", "Monday - Friday: 9:00 AM - 5:00 PM\nSaturday: 10:00 AM - 2:00 PM"}
        };
        
        for (String[] info : contactInfo) {
            JPanel contactCard = createContactCard(info[0], info[1], info[2]);
            cardsPanel.add(contactCard);
        }
        
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(cardsPanel);
        
        jPanel6.add(contentPanel, BorderLayout.CENTER);
        jPanel6.revalidate();
        jPanel6.repaint();
    }
    
    private JPanel createContactCard(String icon, String title, String details) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(HEADER_BG, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        iconLabel.setForeground(HEADER_BG);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(HEADER_BG);
        
        JTextArea detailsArea = new JTextArea(details);
        detailsArea.setEditable(false);
        detailsArea.setBackground(CARD_BG);
        detailsArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setForeground(TEXT_COLOR);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(CARD_BG);
        topPanel.add(iconLabel, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        
        card.add(topPanel, BorderLayout.NORTH);
        card.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        
        // Add hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(new Color(250, 250, 250));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_COLOR, 2),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(CARD_BG);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(HEADER_BG, 1),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
        });
        
        return card;
    }
    
    private void createFAQContent() {
        jPanel7.removeAll();
        jPanel7.setLayout(new BorderLayout());
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(CARD_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        
        // Title
        JLabel titleLabel = new JLabel("Frequently Asked Questions", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(HEADER_BG);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // FAQ items panel
        JPanel faqPanel = new JPanel();
        faqPanel.setLayout(new BoxLayout(faqPanel, BoxLayout.Y_AXIS));
        faqPanel.setBackground(CARD_BG);
        
        String[][] faqs = {
            {"How do I register as a student?", 
             "Click on 'Student Login' button, then select 'Register'. Fill in your details including name, email, and password. You'll receive a confirmation email to activate your account."},
            {"How are rooms allocated?", 
             "Rooms are allocated using a first-come-first-served queue system. Once you complete registration and fee payment, you'll be placed in the queue for room assignment."},
            {"Can I change my room after allocation?", 
             "Room changes are subject to availability. You can submit a room change request through your dashboard, which will be reviewed by the hostel administration."},
            {"How do I pay my hostel fees?", 
             "Fees can be paid online through your student dashboard. We accept various payment methods including credit/debit cards and bank transfers."},
            {"What should I do if I have a complaint?", 
             "Use the complaint submission feature in your dashboard. Complaints are prioritized based on urgency and will be addressed by the administration."}
        };
        
        for (String[] faq : faqs) {
            FAQItem item = new FAQItem(faq[0], faq[1]);
            faqPanel.add(item);
            faqPanel.add(Box.createVerticalStrut(10));
        }
        
        JScrollPane scrollPane = new JScrollPane(faqPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(scrollPane);
        
        jPanel7.add(contentPanel, BorderLayout.CENTER);
        jPanel7.revalidate();
        jPanel7.repaint();
    }
    
    // Inner class for FAQ items - ADD THIS CLASS
    private class FAQItem extends JPanel {
        private JLabel questionLabel;
        private JTextArea answerArea;
        private boolean isExpanded = false;
        
        public FAQItem(String question, String answer) {
            setLayout(new BorderLayout());
            setBackground(CARD_BG);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HEADER_BG, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            
            // Question panel with toggle button
            JPanel questionPanel = new JPanel(new BorderLayout());
            questionPanel.setBackground(CARD_BG);
            
            questionLabel = new JLabel(question);
            questionLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            questionLabel.setForeground(HEADER_BG);
            
            JLabel toggleLabel = new JLabel("▶");
            toggleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            toggleLabel.setForeground(HEADER_BG);
            
            questionPanel.add(questionLabel, BorderLayout.CENTER);
            questionPanel.add(toggleLabel, BorderLayout.EAST);
            
            // Answer area (initially hidden)
            answerArea = new JTextArea(answer);
            answerArea.setEditable(false);
            answerArea.setLineWrap(true);
            answerArea.setWrapStyleWord(true);
            answerArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            answerArea.setBackground(CARD_BG);
            answerArea.setForeground(TEXT_COLOR);
            answerArea.setVisible(false);
            
            JScrollPane answerScroll = new JScrollPane(answerArea);
            answerScroll.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
            answerScroll.setVisible(false);
            
            add(questionPanel, BorderLayout.NORTH);
            add(answerScroll, BorderLayout.CENTER);
            
            // Add click listener to toggle answer visibility
            questionPanel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    isExpanded = !isExpanded;
                    answerScroll.setVisible(isExpanded);
                    answerArea.setVisible(isExpanded);
                    toggleLabel.setText(isExpanded ? "▼" : "▶");
                    
                    if (isExpanded) {
                        setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(ACCENT_COLOR, 2),
                            BorderFactory.createEmptyBorder(15, 15, 15, 15)
                        ));
                    } else {
                        setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(HEADER_BG, 1),
                            BorderFactory.createEmptyBorder(15, 15, 15, 15)
                        ));
                    }
                    
                    revalidate();
                    repaint();
                }
            });
            
            // Add hover effect
            questionPanel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    questionPanel.setBackground(new Color(245, 245, 245));
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    questionPanel.setBackground(CARD_BG);
                }
            });
        }
    }
    
    private void highlightActiveButton(JButton activeButton) {
        // Reset all navigation buttons to original color
        jButton3.setBackground(BUTTON_BG);
        jButton4.setBackground(BUTTON_BG);
        jButton5.setBackground(BUTTON_BG);
        jButton6.setBackground(BUTTON_BG);
        
        // Highlight active button with accent color
        activeButton.setBackground(ACCENT_COLOR);
        activeButton.setForeground(Color.BLACK);
    }
    
                                           



   
    @SuppressWarnings("unchecked")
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
        jPanel7 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();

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

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 968, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 390, Short.MAX_VALUE)
        );

        jPanel4.add(jPanel8, "card5");

        jPanel7.setBackground(new java.awt.Color(204, 255, 204));

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 968, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 390, Short.MAX_VALUE)
        );

        jPanel4.add(jPanel7, "card4");

        jPanel6.setBackground(new java.awt.Color(204, 204, 255));

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 968, Short.MAX_VALUE)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 390, Short.MAX_VALUE)
        );

        jPanel4.add(jPanel6, "card3");

        jPanel5.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 968, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 390, Short.MAX_VALUE)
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
        //this.dispose();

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
        // TODO add your handling code here:
        cardLayout.show(jPanel4, "card5");
        highlightActiveButton(jButton3);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        cardLayout.show(jPanel4, "card2");
        highlightActiveButton(jButton4);
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // TODO add your handling code here:
        cardLayout.show(jPanel4, "card3");
        highlightActiveButton(jButton5);
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        // TODO add your handling code here:
       cardLayout.show(jPanel4, "card4");
        highlightActiveButton(jButton6);
    }//GEN-LAST:event_jButton6ActionPerformed

   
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
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        /* Create and display the form */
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
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    // End of variables declaration//GEN-END:variables
}
