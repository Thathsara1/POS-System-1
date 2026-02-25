package hardwarepos.views;

import hardwarepos.db.DbConnection;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.border.*;

public class StockAlertPanel extends JPanel {
    private JTable alertTable;
    private DefaultTableModel tableModel;
    private JLabel lblTotalLowStock, lblTotalOutOfStock, lblTotalItems, lblHealthValue;
    private JButton btnRefresh, btnReorder, btnPrintReport;
    private JComboBox<String> cmbFilter;
    private JTextField txtSearch;
    private JProgressBar stockHealthBar;
    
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
    
    public StockAlertPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(lightBgColor);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        loadLowStockItems();
    }
    
    private void initComponents() {
        // Top Warning Banner
        JPanel bannerPanel = createBannerPanel();
        
        // Stats Panel
        JPanel statsPanel = createStatsPanel();
        
        // Toolbar Panel
        JPanel toolbarPanel = createToolbar();
        
        // Combine top panels
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(lightBgColor);
        topPanel.add(bannerPanel, BorderLayout.NORTH);
        topPanel.add(statsPanel, BorderLayout.CENTER);
        topPanel.add(toolbarPanel, BorderLayout.SOUTH);
        
        // Center Panel - Table
        JPanel tablePanel = createTablePanel();
        
        // Add panels
        add(topPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
    }
    
    private JPanel createBannerPanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, dangerColor, getWidth(), 0, dangerColor.darker());
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setPreferredSize(new Dimension(1400, 60));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        
        // Left side with warning icon and text
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        leftPanel.setOpaque(false);
        
        JLabel lblWarningIcon = new JLabel("⚠️");
        lblWarningIcon.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        lblWarningIcon.setForeground(Color.WHITE);
        leftPanel.add(lblWarningIcon);
        
        JLabel lblWarningText = new JLabel("LOW STOCK ALERT");
        lblWarningText.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblWarningText.setForeground(Color.WHITE);
        leftPanel.add(lblWarningText);
        
        JLabel lblWarningDesc = new JLabel("Items below minimum stock level require immediate attention");
        lblWarningDesc.setFont(regularFont);
        lblWarningDesc.setForeground(new Color(255, 200, 200));
        leftPanel.add(lblWarningDesc);
        
        panel.add(leftPanel, BorderLayout.WEST);
        
        return panel;
    }
    
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 0));
        panel.setBackground(lightBgColor);
        
        // Total Low Stock Card
        JPanel lowStockCard = createStatCard("📊 Low Stock Items", "0", warningColor, 
            "Items below minimum stock level");
        lblTotalLowStock = (JLabel) findComponentByName(lowStockCard, "valueLabel");
        
        // Out of Stock Card
        JPanel outStockCard = createStatCard("🚫 Out of Stock", "0", dangerColor, 
            "Items with zero quantity");
        lblTotalOutOfStock = (JLabel) findComponentByName(outStockCard, "valueLabel");
        
        // Total Products Card
        JPanel totalCard = createStatCard("📦 Total Products", "0", primaryColor, 
            "Total products in inventory");
        lblTotalItems = (JLabel) findComponentByName(totalCard, "valueLabel");
        
        // Stock Health Card with progress bar
        JPanel healthCard = createHealthCard();
        
        panel.add(lowStockCard);
        panel.add(outStockCard);
        panel.add(totalCard);
        panel.add(healthCard);
        
        return panel;
    }
    
    private JPanel createStatCard(String title, String value, Color color, String tooltip) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(panelBgColor);
        card.setToolTipText(tooltip);
        
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Title panel with icon
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        titlePanel.setBackground(panelBgColor);
        
        String icon = title.substring(0, 2);
        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        titlePanel.add(lblIcon);
        
        JLabel lblTitle = new JLabel(title.substring(3));
        lblTitle.setFont(regularFont);
        lblTitle.setForeground(textSecondary);
        titlePanel.add(lblTitle);
        
        // Value panel
        JPanel valuePanel = new JPanel(new BorderLayout());
        valuePanel.setBackground(panelBgColor);
        
        JLabel lblValue = new JLabel(value, SwingConstants.LEFT);
        lblValue.setName("valueLabel");
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblValue.setForeground(color);
        valuePanel.add(lblValue, BorderLayout.WEST);
        
        card.add(titlePanel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createHealthCard() {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(panelBgColor);
        
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setToolTipText("Overall stock health");
        
        // Title panel
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        titlePanel.setBackground(panelBgColor);
        
        JLabel lblIcon = new JLabel("💊");
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        titlePanel.add(lblIcon);
        
        JLabel lblTitle = new JLabel("Stock Health");
        lblTitle.setFont(regularFont);
        lblTitle.setForeground(textSecondary);
        titlePanel.add(lblTitle);
        
        // Progress panel
        JPanel progressPanel = new JPanel(new BorderLayout(10, 0));
        progressPanel.setBackground(panelBgColor);
        
        stockHealthBar = new JProgressBar(0, 100);
        stockHealthBar.setStringPainted(true);
        stockHealthBar.setFont(boldFont);
        stockHealthBar.setForeground(successColor);
        stockHealthBar.setBackground(new Color(243, 244, 246));
        stockHealthBar.setBorderPainted(false);
        stockHealthBar.setPreferredSize(new Dimension(150, 25));
        
        lblHealthValue = new JLabel("0%");
        lblHealthValue.setFont(boldFont);
        lblHealthValue.setForeground(successColor);
        lblHealthValue.setPreferredSize(new Dimension(50, 25));
        
        progressPanel.add(stockHealthBar, BorderLayout.CENTER);
        progressPanel.add(lblHealthValue, BorderLayout.EAST);
        
        card.add(titlePanel, BorderLayout.NORTH);
        card.add(progressPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(15, 0));
        toolbar.setBackground(panelBgColor);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, borderColor),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Left side - Filter and Search
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setBackground(panelBgColor);
        
        JLabel lblFilter = new JLabel("Filter:");
        lblFilter.setFont(boldFont);
        lblFilter.setForeground(textPrimary);
        leftPanel.add(lblFilter);
        
        cmbFilter = new JComboBox<>(new String[]{"All Low Stock", "Critical (≤ 50%)", "Out of Stock", "Warning (≤ Min Stock)"});
        cmbFilter.setFont(regularFont);
        cmbFilter.setBackground(Color.WHITE);
        cmbFilter.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        cmbFilter.setPreferredSize(new Dimension(160, 35));
        cmbFilter.addActionListener(e -> filterStock());
        leftPanel.add(cmbFilter);
        
        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(boldFont);
        lblSearch.setForeground(textPrimary);
        leftPanel.add(lblSearch);
        
        txtSearch = new JTextField(15);
        txtSearch.setFont(regularFont);
        txtSearch.setPreferredSize(new Dimension(200, 35));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        txtSearch.putClientProperty("JTextField.placeholderText", "Search products...");
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                searchProducts();
            }
        });
        leftPanel.add(txtSearch);
        
        // Right side - Action buttons
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setBackground(panelBgColor);
        
        btnRefresh = createModernButton("🔄 Refresh", darkColor, 120, 38);
        btnRefresh.addActionListener(e -> loadLowStockItems());
        rightPanel.add(btnRefresh);
        
        btnReorder = createModernButton("📦 Create Reorder", primaryColor, 150, 38);
        btnReorder.addActionListener(e -> createReorder());
        rightPanel.add(btnReorder);
        
        btnPrintReport = createModernButton("🖨️ Print Report", warningColor, 140, 38);
        btnPrintReport.addActionListener(e -> printReport());
        rightPanel.add(btnPrintReport);
        
        toolbar.add(leftPanel, BorderLayout.WEST);
        toolbar.add(rightPanel, BorderLayout.EAST);
        
        return toolbar;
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
        
        JLabel lblTitle = new JLabel("LOW STOCK ITEMS");
        lblTitle.setFont(subHeadingFont);
        lblTitle.setForeground(dangerColor);
        titlePanel.add(lblTitle);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        
        // Create table with modern styling
        String[] columns = {"ID", "Code", "Name", "Category", "Stock", "Min", "Status", "Action"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // Only action column editable
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 4 || columnIndex == 5) return Integer.class;
                if (columnIndex == 7) return String.class;
                return String.class;
            }
        };
        
        alertTable = new JTable(tableModel);
        alertTable.setFont(regularFont);
        alertTable.setRowHeight(45);
        alertTable.setShowGrid(false);
        alertTable.setIntercellSpacing(new Dimension(0, 0));
        alertTable.setFillsViewportHeight(true);
        alertTable.setAutoCreateRowSorter(true);
        alertTable.setSelectionBackground(new Color(238, 242, 255));
        alertTable.setSelectionForeground(textPrimary);
        
        // Table header styling
        JTableHeader header = alertTable.getTableHeader();
        header.setFont(boldFont);
        header.setBackground(new Color(243, 244, 246));
        header.setForeground(textPrimary);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, dangerColor));
        
        // Set column widths
        alertTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        alertTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        alertTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        alertTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        alertTable.getColumnModel().getColumn(4).setPreferredWidth(70);
        alertTable.getColumnModel().getColumn(5).setPreferredWidth(70);
        alertTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        alertTable.getColumnModel().getColumn(7).setPreferredWidth(100);
        
        // Center align some columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        alertTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        alertTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        alertTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        
        // Custom renderer for status column
        alertTable.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());
        
        // Action column renderer
        alertTable.getColumnModel().getColumn(7).setCellRenderer(new ActionRenderer());
        
        // Add click handler for action column
        alertTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int column = alertTable.columnAtPoint(e.getPoint());
                int row = alertTable.rowAtPoint(e.getPoint());
                
                if (column == 7 && row >= 0) {
                    handleReorder(row);
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(alertTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadLowStockItems() {
        tableModel.setRowCount(0);
        int lowStockCount = 0;
        int outOfStockCount = 0;
        int totalProducts = 0;
        
        try (Connection conn = DbConnection.getConnection()) {
            // Get total products
            String totalSql = "SELECT COUNT(*) FROM products";
            Statement totalStmt = conn.createStatement();
            ResultSet totalRs = totalStmt.executeQuery(totalSql);
            if (totalRs.next()) {
                totalProducts = totalRs.getInt(1);
            }
            
            // Get low stock items with category
            String sql = "SELECT p.*, c.category_name FROM products p " +
                        "LEFT JOIN categories c ON p.category_id = c.category_id " +
                        "WHERE p.quantity <= p.min_stock_level " +
                        "ORDER BY p.quantity ASC";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                int currentStock = rs.getInt("quantity");
                int minStock = rs.getInt("min_stock_level");
                
                if (currentStock == 0) {
                    outOfStockCount++;
                } else {
                    lowStockCount++;
                }
                
                String status = getStockStatus(currentStock, minStock);
                
                Object[] row = {
                    rs.getInt("product_id"),
                    rs.getString("product_code"),
                    rs.getString("product_name"),
                    rs.getString("category_name") != null ? rs.getString("category_name") : "Uncategorized",
                    currentStock,
                    minStock,
                    status,
                    "REORDER"
                };
                tableModel.addRow(row);
            }
            
            // Update stats
            updateStats(lowStockCount, outOfStockCount, totalProducts);
            
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Error loading stock data: " + e.getMessage());
        }
    }
    
    private String getStockStatus(int currentStock, int minStock) {
        if (currentStock == 0) {
            return "OUT OF STOCK";
        } else if (currentStock <= minStock / 2) {
            return "CRITICAL";
        } else if (currentStock <= minStock) {
            return "LOW STOCK";
        } else {
            return "NORMAL";
        }
    }
    
    private void updateStats(int lowStock, int outOfStock, int total) {
        lblTotalLowStock.setText(String.valueOf(lowStock));
        lblTotalOutOfStock.setText(String.valueOf(outOfStock));
        lblTotalItems.setText(String.valueOf(total));
        
        // Calculate stock health percentage
        int healthyStock = total - (lowStock + outOfStock);
        int healthPercentage = total > 0 ? (healthyStock * 100 / total) : 0;
        
        stockHealthBar.setValue(healthPercentage);
        lblHealthValue.setText(healthPercentage + "%");
        
        // Update health bar color based on percentage
        if (healthPercentage >= 70) {
            stockHealthBar.setForeground(successColor);
            lblHealthValue.setForeground(successColor);
        } else if (healthPercentage >= 40) {
            stockHealthBar.setForeground(warningColor);
            lblHealthValue.setForeground(warningColor);
        } else {
            stockHealthBar.setForeground(dangerColor);
            lblHealthValue.setForeground(dangerColor);
        }
    }
    
    private void filterStock() {
        String filter = (String) cmbFilter.getSelectedItem();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        alertTable.setRowSorter(sorter);
        
        if (filter.equals("All Low Stock")) {
            sorter.setRowFilter(null);
        } else if (filter.equals("Critical (≤ 50%)")) {
            sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
                public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                    String status = entry.getStringValue(6);
                    return status.equals("CRITICAL") || status.equals("OUT OF STOCK");
                }
            });
        } else if (filter.equals("Out of Stock")) {
            sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
                public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                    String status = entry.getStringValue(6);
                    return status.equals("OUT OF STOCK");
                }
            });
        } else if (filter.equals("Warning (≤ Min Stock)")) {
            sorter.setRowFilter(null); // All rows are already low stock
        }
    }
    
    private void searchProducts() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            alertTable.setRowSorter(null);
            return;
        }
        
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        alertTable.setRowSorter(sorter);
        
        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                String code = entry.getStringValue(1).toLowerCase();
                String name = entry.getStringValue(2).toLowerCase();
                String category = entry.getStringValue(3).toLowerCase();
                
                return code.contains(keyword) || name.contains(keyword) || category.contains(keyword);
            }
        });
    }
    
    private void handleReorder(int row) {
        int modelRow = alertTable.convertRowIndexToModel(row);
        int productId = (int) tableModel.getValueAt(modelRow, 0);
        String productCode = tableModel.getValueAt(modelRow, 1).toString();
        String productName = tableModel.getValueAt(modelRow, 2).toString();
        int currentStock = (int) tableModel.getValueAt(modelRow, 4);
        int minStock = (int) tableModel.getValueAt(modelRow, 5);
        int suggestedOrder = minStock * 2 - currentStock;
        
        String message = String.format(
            "<html><b style='font-size:14px'>Create Reorder</b><br><br>" +
            "<b>Product:</b> %s<br>" +
            "<b>Code:</b> %s<br>" +
            "<b>Current Stock:</b> <span style='color:%s;'>%d</span><br>" +
            "<b>Minimum Stock:</b> %d<br>" +
            "<b>Suggested Order Quantity:</b> <span style='color:%s;'>%d</span><br><br>" +
            "Do you want to create a reorder for this product?</html>",
            productName,
            productCode,
            currentStock == 0 ? "#EF4444" : (currentStock <= minStock/2 ? "#F59E0B" : "#3B82F6"),
            currentStock,
            minStock,
            suggestedOrder > 0 ? "#10B981" : "#6B7280",
            suggestedOrder > 0 ? suggestedOrder : minStock
        );
        
        int confirm = JOptionPane.showConfirmDialog(this,
            message,
            "Confirm Reorder",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            // Here you would actually create the reorder in database
            JOptionPane.showMessageDialog(this,
                "<html><b>✅ Reorder created successfully!</b><br>" +
                "Order has been sent to purchasing department.</html>",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void createReorder() {
        int[] selectedRows = alertTable.getSelectedRows();
        if (selectedRows.length == 0) {
            showWarning("Please select products to reorder!");
            return;
        }
        
        StringBuilder reorderList = new StringBuilder();
        reorderList.append("<html><b style='font-size:14px'>Products to Reorder</b><br><br>");
        
        double totalValue = 0;
        
        for (int row : selectedRows) {
            int modelRow = alertTable.convertRowIndexToModel(row);
            String code = tableModel.getValueAt(modelRow, 1).toString();
            String name = tableModel.getValueAt(modelRow, 2).toString();
            int currentStock = (int) tableModel.getValueAt(modelRow, 4);
            int minStock = (int) tableModel.getValueAt(modelRow, 5);
            int reorderQty = minStock * 2 - currentStock;
            
            reorderList.append(String.format(
                "<b>%s</b> - %s<br>" +
                "  Current: %d, Min: %d, <b style='color:#10B981;'>Order: %d</b><br><br>",
                code, name, currentStock, minStock, reorderQty > 0 ? reorderQty : minStock));
        }
        
        reorderList.append("</html>");
        
        JTextArea textArea = new JTextArea(reorderList.toString().replaceAll("<[^>]*>", ""));
        textArea.setFont(regularFont);
        textArea.setEditable(false);
        textArea.setBackground(new Color(248, 250, 252));
        textArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 300));
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            scrollPane, 
            "Create Reorder", 
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
            
        if (confirm == JOptionPane.OK_OPTION) {
            JOptionPane.showMessageDialog(this, 
                "<html><b>✅ Reorder created successfully!</b><br>" +
                selectedRows.length + " product(s) have been sent to purchasing department.</html>", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void printReport() {
        // Create a simple print dialog
        StringBuilder report = new StringBuilder();
        report.append("STOCK ALERT REPORT\n");
//        report.append("=".repeat(50)).append("\n");
        report.append("Date: ").append(new java.util.Date()).append("\n\n");
        report.append("Low Stock Items: ").append(lblTotalLowStock.getText()).append("\n");
        report.append("Out of Stock: ").append(lblTotalOutOfStock.getText()).append("\n");
        report.append("Total Products: ").append(lblTotalItems.getText()).append("\n");
        report.append("Stock Health: ").append(lblHealthValue.getText()).append("\n\n");
        report.append("DETAILS:\n");
//        report.append("-".repeat(50)).append("\n");
        
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            report.append(String.format("%s - %s: Stock=%d, Min=%d, Status=%s\n",
                tableModel.getValueAt(i, 1),
                tableModel.getValueAt(i, 2),
                tableModel.getValueAt(i, 4),
                tableModel.getValueAt(i, 5),
                tableModel.getValueAt(i, 6)));
        }
        
        JTextArea textArea = new JTextArea(report.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        textArea.setEditable(false);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        
        JOptionPane.showMessageDialog(this, 
            scrollPane, 
            "Stock Alert Report", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private Component findComponentByName(Container container, String name) {
        for (Component comp : container.getComponents()) {
            if (name.equals(comp.getName())) {
                return comp;
            }
            if (comp instanceof Container) {
                Component found = findComponentByName((Container) comp, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, 
            "<html><b>Error</b><br>" + message + "</html>", 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
    }
    
    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, 
            "<html><b>Warning</b><br>" + message + "</html>", 
            "Warning", 
            JOptionPane.WARNING_MESSAGE);
    }
    
    // Custom renderer for status column
    class StatusRenderer extends DefaultTableCellRenderer {
        public StatusRenderer() {
            setHorizontalAlignment(JLabel.CENTER);
            setOpaque(true);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null && !isSelected) {
                String status = value.toString();
                switch (status) {
                    case "OUT OF STOCK":
                        setBackground(new Color(254, 242, 242));
                        setForeground(dangerColor);
                        setFont(boldFont);
                        setText("🚫 " + status);
                        break;
                    case "CRITICAL":
                        setBackground(new Color(255, 247, 237));
                        setForeground(warningColor);
                        setFont(boldFont);
                        setText("⚠️ " + status);
                        break;
                    case "LOW STOCK":
                        setBackground(new Color(254, 245, 230));
                        setForeground(new Color(245, 158, 11));
                        setText("📉 " + status);
                        break;
                    default:
                        setBackground(Color.WHITE);
                        setForeground(textSecondary);
                }
            } else if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            }
            
            return c;
        }
    }
    
    // Custom renderer for action column
    class ActionRenderer extends DefaultTableCellRenderer {
        public ActionRenderer() {
            setHorizontalAlignment(JLabel.CENTER);
            setOpaque(true);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                setBackground(primaryColor);
                setForeground(Color.WHITE);
                setFont(boldFont);
                setText("📦 REORDER");
                setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            } else {
                setBackground(primaryColor.darker());
                setForeground(Color.WHITE);
            }
            
            return c;
        }
    }
}