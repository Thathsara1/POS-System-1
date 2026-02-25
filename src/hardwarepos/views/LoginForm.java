package hardwarepos.views;

import hardwarepos.db.DbConnection;
import java.sql.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.border.*;
import java.io.*;

public class LoginForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnCancel;
    private JCheckBox chkShowPassword;
    private Color primaryColor = new Color(41, 128, 185); // Blue
    private Color successColor = new Color(46, 204, 113); // Green
    private Color dangerColor = new Color(192, 57, 43); // Red
    private Color darkColor = new Color(44, 62, 80); // Dark Blue
    private Color lightColor = new Color(236, 240, 241); // Light Gray
    private Color backgroundColor = new Color(52, 73, 94); // Darker Blue
    
    public LoginForm() {
        initComponents();
        
        //========SET TASKBAR ICON HERE============
        setApplicationIcon();
    }
    
    /**
     * Set the application icon for taskbar and window - Java 8 compatible
     */
    private void setApplicationIcon() {
        try {
            Image icon = null;
            
            // Try to load from various locations
            String[] paths = {
                "pos_icon.png",
                "/pos_icon.png",
                "/icons/pos_icon.png", 
                "/images/pos_icon.png"
            };
            
            for (String path : paths) {
                java.net.URL iconURL = getClass().getResource(path);
                if (iconURL != null) {
                    icon = new ImageIcon(iconURL).getImage();
                    System.out.println("Icon loaded from: " + path);
                    break;
                }
            }
            
            // Also try from file system
            if (icon == null) {
                File iconFile = new File("pos_icon.png");
                if (iconFile.exists()) {
                    icon = new ImageIcon(iconFile.getAbsolutePath()).getImage();
                    System.out.println("Icon loaded from file: pos_icon.png");
                }
            }
            
            // Set icon if found, otherwise create default
            if (icon != null) {
                setIconImage(icon);
            } else {
                createDefaultIcon();
                System.out.println("Default icon created for LoginForm");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            createDefaultIcon(); // Fallback to default
        }
    }
    
    /**
     * Create a default icon programmatically (matching the logo design)
     */
    private void createDefaultIcon() {
        int size = 64;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        
        // Enable anti-aliasing
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw circle with gradient (matching the logo panel)
        GradientPaint gradient = new GradientPaint(0, 0, primaryColor, size, size, primaryColor.darker());
        g2.setPaint(gradient);
        g2.fillOval(5, 5, size-10, size-10);
        
        // Draw border
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(5, 5, size-10, size-10);
        
        // Draw HARDWARE text
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();
        String text1 = "HARDWARE";
        int x1 = (size - fm.stringWidth(text1)) / 2;
        int y1 = 25;
        g2.drawString(text1, x1, y1);
        
        // Draw POS text
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        fm = g2.getFontMetrics();
        String text2 = "POS";
        int x2 = (size - fm.stringWidth(text2)) / 2;
        int y2 = 45;
        g2.drawString(text2, x2, y2);
        
        g2.dispose();
        
        setIconImage(image);
    }
    
    private void initComponents() {
        setTitle("Hardware POS - Login");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Main panel with solid background color
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(backgroundColor);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Logo Panel
        JPanel logoPanel = createLogoPanel();
        mainPanel.add(logoPanel, gbc);
        
        // Welcome Label
        JLabel lblWelcome = new JLabel("Welcome Back!");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(lblWelcome, gbc);
        
        JLabel lblSubtitle = new JLabel("Please sign in to continue");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(lightColor);
        lblSubtitle.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(lblSubtitle, gbc);
        
        // Add some vertical space
        mainPanel.add(Box.createVerticalStrut(20), gbc);
        
        // Username Field
        JPanel usernamePanel = new JPanel(new BorderLayout(5, 5));
        usernamePanel.setBackground(backgroundColor);
        
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(Color.WHITE);
        
        txtUsername = createModernTextField();
        
        usernamePanel.add(lblUser, BorderLayout.NORTH);
        usernamePanel.add(txtUsername, BorderLayout.CENTER);
        mainPanel.add(usernamePanel, gbc);
        
        // Password Field
        JPanel passwordPanel = new JPanel(new BorderLayout(5, 5));
        passwordPanel.setBackground(backgroundColor);
        
        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPassword.setForeground(Color.WHITE);
        
        txtPassword = createModernPasswordField();
        
        passwordPanel.add(lblPassword, BorderLayout.NORTH);
        passwordPanel.add(txtPassword, BorderLayout.CENTER);
        mainPanel.add(passwordPanel, gbc);
        
        // Show Password Checkbox
        JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        optionsPanel.setBackground(backgroundColor);
        
        chkShowPassword = new JCheckBox("Show Password");
        chkShowPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkShowPassword.setForeground(Color.WHITE);
        chkShowPassword.setBackground(backgroundColor);
        chkShowPassword.setFocusPainted(false);
        chkShowPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkShowPassword.addActionListener(e -> {
            if (chkShowPassword.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar('•');
            }
        });
        
        optionsPanel.add(chkShowPassword);
        mainPanel.add(optionsPanel, gbc);
        
        // Add some vertical space
        mainPanel.add(Box.createVerticalStrut(10), gbc);
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBackground(backgroundColor);
        
        btnLogin = createModernButton("SIGN IN", primaryColor, 0, 40);
        btnLogin.addActionListener(e -> login());
        
        btnCancel = createModernButton("CANCEL", dangerColor, 0, 40);
        btnCancel.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to exit?", 
                "Exit", 
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnCancel);
        mainPanel.add(buttonPanel, gbc);
        
        // Forgot Password Link
        JLabel lblForgotPassword = new JLabel("Forgot Password?");
        lblForgotPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblForgotPassword.setForeground(lightColor);
        lblForgotPassword.setHorizontalAlignment(SwingConstants.CENTER);
        lblForgotPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblForgotPassword.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(LoginForm.this, 
                    "Please contact your administrator to reset your password.", 
                    "Forgot Password", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
            public void mouseEntered(MouseEvent e) {
                lblForgotPassword.setForeground(Color.WHITE);
            }
            
            public void mouseExited(MouseEvent e) {
                lblForgotPassword.setForeground(lightColor);
            }
        });
        mainPanel.add(lblForgotPassword, gbc);
        
        add(mainPanel);
        
        // Enter key press triggers login
        txtPassword.addActionListener(e -> login());
        
        // Set default button
        getRootPane().setDefaultButton(btnLogin);
        
        // Focus on username field
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                txtUsername.requestFocus();
            }
        });
    }
    
    /**
     * Create modern styled text field
     */
    private JTextField createModernTextField() {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(300, 40));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(Color.BLACK);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(lightColor, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }
    
    /**
     * Create modern styled password field
     */
    private JPasswordField createModernPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setPreferredSize(new Dimension(300, 40));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(Color.BLACK);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(lightColor, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }
    
    /**
     * ENHANCED BUTTON CREATION METHOD - Same as POSInterface
     */
    private JButton createModernButton(String text, Color bgColor, int width, int height) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Set color based on button state
                if (getModel().isPressed()) {
                    g2.setColor(bgColor.darker().darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bgColor.darker());
                } else {
                    g2.setColor(bgColor);
                }
                
                // Fill button background with rounded corners
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                
                // Paint text
                super.paintComponent(g);
            }
            
            @Override
            protected void paintBorder(Graphics g) {
                // No border - we handle painting in paintComponent
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false); // This is key - prevents default painting
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if (width > 0 && height > 0) {
            button.setPreferredSize(new Dimension(width, height));
        }
        
        return button;
    }
    
    private JPanel createLogoPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                // Draw circle with gradient
                GradientPaint gradient = new GradientPaint(0, 0, primaryColor, 80, 80, primaryColor.darker());
                g2d.setPaint(gradient);
                g2d.fillOval(0, 0, 80, 80);
                
                // Draw border
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(0, 0, 80, 80);
                
                // Draw HARDWARE text
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2d.getFontMetrics();
                String text1 = "HARDWARE";
                int x1 = (80 - fm.stringWidth(text1)) / 2;
                int y1 = 35;
                g2d.drawString(text1, x1, y1);
                
                // Draw POS text
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
                fm = g2d.getFontMetrics();
                String text2 = "POS";
                int x2 = (80 - fm.stringWidth(text2)) / 2;
                int y2 = 55;
                g2d.drawString(text2, x2, y2);
            }
        };
        panel.setPreferredSize(new Dimension(80, 80));
        panel.setBackground(backgroundColor);
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add click effect to logo
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Pulse effect
                new Thread(() -> {
                    try {
                        for (int i = 0; i < 3; i++) {
                            panel.repaint();
                            Thread.sleep(50);
                        }
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                    }
                }).start();
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
        });
        
        return panel;
    }
    
    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        
        if (username.isEmpty()) {
            showError("Please enter username");
            txtUsername.requestFocus();
            return;
        }
        
        if (password.isEmpty()) {
            showError("Please enter password");
            txtPassword.requestFocus();
            return;
        }
        
        // Disable login button
        btnLogin.setEnabled(false);
        btnLogin.setText("SIGNING IN...");
        
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            private String role;
            private int userId;
            private String fullName;
            
            @Override
            protected Boolean doInBackground() {
                Connection conn = null;
                PreparedStatement pstmt = null;
                ResultSet rs = null;
                
                try {
                    conn = DbConnection.getConnection();
                    
                    String sql = "SELECT user_id, username, full_name, role FROM users " +
                                "WHERE username = ? AND password = MD5(?)";
                    
                    pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, username);
                    pstmt.setString(2, password);
                    
                    rs = pstmt.executeQuery();
                    
                    if (rs.next()) {
                        userId = rs.getInt("user_id");
                        fullName = rs.getString("full_name");
                        role = rs.getString("role");
                        return true;
                    }
                    
                } catch (SQLException e) {
                    e.printStackTrace();
                } finally {
                    DbConnection.closeResources(conn, pstmt, rs);
                }
                
                return false;
            }
            
            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(LoginForm.this, 
                            "Welcome " + fullName + "!", 
                            "Login Successful", 
                            JOptionPane.INFORMATION_MESSAGE);
                        
                        if (role != null && role.equalsIgnoreCase("admin")) {
                            new AdminDashboard(userId, fullName).setVisible(true);
                        } else {
                            new POSInterface(userId, fullName).setVisible(true);
                        }
                        
                        dispose();
                    } else {
                        showError("Invalid username or password");
                        txtPassword.setText("");
                        txtPassword.requestFocus();
                    }
                } catch (Exception e) {
                    showError("Login error: " + e.getMessage());
                } finally {
                    btnLogin.setEnabled(true);
                    btnLogin.setText("SIGN IN");
                }
            }
        };
        
        worker.execute();
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, 
            message, 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                
                // Set custom UI properties for better look
                UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
                UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 12));
                UIManager.put("CheckBox.font", new Font("Segoe UI", Font.PLAIN, 12));
                
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LoginForm().setVisible(true);
        });
    }
}