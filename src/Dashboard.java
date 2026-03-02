import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Dashboard extends JFrame {

    public Dashboard() {
        setTitle("Blood Bank Management System - Dashboard");
        setSize(480, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(245, 245, 245));
        add(panel);

        // Header bar
        JPanel header = new JPanel(null);
        header.setBackground(new Color(200, 0, 0));
        header.setBounds(0, 0, 480, 70);
        panel.add(header);

        JLabel lblTitle = new JLabel("Blood Bank Management System", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(0, 10, 480, 30);
        header.add(lblTitle);

        JLabel lblSub = new JLabel("Dashboard", SwingConstants.CENTER);
        lblSub.setFont(new Font("Arial", Font.PLAIN, 13));
        lblSub.setForeground(new Color(255, 200, 200));
        lblSub.setBounds(0, 40, 480, 20);
        header.add(lblSub);

        // Button definitions
        String[] labels = {"Add Donor", "View Donors", "Manage Stock", "Issue Blood", "View Issued", "Logout"};
        Color[] colors = {
            new Color(220, 50, 50),
            new Color(200, 0, 0),
            new Color(30, 130, 200),
            new Color(40, 180, 80),
            new Color(34, 139, 34),
            new Color(100, 100, 100)
        };
        int[] yPos = {80, 125, 170, 215, 260, 305};

        for (int i = 0; i < labels.length; i++) {
            JButton btn = new JButton(labels[i]);
            btn.setBackground(colors[i]);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Arial", Font.BOLD, 14));
            btn.setBounds(130, yPos[i], 220, 35);
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            panel.add(btn);

            final String label = labels[i];
            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    switch (label) {
                        case "Add Donor":
                            new AddDonor();
                            break;
                        case "View Donors":
                            new ViewDonors();
                            break;
                        case "Manage Stock":
                            new ManageStock();
                            break;
                        case "Issue Blood":
                            new IssueBlood();
                            break;
                        case "View Issued":
                            new ViewIssuedBlood();
                            break;
                        case "Logout":
                            int confirm = JOptionPane.showConfirmDialog(
                                    Dashboard.this,
                                    "Are you sure you want to logout?",
                                    "Confirm Logout", JOptionPane.YES_NO_OPTION);
                            if (confirm == JOptionPane.YES_OPTION) {
                                new Login();
                                dispose();
                            }
                            break;
                    }
                }
            });
        }

        setVisible(true);
    }
}
