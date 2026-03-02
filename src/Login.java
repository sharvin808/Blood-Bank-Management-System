import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Login extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblTitle, lblUsername, lblPassword;

    public Login() {
        setTitle("Blood Bank Management System - Login");
        setSize(420, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Background panel
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(200, 0, 0));
        add(panel);

        // Title
        lblTitle = new JLabel("Blood Bank Management System", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(10, 20, 390, 30);
        panel.add(lblTitle);

        // White card panel
        JPanel card = new JPanel(null);
        card.setBackground(Color.WHITE);
        card.setBounds(40, 65, 330, 180);
        card.setBorder(BorderFactory.createLineBorder(new Color(180, 0, 0), 1));
        panel.add(card);

        lblUsername = new JLabel("Username:");
        lblUsername.setFont(new Font("Arial", Font.PLAIN, 13));
        lblUsername.setBounds(20, 20, 90, 25);
        card.add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(120, 20, 180, 25);
        card.add(txtUsername);

        lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Arial", Font.PLAIN, 13));
        lblPassword.setBounds(20, 60, 90, 25);
        card.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(120, 60, 180, 25);
        card.add(txtPassword);

        btnLogin = new JButton("Login");
        btnLogin.setBackground(new Color(200, 0, 0));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 13));
        btnLogin.setBounds(110, 110, 110, 32);
        btnLogin.setFocusPainted(false);
        card.add(btnLogin);

        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loginAction();
            }
        });

        // Allow Enter key to trigger login
        txtPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loginAction();
            }
        });

        setVisible(true);
    }

    private void loginAction() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Obtain connection first — this throws a descriptive RuntimeException on failure
        Connection con;
        try {
            con = DBConnection.getConnection();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Could not connect to the database.\n\n" + ex.getMessage(),
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM admin WHERE username = ? AND password = ?")) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                new Dashboard();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Query error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try { con.close(); } catch (Exception ignored) {}
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login());
    }
}
