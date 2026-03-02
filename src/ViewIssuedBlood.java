import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ViewIssuedBlood extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnRefresh, btnExit;

    public ViewIssuedBlood() {
        setTitle("View Issued Blood Details");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        add(panel);

        // Header
        JPanel header = new JPanel(null);
        header.setBackground(new Color(40, 180, 80));
        header.setPreferredSize(new Dimension(800, 60));
        panel.add(header, BorderLayout.NORTH);

        JLabel lblTitle = new JLabel("Issued Blood / Patient Details", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(0, 15, 800, 30);
        header.add(lblTitle);

        // Table
        String[] columns = {"Patient ID", "Name", "Phone", "Blood Group", "Units", "Issue Date"};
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
        table.getTableHeader().setBackground(new Color(40, 180, 80));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(200, 255, 200));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Bottom panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        bottomPanel.setBackground(Color.WHITE);

        btnRefresh = new JButton("Refresh Data");
        btnRefresh.setBackground(new Color(40, 180, 80));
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

        btnRefresh.addActionListener(e -> loadIssuedData());
        btnExit.addActionListener(e -> dispose());

        loadIssuedData();
        setVisible(true);
    }

    private void loadIssuedData() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM patient ORDER BY patient_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("patient_id"),
                    rs.getString("name"),
                    rs.getString("phone"),
                    rs.getString("blood_group"),
                    rs.getInt("units"),
                    rs.getTimestamp("issue_date")
                });
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No issued records found.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
