package hardwarepos.views;

import hardwarepos.db.DbConnection;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.io.*;

public class AdminDashboard extends JFrame {
    private int userId;
    private String userName;
    private JTabbedPane tabbedPane;
    private JLabel lblTotalProducts, lblTodaySales, lblLowStock, lblTodayProfit;
    private JPanel contentPane;
    private Color primaryColor = new Color(41, 128, 185);
    private Color successColor = new Color(46, 204, 113);
    private Color dangerColor = new Color(231, 76, 60);
    private Color warningColor = new Color(241, 196, 15);
    private Color darkColor = new Color(52, 73, 94);
    
    public AdminDashboard(int userId, String userName) {
        this.userId = userId;
        this.userName = userName;
        initComponents();
        loadDashboardStats();
        
        //========SET TASKBAR ICON HERE============
        setApplicationIcon();
        
        setVisible(true);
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
                System.out.println("Default icon created for AdminDashboard");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            createDefaultIcon(); // Fallback to default
        }
    }
    
    /**
     * Create a default icon programmatically
     */
    private void createDefaultIcon() {
        int size = 64;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        
        // Enable anti-aliasing
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw gradient background (using admin dashboard colors)
        GradientPaint gp = new GradientPaint(0, 0, new Color(41, 128, 185), size, size, new Color(52, 73, 94));
        g2.setPaint(gp);
        g2.fillRoundRect(5, 5, size-10, size-10, 15, 15);
        
        // Draw border
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(5, 5, size-10, size-10, 15, 15);
        
        // Draw "ADMIN" text
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
        FontMetrics fm = g2.getFontMetrics();
        String text = "ADMIN";
        int x = (size - fm.stringWidth(text)) / 2;
        int y = ((size - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(text, x, y);
        
        g2.dispose();
        
        setIconImage(image);
    }
    
    private void initComponents() {
        setTitle("Admin Dashboard - Welcome " + userName);
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("TabbedPane.selected", primaryColor);
            UIManager.put("TabbedPane.background", Color.WHITE);
            UIManager.put("TabbedPane.foreground", darkColor);
            UIManager.put("TabbedPane.font", new Font("Segoe UI", Font.PLAIN, 14));
            UIManager.put("Button.font", new Font("Segoe UI", Font.PLAIN, 12));
            UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 12));
            UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 12));
            UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 12));
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Custom Menu Bar
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(52, 73, 94));
        menuBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        // File Menu
        JMenu fileMenu = createModernMenu("File");
        JMenuItem logoutItem = createModernMenuItem("Logout");
        JMenuItem exitItem = createModernMenuItem("Exit");
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // Reports Menu
        JMenu reportsMenu = createModernMenu("Reports");
        JMenuItem salesReport = createModernMenuItem("Sales Report");
        JMenuItem stockReport = createModernMenuItem("Stock Report");
        JMenuItem profitReport = createModernMenuItem("Profit Report");
        reportsMenu.add(salesReport);
        reportsMenu.add(stockReport);
        reportsMenu.add(profitReport);
        
        // Help Menu
        JMenu helpMenu = createModernMenu("Help");
        JMenuItem aboutItem = createModernMenuItem("About");
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(reportsMenu);
        menuBar.add(helpMenu);
        
        // Add user info to menu bar
        JLabel lblUser = new JLabel("Logged in as: " + userName);
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(lblUser);
        
        setJMenuBar(menuBar);
        
        // Main content pane with gradient background
        contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(Color.WHITE);
        setContentPane(contentPane);
        
        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        contentPane.add(headerPanel, BorderLayout.NORTH);
        
        // Tabbed Pane with modern styling
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(Color.WHITE);
        
        // Add tabs
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Products", new ProductManagementPanel());
        tabbedPane.addTab("Categories", new CategoryManagementPanel());
        tabbedPane.addTab("Sales", new SalesPanel());
        tabbedPane.addTab("Stock Alert", new StockAlertPanel());
        tabbedPane.addTab("Users", new UserManagementPanel());
        
        contentPane.add(tabbedPane, BorderLayout.CENTER);
        
        // Status Bar
        JPanel statusBar = createStatusBar();
        contentPane.add(statusBar, BorderLayout.SOUTH);
        
        // Menu actions
        logoutItem.addActionListener(e -> logout());
        exitItem.addActionListener(e -> System.exit(0));
        salesReport.addActionListener(e -> new SalesReportDialog(this).setVisible(true));
        stockReport.addActionListener(e -> new StockReportDialog(this).setVisible(true));
        profitReport.addActionListener(e -> new ProfitReportDialog(this).setVisible(true));
        aboutItem.addActionListener(e -> showAboutDialog());
        
        // Add window listener for refresh
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                loadDashboardStats();
            }
        });
    }
    
    private JMenu createModernMenu(String title) {
        JMenu menu = new JMenu(title);
        menu.setForeground(Color.WHITE);
        menu.setFont(new Font("Segoe UI", Font.BOLD, 12));
        menu.setBackground(new Color(52, 73, 94));
        return menu;
    }
    
    private JMenuItem createModernMenuItem(String title) {
        JMenuItem item = new JMenuItem(title);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        item.setBackground(Color.WHITE);
        item.setForeground(darkColor);
        item.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        // Hover effect
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                item.setBackground(new Color(240, 240, 240));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                item.setBackground(Color.WHITE);
            }
        });
        
        return item;
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(52, 73, 94));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        // Title
        JLabel lblTitle = new JLabel("HARDWARE POS SYSTEM");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        
        // Date and Time
        JLabel lblDateTime = new JLabel();
        lblDateTime.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDateTime.setForeground(new Color(200, 200, 200));
        
        // Update time every second
        Timer timer = new Timer(1000, e -> {
            lblDateTime.setText(new SimpleDateFormat("EEEE, MMMM dd, yyyy HH:mm:ss").format(new Date()));
        });
        timer.start();
        
        header.add(lblTitle, BorderLayout.WEST);
        header.add(lblDateTime, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(new Color(240, 240, 240));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));
        
        JLabel lblStatus = new JLabel("Ready");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStatus.setForeground(darkColor);
        
        statusBar.add(lblStatus);
        
        return statusBar;
    }
    
    private JPanel createDashboardPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        // Welcome message
        JPanel welcomePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        welcomePanel.setBackground(Color.WHITE);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        JLabel lblWelcome = new JLabel("Welcome back, " + userName + "!");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblWelcome.setForeground(darkColor);
        welcomePanel.add(lblWelcome);
        
        mainPanel.add(welcomePanel, BorderLayout.NORTH);
        
        // Stats cards panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Create modern stat cards
        JPanel productCard = createModernStatCard("Total Products", "0", primaryColor, 
            "Total products in inventory");
        JPanel salesCard = createModernStatCard("Today's Sales", "$0.00", successColor, 
            "Sales amount for today");
        JPanel stockCard = createModernStatCard("Low Stock Items", "0", dangerColor, 
            "Items below minimum stock level");
        JPanel profitCard = createModernStatCard("Today's Profit", "$0.00", warningColor, 
            "Profit for today");
        
        // Store references to value labels
        lblTotalProducts = (JLabel) findComponentByName(productCard, "valueLabel");
        lblTodaySales = (JLabel) findComponentByName(salesCard, "valueLabel");
        lblLowStock = (JLabel) findComponentByName(stockCard, "valueLabel");
        lblTodayProfit = (JLabel) findComponentByName(profitCard, "valueLabel");
        
        statsPanel.add(productCard);
        statsPanel.add(salesCard);
        statsPanel.add(stockCard);
        statsPanel.add(profitCard);
        
        // Recent activity panel
        JPanel activityPanel = createRecentActivityPanel();
        
        // Split pane for stats and activity
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, statsPanel, activityPanel);
        splitPane.setResizeWeight(0.4);
        splitPane.setBorder(null);
        splitPane.setBackground(Color.WHITE);
        
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    private JPanel createModernStatCard(String title, String value, Color color, String tooltip) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setToolTipText(tooltip);
        
        // Add colored top border
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 0, 0, 0, color),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        // Add shadow effect
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(9, 14, 9, 14)
        ));
        
        // Title panel
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        titlePanel.setBackground(Color.WHITE);
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTitle.setForeground(new Color(100, 100, 100));
        titlePanel.add(lblTitle);
        
        // Value panel
        JPanel valuePanel = new JPanel(new BorderLayout());
        valuePanel.setBackground(Color.WHITE);
        
        JLabel lblValue = new JLabel(value, SwingConstants.LEFT);
        lblValue.setName("valueLabel");
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblValue.setForeground(color);
        valuePanel.add(lblValue, BorderLayout.WEST);
        
        card.add(titlePanel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createRecentActivityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(0, 20, 20, 20),
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                "Recent Activities",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                darkColor
            )
        ));
        
        // Create table for recent activities
        String[] columns = {"Time", "Activity", "User", "Amount"};
        Object[][] data = getRecentActivities();
        
        JTable table = new JTable(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(240, 240, 240));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private Object[][] getRecentActivities() {
        Object[][] activities = new Object[10][4];
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DbConnection.getConnection();
            String sql = "SELECT TIME_FORMAT(s.sale_date, '%H:%i') as time, " +
                        "CONCAT('Sale #', s.sale_id) as activity, " +
                        "u.username as user, " +
                        "s.net_amount as amount " +
                        "FROM sales s " +
                        "JOIN users u ON s.user_id = u.user_id " +
                        "ORDER BY s.sale_date DESC LIMIT 10";
            
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            int i = 0;
            while (rs.next() && i < 10) {
                activities[i][0] = rs.getString("time");
                activities[i][1] = rs.getString("activity");
                activities[i][2] = rs.getString("user");
                activities[i][3] = String.format("$%.2f", rs.getDouble("amount"));
                i++;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DbConnection.closeResources(conn, pstmt, rs);
        }
        
        return activities;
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
    
    private void loadDashboardStats() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                Connection conn = null;
                Statement stmt = null;
                ResultSet rs = null;
                
                try {
                    conn = DbConnection.getConnection();
                    stmt = conn.createStatement();
                    
                    // Total products - removed 'deleted' column
                    rs = stmt.executeQuery("SELECT COUNT(*) FROM products");
                    if (rs.next()) {
                        final int count = rs.getInt(1);
                        SwingUtilities.invokeLater(() -> lblTotalProducts.setText(String.valueOf(count)));
                    }
                    rs.close();
                    
                    // Today's sales
                    rs = stmt.executeQuery("SELECT COALESCE(SUM(net_amount), 0) FROM sales WHERE DATE(sale_date) = CURDATE()");
                    if (rs.next()) {
                        final double amount = rs.getDouble(1);
                        SwingUtilities.invokeLater(() -> lblTodaySales.setText(String.format("$%.2f", amount)));
                    }
                    rs.close();
                    
                    // Low stock items - removed 'deleted' column
                    rs = stmt.executeQuery("SELECT COUNT(*) FROM products WHERE quantity <= min_stock_level");
                    if (rs.next()) {
                        final int count = rs.getInt(1);
                        SwingUtilities.invokeLater(() -> lblLowStock.setText(String.valueOf(count)));
                    }
                    rs.close();
                    
                    // Today's profit
                    rs = stmt.executeQuery(
                        "SELECT COALESCE(SUM((si.price - p.buying_price) * si.quantity), 0) " +
                        "FROM sales s " +
                        "JOIN sale_items si ON s.sale_id = si.sale_id " +
                        "JOIN products p ON si.product_id = p.product_id " +
                        "WHERE DATE(s.sale_date) = CURDATE()"
                    );
                    if (rs.next()) {
                        final double profit = rs.getDouble(1);
                        SwingUtilities.invokeLater(() -> lblTodayProfit.setText(String.format("$%.2f", profit)));
                    }
                    
                } catch (SQLException e) {
                    e.printStackTrace();
                    SwingUtilities.invokeLater(() -> 
                        JOptionPane.showMessageDialog(AdminDashboard.this, 
                            "Error loading dashboard stats: " + e.getMessage(),
                            "Database Error", 
                            JOptionPane.ERROR_MESSAGE)
                    );
                } finally {
                    DbConnection.closeResources(conn, stmt, rs);
                }
                return null;
            }
            
            @Override
            protected void done() {
                // Refresh recent activities
                refreshRecentActivities();
            }
        };
        
        worker.execute();
    }
    
    private void refreshRecentActivities() {
        // Find and refresh the dashboard panel
        Component[] components = contentPane.getComponents();
        for (Component comp : components) {
            if (comp instanceof JTabbedPane) {
                JTabbedPane tabPane = (JTabbedPane) comp;
                Component dashboardComp = tabPane.getComponentAt(0);
                if (dashboardComp instanceof JPanel) {
                    Component[] dashboardComponents = ((JPanel) dashboardComp).getComponents();
                    for (Component dashComp : dashboardComponents) {
                        if (dashComp instanceof JSplitPane) {
                            JSplitPane splitPane = (JSplitPane) dashComp;
                            Component rightComp = splitPane.getRightComponent();
                            if (rightComp instanceof JPanel) {
                                ((JPanel) rightComp).removeAll();
                                ((JPanel) rightComp).add(createRecentActivityPanel(), BorderLayout.CENTER);
                                ((JPanel) rightComp).revalidate();
                                ((JPanel) rightComp).repaint();
                                break;
                            }
                        }
                    }
                }
                break;
            }
        }
    }
    
    private void showAboutDialog() {
        JDialog aboutDialog = new JDialog(this, "About Hardware POS", true);
        aboutDialog.setSize(400, 300);
        aboutDialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblTitle = new JLabel("Hardware POS System", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(primaryColor);
        
        JTextArea textArea = new JTextArea(
            "Version 1.0\n\n" +
            "A modern Point of Sale system for hardware stores.\n\n" +
            "Features:\n" +
            "• Product Management\n" +
            "• Sales Processing\n" +
            "• Stock Alert System\n" +
            "• User Management\n" +
            "• Reports Generation\n\n" +
            "© 2024 Hardware POS. All rights reserved."
        );
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(Color.WHITE);
        textArea.setForeground(darkColor);
        
        JButton btnClose = new JButton("Close");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnClose.setBackground(primaryColor);
        btnClose.setForeground(Color.WHITE);
        btnClose.setBorderPainted(false);
        btnClose.setFocusPainted(false);
        btnClose.addActionListener(e -> aboutDialog.dispose());
        
        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(textArea, BorderLayout.CENTER);
        panel.add(btnClose, BorderLayout.SOUTH);
        
        aboutDialog.add(panel);
        aboutDialog.setVisible(true);
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", 
            "Logout", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginForm().setVisible(true);
            this.dispose();
        }
    }
}