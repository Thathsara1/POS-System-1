package hardwarepos.views;

import hardwarepos.db.DbConnection;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.border.*;

public class UserManagementPanel extends JPanel {
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JTextField txtUsername, txtFullName, txtSearch;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnRefresh;
    private JLabel lblTotalUsers;
    
    // Modern color palette matching POSInterface
    private Color primaryColor = new Color(79, 70, 229); // Indigo
    private Color successColor = new Color(16, 185, 129); // Emerald
    private Color dangerColor = new Color(239, 68, 68); // Red
    private Color warningColor = new Color(245, 158, 11); // Amber
    private Color darkColor = new Color(31, 41, 55); // Gray 800
    private Color lightBgColor = new Color(249, 250, 251); // Gray 50
    private Color panelBgColor = Color.WHITE;
    private Color borderColor = new Color(229, 231, 235); // Gray 200
    private Color textPrimary = new Color(17, 24, 39); // Gray 900
    private Color textSecondary = new Color(107, 114, 128); // Gray 500
    
    // Fonts
    private Font headingFont = new Font("Segoe UI", Font.BOLD, 18);
    private Font subHeadingFont = new Font("Segoe UI", Font.BOLD, 14);
    private Font regularFont = new Font("Segoe UI", Font.PLAIN, 13);
    private Font smallFont = new Font("Segoe UI", Font.PLAIN, 12);
    private Font boldFont = new Font("Segoe UI", Font.BOLD, 13);
    
    public UserManagementPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(lightBgColor);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        loadUsers();
    }
    
    private void initComponents() {
        // Top Toolbar
        JPanel toolbarPanel = createToolbar();
        
        // Center Panel - Table
        JPanel tablePanel = createTablePanel();
        
        // Bottom Panel - Form
        JPanel formPanel = createFormPanel();
        
        // Add panels
        add(toolbarPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(formPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(15, 0));
        toolbar.setBackground(panelBgColor);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        // Left side - Title and total users
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setBackground(panelBgColor);
        
        JLabel lblTitleIcon = new JLabel("👥");
        lblTitleIcon.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        leftPanel.add(lblTitleIcon);
        
        JLabel lblTitle = new JLabel("USER MANAGEMENT");
        lblTitle.setFont(headingFont);
        lblTitle.setForeground(primaryColor);
        leftPanel.add(lblTitle);
        
        lblTotalUsers = new JLabel("Total: 0");
        lblTotalUsers.setFont(boldFont);
        lblTotalUsers.setForeground(textSecondary);
        lblTotalUsers.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        leftPanel.add(lblTotalUsers);
        
        // Right side - Search
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        searchPanel.setBackground(panelBgColor);
        
        JLabel lblSearchIcon = new JLabel("🔍");
        lblSearchIcon.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchPanel.add(lblSearchIcon);
        
        txtSearch = new JTextField(15);
        txtSearch.setPreferredSize(new Dimension(200, 38));
        txtSearch.setFont(regularFont);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        txtSearch.putClientProperty("JTextField.placeholderText", "Search users...");
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                searchUsers();
            }
        });
        searchPanel.add(txtSearch);
        
        btnSearch = createModernButton("Search", primaryColor, 80, 38);
        btnSearch.addActionListener(e -> searchUsers());
        searchPanel.add(btnSearch);
        
        btnRefresh = createModernButton("⟲", darkColor, 50, 38);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnRefresh.addActionListener(e -> {
            loadUsers();
            clearForm();
            txtSearch.setText("");
        });
        searchPanel.add(btnRefresh);
        
        toolbar.add(leftPanel, BorderLayout.WEST);
        toolbar.add(searchPanel, BorderLayout.EAST);
        
        return toolbar;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(panelBgColor);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titlePanel.setBackground(panelBgColor);
        
        JLabel lblTitleIcon = new JLabel("📋");
        lblTitleIcon.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        titlePanel.add(lblTitleIcon);
        
        JLabel lblTitle = new JLabel("SYSTEM USERS");
        lblTitle.setFont(subHeadingFont);
        lblTitle.setForeground(primaryColor);
        titlePanel.add(lblTitle);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        
        // Create table with modern styling
        String[] columns = {"ID", "Username", "Full Name", "Role", "Created Date"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                return String.class;
            }
        };
        
        userTable = new JTable(tableModel);
        userTable.setFont(regularFont);
        userTable.setRowHeight(40);
        userTable.setShowGrid(false);
        userTable.setIntercellSpacing(new Dimension(0, 0));
        userTable.setFillsViewportHeight(true);
        userTable.setAutoCreateRowSorter(true);
        userTable.setSelectionBackground(new Color(238, 242, 255)); // Light indigo
        userTable.setSelectionForeground(textPrimary);
        
        // Table header styling
        JTableHeader header = userTable.getTableHeader();
        header.setFont(boldFont);
        header.setBackground(new Color(243, 244, 246));
        header.setForeground(textPrimary);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, primaryColor));
        
        // Set column widths
        userTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        userTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        userTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        userTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        userTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        
        // Center align ID and Role columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        userTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        userTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        
        // Role column with color coding
        userTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                
                if (!isSelected && value != null) {
                    String role = value.toString();
                    if (role.equalsIgnoreCase("admin")) {
                        setForeground(primaryColor);
                        setFont(boldFont);
                        setText("👑 " + role);
                    } else {
                        setForeground(textSecondary);
                        setText("👤 " + role);
                    }
                }
                return c;
            }
        });
        
        // Selection listener
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedUser();
            }
        });
        
        // Double click to edit
        userTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    loadSelectedUser();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(panelBgColor);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, borderColor),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Title with icon
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titlePanel.setBackground(panelBgColor);
        
        JLabel lblFormIcon = new JLabel("✏️");
        lblFormIcon.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        titlePanel.add(lblFormIcon);
        
        JLabel lblFormTitle = new JLabel("USER DETAILS");
        lblFormTitle.setFont(subHeadingFont);
        lblFormTitle.setForeground(primaryColor);
        titlePanel.add(lblFormTitle);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        
        // Form fields panel
        JPanel formFields = new JPanel(new GridBagLayout());
        formFields.setBackground(panelBgColor);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Row 1: Username and Password
        gbc.gridy = 0;
        
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        JLabel lblUsername = new JLabel("Username:*");
        lblUsername.setFont(boldFont);
        lblUsername.setForeground(textPrimary);
        formFields.add(lblUsername, gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        txtUsername = createStyledTextField();
        formFields.add(txtUsername, gbc);
        
        gbc.gridx = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(boldFont);
        lblPassword.setForeground(textPrimary);
        formFields.add(lblPassword, gbc);
        
        gbc.gridx = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        txtPassword = createStyledPasswordField();
        formFields.add(txtPassword, gbc);
        
        // Row 2: Full Name and Role
        gbc.gridy = 1;
        
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        JLabel lblFullName = new JLabel("Full Name:");
        lblFullName.setFont(boldFont);
        lblFullName.setForeground(textPrimary);
        formFields.add(lblFullName, gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        txtFullName = createStyledTextField();
        formFields.add(txtFullName, gbc);
        
        gbc.gridx = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        JLabel lblRole = new JLabel("Role:*");
        lblRole.setFont(boldFont);
        lblRole.setForeground(textPrimary);
        formFields.add(lblRole, gbc);
        
        gbc.gridx = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        cmbRole = new JComboBox<>(new String[]{"admin", "cashier"});
        cmbRole.setFont(regularFont);
        cmbRole.setBackground(Color.WHITE);
        cmbRole.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        cmbRole.setPreferredSize(new Dimension(150, 38));
        formFields.add(cmbRole, gbc);
        
        panel.add(formFields, BorderLayout.CENTER);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(panelBgColor);
        
        btnAdd = createModernButton("➕ ADD USER", successColor, 120, 40);
        btnAdd.addActionListener(e -> addUser());
        buttonPanel.add(btnAdd);
        
        btnUpdate = createModernButton("✏️ UPDATE", primaryColor, 120, 40);
        btnUpdate.addActionListener(e -> updateUser());
        buttonPanel.add(btnUpdate);
        
        btnDelete = createModernButton("🗑️ DELETE", dangerColor, 120, 40);
        btnDelete.addActionListener(e -> deleteUser());
        buttonPanel.add(btnDelete);
        
        btnClear = createModernButton("🔄 CLEAR", darkColor, 120, 40);
        btnClear.addActionListener(e -> clearForm());
        buttonPanel.add(btnClear);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField(15);
        field.setFont(regularFont);
        field.setPreferredSize(new Dimension(150, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }
    
    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(15);
        field.setFont(regularFont);
        field.setPreferredSize(new Dimension(150, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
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
        
        button.setFont(boldFont);
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(width, height));
        
        return button;
    }
    
    private void loadUsers() {
        tableModel.setRowCount(0);
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT user_id, username, full_name, role, created_at FROM users ORDER BY user_id DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("full_name") != null ? rs.getString("full_name") : "-",
                    rs.getString("role"),
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(rs.getTimestamp("created_at"))
                };
                tableModel.addRow(row);
            }
            
            // Update total users count
            lblTotalUsers.setText("Total: " + tableModel.getRowCount());
            
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Error loading users: " + e.getMessage());
        }
    }
    
    private void addUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String fullName = txtFullName.getText().trim();
        String role = (String) cmbRole.getSelectedItem();
        
        if (username.isEmpty()) {
            showFieldError("Username", txtUsername);
            return;
        }
        
        if (password.isEmpty()) {
            showFieldError("Password", txtPassword);
            return;
        }
        
        btnAdd.setEnabled(false);
        btnAdd.setText("⏳ ADDING...");
        
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                try (Connection conn = DbConnection.getConnection()) {
                    String sql = "INSERT INTO users (username, password, full_name, role, created_at) " +
                                "VALUES (?, MD5(?), ?, ?, NOW())";
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, username);
                    pstmt.setString(2, password);
                    pstmt.setString(3, fullName.isEmpty() ? null : fullName);
                    pstmt.setString(4, role);
                    pstmt.executeUpdate();
                    return true;
                } catch (SQLException e) {
                    if (e.getErrorCode() == 1062) {
                        SwingUtilities.invokeLater(() -> 
                            showError("Username already exists!")
                        );
                    } else {
                        e.printStackTrace();
                        SwingUtilities.invokeLater(() -> 
                            showError("Error adding user: " + e.getMessage())
                        );
                    }
                    return false;
                }
            }
            
            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(UserManagementPanel.this, 
                            "<html><b>✅ User added successfully!</b></html>", 
                            "Success", 
                            JOptionPane.INFORMATION_MESSAGE);
                        loadUsers();
                        clearForm();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    btnAdd.setEnabled(true);
                    btnAdd.setText("➕ ADD USER");
                }
            }
        };
        
        worker.execute();
    }
    
    private void updateUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Please select a user to update!");
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String fullName = txtFullName.getText().trim();
        String role = (String) cmbRole.getSelectedItem();
        
        if (username.isEmpty()) {
            showFieldError("Username", txtUsername);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "<html><b>Are you sure you want to update this user?</b></html>", 
            "Confirm Update", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DbConnection.getConnection()) {
                String sql;
                PreparedStatement pstmt;
                
                if (password.isEmpty()) {
                    sql = "UPDATE users SET username = ?, full_name = ?, role = ? WHERE user_id = ?";
                    pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, username);
                    pstmt.setString(2, fullName.isEmpty() ? null : fullName);
                    pstmt.setString(3, role);
                    pstmt.setInt(4, userId);
                } else {
                    sql = "UPDATE users SET username = ?, password = MD5(?), full_name = ?, role = ? WHERE user_id = ?";
                    pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, username);
                    pstmt.setString(2, password);
                    pstmt.setString(3, fullName.isEmpty() ? null : fullName);
                    pstmt.setString(4, role);
                    pstmt.setInt(5, userId);
                }
                
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this, 
                    "<html><b>✅ User updated successfully!</b></html>", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadUsers();
                clearForm();
            } catch (SQLException e) {
                e.printStackTrace();
                showError("Error updating user: " + e.getMessage());
            }
        }
    }
    
    private void deleteUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Please select a user to delete!");
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String username = tableModel.getValueAt(selectedRow, 1).toString();
        
        if (username.equals("admin")) {
            showError("Cannot delete admin user!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            String.format(
                "<html><b>⚠️ Delete User</b><br><br>" +
                "Are you sure you want to delete user <b style='color: #EF4444;'>'%s'</b>?<br>" +
                "This action cannot be undone!</html>", 
                username), 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DbConnection.getConnection()) {
                String sql = "DELETE FROM users WHERE user_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, userId);
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this, 
                    "<html><b>✅ User deleted successfully!</b></html>", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadUsers();
                clearForm();
            } catch (SQLException e) {
                e.printStackTrace();
                showError("Error deleting user: " + e.getMessage());
            }
        }
    }
    
    private void loadSelectedUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow >= 0) {
            txtUsername.setText(tableModel.getValueAt(selectedRow, 1).toString());
            
            String fullName = tableModel.getValueAt(selectedRow, 2).toString();
            txtFullName.setText(fullName.equals("-") ? "" : fullName);
            
            String role = tableModel.getValueAt(selectedRow, 3).toString();
            cmbRole.setSelectedItem(role);
            
            txtPassword.setText("");
            
            // Disable username editing for admin user
            String username = tableModel.getValueAt(selectedRow, 1).toString();
            if (username.equals("admin")) {
                txtUsername.setEnabled(false);
                btnDelete.setEnabled(false);
            } else {
                txtUsername.setEnabled(true);
                btnDelete.setEnabled(true);
            }
        }
    }
    
    private void clearForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtFullName.setText("");
        cmbRole.setSelectedIndex(0);
        txtSearch.setText("");
        userTable.clearSelection();
        txtUsername.setEnabled(true);
        btnDelete.setEnabled(true);
        txtUsername.requestFocus();
    }
    
    private void searchUsers() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            loadUsers();
            return;
        }
        
        tableModel.setRowCount(0);
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT user_id, username, full_name, role, created_at FROM users " +
                        "WHERE username LIKE ? OR full_name LIKE ? OR role LIKE ? " +
                        "ORDER BY user_id DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("full_name") != null ? rs.getString("full_name") : "-",
                    rs.getString("role"),
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(rs.getTimestamp("created_at"))
                };
                tableModel.addRow(row);
            }
            
            lblTotalUsers.setText("Found: " + tableModel.getRowCount());
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, 
            "<html><b>Error</b><br>" + message + "</html>", 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
    }
    
    private void showFieldError(String field, JComponent component) {
        JOptionPane.showMessageDialog(this, 
            "<html><b>Validation Error</b><br>" + field + " is required!</html>", 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
        component.requestFocus();
    }
}