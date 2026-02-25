package hardwarepos.views;

import hardwarepos.db.DbConnection;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;
import javax.swing.border.*;

public class SalesPanel extends JPanel {
    private JTable salesTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> cmbFilter;
    private JTextField txtSearch;
    private JButton btnSearch, btnRefresh, btnViewDetails, btnPrint, btnExport;
    private JLabel lblTotalSales, lblTotalAmount, lblTotalTransactions;
    private JComboBox<String> cmbPaymentMethod;
    private JDatePicker startDatePicker, endDatePicker;
    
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
    
    public SalesPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(lightBgColor);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initComponents();
        loadSales();
    }
    
    private void initComponents() {
        // Top Toolbar
        JPanel toolbarPanel = createToolbar();
        
        // Stats Panel
        JPanel statsPanel = createStatsPanel();
        
        // Filter Panel
        JPanel filterPanel = createFilterPanel();
        
        // Combine top panels
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(lightBgColor);
        topPanel.add(toolbarPanel, BorderLayout.NORTH);
        topPanel.add(statsPanel, BorderLayout.CENTER);
        topPanel.add(filterPanel, BorderLayout.SOUTH);
        
        // Center Panel - Table
        JPanel tablePanel = createTablePanel();
        
        // Add panels
        add(topPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
    }
    
    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(15, 0));
        toolbar.setBackground(panelBgColor);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        // Left side - Title with icon
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setBackground(panelBgColor);
        
        JLabel lblIcon = new JLabel("💰");
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        leftPanel.add(lblIcon);
        
        JLabel lblTitle = new JLabel("SALES MANAGEMENT");
        lblTitle.setFont(headingFont);
        lblTitle.setForeground(primaryColor);
        leftPanel.add(lblTitle);
        
        // Right side - Action buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setBackground(panelBgColor);
        
        btnViewDetails = createModernButton("👁️ VIEW DETAILS", primaryColor, 140, 38);
        btnViewDetails.addActionListener(e -> viewSaleDetails());
        actionPanel.add(btnViewDetails);
        
        btnPrint = createModernButton("🖨️ PRINT", warningColor, 120, 38);
        btnPrint.addActionListener(e -> printInvoice());
        actionPanel.add(btnPrint);
        
        btnExport = createModernButton("📤 EXPORT", new Color(155, 89, 182), 120, 38);
        btnExport.addActionListener(e -> exportData());
        actionPanel.add(btnExport);
        
        toolbar.add(leftPanel, BorderLayout.WEST);
        toolbar.add(actionPanel, BorderLayout.EAST);
        
        return toolbar;
    }
    
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 15, 0));
        panel.setBackground(lightBgColor);
        
        // Total Transactions Card
        JPanel transactionsCard = createStatCard("📊 Total Transactions", "0", primaryColor, 
            "Number of sales transactions");
        lblTotalTransactions = (JLabel) findComponentByName(transactionsCard, "valueLabel");
        
        // Total Sales Card
        JPanel salesCard = createStatCard("💰 Total Sales", "$0.00", successColor, 
            "Total revenue from all sales");
        lblTotalAmount = (JLabel) findComponentByName(salesCard, "valueLabel");
        
        // Average Transaction Card
        JPanel avgCard = createStatCard("📈 Average Transaction", "$0.00", warningColor, 
            "Average sale amount");
        
        panel.add(transactionsCard);
        panel.add(salesCard);
        panel.add(avgCard);
        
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
        
        // Title panel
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
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValue.setForeground(color);
        valuePanel.add(lblValue, BorderLayout.WEST);
        
        card.add(titlePanel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(panelBgColor);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, borderColor),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 8, 0, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Quick Filter
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lblQuickFilter = new JLabel("⏱️ Quick Filter:");
        lblQuickFilter.setFont(boldFont);
        lblQuickFilter.setForeground(textPrimary);
        panel.add(lblQuickFilter, gbc);
        
        gbc.gridx = 1;
        cmbFilter = new JComboBox<>(new String[]{"Today", "This Week", "This Month", "Last Month", "This Year", "All Time"});
        cmbFilter.setFont(regularFont);
        cmbFilter.setBackground(Color.WHITE);
        cmbFilter.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        cmbFilter.setPreferredSize(new Dimension(130, 35));
        cmbFilter.addActionListener(e -> loadSales());
        panel.add(cmbFilter, gbc);
        
        // Date Range
        gbc.gridx = 2;
        JLabel lblDateRange = new JLabel("📅 Date Range:");
        lblDateRange.setFont(boldFont);
        lblDateRange.setForeground(textPrimary);
        panel.add(lblDateRange, gbc);
        
        gbc.gridx = 3;
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        datePanel.setBackground(panelBgColor);
        
        startDatePicker = new JDatePicker();
        startDatePicker.setPreferredSize(new Dimension(120, 35));
        datePanel.add(startDatePicker);
        
        JLabel lblTo = new JLabel("to");
        lblTo.setFont(regularFont);
        lblTo.setForeground(textSecondary);
        datePanel.add(lblTo);
        
        endDatePicker = new JDatePicker();
        endDatePicker.setPreferredSize(new Dimension(120, 35));
        datePanel.add(endDatePicker);
        
        panel.add(datePanel, gbc);
        
        // Payment Method
        gbc.gridx = 4;
        JLabel lblPayment = new JLabel("💳 Payment:");
        lblPayment.setFont(boldFont);
        lblPayment.setForeground(textPrimary);
        panel.add(lblPayment, gbc);
        
        gbc.gridx = 5;
        cmbPaymentMethod = new JComboBox<>(new String[]{"All", "Cash", "Card", "Mobile Money", "Credit", "Partial"});
        cmbPaymentMethod.setFont(regularFont);
        cmbPaymentMethod.setBackground(Color.WHITE);
        cmbPaymentMethod.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        cmbPaymentMethod.setPreferredSize(new Dimension(130, 35));
        cmbPaymentMethod.addActionListener(e -> loadSales());
        panel.add(cmbPaymentMethod, gbc);
        
        // Search
        gbc.gridx = 6;
        JLabel lblSearch = new JLabel("🔍 Search:");
        lblSearch.setFont(boldFont);
        lblSearch.setForeground(textPrimary);
        panel.add(lblSearch, gbc);
        
        gbc.gridx = 7;
        txtSearch = new JTextField(12);
        txtSearch.setPreferredSize(new Dimension(150, 35));
        txtSearch.setFont(regularFont);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        txtSearch.putClientProperty("JTextField.placeholderText", "Invoice #...");
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                searchSales();
            }
        });
        panel.add(txtSearch, gbc);
        
        gbc.gridx = 8;
        btnSearch = createModernButton("🔍 SEARCH", primaryColor, 90, 35);
        btnSearch.addActionListener(e -> searchSales());
        panel.add(btnSearch, gbc);
        
        gbc.gridx = 9;
        btnRefresh = createModernButton("🔄 RESET", darkColor, 90, 35);
        btnRefresh.addActionListener(e -> resetFilters());
        panel.add(btnRefresh, gbc);
        
        return panel;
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
        
        JLabel lblTitle = new JLabel("SALES HISTORY");
        lblTitle.setFont(subHeadingFont);
        lblTitle.setForeground(primaryColor);
        titlePanel.add(lblTitle);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        
        // Create table with modern styling - REMOVED TAX AND STATUS COLUMNS
        String[] columns = {"Invoice No", "Date & Time", "Cashier", "Items", "Subtotal", 
                           "Discount", "Net Total", "Payment"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) return Integer.class;
                if (columnIndex == 4 || columnIndex == 5 || columnIndex == 6) return Double.class;
                return String.class;
            }
        };
        
        salesTable = new JTable(tableModel);
        salesTable.setFont(regularFont);
        salesTable.setRowHeight(40);
        salesTable.setShowGrid(false);
        salesTable.setIntercellSpacing(new Dimension(0, 0));
        salesTable.setFillsViewportHeight(true);
        salesTable.setAutoCreateRowSorter(true);
        salesTable.setSelectionBackground(new Color(238, 242, 255)); // Light indigo
        salesTable.setSelectionForeground(textPrimary);
        
        // Table header styling
        JTableHeader header = salesTable.getTableHeader();
        header.setFont(boldFont);
        header.setBackground(new Color(243, 244, 246));
        header.setForeground(textPrimary);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, primaryColor));
        
        // Set column widths
        salesTable.getColumnModel().getColumn(0).setPreferredWidth(120);
        salesTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        salesTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        salesTable.getColumnModel().getColumn(3).setPreferredWidth(60);
        salesTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        salesTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        salesTable.getColumnModel().getColumn(6).setPreferredWidth(90);
        salesTable.getColumnModel().getColumn(7).setPreferredWidth(110);
        
        // Center align some columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        salesTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        salesTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        
        // Right align amount columns with currency formatting
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer() {
            private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "US"));
            
            @Override
            protected void setValue(Object value) {
                if (value instanceof Number) {
                    setText(currencyFormat.format(value));
                    setHorizontalAlignment(JLabel.RIGHT);
                } else {
                    super.setValue(value);
                }
            }
        };
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        salesTable.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        salesTable.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);
        salesTable.getColumnModel().getColumn(6).setCellRenderer(rightRenderer);
        
        // Payment method column with color coding
        salesTable.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                
                if (!isSelected && value != null) {
                    String payment = value.toString().toLowerCase();
                    if (payment.equals("cash")) {
                        setForeground(successColor);
                        setText("💵 Cash");
                    } else if (payment.equals("card")) {
                        setForeground(primaryColor);
                        setText("💳 Card");
                    } else if (payment.equals("mobile money")) {
                        setForeground(warningColor);
                        setText("📱 Mobile");
                    } else if (payment.equals("credit")) {
                        setForeground(dangerColor);
                        setText("⚠️ Credit");
                    } else if (payment.equals("partial")) {
                        setForeground(new Color(147, 51, 234)); // Purple
                        setText("⏳ Partial");
                    } else {
                        setText(payment);
                    }
                }
                return c;
            }
        });
        
        // Double click to view details
        salesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewSaleDetails();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(salesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadSales() {
        tableModel.setRowCount(0);
        String filter = (String) cmbFilter.getSelectedItem();
        String paymentFilter = (String) cmbPaymentMethod.getSelectedItem();
        StringBuilder sql = new StringBuilder();
        
        sql.append("SELECT s.*, u.username, ");
        sql.append("(SELECT COUNT(*) FROM sale_items si WHERE si.sale_id = s.sale_id) as item_count ");
        sql.append("FROM sales s ");
        sql.append("JOIN users u ON s.user_id = u.user_id ");
        sql.append("WHERE 1=1 ");
        
        // Apply date filter
        java.sql.Date startDate = startDatePicker.getDate();
        java.sql.Date endDate = endDatePicker.getDate();
        
        if (startDate != null && endDate != null) {
            sql.append("AND DATE(s.sale_date) BETWEEN ? AND ? ");
        } else {
            switch (filter) {
                case "Today":
                    sql.append("AND DATE(s.sale_date) = CURDATE() ");
                    break;
                case "This Week":
                    sql.append("AND YEARWEEK(s.sale_date) = YEARWEEK(CURDATE()) ");
                    break;
                case "This Month":
                    sql.append("AND MONTH(s.sale_date) = MONTH(CURDATE()) ");
                    sql.append("AND YEAR(s.sale_date) = YEAR(CURDATE()) ");
                    break;
                case "Last Month":
                    sql.append("AND MONTH(s.sale_date) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)) ");
                    sql.append("AND YEAR(s.sale_date) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)) ");
                    break;
                case "This Year":
                    sql.append("AND YEAR(s.sale_date) = YEAR(CURDATE()) ");
                    break;
            }
        }
        
        // Apply payment method filter
        if (!paymentFilter.equals("All")) {
            sql.append("AND s.payment_method = ? ");
        }
        
        sql.append("ORDER BY s.sale_date DESC");
        
        try (Connection conn = DbConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            
            int paramIndex = 1;
            if (startDate != null && endDate != null) {
                pstmt.setDate(paramIndex++, startDate);
                pstmt.setDate(paramIndex++, endDate);
            }
            
            if (!paymentFilter.equals("All")) {
                pstmt.setString(paramIndex, paymentFilter.toLowerCase());
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            double totalAmount = 0;
            int transactionCount = 0;
            
            while (rs.next()) {
                double netAmount = rs.getDouble("net_amount");
                totalAmount += netAmount;
                transactionCount++;
                
                Object[] row = {
                    rs.getString("invoice_no"),
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(rs.getTimestamp("sale_date")),
                    rs.getString("username"),
                    rs.getInt("item_count"),
                    rs.getDouble("total_amount"),
                    rs.getDouble("discount"),
                    netAmount,
                    rs.getString("payment_method")
                };
                tableModel.addRow(row);
            }
            
            // Update stats
            updateStats(totalAmount, transactionCount);
            
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Error loading sales: " + e.getMessage());
        }
    }
    
    private void updateStats(double totalAmount, int transactionCount) {
        lblTotalTransactions.setText(String.valueOf(transactionCount));
        lblTotalAmount.setText(String.format("$%.2f", totalAmount));
        
        // Find average card and update
        Container parent = lblTotalAmount.getParent().getParent().getParent();
        if (parent instanceof JPanel) {
            Component[] components = ((JPanel) parent).getComponents();
            for (Component comp : components) {
                if (comp instanceof JPanel) {
                    JPanel card = (JPanel) comp;
                    if (card.getComponentCount() > 1) {
                        JPanel valuePanel = (JPanel) card.getComponent(1);
                        if (valuePanel.getComponentCount() > 0) {
                            JLabel valueLabel = (JLabel) valuePanel.getComponent(0);
                            if (valueLabel != lblTotalTransactions && valueLabel != lblTotalAmount) {
                                double avg = transactionCount > 0 ? totalAmount / transactionCount : 0;
                                valueLabel.setText(String.format("$%.2f", avg));
                                break;
                            }
                        }
                    }
                }
            }
        }
    }
    
    private void searchSales() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadSales();
            return;
        }
        
        tableModel.setRowCount(0);
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT s.*, u.username, " +
                        "(SELECT COUNT(*) FROM sale_items si WHERE si.sale_id = s.sale_id) as item_count " +
                        "FROM sales s " +
                        "JOIN users u ON s.user_id = u.user_id " +
                        "WHERE s.invoice_no LIKE ? OR u.username LIKE ? " +
                        "ORDER BY s.sale_date DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            
            double totalAmount = 0;
            int transactionCount = 0;
            
            while (rs.next()) {
                double netAmount = rs.getDouble("net_amount");
                totalAmount += netAmount;
                transactionCount++;
                
                Object[] row = {
                    rs.getString("invoice_no"),
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(rs.getTimestamp("sale_date")),
                    rs.getString("username"),
                    rs.getInt("item_count"),
                    rs.getDouble("total_amount"),
                    rs.getDouble("discount"),
                    netAmount,
                    rs.getString("payment_method")
                };
                tableModel.addRow(row);
            }
            
            updateStats(totalAmount, transactionCount);
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void resetFilters() {
        cmbFilter.setSelectedIndex(0);
        cmbPaymentMethod.setSelectedIndex(0);
        startDatePicker.clearDate();
        endDatePicker.clearDate();
        txtSearch.setText("");
        loadSales();
    }
    
    private void viewSaleDetails() {
        int selectedRow = salesTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Please select a sale to view details!");
            return;
        }
        
        String invoiceNo = tableModel.getValueAt(selectedRow, 0).toString();
        
        // Create a simple details dialog
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Sale Details - " + invoiceNo, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(panelBgColor);
        
        JTextArea detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        detailsArea.setBackground(lightBgColor);
        
        // Load sale details
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT s.*, u.username FROM sales s " +
                        "JOIN users u ON s.user_id = u.user_id " +
                        "WHERE s.invoice_no = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, invoiceNo);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                StringBuilder details = new StringBuilder();
//                details.append("=".repeat(50)).append("\n");
                details.append("           SALE DETAILS\n");
//                details.append("=".repeat(50)).append("\n");
                details.append(String.format("Invoice: %s\n", rs.getString("invoice_no")));
                details.append(String.format("Date: %s\n", rs.getTimestamp("sale_date")));
                details.append(String.format("Cashier: %s\n", rs.getString("username")));
                details.append(String.format("Customer: %s\n", rs.getString("customer_name")));
//                details.append("-".repeat(50)).append("\n");
                details.append(String.format("Subtotal: $%.2f\n", rs.getDouble("total_amount")));
                details.append(String.format("Discount: $%.2f\n", rs.getDouble("discount")));
                details.append(String.format("Net Total: $%.2f\n", rs.getDouble("net_amount")));
                details.append(String.format("Payment: %s\n", rs.getString("payment_method")));
                details.append(String.format("Amount Paid: $%.2f\n", rs.getDouble("amount_paid")));
                details.append(String.format("Due Amount: $%.2f\n", rs.getDouble("due_amount")));
//                details.append("=".repeat(50)).append("\n");
                
                detailsArea.setText(details.toString());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        JScrollPane scrollPane = new JScrollPane(detailsArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        
        JButton btnClose = createModernButton("CLOSE", darkColor, 100, 35);
        btnClose.addActionListener(e -> dialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(panelBgColor);
        buttonPanel.add(btnClose);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void printInvoice() {
        int selectedRow = salesTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Please select a sale to print!");
            return;
        }
        
        String invoiceNo = tableModel.getValueAt(selectedRow, 0).toString();
        
        JOptionPane.showMessageDialog(this, 
            "<html><b>🖨️ Printing Invoice</b><br>" +
            "Invoice: " + invoiceNo + "<br><br>" +
            "This feature will send the invoice to the printer.</html>", 
            "Print", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void exportData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Sales Data");
        fileChooser.setSelectedFile(new java.io.File("sales_export.csv"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File file = fileChooser.getSelectedFile();
                java.io.PrintWriter writer = new java.io.PrintWriter(file);
                
                // Write header
                for (int i = 0; i < salesTable.getColumnCount(); i++) {
                    writer.print(salesTable.getColumnName(i));
                    if (i < salesTable.getColumnCount() - 1) writer.print(",");
                }
                writer.println();
                
                // Write data
                for (int i = 0; i < salesTable.getRowCount(); i++) {
                    for (int j = 0; j < salesTable.getColumnCount(); j++) {
                        Object value = salesTable.getValueAt(i, j);
                        writer.print(value != null ? value.toString() : "");
                        if (j < salesTable.getColumnCount() - 1) writer.print(",");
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
    
    // Simple Date Picker class
    class JDatePicker extends JPanel {
        private JTextField dateField;
        private JButton pickerButton;
        private java.util.Date selectedDate;
        
        public JDatePicker() {
            setLayout(new BorderLayout(2, 0));
            setBackground(panelBgColor);
            
            dateField = new JTextField(8);
            dateField.setFont(regularFont);
            dateField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            dateField.setEditable(false);
            
            pickerButton = new JButton("📅");
            pickerButton.setFont(regularFont);
            pickerButton.setBackground(Color.WHITE);
            pickerButton.setBorder(BorderFactory.createLineBorder(borderColor, 1));
            pickerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            pickerButton.setPreferredSize(new Dimension(40, 35));
            pickerButton.addActionListener(e -> showDatePicker());
            
            // Hover effect for picker button
            pickerButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    pickerButton.setBackground(new Color(243, 244, 246));
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    pickerButton.setBackground(Color.WHITE);
                }
            });
            
            add(dateField, BorderLayout.CENTER);
            add(pickerButton, BorderLayout.EAST);
        }
        
        private void showDatePicker() {
            // Simple date input dialog
            String input = JOptionPane.showInputDialog(this, 
                "<html><b>Enter Date</b><br>Format: yyyy-MM-dd<br>Example: 2024-01-31</html>", 
                "Select Date", 
                JOptionPane.PLAIN_MESSAGE);
            
            if (input != null && !input.trim().isEmpty()) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    selectedDate = sdf.parse(input);
                    dateField.setText(sdf.format(selectedDate));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, 
                        "<html><b>Invalid date format!</b><br>Please use yyyy-MM-dd</html>", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
        
        public java.sql.Date getDate() {
            if (selectedDate != null) {
                return new java.sql.Date(selectedDate.getTime());
            }
            return null;
        }
        
        public void clearDate() {
            selectedDate = null;
            dateField.setText("");
        }
        
        @Override
        public void setPreferredSize(Dimension dim) {
            super.setPreferredSize(dim);
            dateField.setPreferredSize(new Dimension(dim.width - 42, dim.height));
        }
    }
}