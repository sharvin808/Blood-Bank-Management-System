import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ManageStock extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnRefresh;

    public ManageStock() {
        setTitle("Manage Blood Stock");
        setSize(420, 380);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        add(panel);

        // Header
        JPanel header = new JPanel(null);
        header.setBackground(new Color(30, 130, 200));
        header.setPreferredSize(new Dimension(420, 55));
        panel.add(header, BorderLayout.NORTH);

        JLabel lblTitle = new JLabel("Blood Stock Overview", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 17));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(0, 12, 420, 30);
        header.add(lblTitle);

        // Table
        String[] columns = {"Blood Group", "Available Units"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(30, 130, 200));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(200, 225, 255));
        table.setGridColor(new Color(200, 200, 200));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Bottom panel with Buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(Color.WHITE);

        btnRefresh = new JButton("Refresh");
        btnRefresh.setBackground(new Color(30, 130, 200));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(new Font("Arial", Font.BOLD, 13));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setPreferredSize(new Dimension(120, 32));
        bottomPanel.add(btnRefresh);

        JButton btnExit = new JButton("Exit");
        btnExit.setBackground(new Color(100, 100, 100));
        btnExit.setForeground(Color.WHITE);
        btnExit.setFont(new Font("Arial", Font.BOLD, 13));
        btnExit.setFocusPainted(false);
        btnExit.setPreferredSize(new Dimension(100, 32));
        bottomPanel.add(btnExit);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadStock());
        btnExit.addActionListener(e -> dispose());

        loadStock();
        setVisible(true);
    }

    private void loadStock() {
        tableModel.setRowCount(0);
        String sql = "SELECT blood_group, units FROM blood_stock ORDER BY blood_group";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String bg = rs.getString("blood_group");
                int units = rs.getInt("units");
                tableModel.addRow(new Object[]{bg, units});
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No stock records found.",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading stock: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
