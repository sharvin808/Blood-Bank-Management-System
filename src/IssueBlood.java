import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class IssueBlood extends JFrame {

    private JTextField txtPatientName, txtPhone, txtUnits;
    private JComboBox<String> cmbBloodGroup;
    private JButton btnIssue, btnClear;
    private JLabel lblAvailableStock;

    private static final String[] BLOOD_GROUPS = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};

    public IssueBlood() {
        setTitle("Issue Blood");
        setSize(500, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);
        add(panel);

        // Header
        JPanel header = new JPanel(null);
        header.setBackground(new Color(40, 180, 80));
        header.setBounds(0, 0, 500, 55);
        panel.add(header);

        JLabel lblTitle = new JLabel("Issue Blood to Patient", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(0, 12, 500, 30);
        header.add(lblTitle);

        // Form fields
        int labelX = 30, fieldX = 180, y = 75, gap = 48, labelW = 140, fieldW = 270, rowH = 28;

        addLabel(panel, "Patient Name:", labelX, y, labelW, rowH);
        txtPatientName = new JTextField();
        txtPatientName.setBounds(fieldX, y, fieldW, rowH);
        panel.add(txtPatientName);

        y += gap;
        addLabel(panel, "Phone:", labelX, y, labelW, rowH);
        txtPhone = new JTextField();
        txtPhone.setBounds(fieldX, y, fieldW, rowH);
        panel.add(txtPhone);

        y += gap;
        addLabel(panel, "Blood Group:", labelX, y, labelW, rowH);
        cmbBloodGroup = new JComboBox<>(BLOOD_GROUPS);
        cmbBloodGroup.setBounds(fieldX, y, 140, rowH);
        panel.add(cmbBloodGroup);

        // Available stock label
        lblAvailableStock = new JLabel("Available: --");
        lblAvailableStock.setFont(new Font("Arial", Font.ITALIC, 12));
        lblAvailableStock.setForeground(new Color(60, 130, 60));
        lblAvailableStock.setBounds(fieldX + 150, y, 130, rowH);
        panel.add(lblAvailableStock);

        // Listen to blood group changes to show current stock
        cmbBloodGroup.addActionListener(e -> updateAvailableStockLabel());

        y += gap;
        addLabel(panel, "Units Required:", labelX, y, labelW, rowH);
        txtUnits = new JTextField();
        txtUnits.setBounds(fieldX, y, fieldW, rowH);
        panel.add(txtUnits);

        y += gap + 15;
        btnIssue = new JButton("Issue Blood");
        btnIssue.setBackground(new Color(40, 180, 80));
        btnIssue.setForeground(Color.WHITE);
        btnIssue.setFont(new Font("Arial", Font.BOLD, 13));
        btnIssue.setBounds(60, y, 130, 35);
        btnIssue.setFocusPainted(false);
        panel.add(btnIssue);

        btnClear = new JButton("Clear");
        btnClear.setBackground(new Color(120, 120, 120));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Arial", Font.BOLD, 13));
        btnClear.setBounds(205, y, 100, 35);
        btnClear.setFocusPainted(false);
        panel.add(btnClear);

        JButton btnExit = new JButton("Exit");
        btnExit.setBackground(new Color(60, 60, 60));
        btnExit.setForeground(Color.WHITE);
        btnExit.setFont(new Font("Arial", Font.BOLD, 13));
        btnExit.setBounds(320, y, 100, 35);
        btnExit.setFocusPainted(false);
        panel.add(btnExit);

        btnIssue.addActionListener(e -> issueBlood());
        btnClear.addActionListener(e -> clearFields());
        btnExit.addActionListener(e -> dispose());

        // Load initial stock for first blood group
        updateAvailableStockLabel();

        setVisible(true);
    }

    private void addLabel(JPanel panel, String text, int x, int y, int w, int h) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        lbl.setBounds(x, y, w, h);
        panel.add(lbl);
    }

    private void updateAvailableStockLabel() {
        String bloodGroup = (String) cmbBloodGroup.getSelectedItem();
        String sql = "SELECT units FROM blood_stock WHERE blood_group = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bloodGroup);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int units = rs.getInt("units");
                lblAvailableStock.setText("Available: " + units);
                lblAvailableStock.setForeground(units > 0 ? new Color(30, 130, 30) : Color.RED);
            } else {
                lblAvailableStock.setText("Available: 0");
                lblAvailableStock.setForeground(Color.RED);
            }
        } catch (Exception ex) {
            lblAvailableStock.setText("Available: --");
        }
    }

    private void issueBlood() {
        String patientName = txtPatientName.getText().trim();
        String phone = txtPhone.getText().trim();
        String bloodGroup = (String) cmbBloodGroup.getSelectedItem();
        String unitsText = txtUnits.getText().trim();

        if (patientName.isEmpty() || phone.isEmpty() || unitsText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int requestedUnits;
        try {
            requestedUnits = Integer.parseInt(unitsText);
            if (requestedUnits <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number of units (> 0).",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // Check available stock
            int availableUnits = 0;
            String checkSQL = "SELECT units FROM blood_stock WHERE blood_group = ?";
            try (PreparedStatement ps = con.prepareStatement(checkSQL)) {
                ps.setString(1, bloodGroup);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    availableUnits = rs.getInt("units");
                }
            }

            if (availableUnits < requestedUnits) {
                JOptionPane.showMessageDialog(this,
                        "Not enough stock available!\n"
                        + "Requested: " + requestedUnits + " unit(s)\n"
                        + "Available: " + availableUnits + " unit(s) of " + bloodGroup,
                        "Insufficient Stock", JOptionPane.ERROR_MESSAGE);
                con.rollback();
                return;
            }

            // Insert into patient table
            String insertSQL = "INSERT INTO patient (patient_id, name, phone, blood_group, units, issue_date) "
                    + "VALUES (patient_seq.NEXTVAL, ?, ?, ?, ?, SYSDATE)";
            try (PreparedStatement ps = con.prepareStatement(insertSQL)) {
                ps.setString(1, patientName);
                ps.setString(2, phone);
                ps.setString(3, bloodGroup);
                ps.setInt(4, requestedUnits);
                ps.executeUpdate();
            }

            // Reduce blood stock
            String updateSQL = "UPDATE blood_stock SET units = units - ? WHERE blood_group = ?";
            try (PreparedStatement ps = con.prepareStatement(updateSQL)) {
                ps.setInt(1, requestedUnits);
                ps.setString(2, bloodGroup);
                ps.executeUpdate();
            }

            con.commit();
            JOptionPane.showMessageDialog(this,
                    "Blood issued successfully!\n"
                    + requestedUnits + " unit(s) of " + bloodGroup + " issued to " + patientName + ".",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            updateAvailableStockLabel();

        } catch (Exception ex) {
            ex.printStackTrace();
            if (con != null) {
                try { con.rollback(); } catch (Exception ignored) {}
            }
            JOptionPane.showMessageDialog(this, "Error issuing blood: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            if (con != null) {
                try { con.setAutoCommit(true); con.close(); } catch (Exception ignored) {}
            }
        }
    }

    private void clearFields() {
        txtPatientName.setText("");
        txtPhone.setText("");
        txtUnits.setText("");
        cmbBloodGroup.setSelectedIndex(0);
        updateAvailableStockLabel();
    }
}
