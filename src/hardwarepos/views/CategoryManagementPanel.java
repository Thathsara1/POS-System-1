package hardwarepos.views;

import hardwarepos.db.DbConnection;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.border.*;

public class CategoryManagementPanel extends JPanel {
    private JTable categoryTable;
    private DefaultTableModel tableModel;
    private JTextField txtCategoryName, txtDescription, txtSearch;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnRefresh;
    private JLabel lblTotalCategories;
    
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
    
    public CategoryManagementPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(lightBgColor);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        loadCategories();
        updateTotalCategories();
    }
    
    private void initComponents() {
        // Top Toolbar with modern design
        JPanel toolbarPanel = createToolbar();
        
        // Center Panel - Table with modern styling
        JPanel tablePanel = createTablePanel();
        
        // Bottom Panel - Form with modern styling
        JPanel formPanel = createFormPanel();
        
        // Add all panels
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
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchPanel.setBackground(panelBgColor);
        
        JLabel lblSearchIcon = new JLabel("🔍");
        lblSearchIcon.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        searchPanel.add(lblSearchIcon);
        
        txtSearch = new JTextField(20);
        txtSearch.setPreferredSize(new Dimension(250, 38));
        txtSearch.setFont(regularFont);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        txtSearch.putClientProperty("JTextField.placeholderText", "Search categories...");
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                searchCategories(txtSearch.getText());
            }
        });
        searchPanel.add(txtSearch);
        
        btnSearch = createModernButton("Search", primaryColor, 90, 38);
        btnSearch.addActionListener(e -> searchCategories(txtSearch.getText()));
        searchPanel.add(btnSearch);
        
        btnRefresh = createModernButton("⟲", darkColor, 50, 38);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnRefresh.addActionListener(e -> {
            loadCategories();
            updateTotalCategories();
            clearForm();
            txtSearch.setText("");
        });
        searchPanel.add(btnRefresh);
        
        // Right side stats
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsPanel.setBackground(panelBgColor);
        
        JLabel lblIcon = new JLabel("📊");
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        statsPanel.add(lblIcon);
        
        lblTotalCategories = new JLabel("Total Categories: 0");
        lblTotalCategories.setFont(boldFont);
        lblTotalCategories.setForeground(primaryColor);
        statsPanel.add(lblTotalCategories);
        
        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(statsPanel, BorderLayout.EAST);
        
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
        
        JLabel lblTitle = new JLabel("CATEGORY LIST");
        lblTitle.setFont(subHeadingFont);
        lblTitle.setForeground(primaryColor);
        titlePanel.add(lblTitle);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        
        // Create table with modern styling
        String[] columns = {"ID", "Category Name", "Description", "Products"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 3) return Integer.class;
                return String.class;
            }
        };
        
        categoryTable = new JTable(tableModel);
        categoryTable.setFont(regularFont);
        categoryTable.setRowHeight(40);
        categoryTable.setShowGrid(false);
        categoryTable.setIntercellSpacing(new Dimension(0, 0));
        categoryTable.setFillsViewportHeight(true);
        categoryTable.setAutoCreateRowSorter(true);
        categoryTable.setSelectionBackground(new Color(238, 242, 255)); // Light indigo
        categoryTable.setSelectionForeground(textPrimary);
        
        // Table header styling
        JTableHeader header = categoryTable.getTableHeader();
        header.setFont(boldFont);
        header.setBackground(new Color(243, 244, 246));
        header.setForeground(textPrimary);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, primaryColor));
        
        // Set column widths
        categoryTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        categoryTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        categoryTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        categoryTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        
        // Center align ID and Products Count columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        categoryTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        categoryTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        
        // Custom renderer for product count with color coding
        categoryTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                
                if (!isSelected) {
                    int count = (int) value;
                    if (count > 10) {
                        setForeground(successColor);
                        setFont(boldFont);
                    } else if (count > 5) {
                        setForeground(warningColor);
                    } else if (count > 0) {
                        setForeground(primaryColor);
                    } else {
                        setForeground(textSecondary);
                    }
                }
                return c;
            }
        });
        
        // Selection listener
        categoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedCategory();
            }
        });
        
        // Double click to edit
        categoryTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    loadSelectedCategory();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(categoryTable);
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
        
        JLabel lblFormTitle = new JLabel("CATEGORY DETAILS");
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
        
        // Category Name field
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.15;
        JLabel lblName = new JLabel("Category Name:");
        lblName.setFont(boldFont);
        lblName.setForeground(textPrimary);
        formFields.add(lblName, gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.85;
        txtCategoryName = createStyledTextField();
        txtCategoryName.setPreferredSize(new Dimension(400, 38));
        formFields.add(txtCategoryName, gbc);
        
        // Description field
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.15;
        JLabel lblDescription = new JLabel("Description:");
        lblDescription.setFont(boldFont);
        lblDescription.setForeground(textPrimary);
        formFields.add(lblDescription, gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.85;
        txtDescription = createStyledTextField();
        txtDescription.setPreferredSize(new Dimension(400, 38));
        formFields.add(txtDescription, gbc);
        
        panel.add(formFields, BorderLayout.CENTER);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(panelBgColor);
        
        btnAdd = createModernButton("➕ ADD", successColor, 120, 40);
        btnAdd.addActionListener(e -> addCategory());
        buttonPanel.add(btnAdd);
        
        btnUpdate = createModernButton("✏️ UPDATE", primaryColor, 120, 40);
        btnUpdate.addActionListener(e -> updateCategory());
        buttonPanel.add(btnUpdate);
        
        btnDelete = createModernButton("🗑️ DELETE", dangerColor, 120, 40);
        btnDelete.addActionListener(e -> deleteCategory());
        buttonPanel.add(btnDelete);
        
        btnClear = createModernButton("🔄 CLEAR", darkColor, 120, 40);
        btnClear.addActionListener(e -> clearForm());
        buttonPanel.add(btnClear);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(regularFont);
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
    
    private void loadCategories() {
        tableModel.setRowCount(0);
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT c.*, " +
                        "(SELECT COUNT(*) FROM products p WHERE p.category_id = c.category_id) as product_count " +
                        "FROM categories c ORDER BY c.category_id DESC";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("category_id"),
                    rs.getString("category_name"),
                    rs.getString("description") != null ? rs.getString("description") : "",
                    rs.getInt("product_count")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "<html><b>Database Error</b><br>" + e.getMessage() + "</html>",
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateTotalCategories() {
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT COUNT(*) FROM categories";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                lblTotalCategories.setText("Total Categories: " + rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void addCategory() {
        String categoryName = txtCategoryName.getText().trim();
        String description = txtDescription.getText().trim();
        
        if (categoryName.isEmpty()) {
            showError("Category name is required!", txtCategoryName);
            return;
        }
        
        btnAdd.setEnabled(false);
        btnAdd.setText("⏳ ADDING...");
        
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                try (Connection conn = DbConnection.getConnection()) {
                    String sql = "INSERT INTO categories (category_name, description) VALUES (?, ?)";
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, categoryName);
                    pstmt.setString(2, description.isEmpty() ? null : description);
                    pstmt.executeUpdate();
                    return true;
                } catch (SQLException e) {
                    if (e.getErrorCode() == 1062) { // Duplicate entry
                        SwingUtilities.invokeLater(() -> 
                            showError("Category name already exists!", txtCategoryName)
                        );
                    } else {
                        e.printStackTrace();
                        SwingUtilities.invokeLater(() -> 
                            showError("Error adding category: " + e.getMessage(), null)
                        );
                    }
                    return false;
                }
            }
            
            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(CategoryManagementPanel.this, 
                            "<html><b>✅ Category added successfully!</b></html>", 
                            "Success", 
                            JOptionPane.INFORMATION_MESSAGE);
                        loadCategories();
                        updateTotalCategories();
                        clearForm();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    btnAdd.setEnabled(true);
                    btnAdd.setText("➕ ADD");
                }
            }
        };
        
        worker.execute();
    }
    
    private void updateCategory() {
        int selectedRow = categoryTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Please select a category to update!", null);
            return;
        }
        
        String categoryName = txtCategoryName.getText().trim();
        if (categoryName.isEmpty()) {
            showError("Category name is required!", txtCategoryName);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "<html><b>Are you sure you want to update this category?</b></html>", 
            "Confirm Update", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int categoryId = (int) tableModel.getValueAt(selectedRow, 0);
            String description = txtDescription.getText().trim();
            
            try (Connection conn = DbConnection.getConnection()) {
                String sql = "UPDATE categories SET category_name = ?, description = ? WHERE category_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, categoryName);
                pstmt.setString(2, description.isEmpty() ? null : description);
                pstmt.setInt(3, categoryId);
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this, 
                    "<html><b>✅ Category updated successfully!</b></html>", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadCategories();
                updateTotalCategories();
                clearForm();
            } catch (SQLException e) {
                if (e.getErrorCode() == 1062) {
                    showError("Category name already exists!", txtCategoryName);
                } else {
                    e.printStackTrace();
                    showError("Error updating category: " + e.getMessage(), null);
                }
            }
        }
    }
    
    private void deleteCategory() {
        int selectedRow = categoryTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Please select a category to delete!", null);
            return;
        }
        
        int productCount = (int) tableModel.getValueAt(selectedRow, 3);
        String categoryName = tableModel.getValueAt(selectedRow, 1).toString();
        
        String message;
        int messageType;
        
        if (productCount > 0) {
            message = String.format(
                "<html><b>⚠️ Warning</b><br><br>" +
                "Category <b>'%s'</b> has <b style='color: #EF4444;'>%d product(s)</b>.<br>" +
                "Deleting this category will remove category association from these products!<br><br>" +
                "<b>Are you sure you want to continue?</b></html>", 
                categoryName, productCount);
            messageType = JOptionPane.WARNING_MESSAGE;
        } else {
            message = String.format(
                "<html><b>Are you sure you want to delete category <b style='color: #EF4444;'>'%s'</b>?</b></html>", 
                categoryName);
            messageType = JOptionPane.QUESTION_MESSAGE;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            message, 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION,
            messageType);
            
        if (confirm == JOptionPane.YES_OPTION) {
            int categoryId = (int) tableModel.getValueAt(selectedRow, 0);
            
            try (Connection conn = DbConnection.getConnection()) {
                // Start transaction
                conn.setAutoCommit(false);
                
                try {
                    // First, set category_id to NULL for products in this category
                    String updateProductsSql = "UPDATE products SET category_id = NULL WHERE category_id = ?";
                    PreparedStatement updatePstmt = conn.prepareStatement(updateProductsSql);
                    updatePstmt.setInt(1, categoryId);
                    updatePstmt.executeUpdate();
                    
                    // Then delete the category
                    String deleteSql = "DELETE FROM categories WHERE category_id = ?";
                    PreparedStatement deletePstmt = conn.prepareStatement(deleteSql);
                    deletePstmt.setInt(1, categoryId);
                    deletePstmt.executeUpdate();
                    
                    // Commit transaction
                    conn.commit();
                    
                    JOptionPane.showMessageDialog(this, 
                        "<html><b>✅ Category deleted successfully!</b></html>", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    loadCategories();
                    updateTotalCategories();
                    clearForm();
                } catch (SQLException e) {
                    // Rollback in case of error
                    conn.rollback();
                    throw e;
                }
            } catch (SQLException e) {
                e.printStackTrace();
                showError("Error deleting category: " + e.getMessage(), null);
            }
        }
    }
    
    private void loadSelectedCategory() {
        int selectedRow = categoryTable.getSelectedRow();
        if (selectedRow >= 0) {
            txtCategoryName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtDescription.setText(tableModel.getValueAt(selectedRow, 2) != null ? 
                tableModel.getValueAt(selectedRow, 2).toString() : "");
        }
    }
    
    private void clearForm() {
        txtCategoryName.setText("");
        txtDescription.setText("");
        categoryTable.clearSelection();
        txtCategoryName.requestFocus();
    }
    
    private void searchCategories(String keyword) {
        if (keyword.trim().isEmpty()) {
            loadCategories();
            updateTotalCategories();
            return;
        }
        
        tableModel.setRowCount(0);
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT c.*, " +
                        "(SELECT COUNT(*) FROM products p WHERE p.category_id = c.category_id) as product_count " +
                        "FROM categories c " +
                        "WHERE c.category_name LIKE ? OR c.description LIKE ? " +
                        "ORDER BY c.category_id DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("category_id"),
                    rs.getString("category_name"),
                    rs.getString("description") != null ? rs.getString("description") : "",
                    rs.getInt("product_count")
                };
                tableModel.addRow(row);
            }
            
            // Update total label to show search results count
            lblTotalCategories.setText("Search Results: " + tableModel.getRowCount());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void showError(String message, JComponent focusComponent) {
        JOptionPane.showMessageDialog(this, 
            "<html><b>Error</b><br>" + message + "</html>", 
            "Validation Error", 
            JOptionPane.ERROR_MESSAGE);
        if (focusComponent != null) {
            focusComponent.requestFocus();
        }
    }
}