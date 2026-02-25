package hardwarepos.views;

import hardwarepos.db.DbConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class SalesReportDialog extends JDialog {
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> cmbReportType;
    private JTextField txtStartDate, txtEndDate;
    private JButton btnGenerate, btnPrint;
    
    public SalesReportDialog(Frame parent) {
        super(parent, "Sales Report", true);
        setSize(900, 600);
        setLocationRelativeTo(parent);
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Top panel for filters
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Report Filters"));
        
        topPanel.add(new JLabel("Report Type:"));
        cmbReportType = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly", "Custom Range"});
        topPanel.add(cmbReportType);
        
        topPanel.add(new JLabel("From:"));
        txtStartDate = new JTextField(10);
        txtStartDate.setText(LocalDate.now().toString());
        topPanel.add(txtStartDate);
        
        topPanel.add(new JLabel("To:"));
        txtEndDate = new JTextField(10);
        txtEndDate.setText(LocalDate.now().toString());
        topPanel.add(txtEndDate);
        
        btnGenerate = new JButton("Generate Report");
        topPanel.add(btnGenerate);
        
        btnPrint = new JButton("Print");
        topPanel.add(btnPrint);
        
        // Table
        String[] columns = {"Date", "Invoice No", "Cashier", "Total", "Discount", "Net Total", "Payment"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        reportTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(reportTable);
        
        // Summary panel
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Summary"));
        summaryPanel.add(new JLabel("Total Sales: 0"));
        summaryPanel.add(new JLabel("Total Discount: 0"));
        summaryPanel.add(new JLabel("Net Total: 0"));
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(summaryPanel, BorderLayout.SOUTH);
        
        // Actions
        btnGenerate.addActionListener(e -> generateReport());
        cmbReportType.addActionListener(e -> updateDateFields());
    }
    
    private void updateDateFields() {
        String type = (String) cmbReportType.getSelectedItem();
        LocalDate now = LocalDate.now();
        
        switch (type) {
            case "Daily":
                txtStartDate.setText(now.toString());
                txtEndDate.setText(now.toString());
                txtStartDate.setEnabled(false);
                txtEndDate.setEnabled(false);
                break;
            case "Weekly":
                txtStartDate.setText(now.minusDays(7).toString());
                txtEndDate.setText(now.toString());
                txtStartDate.setEnabled(false);
                txtEndDate.setEnabled(false);
                break;
            case "Monthly":
                txtStartDate.setText(now.minusDays(30).toString());
                txtEndDate.setText(now.toString());
                txtStartDate.setEnabled(false);
                txtEndDate.setEnabled(false);
                break;
            default:
                txtStartDate.setEnabled(true);
                txtEndDate.setEnabled(true);
        }
    }
    
    private void generateReport() {
        String startDate = txtStartDate.getText();
        String endDate = txtEndDate.getText();
        
        tableModel.setRowCount(0);
        
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT DATE(s.sale_date) as sale_date, s.invoice_no, u.username, " +
                        "s.total_amount, s.discount, s.net_amount, s.payment_method " +
                        "FROM sales s JOIN users u ON s.user_id = u.user_id " +
                        "WHERE DATE(s.sale_date) BETWEEN ? AND ? " +
                        "ORDER BY s.sale_date DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, startDate);
            pstmt.setString(2, endDate);
            ResultSet rs = pstmt.executeQuery();
            
            double totalSales = 0;
            double totalDiscount = 0;
            double netTotal = 0;
            
            while (rs.next()) {
                Object[] row = {
                    rs.getDate("sale_date"),
                    rs.getString("invoice_no"),
                    rs.getString("username"),
                    rs.getDouble("total_amount"),
                    rs.getDouble("discount"),
                    rs.getDouble("net_amount"),
                    rs.getString("payment_method")
                };
                tableModel.addRow(row);
                
                totalSales += rs.getDouble("total_amount");
                totalDiscount += rs.getDouble("discount");
                netTotal += rs.getDouble("net_amount");
            }
            
            // Update summary
            // You would need to get the summary panel labels and update them
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage());
        }
    }
}