package hardwarepos.views;

import hardwarepos.db.DbConnection;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.sql.*;
import javax.swing.border.*;
import java.text.NumberFormat;
import java.util.Locale;

public class ProductManagementPanel extends JPanel {
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField txtCode, txtName, txtBuyingPrice, txtSellingPrice, txtQuantity, txtMinStock, txtUnit, txtSearch;
    private JComboBox<String> cmbCategory;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnRefresh, btnExport;
    private JLabel lblTotalProducts;
    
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
    
    public ProductManagementPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(lightBgColor);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        loadProducts();
        loadCategories();
        updateTotalProducts();
    }
    
    private void initComponents() {
        // Top Toolbar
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
        txtSearch.putClientProperty("JTextField.placeholderText", "Search by code, name or category...");
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                searchProducts(txtSearch.getText());
            }
        });
        searchPanel.add(txtSearch);
        
        btnSearch = createModernButton("Search", primaryColor, 90, 38);
        btnSearch.addActionListener(e -> searchProducts(txtSearch.getText()));
        searchPanel.add(btnSearch);
        
        btnRefresh = createModernButton("⟲", darkColor, 50, 38);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnRefresh.addActionListener(e -> {
            loadProducts();
            loadCategories();
            updateTotalProducts();
            txtSearch.setText("");
        });
        searchPanel.add(btnRefresh);
        
        // Right side stats
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsPanel.setBackground(panelBgColor);
        
        JLabel lblIcon = new JLabel("📊");
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        statsPanel.add(lblIcon);
        
        lblTotalProducts = new JLabel("Total Products: 0");
        lblTotalProducts.setFont(boldFont);
        lblTotalProducts.setForeground(primaryColor);
        statsPanel.add(lblTotalProducts);
        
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
        
        JLabel lblTitleIcon = new JLabel("📦");
        lblTitleIcon.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        titlePanel.add(lblTitleIcon);
        
        JLabel lblTitle = new JLabel("PRODUCT INVENTORY");
        lblTitle.setFont(subHeadingFont);
        lblTitle.setForeground(primaryColor);
        titlePanel.add(lblTitle);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        
        // Create table with modern styling
        String[] columns = {"ID", "Code", "Name", "Category", "Buying Price", "Selling Price", 
                           "Qty", "Min Stock", "Unit", "Status"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 4 || columnIndex == 5) return Double.class;
                if (columnIndex == 6 || columnIndex == 7) return Integer.class;
                return String.class;
            }
        };
        
        productTable = new JTable(tableModel);
        productTable.setFont(regularFont);
        productTable.setRowHeight(40);
        productTable.setShowGrid(false);
        productTable.setIntercellSpacing(new Dimension(0, 0));
        productTable.setFillsViewportHeight(true);
        productTable.setAutoCreateRowSorter(true);
        productTable.setSelectionBackground(new Color(238, 242, 255)); // Light indigo
        productTable.setSelectionForeground(textPrimary);
        
        // Table header styling
        JTableHeader header = productTable.getTableHeader();
        header.setFont(boldFont);
        header.setBackground(new Color(243, 244, 246));
        header.setForeground(textPrimary);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, primaryColor));
        
        // Set column widths
        productTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        productTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        productTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        productTable.getColumnModel().getColumn(6).setPreferredWidth(60);
        productTable.getColumnModel().getColumn(7).setPreferredWidth(70);
        productTable.getColumnModel().getColumn(8).setPreferredWidth(60);
        productTable.getColumnModel().getColumn(9).setPreferredWidth(80);
        
        // Center align certain columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        productTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        productTable.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        productTable.getColumnModel().getColumn(7).setCellRenderer(centerRenderer);
        productTable.getColumnModel().getColumn(8).setCellRenderer(centerRenderer);
        
        // Column renderers
        productTable.getColumnModel().getColumn(4).setCellRenderer(new PriceRenderer());
        productTable.getColumnModel().getColumn(5).setCellRenderer(new PriceRenderer());
        productTable.getColumnModel().getColumn(6).setCellRenderer(new StockRenderer());
        productTable.getColumnModel().getColumn(9).setCellRenderer(new StatusRenderer());
        
        // Selection listener
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedProduct();
            }
        });
        
        // Double click to edit
        productTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    loadSelectedProduct();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(productTable);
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
        
        JLabel lblFormTitle = new JLabel("PRODUCT DETAILS");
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
        
        // Row 1: Code and Name
        gbc.gridy = 0;
        
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        JLabel lblCode = new JLabel("Product Code:");
        lblCode.setFont(boldFont);
        lblCode.setForeground(textPrimary);
        formFields.add(lblCode, gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        txtCode = createStyledTextField();
        formFields.add(txtCode, gbc);
        
        gbc.gridx = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        JLabel lblName = new JLabel("Product Name:");
        lblName.setFont(boldFont);
        lblName.setForeground(textPrimary);
        formFields.add(lblName, gbc);
        
        gbc.gridx = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        txtName = createStyledTextField();
        formFields.add(txtName, gbc);
        
        // Row 2: Category and Unit
        gbc.gridy = 1;
        
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        JLabel lblCategory = new JLabel("Category:");
        lblCategory.setFont(boldFont);
        lblCategory.setForeground(textPrimary);
        formFields.add(lblCategory, gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        cmbCategory = new JComboBox<>();
        cmbCategory.setFont(regularFont);
        cmbCategory.setBackground(Color.WHITE);
        cmbCategory.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        cmbCategory.setPreferredSize(new Dimension(150, 38));
        formFields.add(cmbCategory, gbc);
        
        gbc.gridx = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        JLabel lblUnit = new JLabel("Unit:");
        lblUnit.setFont(boldFont);
        lblUnit.setForeground(textPrimary);
        formFields.add(lblUnit, gbc);
        
        gbc.gridx = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        txtUnit = createStyledTextField();
        txtUnit.setToolTipText("e.g., pcs, kg, meter, box");
        formFields.add(txtUnit, gbc);
        
        // Row 3: Buying Price and Selling Price
        gbc.gridy = 2;
        
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        JLabel lblBuyingPrice = new JLabel("Buying Price:");
        lblBuyingPrice.setFont(boldFont);
        lblBuyingPrice.setForeground(textPrimary);
        formFields.add(lblBuyingPrice, gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        txtBuyingPrice = createStyledTextField();
        txtBuyingPrice.setHorizontalAlignment(JTextField.RIGHT);
        formFields.add(txtBuyingPrice, gbc);
        
        gbc.gridx = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        JLabel lblSellingPrice = new JLabel("Selling Price:");
        lblSellingPrice.setFont(boldFont);
        lblSellingPrice.setForeground(textPrimary);
        formFields.add(lblSellingPrice, gbc);
        
        gbc.gridx = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        txtSellingPrice = createStyledTextField();
        txtSellingPrice.setHorizontalAlignment(JTextField.RIGHT);
        formFields.add(txtSellingPrice, gbc);
        
        // Row 4: Quantity and Min Stock
        gbc.gridy = 3;
        
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        JLabel lblQuantity = new JLabel("Quantity:");
        lblQuantity.setFont(boldFont);
        lblQuantity.setForeground(textPrimary);
        formFields.add(lblQuantity, gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        txtQuantity = createStyledTextField();
        txtQuantity.setHorizontalAlignment(JTextField.RIGHT);
        formFields.add(txtQuantity, gbc);
        
        gbc.gridx = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        JLabel lblMinStock = new JLabel("Min Stock Level:");
        lblMinStock.setFont(boldFont);
        lblMinStock.setForeground(textPrimary);
        formFields.add(lblMinStock, gbc);
        
        gbc.gridx = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        txtMinStock = createStyledTextField();
        txtMinStock.setHorizontalAlignment(JTextField.RIGHT);
        txtMinStock.setText("10");
        txtMinStock.setToolTipText("Minimum stock level before alert");
        formFields.add(txtMinStock, gbc);
        
        panel.add(formFields, BorderLayout.CENTER);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(panelBgColor);
        
        btnAdd = createModernButton("➕ ADD", successColor, 120, 40);
        btnAdd.addActionListener(e -> addProduct());
        buttonPanel.add(btnAdd);
        
        btnUpdate = createModernButton("✏️ UPDATE", primaryColor, 120, 40);
        btnUpdate.addActionListener(e -> updateProduct());
        buttonPanel.add(btnUpdate);
        
        btnDelete = createModernButton("🗑️ DELETE", dangerColor, 120, 40);
        btnDelete.addActionListener(e -> deleteProduct());
        buttonPanel.add(btnDelete);
        
        btnClear = createModernButton("🔄 CLEAR", darkColor, 120, 40);
        btnClear.addActionListener(e -> clearForm());
        buttonPanel.add(btnClear);
        
        btnExport = createModernButton("📤 EXPORT", warningColor, 120, 40);
        btnExport.addActionListener(e -> exportData());
        buttonPanel.add(btnExport);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField(12);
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
    
    private void loadCategories() {
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT category_id, category_name FROM categories ORDER BY category_name";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            cmbCategory.removeAllItems();
            cmbCategory.addItem("Select Category");
            while (rs.next()) {
                cmbCategory.addItem(rs.getInt("category_id") + ":" + rs.getString("category_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadProducts() {
        tableModel.setRowCount(0);
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT p.*, c.category_name FROM products p " +
                        "LEFT JOIN categories c ON p.category_id = c.category_id " +
                        "ORDER BY p.product_id DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                int quantity = rs.getInt("quantity");
                int minStock = rs.getInt("min_stock_level");
                String status = quantity <= minStock ? "Low Stock" : "In Stock";
                
                Object[] row = {
                    rs.getInt("product_id"),
                    rs.getString("product_code"),
                    rs.getString("product_name"),
                    rs.getString("category_name") != null ? rs.getString("category_name") : "Uncategorized",
                    rs.getDouble("buying_price"),
                    rs.getDouble("selling_price"),
                    quantity,
                    minStock,
                    rs.getString("unit") != null ? rs.getString("unit") : "-",
                    status
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Error loading products: " + e.getMessage());
        }
    }
    
    private void updateTotalProducts() {
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT COUNT(*) FROM products";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                lblTotalProducts.setText("Total Products: " + rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void addProduct() {
        // Validate inputs
        if (!validateInputs()) return;
        
        btnAdd.setEnabled(false);
        btnAdd.setText("⏳ ADDING...");
        
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                try (Connection conn = DbConnection.getConnection()) {
                    String sql = "INSERT INTO products (product_code, product_name, category_id, " +
                                "buying_price, selling_price, quantity, min_stock_level, unit) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                    
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, txtCode.getText().trim());
                    pstmt.setString(2, txtName.getText().trim());
                    
                    String selectedCategory = (String) cmbCategory.getSelectedItem();
                    if (selectedCategory == null || selectedCategory.equals("Select Category")) {
                        SwingUtilities.invokeLater(() -> 
                            showError("Please select a category!")
                        );
                        return false;
                    }
                    
                    int categoryId = Integer.parseInt(selectedCategory.split(":")[0]);
                    pstmt.setInt(3, categoryId);
                    
                    pstmt.setDouble(4, Double.parseDouble(txtBuyingPrice.getText().trim()));
                    pstmt.setDouble(5, Double.parseDouble(txtSellingPrice.getText().trim()));
                    pstmt.setInt(6, Integer.parseInt(txtQuantity.getText().trim()));
                    pstmt.setInt(7, Integer.parseInt(txtMinStock.getText().trim()));
                    pstmt.setString(8, txtUnit.getText().trim());
                    
                    pstmt.executeUpdate();
                    return true;
                } catch (SQLException e) {
                    if (e.getErrorCode() == 1062) { // Duplicate entry
                        SwingUtilities.invokeLater(() -> 
                            showError("Product code already exists!")
                        );
                    } else {
                        e.printStackTrace();
                        SwingUtilities.invokeLater(() -> 
                            showError("Error adding product: " + e.getMessage())
                        );
                    }
                    return false;
                }
            }
            
            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(ProductManagementPanel.this, 
                            "<html><b>✅ Product added successfully!</b></html>", 
                            "Success", 
                            JOptionPane.INFORMATION_MESSAGE);
                        loadProducts();
                        updateTotalProducts();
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
    
    private void updateProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Please select a product to update!");
            return;
        }
        
        if (!validateInputs()) return;
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "<html><b>Are you sure you want to update this product?</b></html>", 
            "Confirm Update", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DbConnection.getConnection()) {
                int productId = (int) tableModel.getValueAt(selectedRow, 0);
                
                String sql = "UPDATE products SET product_code=?, product_name=?, category_id=?, " +
                            "buying_price=?, selling_price=?, quantity=?, min_stock_level=?, unit=? " +
                            "WHERE product_id=?";
                
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, txtCode.getText().trim());
                pstmt.setString(2, txtName.getText().trim());
                
                String selectedCategory = (String) cmbCategory.getSelectedItem();
                int categoryId = Integer.parseInt(selectedCategory.split(":")[0]);
                pstmt.setInt(3, categoryId);
                
                pstmt.setDouble(4, Double.parseDouble(txtBuyingPrice.getText().trim()));
                pstmt.setDouble(5, Double.parseDouble(txtSellingPrice.getText().trim()));
                pstmt.setInt(6, Integer.parseInt(txtQuantity.getText().trim()));
                pstmt.setInt(7, Integer.parseInt(txtMinStock.getText().trim()));
                pstmt.setString(8, txtUnit.getText().trim());
                pstmt.setInt(9, productId);
                
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this, 
                    "<html><b>✅ Product updated successfully!</b></html>", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadProducts();
                updateTotalProducts();
                clearForm();
            } catch (SQLException e) {
                if (e.getErrorCode() == 1062) {
                    showError("Product code already exists!");
                } else {
                    e.printStackTrace();
                    showError("Error updating product: " + e.getMessage());
                }
            }
        }
    }
    
    private void deleteProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Please select a product to delete!");
            return;
        }
        
        String productName = tableModel.getValueAt(selectedRow, 2).toString();
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            String.format(
                "<html><b>⚠️ Delete Product</b><br><br>" +
                "Are you sure you want to delete <b style='color: #EF4444;'>'%s'</b>?<br>" +
                "This action cannot be undone!</html>", 
                productName), 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int productId = (int) tableModel.getValueAt(selectedRow, 0);
            
            try (Connection conn = DbConnection.getConnection()) {
                // Check if product has sales
                String checkSql = "SELECT COUNT(*) FROM sale_items WHERE product_id = ?";
                PreparedStatement checkPstmt = conn.prepareStatement(checkSql);
                checkPstmt.setInt(1, productId);
                ResultSet rs = checkPstmt.executeQuery();
                rs.next();
                int salesCount = rs.getInt(1);
                
                if (salesCount > 0) {
                    int confirm2 = JOptionPane.showConfirmDialog(this,
                        String.format(
                            "<html><b>⚠️ Warning</b><br><br>" +
                            "This product has <b style='color: #EF4444;'>%d sale record(s)</b>.<br>" +
                            "Deleting it will affect these records!<br><br>" +
                            "<b>Are you absolutely sure?</b></html>",
                            salesCount),
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                    
                    if (confirm2 != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
                
                String sql = "DELETE FROM products WHERE product_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, productId);
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(this, 
                    "<html><b>✅ Product deleted successfully!</b></html>", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadProducts();
                updateTotalProducts();
                clearForm();
            } catch (SQLException e) {
                e.printStackTrace();
                showError("Error deleting product: " + e.getMessage());
            }
        }
    }
    
    private boolean validateInputs() {
        if (txtCode.getText().trim().isEmpty()) {
            showFieldError("Product Code", txtCode);
            return false;
        }
        if (txtName.getText().trim().isEmpty()) {
            showFieldError("Product Name", txtName);
            return false;
        }
        if (cmbCategory.getSelectedIndex() == 0) {
            showError("Please select a category!");
            cmbCategory.requestFocus();
            return false;
        }
        try {
            double buyingPrice = Double.parseDouble(txtBuyingPrice.getText().trim());
            if (buyingPrice < 0) {
                showError("Buying Price cannot be negative!");
                txtBuyingPrice.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showFieldError("Valid Buying Price", txtBuyingPrice);
            return false;
        }
        try {
            double sellingPrice = Double.parseDouble(txtSellingPrice.getText().trim());
            if (sellingPrice < 0) {
                showError("Selling Price cannot be negative!");
                txtSellingPrice.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showFieldError("Valid Selling Price", txtSellingPrice);
            return false;
        }
        try {
            int qty = Integer.parseInt(txtQuantity.getText().trim());
            if (qty < 0) {
                showError("Quantity cannot be negative!");
                txtQuantity.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showFieldError("Valid Quantity", txtQuantity);
            return false;
        }
        try {
            int minStock = Integer.parseInt(txtMinStock.getText().trim());
            if (minStock < 0) {
                showError("Min Stock Level cannot be negative!");
                txtMinStock.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showFieldError("Valid Min Stock Level", txtMinStock);
            return false;
        }
        return true;
    }
    
    private void showFieldError(String field, JComponent component) {
        JOptionPane.showMessageDialog(this, 
            "<html><b>Validation Error</b><br>Please enter " + field + "!</html>", 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
        component.requestFocus();
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, 
            "<html><b>Error</b><br>" + message + "</html>", 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
    }
    
    private void loadSelectedProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow >= 0) {
            txtCode.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtName.setText(tableModel.getValueAt(selectedRow, 2).toString());
            
            String category = tableModel.getValueAt(selectedRow, 3) != null ? 
                tableModel.getValueAt(selectedRow, 3).toString() : "";
                
            for (int i = 0; i < cmbCategory.getItemCount(); i++) {
                if (cmbCategory.getItemAt(i).contains(category)) {
                    cmbCategory.setSelectedIndex(i);
                    break;
                }
            }
            
            txtBuyingPrice.setText(tableModel.getValueAt(selectedRow, 4).toString());
            txtSellingPrice.setText(tableModel.getValueAt(selectedRow, 5).toString());
            txtQuantity.setText(tableModel.getValueAt(selectedRow, 6).toString());
            txtMinStock.setText(tableModel.getValueAt(selectedRow, 7).toString());
            txtUnit.setText(tableModel.getValueAt(selectedRow, 8) != null && 
                           !tableModel.getValueAt(selectedRow, 8).equals("-") ? 
                tableModel.getValueAt(selectedRow, 8).toString() : "");
        }
    }
    
    private void clearForm() {
        txtCode.setText("");
        txtName.setText("");
        if (cmbCategory.getItemCount() > 0) {
            cmbCategory.setSelectedIndex(0);
        }
        txtBuyingPrice.setText("");
        txtSellingPrice.setText("");
        txtQuantity.setText("");
        txtMinStock.setText("10");
        txtUnit.setText("");
        txtSearch.setText("");
        productTable.clearSelection();
        txtCode.requestFocus();
    }
    
    private void searchProducts(String keyword) {
        if (keyword.trim().isEmpty()) {
            loadProducts();
            updateTotalProducts();
            return;
        }
        
        tableModel.setRowCount(0);
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT p.*, c.category_name FROM products p " +
                        "LEFT JOIN categories c ON p.category_id = c.category_id " +
                        "WHERE p.product_code LIKE ? OR p.product_name LIKE ? " +
                        "OR c.category_name LIKE ? " +
                        "ORDER BY p.product_id DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int quantity = rs.getInt("quantity");
                int minStock = rs.getInt("min_stock_level");
                String status = quantity <= minStock ? "Low Stock" : "In Stock";
                
                Object[] row = {
                    rs.getInt("product_id"),
                    rs.getString("product_code"),
                    rs.getString("product_name"),
                    rs.getString("category_name") != null ? rs.getString("category_name") : "Uncategorized",
                    rs.getDouble("buying_price"),
                    rs.getDouble("selling_price"),
                    quantity,
                    minStock,
                    rs.getString("unit") != null ? rs.getString("unit") : "-",
                    status
                };
                tableModel.addRow(row);
            }
            
            // Update total label to show search results count
            lblTotalProducts.setText("Search Results: " + tableModel.getRowCount());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void exportData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Product List");
        fileChooser.setSelectedFile(new File("products_export.csv"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File file = fileChooser.getSelectedFile();
                java.io.PrintWriter writer = new java.io.PrintWriter(file);
                
                // Write header
                for (int i = 0; i < productTable.getColumnCount(); i++) {
                    writer.print(productTable.getColumnName(i));
                    if (i < productTable.getColumnCount() - 1) writer.print(",");
                }
                writer.println();
                
                // Write data
                for (int i = 0; i < productTable.getRowCount(); i++) {
                    for (int j = 0; j < productTable.getColumnCount(); j++) {
                        Object value = productTable.getValueAt(i, j);
                        writer.print(value != null ? value.toString() : "");
                        if (j < productTable.getColumnCount() - 1) writer.print(",");
                    }
                    writer.println();
                }
                
                writer.close();
                
                JOptionPane.showMessageDialog(this, 
                    "<html><b>✅ Export completed!</b><br>File saved to: " + file.getAbsolutePath() + "</html>", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                e.printStackTrace();
                showError("Error exporting data: " + e.getMessage());
            }
        }
    }
    
    // Custom cell renderers
    class PriceRenderer extends DefaultTableCellRenderer {
        private NumberFormat currencyFormat;
        
        public PriceRenderer() {
            currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "US"));
            setHorizontalAlignment(JLabel.RIGHT);
        }
        
        @Override
        protected void setValue(Object value) {
            if (value instanceof Number) {
                setText(currencyFormat.format(value));
            } else {
                super.setValue(value);
            }
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                double price = (double) value;
                if (column == 4) { // Buying Price
                    setForeground(new Color(107, 114, 128));
                } else if (column == 5) { // Selling Price
                    double buyingPrice = (double) table.getValueAt(row, 4);
                    if (price > buyingPrice) {
                        setForeground(successColor);
                    } else if (price < buyingPrice) {
                        setForeground(dangerColor);
                    } else {
                        setForeground(textPrimary);
                    }
                }
            }
            return c;
        }
    }
    
    class StockRenderer extends DefaultTableCellRenderer {
        public StockRenderer() {
            setHorizontalAlignment(JLabel.CENTER);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected && value != null) {
                int quantity = (int) value;
                int minStock = (int) table.getValueAt(row, 7);
                
                if (quantity <= 0) {
                    setBackground(new Color(254, 242, 242)); // Light red
                    setForeground(dangerColor);
                    setFont(boldFont);
                } else if (quantity <= minStock) {
                    setBackground(new Color(254, 242, 242)); // Light red
                    setForeground(dangerColor);
                } else if (quantity <= minStock + 5) {
                    setBackground(new Color(254, 245, 230)); // Light orange
                    setForeground(warningColor);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(successColor);
                }
            } else {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            }
            
            return c;
        }
    }
    
    class StatusRenderer extends DefaultTableCellRenderer {
        public StatusRenderer() {
            setHorizontalAlignment(JLabel.CENTER);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null && !isSelected) {
                String status = value.toString();
                if (status.equals("Low Stock")) {
                    setBackground(new Color(254, 242, 242));
                    setForeground(dangerColor);
                    setText("⚠️ " + status);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(successColor);
                    setText("✅ " + status);
                }
            } else if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            }
            
            return c;
        }
    }
}