import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AddDonor extends JFrame {

    private JTextField txtName, txtAge, txtPhone, txtAddress;
    private JComboBox<String> cmbGender, cmbBloodGroup;
    private JButton btnSave, btnClear;

    private static final String[] BLOOD_GROUPS = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};

    public AddDonor() {
        setTitle("Add Donor");
        setSize(500, 430);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);
        add(panel);

        // Header
        JPanel header = new JPanel(null);
        header.setBackground(new Color(200, 0, 0));
        header.setBounds(0, 0, 500, 55);
        panel.add(header);

        JLabel lblTitle = new JLabel("Add Donor", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(0, 12, 500, 30);
        header.add(lblTitle);

        // Form fields
        int labelX = 40, fieldX = 170, y = 75, gap = 45, labelW = 120, fieldW = 270, rowH = 28;

        addLabel(panel, "Full Name:", labelX, y, labelW, rowH);
        txtName = new JTextField();
        txtName.setBounds(fieldX, y, fieldW, rowH);
        panel.add(txtName);

        y += gap;
        addLabel(panel, "Age:", labelX, y, labelW, rowH);
        txtAge = new JTextField();
        txtAge.setBounds(fieldX, y, fieldW, rowH);
        panel.add(txtAge);

        y += gap;
        addLabel(panel, "Gender:", labelX, y, labelW, rowH);
        cmbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        cmbGender.setBounds(fieldX, y, fieldW, rowH);
        panel.add(cmbGender);

        y += gap;
        addLabel(panel, "Phone:", labelX, y, labelW, rowH);
        txtPhone = new JTextField();
        txtPhone.setBounds(fieldX, y, fieldW, rowH);
        panel.add(txtPhone);

        y += gap;
        addLabel(panel, "Blood Group:", labelX, y, labelW, rowH);
        cmbBloodGroup = new JComboBox<>(BLOOD_GROUPS);
        cmbBloodGroup.setBounds(fieldX, y, fieldW, rowH);
        panel.add(cmbBloodGroup);

        y += gap;
        addLabel(panel, "Address:", labelX, y, labelW, rowH);
        txtAddress = new JTextField();
        txtAddress.setBounds(fieldX, y, fieldW, rowH);
        panel.add(txtAddress);

        y += gap + 10;
        btnSave = new JButton("Save Donor");
        btnSave.setBackground(new Color(200, 0, 0));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Arial", Font.BOLD, 13));
        btnSave.setBounds(60, y, 120, 35);
        btnSave.setFocusPainted(false);
        panel.add(btnSave);

        btnClear = new JButton("Clear");
        btnClear.setBackground(new Color(120, 120, 120));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Arial", Font.BOLD, 13));
        btnClear.setBounds(200, y, 100, 35);
        btnClear.setFocusPainted(false);
        panel.add(btnClear);

        JButton btnExit = new JButton("Exit");
        btnExit.setBackground(new Color(60, 60, 60));
        btnExit.setForeground(Color.WHITE);
        btnExit.setFont(new Font("Arial", Font.BOLD, 13));
        btnExit.setBounds(320, y, 100, 35);
        btnExit.setFocusPainted(false);
        panel.add(btnExit);

        btnSave.addActionListener(e -> saveDonor());
        btnClear.addActionListener(e -> clearFields());
        btnExit.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void addLabel(JPanel panel, String text, int x, int y, int w, int h) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        lbl.setBounds(x, y, w, h);
        panel.add(lbl);
    }

    private void saveDonor() {
        String name = txtName.getText().trim();
        String ageText = txtAge.getText().trim();
        String gender = (String) cmbGender.getSelectedItem();
        String phone = txtPhone.getText().trim();
        String bloodGroup = (String) cmbBloodGroup.getSelectedItem();
        String address = txtAddress.getText().trim();

        if (name.isEmpty() || ageText.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age <= 0 || age > 120) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid age (1-120).",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // Insert donor
            String donorSQL = "INSERT INTO donor (donor_id, name, age, gender, phone, blood_group, address) "
                    + "VALUES (donor_seq.NEXTVAL, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(donorSQL)) {
                ps.setString(1, name);
                ps.setInt(2, age);
                ps.setString(3, gender);
                ps.setString(4, phone);
                ps.setString(5, bloodGroup);
                ps.setString(6, address);
                ps.executeUpdate();
            }

            // Update blood stock
            String stockSQL = "UPDATE blood_stock SET units = units + 1 WHERE blood_group = ?";
            try (PreparedStatement ps = con.prepareStatement(stockSQL)) {
                ps.setString(1, bloodGroup);
                ps.executeUpdate();
            }

            con.commit();
            JOptionPane.showMessageDialog(this,
                    "Donor added successfully!\nBlood stock for " + bloodGroup + " updated.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();

        } catch (Exception ex) {
            ex.printStackTrace();
            if (con != null) {
                try { con.rollback(); } catch (Exception ignored) {}
            }
            JOptionPane.showMessageDialog(this, "Error saving donor: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            if (con != null) {
                try { con.setAutoCommit(true); con.close(); } catch (Exception ignored) {}
            }
        }
    }

    private void clearFields() {
        txtName.setText("");
        txtAge.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        cmbGender.setSelectedIndex(0);
        cmbBloodGroup.setSelectedIndex(0);
    }
}
