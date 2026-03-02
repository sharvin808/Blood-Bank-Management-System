import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ViewDonors extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnRefresh, btnExit;

    public ViewDonors() {
        setTitle("View Donor Details");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        add(panel);

        // Header
        JPanel header = new JPanel(null);
        header.setBackground(new Color(200, 0, 0));
        header.setPreferredSize(new Dimension(800, 60));
        panel.add(header, BorderLayout.NORTH);

        JLabel lblTitle = new JLabel("All Donor Details", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(0, 15, 800, 30);
        header.add(lblTitle);

        // Table
        String[] columns = {"ID", "Name", "Age", "Gender", "Phone", "Blood Group", "Address"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(200, 0, 0));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(255, 200, 200));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Bottom panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        bottomPanel.setBackground(Color.WHITE);

        btnRefresh = new JButton("Refresh Data");
        btnRefresh.setBackground(new Color(200, 0, 0));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(new Font("Arial", Font.BOLD, 13));
        btnRefresh.setPreferredSize(new Dimension(150, 35));
        btnRefresh.setFocusPainted(false);
        bottomPanel.add(btnRefresh);

        btnExit = new JButton("Exit");
        btnExit.setBackground(new Color(100, 100, 100));
        btnExit.setForeground(Color.WHITE);
        btnExit.setFont(new Font("Arial", Font.BOLD, 13));
        btnExit.setPreferredSize(new Dimension(100, 35));
        btnExit.setFocusPainted(false);
        bottomPanel.add(btnExit);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadDonors());
        btnExit.addActionListener(e -> dispose());

        loadDonors();
        setVisible(true);
    }

    private void loadDonors() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM donor ORDER BY donor_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("donor_id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("phone"),
                    rs.getString("blood_group"),
                    rs.getString("address")
                });
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No donor records found.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading donors: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
