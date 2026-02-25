package hardwarepos.views;

import hardwarepos.db.DbConnection;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.border.*;
import javax.print.*;
import javax.print.attribute.*;
import javax.print.attribute.standard.*;
import java.io.*;

public class POSInterface extends JFrame {
    private int userId;
    private String userName;
    private JTable cartTable, productTable;
    private DefaultTableModel cartModel, productModel;
    private JTextField txtQuantity, txtDiscount, txtSearch, txtCustomerName, txtCustomerPhone, txtAmountPaid;
    private JLabel lblTotal, lblNetTotal, lblDate, lblCashier, lblItemCount, lblChange, lblDueAmount, lblPaymentStatus;
    private JComboBox<String> cmbPayment, cmbCategory;
    private JButton btnAddToCart, btnRemoveItem, btnClearCart, btnCheckout, btnSearch, btnRefresh, btnSpecialPrice;
    private List<CartItem> cartItems;
    private JTabbedPane tabbedPane;
    private double currentTotal = 0;
    private double currentDiscount = 0;
    private double dueAmount = 0;
    private boolean specialPriceMode = false; // Flag for special price mode
    
    // Printer settings for Xprinter XP-80T (80mm thermal printer)
    private static final String PRINTER_NAME = "XP-80"; // Change to match your printer name
    private static final int PRINT_WIDTH = 48; // 42 columns for 80mm paper
    
    // Modern color palette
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
    private Font headingFont = new Font("Segoe UI", Font.BOLD, 24);
    private Font subHeadingFont = new Font("Segoe UI", Font.BOLD, 16);
    private Font regularFont = new Font("Segoe UI", Font.PLAIN, 14);
    private Font smallFont = new Font("Segoe UI", Font.PLAIN, 12);
    private Font boldFont = new Font("Segoe UI", Font.BOLD, 14);
    
    // Screen dimension variables
    private Dimension screenSize;
    private int screenWidth;
    private int screenHeight;
    private int dividerLocation;
    
    // Cart Item inner class
    class CartItem {
        int productId;
        String code;
        String name;
        double price;
        int quantity;
        double subtotal;
        double buyingPrice;
        double originalPrice; // Store original price for reference
        
        CartItem(int productId, String code, String name, double price, int quantity, double buyingPrice) {
            this.productId = productId;
            this.code = code;
            this.name = name;
            this.price = price;
            this.quantity = quantity;
            this.subtotal = price * quantity;
            this.buyingPrice = buyingPrice;
            this.originalPrice = price;
        }
    }
    
    public POSInterface(int userId, String userName) {
        this.userId = userId;
        this.userName = userName;
        this.cartItems = new ArrayList<>();
        
        // Get screen dimensions for responsive design
        screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        screenWidth = (int) screenSize.getWidth();
        screenHeight = (int) screenSize.getHeight();
        
        // Calculate divider location based on screen width (60% left, 40% right)
        dividerLocation = (int)(screenWidth * 0.6);
        
        setTitle("Point of Sale - Cashier: " + userName);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        //========SET TASKBAR ICON HERE============
        setApplicationIcon();
        
        // Set to full screen
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("TabbedPane.font", regularFont);
            UIManager.put("Button.font", boldFont);
            UIManager.put("Label.font", regularFont);
            UIManager.put("Table.font", smallFont);
            UIManager.put("TableHeader.font", boldFont);
            UIManager.put("TextField.font", regularFont);
            UIManager.put("ComboBox.font", regularFont);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        initComponents();
        loadProducts();
        loadCategories();
        updateDateTime();
        startTimer();
        updateItemCount();
        
        // Center on screen (though full screen will override this)
        setLocationRelativeTo(null);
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
                System.out.println("Default icon created");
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
        
        // Draw gradient background
        GradientPaint gp = new GradientPaint(0, 0, new Color(79, 70, 229), size, size, new Color(16, 185, 129));
        g2.setPaint(gp);
        g2.fillRoundRect(5, 5, size-10, size-10, 15, 15);
        
        // Draw border
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(5, 5, size-10, size-10, 15, 15);
        
        // Draw "POS" text
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
        FontMetrics fm = g2.getFontMetrics();
        String text = "POS";
        int x = (size - fm.stringWidth(text)) / 2;
        int y = ((size - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(text, x, y);
        
        g2.dispose();
        
        setIconImage(image);
    }
    
    private void initComponents() {
        // Create main tabbed pane with modern styling
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(panelBgColor);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Add tabs with styled text
        tabbedPane.addTab("  NEW SALE  ", createNewSalePanel());
        tabbedPane.addTab("  SALES  ", createSalesHistoryPanel());
        tabbedPane.addTab("  CREDIT  ", createCreditSalesPanel());
        
        add(tabbedPane);
        
        // Menu bar
        createMenuBar();
    }
    
    private JPanel createNewSalePanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(lightBgColor);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Top Panel - Header with modern design
        JPanel topPanel = createModernHeader();
        mainPanel.add(topPanel, BorderLayout.NORTH);
        
        // Center Panel - Split into left and right with modern split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(dividerLocation); // Dynamic divider location based on screen size
        splitPane.setBorder(null);
        splitPane.setBackground(lightBgColor);
        
        // Left Panel - Product Browser
        JPanel leftPanel = createModernProductBrowser();
        
        // Right Panel - Shopping Cart
        JPanel rightPanel = createModernShoppingCart();
        
        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    private JPanel createModernHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, darkColor, w, 0, primaryColor);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        header.setPreferredSize(new Dimension(screenWidth, 90));
        header.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 30));
        
        // Left side - Logo and Title
        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 25));
        leftHeader.setOpaque(false);
        
        JLabel lblTitle = new JLabel("TSSUNRIX POS");
        lblTitle.setFont(headingFont);
        lblTitle.setForeground(Color.WHITE);
        leftHeader.add(lblTitle);
        
        // Right side - Date and Cashier
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 25, 25));
        rightHeader.setOpaque(false);
        
        // Date panel
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        datePanel.setOpaque(false);
        
        lblDate = new JLabel();
        lblDate.setFont(regularFont);
        lblDate.setForeground(Color.WHITE);
        datePanel.add(lblDate);
        rightHeader.add(datePanel);
        
        // Cashier panel
        JPanel cashierPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cashierPanel.setOpaque(false);
        
        lblCashier = new JLabel(userName);
        lblCashier.setFont(boldFont);
        lblCashier.setForeground(successColor);
        cashierPanel.add(lblCashier);
        rightHeader.add(cashierPanel);
        
        header.add(leftHeader, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createModernProductBrowser() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(panelBgColor);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titlePanel.setBackground(panelBgColor);
        
        JLabel lblTitleIcon = new JLabel("🔍");
        lblTitleIcon.setFont(subHeadingFont);
        titlePanel.add(lblTitleIcon);
        
        JLabel lblTitle = new JLabel("PRODUCT BROWSER");
        lblTitle.setFont(subHeadingFont);
        lblTitle.setForeground(primaryColor);
        titlePanel.add(lblTitle);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        
        // Search Section
        JPanel searchSection = new JPanel(new BorderLayout(10, 10));
        searchSection.setBackground(panelBgColor);
        searchSection.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        
        // Search bar
        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(panelBgColor);
        
        txtSearch = new JTextField();
        txtSearch.setFont(regularFont);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        txtSearch.putClientProperty("JTextField.placeholderText", "Search by name or code...");
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                searchProducts();
            }
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonPanel.setBackground(panelBgColor);
        
        btnSearch = createModernButton("Search", primaryColor, 90, 40);
        btnSearch.addActionListener(e -> searchProducts());
        
        btnRefresh = createModernButton("⟲", darkColor, 50, 40);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnRefresh.addActionListener(e -> {
            loadProducts();
            txtSearch.setText("");
            cmbCategory.setSelectedIndex(0);
        });
        
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnRefresh);
        
        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(buttonPanel, BorderLayout.EAST);
        
        // Category filter
        JPanel categoryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        categoryPanel.setBackground(panelBgColor);
        
        JLabel lblCategory = new JLabel("Category:");
        lblCategory.setFont(boldFont);
        lblCategory.setForeground(textPrimary);
        
        cmbCategory = new JComboBox<>();
        cmbCategory.setFont(regularFont);
        cmbCategory.setBackground(Color.WHITE);
        cmbCategory.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        cmbCategory.setPreferredSize(new Dimension(180, 35));
        cmbCategory.addItem("All Categories");
        cmbCategory.addActionListener(e -> searchProducts());
        
        categoryPanel.add(lblCategory);
        categoryPanel.add(cmbCategory);
        
        searchSection.add(searchBar, BorderLayout.NORTH);
        searchSection.add(categoryPanel, BorderLayout.SOUTH);
        
        // Product table
        String[] productColumns = {"ID", "Code", "Product", "Selling Price", "Buying Price", "Stock", "Unit"};
        productModel = new DefaultTableModel(productColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        productTable = new JTable(productModel);
        productTable.setRowHeight(40);
        productTable.setFont(regularFont);
        productTable.setShowGrid(false);
        productTable.setIntercellSpacing(new Dimension(0, 0));
        productTable.setSelectionBackground(new Color(238, 242, 255));
        productTable.setSelectionForeground(textPrimary);
        
        // DOUBLE CLICK TO ADD TO CART
        productTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    addSelectedProductToCart();
                }
            }
        });
        
        // Table header styling
        JTableHeader productHeader = productTable.getTableHeader();
        productHeader.setBackground(new Color(243, 244, 246));
        productHeader.setForeground(textPrimary);
        productHeader.setFont(boldFont);
        productHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, primaryColor));
        
        // Column widths
        productTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        productTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        productTable.getColumnModel().getColumn(5).setPreferredWidth(70);
        productTable.getColumnModel().getColumn(6).setPreferredWidth(60);
        
        // Right align prices and stock
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        productTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        productTable.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        productTable.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);
        
        // Stock color renderer
        productTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.RIGHT);
                
                if (!isSelected) {
                    int stock = Integer.parseInt(value.toString());
                    if (stock <= 0) {
                        c.setForeground(dangerColor);
                        c.setFont(boldFont);
                    } else if (stock <= 5) {
                        c.setForeground(dangerColor);
                    } else if (stock <= 10) {
                        c.setForeground(warningColor);
                    } else {
                        c.setForeground(successColor);
                    }
                }
                return c;
            }
        });
        
        JScrollPane productScroll = new JScrollPane(productTable);
        productScroll.setBorder(BorderFactory.createLineBorder(borderColor));
        productScroll.getViewport().setBackground(Color.WHITE);
        
        panel.add(searchSection, BorderLayout.NORTH);
        panel.add(productScroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createModernShoppingCart() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(panelBgColor);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Title with icon and item count
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(panelBgColor);
        
        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftTitle.setBackground(panelBgColor);
        
        JLabel lblCartIcon = new JLabel("🛒");
        lblCartIcon.setFont(subHeadingFont);
        leftTitle.add(lblCartIcon);
        
        JLabel lblTitle = new JLabel("SHOPPING CART");
        lblTitle.setFont(subHeadingFont);
        lblTitle.setForeground(successColor);
        leftTitle.add(lblTitle);
        
        lblItemCount = new JLabel("0 items");
        lblItemCount.setFont(boldFont);
        lblItemCount.setForeground(textSecondary);
        
        titlePanel.add(leftTitle, BorderLayout.WEST);
        titlePanel.add(lblItemCount, BorderLayout.EAST);
        
        // Cart table
        String[] cartColumns = {"ID", "Code", "Product", "Price", "Qty", "Subtotal"};
        cartModel = new DefaultTableModel(cartColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(40);
        cartTable.setFont(regularFont);
        cartTable.setShowGrid(false);
        cartTable.setIntercellSpacing(new Dimension(0, 0));
        cartTable.setSelectionBackground(new Color(254, 242, 242));
        cartTable.getTableHeader().setBackground(new Color(243, 244, 246));
        cartTable.getTableHeader().setForeground(textPrimary);
        cartTable.getTableHeader().setFont(boldFont);
        
        // Column widths
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        cartTable.getColumnModel().getColumn(4).setPreferredWidth(50);
        cartTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        
        // Right align price and subtotal
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        cartTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        cartTable.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);
        
        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setBorder(BorderFactory.createLineBorder(borderColor));
        cartScroll.getViewport().setBackground(Color.WHITE);
        
        // Cart Controls
        JPanel cartControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        cartControls.setBackground(panelBgColor);
        
        btnRemoveItem = createModernButton("Remove Item", dangerColor, 120, 35);
        btnRemoveItem.addActionListener(e -> removeFromCart());
        
        btnClearCart = createModernButton("Clear Cart", textSecondary, 100, 35);
        btnClearCart.addActionListener(e -> clearCart());
        
        // Special Price Button
        btnSpecialPrice = createModernButton("Special Price", new Color(147, 51, 234), 120, 35); // Purple color
        btnSpecialPrice.addActionListener(e -> toggleSpecialPriceMode());
        
        cartControls.add(btnRemoveItem);
        cartControls.add(btnClearCart);
        cartControls.add(btnSpecialPrice);
        
        // Checkout Panel
        JPanel checkoutPanel = createModernCheckoutPanel();
        
        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(cartScroll, BorderLayout.CENTER);
        
        JPanel southPanel = new JPanel(new BorderLayout(10, 10));
        southPanel.setBackground(panelBgColor);
        southPanel.add(cartControls, BorderLayout.NORTH);
        southPanel.add(checkoutPanel, BorderLayout.SOUTH);
        
        panel.add(southPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createModernCheckoutPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(249, 250, 251));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, borderColor),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        panel.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Row 0: Quantity
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1; gbc.weightx = 0.15;
        JLabel lblQty = new JLabel("Quantity:");
        lblQty.setFont(boldFont);
        lblQty.setForeground(textPrimary);
        panel.add(lblQty, gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.20;
        txtQuantity = createModernTextField();
        txtQuantity.setText("1");
        txtQuantity.setHorizontalAlignment(JTextField.CENTER);
        panel.add(txtQuantity, gbc);
        
        gbc.gridx = 2; gbc.gridwidth = 2; gbc.weightx = 0.30;
        btnAddToCart = createModernButton("Add to Cart", successColor, 120, 35);
        btnAddToCart.addActionListener(e -> addSelectedProductToCart());
        panel.add(btnAddToCart, gbc);
        
        // Row 1: Customer Info
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.15;
        JLabel lblCustomer = new JLabel("Customer:");
        lblCustomer.setFont(boldFont);
        lblCustomer.setForeground(textPrimary);
        panel.add(lblCustomer, gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.20;
        txtCustomerName = createModernTextField();
        txtCustomerName.putClientProperty("JTextField.placeholderText", "Name");
        panel.add(txtCustomerName, gbc);
        
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.15;
        JLabel lblPhone = new JLabel("Phone:");
        lblPhone.setFont(boldFont);
        lblPhone.setForeground(textPrimary);
        panel.add(lblPhone, gbc);
        
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.20;
        txtCustomerPhone = createModernTextField();
        txtCustomerPhone.putClientProperty("JTextField.placeholderText", "Phone");
        panel.add(txtCustomerPhone, gbc);
        
        // Row 2: Payment Method and Discount
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1; gbc.weightx = 0.15;
        JLabel lblPayment = new JLabel("Payment:");
        lblPayment.setFont(boldFont);
        lblPayment.setForeground(textPrimary);
        panel.add(lblPayment, gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.20;
        cmbPayment = new JComboBox<>(new String[]{"Cash", "Card", "Credit", "Partial", "Mobile Money"});
        cmbPayment.setFont(regularFont);
        cmbPayment.setBackground(Color.WHITE);
        cmbPayment.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        cmbPayment.setPreferredSize(new Dimension(120, 35));
        cmbPayment.addActionListener(e -> onPaymentMethodChange());
        panel.add(cmbPayment, gbc);
        
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.15;
        JLabel lblDiscount = new JLabel("Discount:");
        lblDiscount.setFont(boldFont);
        lblDiscount.setForeground(textPrimary);
        panel.add(lblDiscount, gbc);
        
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.20;
        txtDiscount = createModernTextField();
        txtDiscount.setText("0");
        txtDiscount.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                calculateTotal();
            }
        });
        panel.add(txtDiscount, gbc);
        
        // Row 3: Amount Paid and Change
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1; gbc.weightx = 0.15;
        JLabel lblPaid = new JLabel("Amount:");
        lblPaid.setFont(boldFont);
        lblPaid.setForeground(textPrimary);
        panel.add(lblPaid, gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.20;
        txtAmountPaid = createModernTextField();
        txtAmountPaid.setText("0");
        txtAmountPaid.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                calculateChange();
            }
        });
        panel.add(txtAmountPaid, gbc);
        
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.15;
        JLabel lblChangeLabel = new JLabel("Change:");
        lblChangeLabel.setFont(boldFont);
        lblChangeLabel.setForeground(textPrimary);
        panel.add(lblChangeLabel, gbc);
        
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.20;
        lblChange = new JLabel("0.00");
        lblChange.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblChange.setForeground(successColor);
        lblChange.setHorizontalAlignment(SwingConstants.RIGHT);
        panel.add(lblChange, gbc);
        
        // Row 4: Due Amount
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 1; gbc.weightx = 0.15;
        JLabel lblDue = new JLabel("Due:");
        lblDue.setFont(boldFont);
        lblDue.setForeground(textPrimary);
        panel.add(lblDue, gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 0.35;
        lblDueAmount = new JLabel("0.00");
        lblDueAmount.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblDueAmount.setForeground(dangerColor);
        panel.add(lblDueAmount, gbc);
        
        // Row 5: Subtotal
        gbc.gridx = 2; gbc.gridy = 5; gbc.gridwidth = 1; gbc.weightx = 0.15;
        JLabel lblSubtotalLabel = new JLabel("Subtotal:");
        lblSubtotalLabel.setFont(boldFont);
        lblSubtotalLabel.setForeground(textSecondary);
        panel.add(lblSubtotalLabel, gbc);
        
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.20;
        lblTotal = new JLabel("0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotal.setForeground(textPrimary);
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        panel.add(lblTotal, gbc);
        
        // Row 6: Net Total
        gbc.gridx = 2; gbc.gridy = 6; gbc.gridwidth = 1; gbc.weightx = 0.15;
        JLabel lblNetTotalLabel = new JLabel("TOTAL:");
        lblNetTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblNetTotalLabel.setForeground(textPrimary);
        panel.add(lblNetTotalLabel, gbc);
        
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.20;
        lblNetTotal = new JLabel("0.00");
        lblNetTotal.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblNetTotal.setForeground(successColor);
        lblNetTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        panel.add(lblNetTotal, gbc);
        
        // Row 7: Checkout Button
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        
        btnCheckout = createModernButton("COMPLETE SALE", successColor, 250, 50);
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnCheckout.addActionListener(e -> checkout());
        panel.add(btnCheckout, gbc);
        
        return panel;
    }
    
    private JTextField createModernTextField() {
        JTextField field = new JTextField();
        field.setFont(regularFont);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }
    
    /**
     * ENHANCED BUTTON CREATION METHOD - Ensures colors show properly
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
        button.setContentAreaFilled(false); // This is key - prevents default painting
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(width, height));
        
        return button;
    }
    
    /**
     * Toggle Special Price Mode
     */
    private void toggleSpecialPriceMode() {
        specialPriceMode = !specialPriceMode;
        if (specialPriceMode) {
            btnSpecialPrice.setBackground(new Color(124, 58, 237)); // Darker purple
            btnSpecialPrice.setText("Special Price ON");
            JOptionPane.showMessageDialog(this, 
                "Special Price Mode ACTIVE\nYou can now set custom prices for your friend!", 
                "Special Price Mode", 
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            btnSpecialPrice.setBackground(new Color(147, 51, 234)); // Original purple
            btnSpecialPrice.setText("Special Price");
            
            // Reset all prices in cart to original
            for (CartItem item : cartItems) {
                item.price = item.originalPrice;
                item.subtotal = item.price * item.quantity;
            }
            refreshCartTable();
            calculateTotal();
            
            JOptionPane.showMessageDialog(this, 
                "Special Price Mode OFF\nPrices reset to original", 
                "Special Price Mode", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void onPaymentMethodChange() {
        String method = (String) cmbPayment.getSelectedItem();
        if (method.equals("Credit") || method.equals("Partial")) {
            txtCustomerName.setBackground(new Color(255, 255, 200));
            txtCustomerPhone.setBackground(new Color(255, 255, 200));
            if (method.equals("Credit")) {
                txtAmountPaid.setText("0");
                txtAmountPaid.setEnabled(false);
                txtAmountPaid.setBackground(new Color(243, 244, 246));
            } else {
                txtAmountPaid.setEnabled(true);
                txtAmountPaid.setBackground(Color.WHITE);
            }
        } else {
            txtCustomerName.setBackground(Color.WHITE);
            txtCustomerPhone.setBackground(Color.WHITE);
            txtAmountPaid.setEnabled(true);
            txtAmountPaid.setBackground(Color.WHITE);
        }
        calculateChange();
    }
    
    private void calculateChange() {
        double netTotal = Double.parseDouble(lblNetTotal.getText());
        double amountPaid = 0;
        
        try {
            amountPaid = Double.parseDouble(txtAmountPaid.getText());
        } catch (NumberFormatException e) {
            amountPaid = 0;
        }
        
        String method = (String) cmbPayment.getSelectedItem();
        
        if (method.equals("Credit")) {
            dueAmount = netTotal;
            lblChange.setText(String.format("%.2f", dueAmount));
            lblChange.setForeground(dangerColor);
            lblDueAmount.setText(String.format("%.2f", dueAmount));
        } else if (method.equals("Partial")) {
            if (amountPaid >= netTotal) {
                double change = amountPaid - netTotal;
                lblChange.setText(String.format("%.2f", change));
                lblChange.setForeground(successColor);
                dueAmount = 0;
                lblDueAmount.setText("0.00");
            } else if (amountPaid <= 0) {
                dueAmount = netTotal;
                lblChange.setText(String.format("%.2f", dueAmount));
                lblChange.setForeground(dangerColor);
                lblDueAmount.setText(String.format("%.2f", dueAmount));
            } else {
                dueAmount = netTotal - amountPaid;
                lblChange.setText(String.format("%.2f", dueAmount));
                lblChange.setForeground(warningColor);
                lblDueAmount.setText(String.format("%.2f", dueAmount));
            }
        } else {
            if (amountPaid < netTotal) {
                lblChange.setText("INSUFFICIENT");
                lblChange.setForeground(dangerColor);
                dueAmount = netTotal - amountPaid;
                lblDueAmount.setText(String.format("%.2f", dueAmount));
            } else {
                double change = amountPaid - netTotal;
                lblChange.setText(String.format("%.2f", change));
                lblChange.setForeground(successColor);
                dueAmount = 0;
                lblDueAmount.setText("0.00");
            }
        }
    }
    
    /**
     * Add selected product to cart with special price option
     */
    private void addSelectedProductToCart() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a product from the list!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String productCode = productModel.getValueAt(selectedRow, 1).toString();
        double sellingPrice = Double.parseDouble(productModel.getValueAt(selectedRow, 3).toString());
        double buyingPrice = Double.parseDouble(productModel.getValueAt(selectedRow, 4).toString());
        
        int quantity;
        try {
            quantity = Integer.parseInt(txtQuantity.getText());
            if (quantity <= 0) quantity = 1;
        } catch (NumberFormatException e) {
            quantity = 1;
        }
        
        // If special price mode is active, ask for custom price
        double priceToUse = sellingPrice;
        if (specialPriceMode) {
            String input = JOptionPane.showInputDialog(this,
                String.format("Enter special price for this product:\nProduct: %s\nRegular Price: $%.2f\nBuying Price: $%.2f",
                    productModel.getValueAt(selectedRow, 2), sellingPrice, buyingPrice),
                "Special Price", JOptionPane.PLAIN_MESSAGE);
            
            if (input != null && !input.trim().isEmpty()) {
                try {
                    priceToUse = Double.parseDouble(input);
                    if (priceToUse < buyingPrice) {
                        int confirm = JOptionPane.showConfirmDialog(this,
                            String.format("Price ($%.2f) is below buying price ($%.2f)!\nThis will result in a loss.\nContinue?", 
                                priceToUse, buyingPrice),
                            "Price Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                        if (confirm != JOptionPane.YES_OPTION) {
                            return;
                        }
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid price! Using regular price.", "Error", JOptionPane.ERROR_MESSAGE);
                    priceToUse = sellingPrice;
                }
            }
        }
        
        addToCartWithPrice(productCode, quantity, priceToUse, buyingPrice);
        txtQuantity.setText("1");
    }
    
    /**
     * Add to cart with specified price (for special pricing)
     */
    private void addToCartWithPrice(String productCode, int quantity, double customPrice, double buyingPrice) {
        String sql = "SELECT * FROM products WHERE product_code = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, productCode);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int productId = rs.getInt("product_id");
                String name = rs.getString("product_name");
                int availableStock = rs.getInt("quantity");
                
                if (quantity > availableStock) {
                    int option = JOptionPane.showConfirmDialog(this, 
                        "Insufficient stock! Available: " + availableStock + 
                        "\nDo you want to add available quantity (" + availableStock + ") instead?",
                        "Stock Alert", 
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                    
                    if (option == JOptionPane.YES_OPTION) {
                        quantity = availableStock;
                    } else {
                        return;
                    }
                }
                
                boolean found = false;
                for (CartItem item : cartItems) {
                    if (item.productId == productId) {
                        int newQuantity = item.quantity + quantity;
                        if (newQuantity > availableStock) {
                            JOptionPane.showMessageDialog(this,
                                "Cannot add more than available stock!",
                                "Stock Limit",
                                JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        item.quantity = newQuantity;
                        item.subtotal = item.price * item.quantity;
                        found = true;
                        break;
                    }
                }
                
                if (!found) {
                    cartItems.add(new CartItem(productId, productCode, name, customPrice, quantity, buyingPrice));
                }
                
                refreshCartTable();
                calculateTotal();
                updateItemCount();
                
                // Show price info if special price was used
                if (customPrice != rs.getDouble("selling_price")) {
                    JOptionPane.showMessageDialog(this,
                        String.format("Added with special price: $%.2f\nRegular price was: $%.2f", customPrice, rs.getDouble("selling_price")),
                        "Special Price Applied", JOptionPane.INFORMATION_MESSAGE);
                }
                
                Toolkit.getDefaultToolkit().beep();
                
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Product not found!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Database error: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void checkout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Cart is empty!", 
                "Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        double netTotal = Double.parseDouble(lblNetTotal.getText());
        double amountPaid = 0;
        
        try {
            amountPaid = Double.parseDouble(txtAmountPaid.getText());
        } catch (NumberFormatException e) {
            amountPaid = 0;
        }
        
        String paymentMethod = (String) cmbPayment.getSelectedItem();
        String customerName = txtCustomerName.getText().trim();
        
        if (paymentMethod.equals("Credit") || paymentMethod.equals("Partial")) {
            if (customerName.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Customer name is required for credit/partial sales!",
                    "Customer Required", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (paymentMethod.equals("Partial") && amountPaid < 0) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter a valid payment amount!",
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            if (amountPaid < netTotal) {
                int option = JOptionPane.showConfirmDialog(this,
                    String.format("Insufficient payment!\nTotal: $%.2f\nPaid: $%.2f\nDue: $%.2f\n\nDo you want to process as PARTIAL payment?",
                        netTotal, amountPaid, (netTotal - amountPaid)),
                    "Payment Options", 
                    JOptionPane.YES_NO_OPTION);
                
                if (option == JOptionPane.YES_OPTION) {
                    cmbPayment.setSelectedItem("Partial");
                    if (customerName.isEmpty()) {
                        String name = JOptionPane.showInputDialog(this, "Enter customer name for partial payment:");
                        if (name != null && !name.trim().isEmpty()) {
                            txtCustomerName.setText(name);
                            checkout();
                        }
                    } else {
                        checkout();
                    }
                }
                return;
            }
        }
        
        double dueAmount = 0;
        if (paymentMethod.equals("Credit")) {
            dueAmount = netTotal;
        } else if (paymentMethod.equals("Partial")) {
            dueAmount = netTotal - amountPaid;
            if (dueAmount < 0) dueAmount = 0;
        }
        
        String confirmMessage;
        if (paymentMethod.equals("Credit")) {
            confirmMessage = String.format("Process CREDIT sale?\nTotal: $%.2f\nDue Date: 30 days\nCustomer: %s",
                netTotal, customerName);
        } else if (paymentMethod.equals("Partial")) {
            confirmMessage = String.format("Process PARTIAL payment?\nTotal: $%.2f\nPaid Now: $%.2f\nRemaining Due: $%.2f\nCustomer: %s",
                netTotal, amountPaid, dueAmount, customerName);
        } else {
            confirmMessage = String.format("Confirm sale?\nTotal: $%.2f\nPaid: $%.2f\nChange: $%.2f",
                netTotal, amountPaid, (amountPaid - netTotal));
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            confirmMessage,
            "Checkout", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            processSale();
        }
    }
    
    /**
     * FIXED processSale method - Stock now decreases correctly by 1 when selling 1 item
     */
    /**
 * FINAL FIX - Let the database trigger handle stock updates
 */
private void processSale() {
    Connection conn = null;
    PreparedStatement saleStmt = null;
    PreparedStatement itemStmt = null;
    PreparedStatement creditStmt = null;
    PreparedStatement checkStockStmt = null;
    PreparedStatement histStmt = null;
    ResultSet generatedKeys = null;
    String invoiceNo = null;
    
    try {
        conn = DbConnection.getConnection();
        conn.setAutoCommit(false);
        
        invoiceNo = "INV-" + System.currentTimeMillis();
        String paymentMethod = ((String) cmbPayment.getSelectedItem()).toLowerCase();
        double netTotal = Double.parseDouble(lblNetTotal.getText());
        double amountPaid = 0;
        double dueAmount = 0;
        
        try {
            amountPaid = Double.parseDouble(txtAmountPaid.getText());
        } catch (NumberFormatException e) {
            amountPaid = 0;
        }
        
        if (paymentMethod.equals("credit")) {
            dueAmount = netTotal;
            amountPaid = 0;
        } else if (paymentMethod.equals("partial")) {
            dueAmount = netTotal - amountPaid;
            if (dueAmount < 0) {
                paymentMethod = "cash";
                dueAmount = 0;
            }
        }
        
        String customerName = txtCustomerName.getText().trim();
        if (customerName.isEmpty()) {
            customerName = "Walk-in";
        }
        String customerPhone = txtCustomerPhone.getText().trim();
        
        String saleStatus;
        if (paymentMethod.equals("credit")) {
            saleStatus = "credit";
        } else if (paymentMethod.equals("partial")) {
            saleStatus = "partial";
        } else {
            saleStatus = "paid";
        }
        
        // DEBUG: Check stock before sale
        System.out.println("\n=== STOCK BEFORE SALE (Trigger will handle update) ===");
        checkStockStmt = conn.prepareStatement("SELECT product_id, product_name, quantity FROM products WHERE product_id = ?");
        for (CartItem item : cartItems) {
            checkStockStmt.setInt(1, item.productId);
            ResultSet rs = checkStockStmt.executeQuery();
            if (rs.next()) {
                int currentStock = rs.getInt("quantity");
                System.out.println("Product: " + item.name + " (ID: " + item.productId + ")");
                System.out.println("  - Current stock: " + currentStock);
                System.out.println("  - Selling: " + item.quantity);
                System.out.println("  - Will become: " + (currentStock - item.quantity) + " (via trigger)");
                
                // Check if enough stock
                if (currentStock < item.quantity) {
                    throw new SQLException("Insufficient stock for product: " + item.name + 
                                          ". Available: " + currentStock + ", Required: " + item.quantity);
                }
            }
            rs.close();
        }
        checkStockStmt.close();
        
        // Insert sale record
        String saleSql = "INSERT INTO sales (invoice_no, user_id, total_amount, discount, net_amount, " +
                       "payment_method, customer_name, customer_phone, amount_paid, due_amount, sale_status, sale_date) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";
        
        saleStmt = conn.prepareStatement(saleSql, Statement.RETURN_GENERATED_KEYS);
        saleStmt.setString(1, invoiceNo);
        saleStmt.setInt(2, userId);
        saleStmt.setDouble(3, currentTotal);
        saleStmt.setDouble(4, currentDiscount);
        saleStmt.setDouble(5, netTotal);
        saleStmt.setString(6, paymentMethod);
        saleStmt.setString(7, customerName);
        saleStmt.setString(8, customerPhone.isEmpty() ? null : customerPhone);
        saleStmt.setDouble(9, amountPaid);
        saleStmt.setDouble(10, dueAmount);
        saleStmt.setString(11, saleStatus);
        
        int saleInserted = saleStmt.executeUpdate();
        System.out.println("Sale record inserted: " + saleInserted);
        
        generatedKeys = saleStmt.getGeneratedKeys();
        int saleId = 0;
        if (generatedKeys.next()) {
            saleId = generatedKeys.getInt(1);
            System.out.println("Sale ID: " + saleId);
        }
        generatedKeys.close();
        saleStmt.close();
        
        // Process each item - ONLY INSERT sale_items
        // The database trigger will automatically update stock
        String itemSql = "INSERT INTO sale_items (sale_id, product_id, quantity, price, subtotal) VALUES (?, ?, ?, ?, ?)";
        
        System.out.println("\n=== PROCESSING SALE ITEMS (Trigger will update stock) ===");
        
        for (CartItem item : cartItems) {
            System.out.println("\nProcessing: " + item.name);
            System.out.println("  Quantity to sell: " + item.quantity);
            
            // ONLY insert sale item - TRIGGER will handle stock update
            itemStmt = conn.prepareStatement(itemSql);
            itemStmt.setInt(1, saleId);
            itemStmt.setInt(2, item.productId);
            itemStmt.setInt(3, item.quantity);
            itemStmt.setDouble(4, item.price);
            itemStmt.setDouble(5, item.subtotal);
            int itemInserted = itemStmt.executeUpdate();
            System.out.println("  Sale item inserted: " + itemInserted + " row(s)");
            itemStmt.close();
            
            // NO MANUAL STOCK UPDATE - LET TRIGGER HANDLE IT
            System.out.println("  ⚡ Stock will be updated by database trigger");
        }
        
        // Handle credit/partial payment
        if (paymentMethod.equals("credit") || paymentMethod.equals("partial")) {
            String creditSql = "INSERT INTO credit_sales (sale_id, customer_name, customer_phone, total_amount, " +
                             "amount_paid, due_amount, due_date, status) VALUES (?, ?, ?, ?, ?, ?, DATE_ADD(NOW(), INTERVAL 30 DAY), 'pending')";
            creditStmt = conn.prepareStatement(creditSql);
            creditStmt.setInt(1, saleId);
            creditStmt.setString(2, customerName);
            creditStmt.setString(3, customerPhone.isEmpty() ? null : customerPhone);
            creditStmt.setDouble(4, netTotal);
            creditStmt.setDouble(5, amountPaid);
            creditStmt.setDouble(6, dueAmount);
            creditStmt.executeUpdate();
            creditStmt.close();
            
            if (paymentMethod.equals("partial") && amountPaid > 0) {
                String paymentHistorySql = "INSERT INTO payment_history (invoice_no, payment_amount, payment_method, notes) " +
                                          "VALUES (?, ?, ?, ?)";
                histStmt = conn.prepareStatement(paymentHistorySql);
                histStmt.setString(1, invoiceNo);
                histStmt.setDouble(2, amountPaid);
                histStmt.setString(3, "Cash");
                histStmt.setString(4, "Initial partial payment");
                histStmt.executeUpdate();
                histStmt.close();
            }
        }
        
        // Commit transaction - trigger will fire when sale_items are inserted
        conn.commit();
        System.out.println("\n✅ Transaction COMMITTED successfully!");
        
        // Verify stock after sale (trigger should have updated it)
        System.out.println("\n=== STOCK AFTER SALE (Verification) ===");
        checkStockStmt = conn.prepareStatement("SELECT product_id, product_name, quantity FROM products WHERE product_id = ?");
        for (CartItem item : cartItems) {
            checkStockStmt.setInt(1, item.productId);
            ResultSet rs = checkStockStmt.executeQuery();
            if (rs.next()) {
                int newStock = rs.getInt("quantity");
                System.out.println("Product: " + item.name);
                System.out.println("  - New stock: " + newStock);
            }
            rs.close();
        }
        checkStockStmt.close();
        
        // Print receipt
        printReceiptToPrinter(invoiceNo);
        
        // Show success message
        if (paymentMethod.equals("credit")) {
            JOptionPane.showMessageDialog(this, 
                "✅ Credit sale completed!\nInvoice: " + invoiceNo + 
                "\nCustomer: " + customerName +
                "\nDue Amount: $" + dueAmount + 
                "\nDue Date: 30 days from now",
                "Credit Sale", 
                JOptionPane.INFORMATION_MESSAGE);
        } else if (paymentMethod.equals("partial")) {
            JOptionPane.showMessageDialog(this, 
                "✅ Partial payment completed!\nInvoice: " + invoiceNo +
                "\nCustomer: " + customerName +
                "\nPaid Now: $" + amountPaid +
                "\nRemaining Due: $" + dueAmount,
                "Partial Payment", 
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            showReceipt(invoiceNo);
        }
        
        // Clear cart and refresh products
        clearCart();
        loadProducts(); // Force reload products with updated stock
        
        // Switch to appropriate tab
        if (paymentMethod.equals("credit") || paymentMethod.equals("partial")) {
            tabbedPane.setSelectedIndex(2); // Credit tab
        } else {
            tabbedPane.setSelectedIndex(1); // Sales history tab
        }
        
    } catch (SQLException e) {
        try {
            if (conn != null) {
                conn.rollback();
                System.out.println("\n❌ Transaction ROLLED BACK due to error: " + e.getMessage());
                JOptionPane.showMessageDialog(this, 
                    "Sale cancelled: " + e.getMessage(),
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        e.printStackTrace();
    } finally {
        // Close resources in finally block
        try {
            if (saleStmt != null && !saleStmt.isClosed()) saleStmt.close();
            if (itemStmt != null && !itemStmt.isClosed()) itemStmt.close();
            if (creditStmt != null && !creditStmt.isClosed()) creditStmt.close();
            if (checkStockStmt != null && !checkStockStmt.isClosed()) checkStockStmt.close();
            if (histStmt != null && !histStmt.isClosed()) histStmt.close();
            if (generatedKeys != null && !generatedKeys.isClosed()) generatedKeys.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
                System.out.println("Database connection closed");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
    
    /**
     * Print receipt to Xprinter XP-80T thermal printer
     */
    private void printReceiptToPrinter(String invoiceNo) {
        try {
            String receiptText = generateReceiptText(invoiceNo);
            
            PrintService printService = findPrinter(PRINTER_NAME);
            
            if (printService == null) {
                printService = PrintServiceLookup.lookupDefaultPrintService();
                if (printService == null) {
                    JOptionPane.showMessageDialog(this, 
                        "No printer found! Receipt saved to file.", 
                        "Printer Info", 
                        JOptionPane.INFORMATION_MESSAGE);
                    saveReceiptToFile(invoiceNo);
                    return;
                }
            }
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            
            // Initialize printer
            baos.write(0x1B); // ESC
            baos.write(0x40); // @
            
            // Set character encoding
            baos.write(0x1B); // ESC
            baos.write(0x74); // t
            baos.write(0x00); // Code page 0 (CP437)
            
            // Print receipt text
            baos.write(receiptText.getBytes("CP437"));
            
            // Feed paper (4 lines)
            baos.write(0x1B); // ESC
            baos.write(0x64); // d
            baos.write(0x04); // 4 lines
            
            // Cut paper
            baos.write(0x1D); // GS
            baos.write(0x56); // V
            baos.write(0x41); // A (cut)
            baos.write(0x00); // 0
            
            DocFlavor flavor = DocFlavor.BYTE_ARRAY.AUTOSENSE;
            Doc doc = new SimpleDoc(baos.toByteArray(), flavor, null);
            PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
            attributes.add(new Copies(1));
            
            printService.createPrintJob().print(doc, attributes);
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Print error: " + e.getMessage() + "\nReceipt saved to file.", 
                "Printer Error", 
                JOptionPane.ERROR_MESSAGE);
            saveReceiptToFile(invoiceNo);
        }
    }
    
    /**
     * Generate receipt text with special price indication
     */
    private String generateReceiptText(String invoiceNo) {
        double amountPaid = 0;
        try {
            amountPaid = Double.parseDouble(txtAmountPaid.getText());
        } catch (NumberFormatException e) {
            amountPaid = 0;
        }
        
        double netTotal = Double.parseDouble(lblNetTotal.getText());
        double change = amountPaid - netTotal;
        String paymentMethod = (String) cmbPayment.getSelectedItem();
        String customerName = txtCustomerName.getText().trim();
        
        StringBuilder receipt = new StringBuilder();
        
        // Header
        receipt.append("\n\n");
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("*** WISHMI STEEL AND FURNITURE ***", PRINT_WIDTH)).append("\n");
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("Wishmi steel pola asala,Kolabage-ara.", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("Tel: 077-553-6714", PRINT_WIDTH)).append("\n");
        receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        
        // Receipt info
        receipt.append(String.format("Invoice: %s\n", invoiceNo));
        receipt.append(String.format("Date: %s\n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        receipt.append(String.format("Cashier: %s\n", userName));
        
        if (!customerName.isEmpty() && !customerName.equals("Walk-in")) {
            receipt.append(String.format("Customer: %s\n", customerName));
        }
        
        receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        
        // Items header
        receipt.append(String.format("** %-18s %3s %8s **\n", "Item", "Qty", "Amount"));
        receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        
        // Items
        for (CartItem item : cartItems) {
            String name = item.name.length() > 20 ? item.name.substring(0, 20) : item.name;
            String priceMarker = (item.price != item.originalPrice) ? "*" : " ";
            receipt.append(String.format("  %-20s %3d %8.2f%s\n", name, item.quantity, item.subtotal, priceMarker));
        }
        
        receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        
        // Totals
        receipt.append(String.format("  %-28s %8.2f\n", "Subtotal:", currentTotal));
        receipt.append(String.format("  %-28s %8.2f\n", "Discount:", currentDiscount));
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        
        // Bold TOTAL
        receipt.append(String.format("  *** %-25s %8.2f ***\n", "TOTAL:", netTotal));
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        
        // Payment info
        receipt.append(String.format("  %-28s %8s\n", "Payment:", paymentMethod));
        
        if (amountPaid > 0) {
            receipt.append(String.format("  %-28s %8.2f\n", "Amount Paid:", amountPaid));
            receipt.append(String.format("  %-28s %8.2f\n", "Change:", change));
        }
        
        if (dueAmount > 0) {
            receipt.append(String.format("  ** DUE AMOUNT: %8.2f **\n", dueAmount));
        }
        
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        
        // Check if any special prices were used
        boolean hasSpecialPrices = false;
        for (CartItem item : cartItems) {
            if (item.price != item.originalPrice) {
                hasSpecialPrices = true;
                break;
            }
        }
        
        if (hasSpecialPrices) {
            receipt.append(centerText("* Special prices applied", PRINT_WIDTH)).append("\n");
        }
        
        receipt.append(centerText("THANK YOU FOR YOUR PURCHASE!", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("PLEASE COME AGAIN", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("pos by TSSUNRIX.0715466251", PRINT_WIDTH)).append("\n");
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        
        return receipt.toString();
    }
    
    /**
     * Generate credit payment receipt
     */
    private String generateCreditPaymentReceipt(String invoiceNo, double payment, double remainingDue, String customerName) {
        StringBuilder receipt = new StringBuilder();
        
        receipt.append("\n\n");
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("*** WISHMI STEEL AND FURNITURE ***", PRINT_WIDTH)).append("\n");
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("CREDIT PAYMENT RECEIPT", PRINT_WIDTH)).append("\n");
        receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        
        receipt.append(String.format("Invoice: %s\n", invoiceNo));
        receipt.append(String.format("Date: %s\n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        receipt.append(String.format("Cashier: %s\n", userName));
        receipt.append(String.format("Customer: %s\n", customerName));
        receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        
        receipt.append(String.format("  %-28s %8.2f\n", "Payment Received:", payment));
        receipt.append(String.format("  %-28s %8.2f\n", "Remaining Due:", remainingDue));
        
        if (remainingDue <= 0) {
            receipt.append(centerText("*** FULLY PAID ***", PRINT_WIDTH)).append("\n");
        } else {
            receipt.append(String.format("  ** %-26s %8.2f **\n", "DUE NOW:", remainingDue));
        }
        
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("THANK YOU FOR YOUR PAYMENT!", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("PLEASE COME AGAIN", PRINT_WIDTH)).append("\n");
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        
        return receipt.toString();
    }
    
    /**
     * Generate credit bill text
     */
    private String generateCreditBillText(String invoiceNo, String customer, String phone, 
                                          double total, double paid, double due, 
                                          String dueDate, String status) {
        StringBuilder receipt = new StringBuilder();
        
        receipt.append("\n\n");
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("*** WISHMI STEEL AND FURNITURE ***", PRINT_WIDTH)).append("\n");
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("CREDIT BILL", PRINT_WIDTH)).append("\n");
        receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        
        receipt.append(centerText("Wishmi steel pola asala,Kolabage-ara.", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("Tel: 077-553-6714", PRINT_WIDTH)).append("\n");
        receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        
        receipt.append(String.format("Invoice: %s\n", invoiceNo));
        receipt.append(String.format("Date: %s\n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        receipt.append(String.format("Cashier: %s\n", userName));
        receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        
        receipt.append(String.format("Customer: %s\n", customer));
        if (!phone.isEmpty()) {
            receipt.append(String.format("Phone: %s\n", phone));
        }
        receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        
        receipt.append(String.format("  %-28s %8.2f\n", "Total Amount:", total));
        receipt.append(String.format("  %-28s %8.2f\n", "Amount Paid:", paid));
        receipt.append(String.format("  %-28s %8.2f\n", "Due Amount:", due));
        receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        
        if (due > 0) {
            receipt.append(String.format("  ** %-26s %8.2f **\n", "AMOUNT DUE:", due));
            receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        }
        
        receipt.append(String.format("  %-28s %8s\n", "Due Date:", dueDate));
        
        String statusDisplay;
        if ("overdue".equals(status)) {
            statusDisplay = "*** OVERDUE ***";
        } else if ("pending".equals(status)) {
            statusDisplay = "** PENDING **";
        } else {
            statusDisplay = "PAID";
        }
        receipt.append(String.format("  %-28s %8s\n", "Status:", statusDisplay));
        
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        
        receipt.append(centerText("PAYMENT INSTRUCTIONS", PRINT_WIDTH)).append("\n");
        receipt.append(repeat("-", PRINT_WIDTH)).append("\n");
        receipt.append("  • Please pay the due amount by the due date\n");
        receipt.append("  • Payments can be made in cash or card\n");
        receipt.append("  • Late payments may incur additional charges\n");
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("THANK YOU FOR YOUR BUSINESS!", PRINT_WIDTH)).append("\n");
        receipt.append(centerText("PLEASE SETTLE DUE AMOUNT", PRINT_WIDTH)).append("\n");
        receipt.append(repeat("=", PRINT_WIDTH)).append("\n");
        
        return receipt.toString();
    }
    
    private String centerText(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int padding = (width - text.length()) / 2;
        return repeat(" ", padding) + text;
    }
    
    private String repeat(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    
    private PrintService findPrinter(String printerName) {
        PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
        for (PrintService printer : printServices) {
            if (printer.getName().toLowerCase().contains(printerName.toLowerCase())) {
                return printer;
            }
        }
        return null;
    }
    
    private void saveReceiptToFile(String invoiceNo) {
        try {
            String receiptText = generateReceiptText(invoiceNo);
            String filename = "receipt_" + invoiceNo + ".txt";
            
            try (FileWriter writer = new FileWriter(filename)) {
                writer.write(receiptText);
            }
            
            JOptionPane.showMessageDialog(this, 
                "Receipt saved to file: " + filename, 
                "Print Fallback", 
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void saveCreditPaymentReceiptToFile(String invoiceNo, double payment, double remainingDue, String customerName) {
        try {
            String receiptText = generateCreditPaymentReceipt(invoiceNo, payment, remainingDue, customerName);
            String filename = "credit_payment_" + invoiceNo + "_" + System.currentTimeMillis() + ".txt";
            
            try (FileWriter writer = new FileWriter(filename)) {
                writer.write(receiptText);
            }
            
            JOptionPane.showMessageDialog(this, 
                "Credit payment receipt saved to file: " + filename, 
                "Print Fallback", 
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void saveCreditBillToFile(String invoiceNo, String customer, double total, double due, String dueDate) {
        try {
            String filename = "credit_bill_" + invoiceNo + ".txt";
            String content = String.format(
                "CREDIT BILL\n" +
                "===========\n" +
                "Invoice: %s\n" +
                "Date: %s\n" +
                "Customer: %s\n" +
                "Total: $%.2f\n" +
                "Due: $%.2f\n" +
                "Due Date: %s\n" +
                "===========",
                invoiceNo, 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                customer, total, due, dueDate);
            
            try (FileWriter writer = new FileWriter(filename)) {
                writer.write(content);
            }
            
            JOptionPane.showMessageDialog(this, 
                "Credit bill saved to file: " + filename, 
                "Print Fallback", 
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void showReceipt(String invoiceNo) {
        JDialog receiptDialog = new JDialog(this, "Receipt - " + invoiceNo, true);
        receiptDialog.setSize(400, 600);
        receiptDialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextArea receiptArea = new JTextArea();
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setEditable(false);
        receiptArea.setBackground(Color.WHITE);
        receiptArea.setMargin(new Insets(10, 10, 10, 10));
        
        receiptArea.setText(generateReceiptText(invoiceNo));
        
        JScrollPane scrollPane = new JScrollPane(receiptArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        JButton btnPrint = createModernButton("Print Again", primaryColor, 130, 35);
        btnPrint.addActionListener(e -> {
            printReceiptToPrinter(invoiceNo);
            JOptionPane.showMessageDialog(receiptDialog, "Receipt sent to printer!", "Success", JOptionPane.INFORMATION_MESSAGE);
        });
        
        JButton btnClose = createModernButton("Close", textSecondary, 100, 35);
        btnClose.addActionListener(e -> receiptDialog.dispose());
        
        buttonPanel.add(btnPrint);
        buttonPanel.add(btnClose);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        receiptDialog.add(panel);
        receiptDialog.setVisible(true);
    }
    
    /**
     * ENHANCED CREDIT SALES PANEL WITH FULL PARTIAL PAYMENT SUPPORT AND SEARCH
     */
    private JPanel createCreditSalesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(lightBgColor);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        String[] columns = {"Invoice", "Date", "Customer", "Phone", "Total", "Paid", "Due", "Due Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable creditTable = new JTable(model);
        creditTable.setRowHeight(35);
        creditTable.setFont(regularFont);
        creditTable.setShowGrid(false);
        creditTable.setIntercellSpacing(new Dimension(0, 0));
        creditTable.setSelectionBackground(new Color(238, 242, 255));
        creditTable.getTableHeader().setBackground(new Color(243, 244, 246));
        creditTable.getTableHeader().setFont(boldFont);
        creditTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, dangerColor));
        
        // Add double-click listener for quick payment
        creditTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showEnhancedPaymentDialog(creditTable, model);
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(creditTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        
        // Top panel with search and buttons
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchPanel.setBackground(Color.WHITE);
        
        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(boldFont);
        lblSearch.setForeground(textPrimary);
        
        JTextField txtCreditSearch = new JTextField(15);
        txtCreditSearch.setFont(regularFont);
        txtCreditSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        txtCreditSearch.putClientProperty("JTextField.placeholderText", "Invoice, Customer or Phone...");
        
        JComboBox<String> cmbSearchType = new JComboBox<>(new String[]{"All Fields", "Invoice", "Customer", "Phone"});
        cmbSearchType.setFont(regularFont);
        cmbSearchType.setBackground(Color.WHITE);
        cmbSearchType.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        cmbSearchType.setPreferredSize(new Dimension(120, 35));
        
        JButton btnSearch = createModernButton("Search", primaryColor, 90, 35);
        JButton btnReset = createModernButton("Reset", textSecondary, 80, 35);
        
        searchPanel.add(lblSearch);
        searchPanel.add(txtCreditSearch);
        searchPanel.add(cmbSearchType);
        searchPanel.add(btnSearch);
        searchPanel.add(btnReset);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonsPanel.setBackground(Color.WHITE);
        
        JButton btnRefresh = createModernButton("Refresh", primaryColor, 100, 35);
        JButton btnReceivePayment = createModernButton("Receive Payment", successColor, 150, 35);
        JButton btnPaymentHistory = createModernButton("Payment History", new Color(128, 0, 128), 150, 35);
        JButton btnOutstanding = createModernButton("Outstanding", warningColor, 120, 35);
        JButton btnViewDetails = createModernButton("View Details", warningColor, 120, 35);
        JButton btnPrintBill = createModernButton("Print Bill", darkColor, 120, 35);
        
        buttonsPanel.add(btnRefresh);
        buttonsPanel.add(btnReceivePayment);
        buttonsPanel.add(btnPaymentHistory);
        buttonsPanel.add(btnOutstanding);
        buttonsPanel.add(btnViewDetails);
        buttonsPanel.add(btnPrintBill);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(buttonsPanel, BorderLayout.EAST);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        loadCreditSales(model);
        
        // Action listeners
        btnRefresh.addActionListener(e -> {
            txtCreditSearch.setText("");
            cmbSearchType.setSelectedIndex(0);
            loadCreditSales(model);
        });
        
        btnSearch.addActionListener(e -> {
            String keyword = txtCreditSearch.getText().trim();
            String searchType = (String) cmbSearchType.getSelectedItem();
            searchCreditSales(model, keyword, searchType);
        });
        
        // Add enter key listener to search field
        txtCreditSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    String keyword = txtCreditSearch.getText().trim();
                    String searchType = (String) cmbSearchType.getSelectedItem();
                    searchCreditSales(model, keyword, searchType);
                }
            }
        });
        
        btnReset.addActionListener(e -> {
            txtCreditSearch.setText("");
            cmbSearchType.setSelectedIndex(0);
            loadCreditSales(model);
        });
        
        btnReceivePayment.addActionListener(e -> showEnhancedPaymentDialog(creditTable, model));
        btnPaymentHistory.addActionListener(e -> showPaymentHistoryDialog(creditTable));
        btnOutstanding.addActionListener(e -> showOutstandingPayments(creditTable, model));
        btnViewDetails.addActionListener(e -> viewCreditDetails(creditTable));
        btnPrintBill.addActionListener(e -> printCreditBill(creditTable));
        
        return panel;
    }
    
    /**
     * Search credit sales based on keyword and search type
     */
    private void searchCreditSales(DefaultTableModel model, String keyword, String searchType) {
        model.setRowCount(0);
        
        if (keyword.isEmpty()) {
            loadCreditSales(model);
            return;
        }
        
        String sql = "SELECT s.invoice_no, s.sale_date, s.customer_name, s.customer_phone, " +
                    "s.total_amount, s.amount_paid, s.due_amount, " +
                    "DATE_ADD(s.sale_date, INTERVAL 30 DAY) as due_date, s.sale_status " +
                    "FROM sales s " +
                    "WHERE s.sale_status IN ('credit', 'partial') ";
        
        // Add search condition based on type
        switch (searchType) {
            case "Invoice":
                sql += " AND s.invoice_no LIKE ? ";
                break;
            case "Customer":
                sql += " AND s.customer_name LIKE ? ";
                break;
            case "Phone":
                sql += " AND s.customer_phone LIKE ? ";
                break;
            case "All Fields":
            default:
                sql += " AND (s.invoice_no LIKE ? OR s.customer_name LIKE ? OR s.customer_phone LIKE ?) ";
                break;
        }
        
        sql += " ORDER BY s.sale_date DESC";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            
            if (searchType.equals("All Fields")) {
                pstmt.setString(1, searchPattern);
                pstmt.setString(2, searchPattern);
                pstmt.setString(3, searchPattern);
            } else {
                pstmt.setString(1, searchPattern);
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            boolean found = false;
            while (rs.next()) {
                found = true;
                LocalDateTime dueDate = rs.getTimestamp("due_date").toLocalDateTime();
                String status = rs.getString("sale_status");
                
                if (dueDate.isBefore(LocalDateTime.now()) && rs.getDouble("due_amount") > 0) {
                    status = "overdue";
                }
                
                Object[] row = {
                    rs.getString("invoice_no"),
                    rs.getTimestamp("sale_date"),
                    rs.getString("customer_name"),
                    rs.getString("customer_phone") != null ? rs.getString("customer_phone") : "",
                    String.format("%.2f", rs.getDouble("total_amount")),
                    String.format("%.2f", rs.getDouble("amount_paid")),
                    String.format("%.2f", rs.getDouble("due_amount")),
                    dueDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    status
                };
                model.addRow(row);
            }
            
            if (!found) {
                JOptionPane.showMessageDialog(this, 
                    "No matching credit sales found for: " + keyword, 
                    "Search Result", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error searching credit sales: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * ENHANCED PAYMENT DIALOG WITH FULL PARTIAL PAYMENT SUPPORT
     */
    private void showEnhancedPaymentDialog(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a credit sale!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String invoiceNo = table.getValueAt(selectedRow, 0).toString();
        String customer = table.getValueAt(selectedRow, 2).toString();
        String phone = table.getValueAt(selectedRow, 3).toString();
        double totalAmount = Double.parseDouble(table.getValueAt(selectedRow, 4).toString());
        double paidAmount = Double.parseDouble(table.getValueAt(selectedRow, 5).toString());
        double dueAmount = Double.parseDouble(table.getValueAt(selectedRow, 6).toString());
        String dueDate = table.getValueAt(selectedRow, 7).toString();
        String status = table.getValueAt(selectedRow, 8).toString();
        
        // Create payment dialog
        JDialog paymentDialog = new JDialog(this, "Process Payment - " + invoiceNo, true);
        paymentDialog.setSize(600, 500);
        paymentDialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Create split pane for history and payment input
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.5);
        splitPane.setBorder(null);
        
        // Top panel - Payment History
        JPanel historyPanel = new JPanel(new BorderLayout(5, 5));
        historyPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(borderColor), 
            "Payment History", 
            TitledBorder.LEFT, 
            TitledBorder.TOP, 
            boldFont, 
            primaryColor
        ));
        
        JTextArea historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        historyArea.setText(getPaymentHistory(invoiceNo));
        
        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setPreferredSize(new Dimension(550, 150));
        historyPanel.add(historyScroll, BorderLayout.CENTER);
        
        // Bottom panel - Payment Input
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(borderColor), 
            "New Payment", 
            TitledBorder.LEFT, 
            TitledBorder.TOP, 
            boldFont, 
            successColor
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Invoice info
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1; gbc.weightx = 0.3;
        inputPanel.add(new JLabel("Invoice:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        inputPanel.add(new JLabel(invoiceNo), gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        inputPanel.add(new JLabel("Customer:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        inputPanel.add(new JLabel(customer + (phone.isEmpty() ? "" : " (" + phone + ")")), gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        inputPanel.add(new JLabel("Total Amount:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JLabel lblTotalVal = new JLabel(String.format("$%.2f", totalAmount));
        lblTotalVal.setFont(boldFont);
        inputPanel.add(lblTotalVal, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1;
        inputPanel.add(new JLabel("Paid Amount:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JLabel lblPaidVal = new JLabel(String.format("$%.2f", paidAmount));
        lblPaidVal.setFont(boldFont);
        lblPaidVal.setForeground(successColor);
        inputPanel.add(lblPaidVal, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 1;
        inputPanel.add(new JLabel("Due Amount:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JLabel lblDueVal = new JLabel(String.format("$%.2f", dueAmount));
        lblDueVal.setFont(boldFont);
        lblDueVal.setForeground(dangerColor);
        inputPanel.add(lblDueVal, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 1;
        inputPanel.add(new JLabel("Due Date:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        inputPanel.add(new JLabel(dueDate + (status.equals("overdue") ? " (OVERDUE)" : "")), gbc);
        
        // Payment amount
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 1;
        inputPanel.add(new JLabel("Payment Amount:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1;
        JTextField paymentField = new JTextField(15);
        paymentField.setFont(regularFont);
        paymentField.setBorder(BorderFactory.createLineBorder(borderColor));
        paymentField.setText(String.valueOf(dueAmount));
        inputPanel.add(paymentField, gbc);
        
        // Payment method
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 1;
        inputPanel.add(new JLabel("Payment Method:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1;
        JComboBox<String> methodCombo = new JComboBox<>(new String[]{"Cash", "Card", "Bank Transfer", "Cheque", "Mobile Money"});
        methodCombo.setFont(regularFont);
        methodCombo.setBorder(BorderFactory.createLineBorder(borderColor));
        inputPanel.add(methodCombo, gbc);
        
        // Notes
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 1;
        inputPanel.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField notesField = new JTextField(20);
        notesField.setFont(regularFont);
        notesField.setBorder(BorderFactory.createLineBorder(borderColor));
        notesField.setToolTipText("Optional notes about this payment");
        inputPanel.add(notesField, gbc);
        
        // Quick amount buttons
        gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 3;
        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        quickPanel.setBackground(inputPanel.getBackground());
        
        JButton btnHalf = createModernButton("50%", warningColor, 70, 30);
        btnHalf.addActionListener(e -> paymentField.setText(String.format("%.2f", dueAmount / 2)));
        
        JButton btnFull = createModernButton("100%", successColor, 70, 30);
        btnFull.addActionListener(e -> paymentField.setText(String.format("%.2f", dueAmount)));
        
        JButton btnClear = createModernButton("Clear", textSecondary, 70, 30);
        btnClear.addActionListener(e -> paymentField.setText(""));
        
        quickPanel.add(btnHalf);
        quickPanel.add(btnFull);
        quickPanel.add(btnClear);
        
        inputPanel.add(quickPanel, gbc);
        
        splitPane.setTopComponent(historyPanel);
        splitPane.setBottomComponent(inputPanel);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton btnProcess = createModernButton("Process Payment", successColor, 150, 40);
        btnProcess.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JButton btnPrintReceipt = createModernButton("Print Receipt", primaryColor, 130, 35);
        btnPrintReceipt.setEnabled(false); // Will enable after successful payment
        
        JButton btnClose = createModernButton("Close", dangerColor, 100, 35);
        
        buttonPanel.add(btnProcess);
        buttonPanel.add(btnPrintReceipt);
        buttonPanel.add(btnClose);
        
        mainPanel.add(splitPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        paymentDialog.add(mainPanel);
        
        // Action listeners
        btnProcess.addActionListener(e -> {
            try {
                double payment = Double.parseDouble(paymentField.getText().trim());
                if (payment <= 0) {
                    JOptionPane.showMessageDialog(paymentDialog, 
                        "Please enter a valid payment amount!", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (payment > dueAmount) {
                    int option = JOptionPane.showConfirmDialog(paymentDialog,
                        String.format("Payment ($%.2f) exceeds due amount ($%.2f).\n" +
                            "Change to return: $%.2f\nContinue with overpayment?", 
                            payment, dueAmount, (payment - dueAmount)),
                        "Overpayment Warning", 
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                    
                    if (option != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
                
                // Process the payment
                processEnhancedCreditPayment(invoiceNo, payment, 
                    methodCombo.getSelectedItem().toString(), 
                    notesField.getText().trim());
                
                // Calculate new due amount
                double newDueAmount = dueAmount - payment;
                if (newDueAmount < 0) newDueAmount = 0;
                
                // Update history area
                historyArea.setText(getPaymentHistory(invoiceNo));
                
                // Enable print button
                btnPrintReceipt.setEnabled(true);
                
                // Update main table
                loadCreditSales(model);
                
                JOptionPane.showMessageDialog(paymentDialog, 
                    String.format("Payment processed successfully!\nAmount: $%.2f\nRemaining Due: $%.2f", 
                        payment, newDueAmount), 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Print receipt option
                int printOption = JOptionPane.showConfirmDialog(paymentDialog,
                    "Print payment receipt?", 
                    "Print Receipt", 
                    JOptionPane.YES_NO_OPTION);
                
                if (printOption == JOptionPane.YES_OPTION) {
                    printCreditPaymentReceipt(invoiceNo, payment, newDueAmount, customer);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(paymentDialog, 
                    "Invalid payment amount!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnPrintReceipt.addActionListener(e -> {
            double payment = Double.parseDouble(paymentField.getText().trim());
            double newDueAmount = dueAmount - payment;
            if (newDueAmount < 0) newDueAmount = 0;
            printCreditPaymentReceipt(invoiceNo, payment, newDueAmount, customer);
        });
        
        btnClose.addActionListener(e -> paymentDialog.dispose());
        
        paymentDialog.setVisible(true);
    }
    
    /**
     * Get payment history for an invoice
     */
    private String getPaymentHistory(String invoiceNo) {
        StringBuilder history = new StringBuilder();
        history.append("Payment History for Invoice: ").append(invoiceNo).append("\n");
        history.append(String.format("%-20s %-12s %-15s %-20s\n", 
            "Date", "Amount", "Method", "Notes"));
        history.append(repeat("-", 70)).append("\n");
        
        String sql = "SELECT * FROM payment_history WHERE invoice_no = ? ORDER BY payment_date DESC";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, invoiceNo);
            ResultSet rs = pstmt.executeQuery();
            
            boolean hasPayments = false;
            while (rs.next()) {
                hasPayments = true;
                history.append(String.format("%-20s $%-11.2f %-15s %-20s\n",
                    rs.getTimestamp("payment_date").toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    rs.getDouble("payment_amount"),
                    rs.getString("payment_method"),
                    rs.getString("notes") != null ? rs.getString("notes") : ""));
            }
            
            if (!hasPayments) {
                history.append("No previous payments recorded.\n");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            history.append("Error loading payment history\n");
        }
        
        return history.toString();
    }
    
    /**
     * Process enhanced credit payment with history tracking
     */
    private void processEnhancedCreditPayment(String invoiceNo, double payment, 
            String method, String notes) {
        Connection conn = null;
        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false);
            
            // Update sales table
            String updateSales = "UPDATE sales SET amount_paid = amount_paid + ?, " +
                "due_amount = due_amount - ?, " +
                "sale_status = CASE " +
                "    WHEN due_amount - ? <= 0 THEN 'paid' " +
                "    ELSE 'partial' " +
                "END " +
                "WHERE invoice_no = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(updateSales);
            pstmt.setDouble(1, payment);
            pstmt.setDouble(2, payment);
            pstmt.setDouble(3, payment);
            pstmt.setString(4, invoiceNo);
            pstmt.executeUpdate();
            
            // Insert payment history
            String insertHistory = "INSERT INTO payment_history (invoice_no, payment_amount, " +
                "payment_method, notes, remaining_due) " +
                "SELECT ?, ?, ?, ?, due_amount FROM sales WHERE invoice_no = ?";
            
            PreparedStatement histStmt = conn.prepareStatement(insertHistory);
            histStmt.setString(1, invoiceNo);
            histStmt.setDouble(2, payment);
            histStmt.setString(3, method);
            histStmt.setString(4, notes.isEmpty() ? null : notes);
            histStmt.setString(5, invoiceNo);
            histStmt.executeUpdate();
            
            conn.commit();
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error processing payment: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    /**
     * Show payment history dialog
     */
    private void showPaymentHistoryDialog(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a credit sale!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String invoiceNo = table.getValueAt(selectedRow, 0).toString();
        String customer = table.getValueAt(selectedRow, 2).toString();
        
        JDialog historyDialog = new JDialog(this, "Payment History - " + invoiceNo, true);
        historyDialog.setSize(700, 500);
        historyDialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Summary panel
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        summaryPanel.setBackground(Color.WHITE);
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT total_amount, amount_paid, due_amount FROM sales WHERE invoice_no = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, invoiceNo);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                double total = rs.getDouble("total_amount");
                double paid = rs.getDouble("amount_paid");
                double due = rs.getDouble("due_amount");
                
                summaryPanel.add(createStatCard("Total Amount", "$" + String.format("%.2f", total), primaryColor));
                summaryPanel.add(createStatCard("Total Paid", "$" + String.format("%.2f", paid), successColor));
                summaryPanel.add(createStatCard("Due Amount", "$" + String.format("%.2f", due), dangerColor));
                summaryPanel.add(createStatCard("Customer", customer, warningColor));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Payment history table
        String[] columns = {"Date", "Amount", "Method", "Notes", "Remaining Due"};
        DefaultTableModel historyModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable historyTable = new JTable(historyModel);
        historyTable.setRowHeight(35);
        historyTable.setFont(regularFont);
        historyTable.setShowGrid(false);
        historyTable.getTableHeader().setBackground(new Color(243, 244, 246));
        historyTable.getTableHeader().setFont(boldFont);
        
        // Load payment history
        String sql = "SELECT * FROM payment_history WHERE invoice_no = ? ORDER BY payment_date DESC";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, invoiceNo);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getTimestamp("payment_date").toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    String.format("$%.2f", rs.getDouble("payment_amount")),
                    rs.getString("payment_method"),
                    rs.getString("notes") != null ? rs.getString("notes") : "-",
                    String.format("$%.2f", rs.getDouble("remaining_due"))
                };
                historyModel.addRow(row);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnPrint = createModernButton("Print History", primaryColor, 150, 35);
        JButton btnClose = createModernButton("Close", dangerColor, 100, 35);
        
        btnPrint.addActionListener(e -> {
            // Print payment history
            JOptionPane.showMessageDialog(historyDialog, 
                "Printing feature coming soon!", 
                "Info", 
                JOptionPane.INFORMATION_MESSAGE);
        });
        
        btnClose.addActionListener(e -> historyDialog.dispose());
        
        buttonPanel.add(btnPrint);
        buttonPanel.add(btnClose);
        
        mainPanel.add(summaryPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        historyDialog.add(mainPanel);
        historyDialog.setVisible(true);
    }
    
    /**
     * Show outstanding payments
     */
    private void showOutstandingPayments(JTable table, DefaultTableModel model) {
        JDialog outstandingDialog = new JDialog(this, "Outstanding Payments", true);
        outstandingDialog.setSize(900, 600);
        outstandingDialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        String[] columns = {"Invoice", "Customer", "Phone", "Total", "Paid", "Due", "Due Date", "Days Overdue", "Status"};
        DefaultTableModel outstandingModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable outstandingTable = new JTable(outstandingModel);
        outstandingTable.setRowHeight(35);
        outstandingTable.setFont(regularFont);
        outstandingTable.setShowGrid(false);
        outstandingTable.getTableHeader().setBackground(new Color(243, 244, 246));
        outstandingTable.getTableHeader().setFont(boldFont);
        
        // Load outstanding payments
        String sql = "SELECT invoice_no, customer_name, customer_phone, total_amount, " +
            "amount_paid, due_amount, " +
            "DATE_ADD(sale_date, INTERVAL 30 DAY) as due_date, " +
            "DATEDIFF(NOW(), DATE_ADD(sale_date, INTERVAL 30 DAY)) as days_overdue, " +
            "sale_status " +
            "FROM sales " +
            "WHERE due_amount > 0 " +
            "ORDER BY due_date";
        
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                LocalDateTime dueDate = rs.getTimestamp("due_date").toLocalDateTime();
                int daysOverdue = rs.getInt("days_overdue");
                String status;
                
                if (dueDate.isBefore(LocalDateTime.now())) {
                    status = "OVERDUE";
                } else {
                    status = "PENDING";
                }
                
                // Color code based on urgency
                String dueDisplay;
                if (daysOverdue > 0) {
                    dueDisplay = daysOverdue + " days overdue";
                } else if (daysOverdue > -7) {
                    dueDisplay = "Due soon (" + (-daysOverdue) + " days)";
                } else {
                    dueDisplay = "Due in " + (-daysOverdue) + " days";
                }
                
                Object[] row = {
                    rs.getString("invoice_no"),
                    rs.getString("customer_name"),
                    rs.getString("customer_phone") != null ? rs.getString("customer_phone") : "",
                    String.format("$%.2f", rs.getDouble("total_amount")),
                    String.format("$%.2f", rs.getDouble("amount_paid")),
                    String.format("$%.2f", rs.getDouble("due_amount")),
                    dueDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    dueDisplay,
                    status
                };
                outstandingModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Set column renderers for colors
        outstandingTable.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    String status = value.toString();
                    if ("OVERDUE".equals(status)) {
                        c.setForeground(dangerColor);
                        c.setFont(boldFont);
                    } else {
                        c.setForeground(warningColor);
                    }
                }
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(outstandingTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(borderColor), 
            "Outstanding Credit Payments", 
            TitledBorder.LEFT, 
            TitledBorder.TOP, 
            boldFont, 
            dangerColor
        ));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton btnProcessSelected = createModernButton("Process Selected Payment", successColor, 200, 35);
        JButton btnViewAll = createModernButton("View All in Credit Tab", primaryColor, 200, 35);
        JButton btnPrintReport = createModernButton("Print Report", warningColor, 150, 35);
        JButton btnClose = createModernButton("Close", dangerColor, 100, 35);
        
        btnProcessSelected.addActionListener(e -> {
            int selected = outstandingTable.getSelectedRow();
            if (selected >= 0) {
                String invNo = outstandingTable.getValueAt(selected, 0).toString();
                // Find and select in main table
                for (int i = 0; i < table.getRowCount(); i++) {
                    if (table.getValueAt(i, 0).toString().equals(invNo)) {
                        table.setRowSelectionInterval(i, i);
                        table.scrollRectToVisible(table.getCellRect(i, 0, true));
                        showEnhancedPaymentDialog(table, model);
                        outstandingDialog.dispose();
                        break;
                    }
                }
            } else {
                JOptionPane.showMessageDialog(outstandingDialog, 
                    "Please select an invoice!", 
                    "No Selection", 
                    JOptionPane.WARNING_MESSAGE);
            }
        });
        
        btnViewAll.addActionListener(e -> {
            tabbedPane.setSelectedIndex(3);
            outstandingDialog.dispose();
        });
        
        btnPrintReport.addActionListener(e -> {
            JOptionPane.showMessageDialog(outstandingDialog, 
                "Printing report feature coming soon!", 
                "Info", 
                JOptionPane.INFORMATION_MESSAGE);
        });
        
        btnClose.addActionListener(e -> outstandingDialog.dispose());
        
        buttonPanel.add(btnProcessSelected);
        buttonPanel.add(btnViewAll);
        buttonPanel.add(btnPrintReport);
        buttonPanel.add(btnClose);
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        outstandingDialog.add(mainPanel);
        outstandingDialog.setVisible(true);
    }
    
    private void loadCreditSales(DefaultTableModel model) {
        model.setRowCount(0);
        
        String sql = "SELECT s.invoice_no, s.sale_date, s.customer_name, s.customer_phone, " +
                    "s.total_amount, s.amount_paid, s.due_amount, " +
                    "DATE_ADD(s.sale_date, INTERVAL 30 DAY) as due_date, s.sale_status " +
                    "FROM sales s " +
                    "WHERE s.sale_status IN ('credit', 'partial') " +
                    "ORDER BY s.sale_date DESC";
        
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                LocalDateTime dueDate = rs.getTimestamp("due_date").toLocalDateTime();
                String status = rs.getString("sale_status");
                
                if (dueDate.isBefore(LocalDateTime.now()) && rs.getDouble("due_amount") > 0) {
                    status = "overdue";
                }
                
                Object[] row = {
                    rs.getString("invoice_no"),
                    rs.getTimestamp("sale_date"),
                    rs.getString("customer_name"),
                    rs.getString("customer_phone") != null ? rs.getString("customer_phone") : "",
                    String.format("%.2f", rs.getDouble("total_amount")),
                    String.format("%.2f", rs.getDouble("amount_paid")),
                    String.format("%.2f", rs.getDouble("due_amount")),
                    dueDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    status
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void receiveCreditPayment(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a credit sale!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String invoiceNo = table.getValueAt(selectedRow, 0).toString();
        String customer = table.getValueAt(selectedRow, 2).toString();
        double dueAmount = Double.parseDouble(table.getValueAt(selectedRow, 6).toString());
        
        String paymentStr = JOptionPane.showInputDialog(this,
            String.format("Customer: %s\nDue Amount: $%.2f\nEnter payment amount:", customer, dueAmount));
        
        if (paymentStr != null && !paymentStr.trim().isEmpty()) {
            try {
                double payment = Double.parseDouble(paymentStr);
                if (payment <= 0) {
                    JOptionPane.showMessageDialog(this, 
                        "Invalid payment amount!", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (payment > dueAmount) {
                    int option = JOptionPane.showConfirmDialog(this,
                        String.format("Payment (%.2f) exceeds due amount (%.2f).\nProcess overpayment? Change: $%.2f",
                            payment, dueAmount, (payment - dueAmount)),
                        "Overpayment", 
                        JOptionPane.YES_NO_OPTION);
                    
                    if (option != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
                
                processCreditPayment(invoiceNo, payment);
                
                double newDueAmount = dueAmount - payment;
                if (newDueAmount < 0) newDueAmount = 0;
                
                printCreditPaymentReceipt(invoiceNo, payment, newDueAmount, customer);
                
                loadCreditSales(model);
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, 
                    "Invalid amount!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void processCreditPayment(String invoiceNo, double payment) {
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "UPDATE sales SET amount_paid = amount_paid + ?, due_amount = due_amount - ?, " +
                        "sale_status = CASE WHEN due_amount - ? <= 0 THEN 'paid' ELSE 'partial' END " +
                        "WHERE invoice_no = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setDouble(1, payment);
            pstmt.setDouble(2, payment);
            pstmt.setDouble(3, payment);
            pstmt.setString(4, invoiceNo);
            pstmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, 
                "Payment received: $" + String.format("%.2f", payment), 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void printCreditPaymentReceipt(String invoiceNo, double payment, double remainingDue, String customerName) {
        try {
            String receiptText = generateCreditPaymentReceipt(invoiceNo, payment, remainingDue, customerName);
            
            PrintService printService = findPrinter(PRINTER_NAME);
            
            if (printService == null) {
                printService = PrintServiceLookup.lookupDefaultPrintService();
                if (printService == null) {
                    saveCreditPaymentReceiptToFile(invoiceNo, payment, remainingDue, customerName);
                    return;
                }
            }
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            
            baos.write(0x1B); // ESC
            baos.write(0x40); // @
            baos.write(0x1B); // ESC
            baos.write(0x74); // t
            baos.write(0x00); // Code page 0 (CP437)
            
            baos.write(receiptText.getBytes("CP437"));
            
            baos.write(0x1B); // ESC
            baos.write(0x64); // d
            baos.write(0x04); // 4 lines
            baos.write(0x1D); // GS
            baos.write(0x56); // V
            baos.write(0x41); // A (cut)
            baos.write(0x00); // 0
            
            DocFlavor flavor = DocFlavor.BYTE_ARRAY.AUTOSENSE;
            Doc doc = new SimpleDoc(baos.toByteArray(), flavor, null);
            PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
            attributes.add(new Copies(1));
            
            printService.createPrintJob().print(doc, attributes);
            
        } catch (Exception e) {
            e.printStackTrace();
            saveCreditPaymentReceiptToFile(invoiceNo, payment, remainingDue, customerName);
        }
    }
    
    private void printCreditBill(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a credit sale to print bill!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String invoiceNo = table.getValueAt(selectedRow, 0).toString();
        String customer = table.getValueAt(selectedRow, 2).toString();
        String phone = table.getValueAt(selectedRow, 3).toString();
        double total = Double.parseDouble(table.getValueAt(selectedRow, 4).toString());
        double paid = Double.parseDouble(table.getValueAt(selectedRow, 5).toString());
        double due = Double.parseDouble(table.getValueAt(selectedRow, 6).toString());
        String dueDate = table.getValueAt(selectedRow, 7).toString();
        String status = table.getValueAt(selectedRow, 8).toString();
        
        try {
            String receiptText = generateCreditBillText(invoiceNo, customer, phone, total, paid, due, dueDate, status);
            
            PrintService printService = findPrinter(PRINTER_NAME);
            
            if (printService == null) {
                printService = PrintServiceLookup.lookupDefaultPrintService();
                if (printService == null) {
                    saveCreditBillToFile(invoiceNo, customer, total, due, dueDate);
                    return;
                }
            }
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            
            baos.write(0x1B); // ESC
            baos.write(0x40); // @
            baos.write(0x1B); // ESC
            baos.write(0x74); // t
            baos.write(0x00); // Code page 0 (CP437)
            
            baos.write(receiptText.getBytes("CP437"));
            
            baos.write(0x1B); // ESC
            baos.write(0x64); // d
            baos.write(0x04); // 4 lines
            baos.write(0x1D); // GS
            baos.write(0x56); // V
            baos.write(0x41); // A (cut)
            baos.write(0x00); // 0
            
            DocFlavor flavor = DocFlavor.BYTE_ARRAY.AUTOSENSE;
            Doc doc = new SimpleDoc(baos.toByteArray(), flavor, null);
            PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
            attributes.add(new Copies(1));
            
            printService.createPrintJob().print(doc, attributes);
            
            JOptionPane.showMessageDialog(this, 
                "Credit bill sent to printer for invoice: " + invoiceNo, 
                "Print Success", 
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            e.printStackTrace();
            saveCreditBillToFile(invoiceNo, customer, total, due, dueDate);
        }
    }
    
    private void viewCreditDetails(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) return;
        
        String invoiceNo = table.getValueAt(selectedRow, 0).toString();
        
        JDialog detailsDialog = new JDialog(this, "Credit Details - " + invoiceNo, true);
        detailsDialog.setSize(600, 500);
        detailsDialog.setLocationRelativeTo(this);
        
        JTextArea detailsArea = new JTextArea();
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        detailsArea.setEditable(false);
        detailsArea.setBackground(Color.WHITE);
        detailsArea.setMargin(new Insets(10, 10, 10, 10));
        
        StringBuilder details = new StringBuilder();
        
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT s.*, u.username FROM sales s " +
                        "JOIN users u ON s.user_id = u.user_id " +
                        "WHERE s.invoice_no = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, invoiceNo);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                details.append(repeat("=", 50)).append("\n");
                details.append("         CREDIT SALE DETAILS\n");
                details.append(repeat("=", 50)).append("\n\n");
                details.append("Invoice: ").append(rs.getString("invoice_no")).append("\n");
                details.append("Date: ").append(rs.getTimestamp("sale_date")).append("\n");
                details.append("Cashier: ").append(rs.getString("username")).append("\n\n");
                details.append("Customer: ").append(rs.getString("customer_name")).append("\n");
                details.append("Phone: ").append(rs.getString("customer_phone") != null ? 
                    rs.getString("customer_phone") : "N/A").append("\n\n");
                details.append(repeat("-", 50)).append("\n");
                details.append(String.format("Total Amount: $%.2f\n", rs.getDouble("total_amount")));
                details.append(String.format("Discount: $%.2f\n", rs.getDouble("discount")));
                details.append(String.format("Net Total: $%.2f\n", rs.getDouble("net_amount")));
                details.append(repeat("-", 50)).append("\n");
                details.append(String.format("Amount Paid: $%.2f\n", rs.getDouble("amount_paid")));
                details.append(String.format("Due Amount: $%.2f\n", rs.getDouble("due_amount")));
                details.append("Status: ").append(rs.getString("sale_status")).append("\n");
                details.append(repeat("=", 50)).append("\n\n");
                
                // Add payment history summary
                details.append("PAYMENT HISTORY:\n");
                details.append(repeat("-", 50)).append("\n");
                details.append(String.format("%-20s %-12s %-15s\n", "Date", "Amount", "Method"));
                details.append(repeat("-", 50)).append("\n");
            }
            
            // Get payment history
            String histSql = "SELECT * FROM payment_history WHERE invoice_no = ? ORDER BY payment_date DESC";
            PreparedStatement histPstmt = conn.prepareStatement(histSql);
            histPstmt.setString(1, invoiceNo);
            ResultSet histRs = histPstmt.executeQuery();
            
            boolean hasHistory = false;
            while (histRs.next()) {
                hasHistory = true;
                details.append(String.format("%-20s $%-11.2f %-15s\n",
                    histRs.getTimestamp("payment_date").toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    histRs.getDouble("payment_amount"),
                    histRs.getString("payment_method")));
            }
            
            if (!hasHistory) {
                details.append("No payment history available\n");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        detailsArea.setText(details.toString());
        
        JScrollPane scrollPane = new JScrollPane(detailsArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        
        JButton btnClose = createModernButton("Close", textSecondary, 100, 35);
        btnClose.addActionListener(e -> detailsDialog.dispose());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(btnClose);
        
        detailsDialog.add(scrollPane, BorderLayout.CENTER);
        detailsDialog.add(buttonPanel, BorderLayout.SOUTH);
        detailsDialog.setVisible(true);
    }
    
    private void loadProducts() {
        productModel.setRowCount(0);
        
        String sql = "SELECT product_id, product_code, product_name, selling_price, buying_price, quantity, unit " +
                     "FROM products ORDER BY product_name";
        
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            System.out.println("\n=== LOADING PRODUCTS ===");
            while (rs.next()) {
                int quantity = rs.getInt("quantity");
                Object[] row = {
                    rs.getInt("product_id"),
                    rs.getString("product_code"),
                    rs.getString("product_name"),
                    String.format("%.2f", rs.getDouble("selling_price")),
                    String.format("%.2f", rs.getDouble("buying_price")),
                    quantity,
                    rs.getString("unit") != null ? rs.getString("unit") : ""
                };
                productModel.addRow(row);
                
                // Debug: Print products with low stock
                if (quantity <= 5) {
                    System.out.println("Low stock alert - " + rs.getString("product_name") + ": " + quantity);
                }
            }
            
            System.out.println("Total products loaded: " + productModel.getRowCount());
            
            // Force table refresh
            productModel.fireTableDataChanged();
            productTable.repaint();
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading products: " + e.getMessage(),
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadCategories() {
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT category_name FROM categories ORDER BY category_name")) {
            
            while (rs.next()) {
                cmbCategory.addItem(rs.getString("category_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void searchProducts() {
        String keyword = txtSearch.getText().trim();
        String category = (String) cmbCategory.getSelectedItem();
        
        productModel.setRowCount(0);
        
        String sql = "SELECT p.product_id, p.product_code, p.product_name, p.selling_price, p.buying_price, p.quantity, p.unit " +
                     "FROM products p LEFT JOIN categories c ON p.category_id = c.category_id " +
                     "WHERE 1=1 ";
        
        if (!keyword.isEmpty()) {
            sql += " AND (p.product_name LIKE ? OR p.product_code LIKE ?) ";
        }
        
        if (category != null && !category.equals("All Categories")) {
            sql += " AND c.category_name = ?";
        }
        
        sql += " ORDER BY p.product_name";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            int paramIndex = 1;
            
            if (!keyword.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + keyword + "%");
                pstmt.setString(paramIndex++, "%" + keyword + "%");
            }
            
            if (category != null && !category.equals("All Categories")) {
                pstmt.setString(paramIndex, category);
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("product_id"),
                    rs.getString("product_code"),
                    rs.getString("product_name"),
                    String.format("%.2f", rs.getDouble("selling_price")),
                    String.format("%.2f", rs.getDouble("buying_price")),
                    rs.getInt("quantity"),
                    rs.getString("unit") != null ? rs.getString("unit") : ""
                };
                productModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void addToCart(String productCode, int quantity) {
        String sql = "SELECT * FROM products WHERE product_code = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, productCode);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int productId = rs.getInt("product_id");
                String name = rs.getString("product_name");
                double price = rs.getDouble("selling_price");
                double buyingPrice = rs.getDouble("buying_price");
                int availableStock = rs.getInt("quantity");
                
                if (quantity > availableStock) {
                    int option = JOptionPane.showConfirmDialog(this, 
                        "Insufficient stock! Available: " + availableStock + 
                        "\nDo you want to add available quantity (" + availableStock + ") instead?",
                        "Stock Alert", 
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                    
                    if (option == JOptionPane.YES_OPTION) {
                        quantity = availableStock;
                    } else {
                        return;
                    }
                }
                
                boolean found = false;
                for (CartItem item : cartItems) {
                    if (item.productId == productId) {
                        int newQuantity = item.quantity + quantity;
                        if (newQuantity > availableStock) {
                            JOptionPane.showMessageDialog(this,
                                "Cannot add more than available stock!",
                                "Stock Limit",
                                JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        item.quantity = newQuantity;
                        item.subtotal = item.price * item.quantity;
                        found = true;
                        break;
                    }
                }
                
                if (!found) {
                    cartItems.add(new CartItem(productId, productCode, name, price, quantity, buyingPrice));
                }
                
                refreshCartTable();
                calculateTotal();
                updateItemCount();
                
                Toolkit.getDefaultToolkit().beep();
                
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Product not found!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Database error: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refreshCartTable() {
        cartModel.setRowCount(0);
        for (CartItem item : cartItems) {
            Object[] row = {
                item.productId,
                item.code,
                item.name,
                String.format("%.2f", item.price),
                item.quantity,
                String.format("%.2f", item.subtotal)
            };
            cartModel.addRow(row);
        }
    }
    
    private void calculateTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.subtotal;
        }
        currentTotal = total;
        
        try {
            currentDiscount = Double.parseDouble(txtDiscount.getText());
            if (currentDiscount < 0) currentDiscount = 0;
            if (currentDiscount > total) currentDiscount = total;
        } catch (NumberFormatException e) {
            currentDiscount = 0;
            txtDiscount.setText("0");
        }
        
        double netTotal = total - currentDiscount;
        if (netTotal < 0) netTotal = 0;
        
        lblTotal.setText(String.format("%.2f", total));
        lblNetTotal.setText(String.format("%.2f", netTotal));
        
        calculateChange();
    }
    
    private void updateItemCount() {
        int count = cartItems.size();
        lblItemCount.setText(count + " item" + (count != 1 ? "s" : ""));
    }
    
    private void removeFromCart() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow >= 0) {
            cartItems.remove(selectedRow);
            refreshCartTable();
            calculateTotal();
            updateItemCount();
        } else {
            JOptionPane.showMessageDialog(this, 
                "Please select an item to remove!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void clearCart() {
        if (!cartItems.isEmpty()) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Clear all items from cart?", 
                "Confirm Clear", 
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                cartItems.clear();
                refreshCartTable();
                calculateTotal();
                updateItemCount();
                txtDiscount.setText("0");
                txtCustomerName.setText("");
                txtCustomerPhone.setText("");
                txtAmountPaid.setText("0");
                lblChange.setText("0.00");
                lblDueAmount.setText("0.00");
                cmbPayment.setSelectedIndex(0);
                specialPriceMode = false;
                btnSpecialPrice.setText("Special Price");
                btnSpecialPrice.setBackground(new Color(147, 51, 234));
            }
        }
    }
    
    private JPanel createSalesHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(lightBgColor);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        String[] columns = {"Invoice No", "Date", "Customer", "Total", "Discount", "Net Total", "Payment", "Cashier"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable historyTable = new JTable(model);
        historyTable.setRowHeight(35);
        historyTable.setFont(regularFont);
        historyTable.setShowGrid(false);
        historyTable.setSelectionBackground(new Color(238, 242, 255));
        historyTable.getTableHeader().setBackground(new Color(243, 244, 246));
        historyTable.getTableHeader().setFont(boldFont);
        historyTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, primaryColor));
        
        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel lblFilter = new JLabel("Filter:");
        lblFilter.setFont(boldFont);
        
        JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"Today", "This Week", "This Month", "All"});
        cmbFilter.setFont(regularFont);
        cmbFilter.setBackground(Color.WHITE);
        cmbFilter.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        cmbFilter.setPreferredSize(new Dimension(120, 35));
        
        JButton btnRefresh = createModernButton("Refresh", primaryColor, 100, 35);
        JButton btnViewDetails = createModernButton("View Details", warningColor, 120, 35);
        
        topPanel.add(lblFilter);
        topPanel.add(cmbFilter);
        topPanel.add(btnRefresh);
        topPanel.add(btnViewDetails);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        loadSalesHistory(model, "All");
        
        btnRefresh.addActionListener(e -> loadSalesHistory(model, (String) cmbFilter.getSelectedItem()));
        btnViewDetails.addActionListener(e -> viewSaleDetails(historyTable));
        
        return panel;
    }
    
    private void loadSalesHistory(DefaultTableModel model, String filter) {
        model.setRowCount(0);
        
        String sql = "SELECT s.invoice_no, s.sale_date, " +
                    "s.customer_name as customer, " +
                    "s.total_amount, s.discount, s.net_amount, " +
                    "s.payment_method, u.username, s.sale_status " +
                    "FROM sales s JOIN users u ON s.user_id = u.user_id ";
        
        switch (filter) {
            case "Today":
                sql += "WHERE DATE(s.sale_date) = CURDATE() ";
                break;
            case "This Week":
                sql += "WHERE YEARWEEK(s.sale_date) = YEARWEEK(CURDATE()) ";
                break;
            case "This Month":
                sql += "WHERE MONTH(s.sale_date) = MONTH(CURDATE()) " +
                       "AND YEAR(s.sale_date) = YEAR(CURDATE()) ";
                break;
        }
        
        sql += "ORDER BY s.sale_date DESC LIMIT 100";
        
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String paymentMethod = rs.getString("payment_method");
                String status = rs.getString("sale_status");
                if (status != null && (status.equals("credit") || status.equals("partial"))) {
                    paymentMethod = status;
                }
                
                Object[] row = {
                    rs.getString("invoice_no"),
                    rs.getTimestamp("sale_date"),
                    rs.getString("customer") != null ? rs.getString("customer") : "Walk-in",
                    String.format("%.2f", rs.getDouble("total_amount")),
                    String.format("%.2f", rs.getDouble("discount")),
                    String.format("%.2f", rs.getDouble("net_amount")),
                    paymentMethod,
                    rs.getString("username")
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void viewSaleDetails(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a sale to view!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String invoiceNo = table.getValueAt(selectedRow, 0).toString();
        
        JDialog detailsDialog = new JDialog(this, "Sale Details - " + invoiceNo, true);
        detailsDialog.setSize(600, 400);
        detailsDialog.setLocationRelativeTo(this);
        
        String[] columns = {"Product", "Quantity", "Price", "Subtotal"};
        DefaultTableModel detailsModel = new DefaultTableModel(columns, 0);
        JTable detailsTable = new JTable(detailsModel);
        detailsTable.setRowHeight(30);
        detailsTable.setFont(regularFont);
        detailsTable.setShowGrid(false);
        
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT p.product_name, si.quantity, si.price, si.subtotal " +
                        "FROM sale_items si " +
                        "JOIN products p ON si.product_id = p.product_id " +
                        "JOIN sales s ON si.sale_id = s.sale_id " +
                        "WHERE s.invoice_no = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, invoiceNo);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                detailsModel.addRow(new Object[]{
                    rs.getString("product_name"),
                    rs.getInt("quantity"),
                    String.format("%.2f", rs.getDouble("price")),
                    String.format("%.2f", rs.getDouble("subtotal"))
                });
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        JScrollPane scrollPane = new JScrollPane(detailsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        
        JButton btnClose = createModernButton("Close", textSecondary, 100, 35);
        btnClose.addActionListener(e -> detailsDialog.dispose());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(btnClose);
        
        detailsDialog.add(scrollPane, BorderLayout.CENTER);
        detailsDialog.add(buttonPanel, BorderLayout.SOUTH);
        detailsDialog.setVisible(true);
    }
    
    private JPanel createTodaySummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(lightBgColor);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setBackground(lightBgColor);
        
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT " +
                        "COUNT(DISTINCT invoice_no) as transactions, " +
                        "COALESCE(SUM(net_amount), 0) as total_sales, " +
                        "COALESCE(AVG(net_amount), 0) as avg_sale, " +
                        "COALESCE(SUM(CASE WHEN sale_status IN ('credit', 'partial') THEN due_amount ELSE 0 END), 0) as credit_due " +
                        "FROM sales WHERE DATE(sale_date) = CURDATE()";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                statsPanel.add(createStatCard("📊 Transactions", rs.getString("transactions"), primaryColor));
                statsPanel.add(createStatCard("💰 Total Sales", "$" + String.format("%.2f", rs.getDouble("total_sales")), successColor));
                statsPanel.add(createStatCard("📈 Average", "$" + String.format("%.2f", rs.getDouble("avg_sale")), warningColor));
                statsPanel.add(createStatCard("⚠️ Credit Due", "$" + String.format("%.2f", rs.getDouble("credit_due")), dangerColor));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        JPanel topProductsPanel = createTopProductsPanel();
        
        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(topProductsPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(smallFont);
        lblTitle.setForeground(textSecondary);
        
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValue.setForeground(color);
        lblValue.setHorizontalAlignment(SwingConstants.CENTER);
        
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createTopProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel lblTitle = new JLabel("🏆 Top Selling Products Today");
        lblTitle.setFont(subHeadingFont);
        lblTitle.setForeground(primaryColor);
        
        String[] columns = {"Product", "Quantity", "Revenue"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(regularFont);
        table.setShowGrid(false);
        table.getTableHeader().setBackground(new Color(243, 244, 246));
        table.getTableHeader().setFont(boldFont);
        
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT p.product_name, SUM(si.quantity) as qty, SUM(si.subtotal) as revenue " +
                        "FROM sale_items si " +
                        "JOIN products p ON si.product_id = p.product_id " +
                        "JOIN sales s ON si.sale_id = s.sale_id " +
                        "WHERE DATE(s.sale_date) = CURDATE() " +
                        "GROUP BY p.product_id " +
                        "ORDER BY qty DESC LIMIT 10";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("product_name"),
                    rs.getInt("qty"),
                    "$" + String.format("%.2f", rs.getDouble("revenue"))
                });
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
        
        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(lightBgColor);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor));
        
        JMenu fileMenu = new JMenu("File");
        JMenu reportsMenu = new JMenu("Reports");
        JMenu toolsMenu = new JMenu("Tools");
        
        Font menuFont = regularFont;
        fileMenu.setFont(menuFont);
        reportsMenu.setFont(menuFont);
        toolsMenu.setFont(menuFont);
        
        JMenuItem newSaleItem = new JMenuItem("New Sale");
        JMenuItem creditSalesItem = new JMenuItem("Credit Sales");
        JMenuItem logoutItem = new JMenuItem("Logout");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        newSaleItem.setFont(menuFont);
        creditSalesItem.setFont(menuFont);
        logoutItem.setFont(menuFont);
        exitItem.setFont(menuFont);
        
        fileMenu.add(newSaleItem);
        fileMenu.add(creditSalesItem);
        fileMenu.addSeparator();
        fileMenu.add(logoutItem);
        fileMenu.add(exitItem);
        
        JMenuItem dailyReport = new JMenuItem("Daily Report");
        JMenuItem weeklyReport = new JMenuItem("Weekly Report");
        JMenuItem monthlyReport = new JMenuItem("Monthly Report");
        JMenuItem creditReport = new JMenuItem("Credit Report");
        
        dailyReport.setFont(menuFont);
        weeklyReport.setFont(menuFont);
        monthlyReport.setFont(menuFont);
        creditReport.setFont(menuFont);
        
        reportsMenu.add(dailyReport);
        reportsMenu.add(weeklyReport);
        reportsMenu.add(monthlyReport);
        reportsMenu.add(creditReport);
        
        JMenuItem calculator = new JMenuItem("Calculator");
        JMenuItem priceChecker = new JMenuItem("Price Checker");
        
        calculator.setFont(menuFont);
        priceChecker.setFont(menuFont);
        
        toolsMenu.add(calculator);
        toolsMenu.add(priceChecker);
        
        menuBar.add(fileMenu);
        menuBar.add(reportsMenu);
        menuBar.add(toolsMenu);
        
        setJMenuBar(menuBar);
        
        newSaleItem.addActionListener(e -> {
            clearCart();
            tabbedPane.setSelectedIndex(0);
        });
        creditSalesItem.addActionListener(e -> tabbedPane.setSelectedIndex(3));
        logoutItem.addActionListener(e -> logout());
        exitItem.addActionListener(e -> System.exit(0));
        dailyReport.addActionListener(e -> JOptionPane.showMessageDialog(this, "Daily Report - Coming soon!"));
        creditReport.addActionListener(e -> tabbedPane.setSelectedIndex(3));
        calculator.addActionListener(e -> {
            try {
                Runtime.getRuntime().exec("calc");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Could not open calculator");
            }
        });
        priceChecker.addActionListener(e -> checkPrice());
    }
    
    private void checkPrice() {
        String code = JOptionPane.showInputDialog(this, "Enter product code:");
        if (code != null && !code.trim().isEmpty()) {
            try (Connection conn = DbConnection.getConnection()) {
                String sql = "SELECT product_name, selling_price, quantity FROM products WHERE product_code = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, code);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    String message = String.format("Product: %s\nPrice: $%.2f\nStock: %d",
                        rs.getString("product_name"),
                        rs.getDouble("selling_price"),
                        rs.getInt("quantity"));
                    JOptionPane.showMessageDialog(this, message, "Price Check", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Product not found!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void updateDateTime() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        lblDate.setText(dtf.format(LocalDateTime.now()));
    }
    
    private void startTimer() {
        Timer timer = new Timer(1000, e -> updateDateTime());
        timer.start();
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", 
            "Logout", 
            JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginForm().setVisible(true);
            this.dispose();
        }
    }
}