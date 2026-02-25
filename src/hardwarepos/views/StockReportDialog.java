package hardwarepos.views;

import hardwarepos.db.DbConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StockReportDialog extends JDialog {
    private JTable stockTable;
    private DefaultTableModel tableModel;
    
    public StockReportDialog(Frame parent) {
        super(parent, "Stock Report", true);
        setSize(800, 500);
        setLocationRelativeTo(parent);
        initComponents();
        loadStockData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        String[] columns = {"Product Code", "Product Name", "Category", "Current Stock", 
                           "Min Stock", "Buying Price", "Selling Price", "Stock Value"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        stockTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(stockTable);
        
        JButton btnPrint = new JButton("Print Report");
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(btnPrint);
        
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        btnPrint.addActionListener(e -> printReport());
    }
    
    private void loadStockData() {
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT p.*, c.category_name FROM products p " +
                        "LEFT JOIN categories c ON p.category_id = c.category_id " +
                        "ORDER BY p.product_name";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            double totalValue = 0;
            
            while (rs.next()) {
                double stockValue = rs.getInt("quantity") * rs.getDouble("buying_price");
                totalValue += stockValue;
                
                Object[] row = {
                    rs.getString("product_code"),
                    rs.getString("product_name"),
                    rs.getString("category_name"),
                    rs.getInt("quantity"),
                    rs.getInt("min_stock_level"),
                    rs.getDouble("buying_price"),
                    rs.getDouble("selling_price"),
                    stockValue
                };
                tableModel.addRow(row);
            }
            
            // Add total row
            tableModel.addRow(new Object[]{"", "", "", "", "", "", "TOTAL VALUE:", totalValue});
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void printReport() {
        JOptionPane.showMessageDialog(this, "Print functionality will be implemented here");
    }
}