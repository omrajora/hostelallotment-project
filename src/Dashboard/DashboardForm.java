package Dashboard;

import DBconnection.DBConnection;
import HostelForm.HostelForm;
import Login.LoginForm;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardForm extends JFrame {

    private JLabel totalStudentsLabel;

    public DashboardForm() {

        setTitle("Hostel Dashboard");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        JLabel title = new JLabel("HOSTEL MANAGEMENT DASHBOARD");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBounds(150, 30, 400, 30);
        add(title);

        totalStudentsLabel = new JLabel("Total Students : 0");
        totalStudentsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalStudentsLabel.setBounds(250, 90, 250, 30);
        add(totalStudentsLabel);

        JButton roomBtn = new JButton("Room Allotment");
        roomBtn.setBounds(250, 160, 200, 45);
        add(roomBtn);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(250, 230, 200, 45);
        add(logoutBtn);

        roomBtn.addActionListener(e -> {
            new HostelForm().setVisible(true);
            dispose();
        });

        logoutBtn.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });

        loadTotalStudents();
    }

    private void loadTotalStudents() {

        try {

            Connection con = DBConnection.getConnection();

            String sql = "SELECT COUNT(*) FROM hostel";

            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int total = rs.getInt(1);

                totalStudentsLabel.setText(
                        "Total Students : " + total
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error : " + e.getMessage()
            );
        }
    }
}