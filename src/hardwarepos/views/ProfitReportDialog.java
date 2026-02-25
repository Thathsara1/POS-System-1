package hardwarepos.views;

import hardwarepos.db.DbConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ProfitReportDialog extends JDialog {
    private JTable profitTable;
    private DefaultTableModel tableModel;
    private JTextField txtStartDate, txtEndDate;
    private JButton btnGenerate;
    private JLabel lblTotalProfit;
    
    public ProfitReportDialog(Frame parent) {
        super(parent, "Profit Report", true);
        setSize(900, 600);
        setLocationRelativeTo(parent);
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Date Range"));
        
        topPanel.add(new JLabel("From:"));
        txtStartDate = new JTextField(10);
        topPanel.add(txtStartDate);
        
        topPanel.add(new JLabel("To:"));
        txtEndDate = new JTextField(10);
        topPanel.add(txtEndDate);
        
        btnGenerate = new JButton("Calculate Profit");
        topPanel.add(btnGenerate);
        
        // Table
        String[] columns = {"Date", "Invoice No", "Product", "Quantity", "Selling Price", 
                           "Buying Price", "Profit"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        profitTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(profitTable);
        
        // Bottom panel with total
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Summary"));
        lblTotalProfit = new JLabel("Total Profit: 0.00");
        lblTotalProfit.setFont(new Font("Arial", Font.BOLD, 16));
        bottomPanel.add(lblTotalProfit);
        
        JButton btnPrint = new JButton("Print Report");
        bottomPanel.add(btnPrint);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Actions
        btnGenerate.addActionListener(e -> calculateProfit());
        btnPrint.addActionListener(e -> printReport());
        
        // Set default dates
        txtStartDate.setText(java.time.LocalDate.now().minusDays(30).toString());
        txtEndDate.setText(java.time.LocalDate.now().toString());
    }
    
    private void calculateProfit() {
        String startDate = txtStartDate.getText();
        String endDate = txtEndDate.getText();
        
        tableModel.setRowCount(0);
        
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT DATE(s.sale_date) as sale_date, s.invoice_no, " +
                        "p.product_name, si.quantity, si.price as selling_price, " +
                        "p.buying_price, (si.price - p.buying_price) * si.quantity as profit " +
                        "FROM sales s " +
                        "JOIN sale_items si ON s.sale_id = si.sale_id " +
                        "JOIN products p ON si.product_id = p.product_id " +
                        "WHERE DATE(s.sale_date) BETWEEN ? AND ? " +
                        "ORDER BY s.sale_date DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, startDate);
            pstmt.setString(2, endDate);
            ResultSet rs = pstmt.executeQuery();
            
            double totalProfit = 0;
            
            while (rs.next()) {
                double profit = rs.getDouble("profit");
                totalProfit += profit;
                
                Object[] row = {
                    rs.getDate("sale_date"),
                    rs.getString("invoice_no"),
                    rs.getString("product_name"),
                    rs.getInt("quantity"),
                    rs.getDouble("selling_price"),
                    rs.getDouble("buying_price"),
                    profit
                };
                tableModel.addRow(row);
            }
            
            lblTotalProfit.setText(String.format("Total Profit: %.2f", totalProfit));
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error calculating profit: " + e.getMessage());
        }
    }
    
    private void printReport() {
        JOptionPane.showMessageDialog(this, "Print functionality will be implemented here");
    }
}