package Login;

import HostelForm.HostelForm;
import DBconnection.DBConnection;

import javax.swing.*;
import java.awt.*;
import Dashboard.DashboardForm;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JCheckBox showPassword;

    public LoginForm() {

        setTitle("Hostel Management Login");
        setSize(500, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        JLabel title = new JLabel("🏨 Hostel Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBounds(90, 30, 320, 40);
        panel.add(title);

        JLabel lblUser = new JLabel("Username");
        lblUser.setBounds(80, 100, 100, 25);
        panel.add(lblUser);

        txtUsername = new JTextField();
        txtUsername.setBounds(180, 100, 200, 35);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        panel.add(txtUsername);

        JLabel lblPass = new JLabel("Password");
        lblPass.setBounds(80, 150, 100, 25);
        panel.add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(180, 150, 200, 35);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        panel.add(txtPassword);

        showPassword = new JCheckBox("Show Password");
        showPassword.setBounds(180, 190, 150, 25);
        showPassword.setBackground(new Color(240, 248, 255));

        showPassword.addActionListener(e -> {
            if (showPassword.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar('•');
            }
        });

        panel.add(showPassword);

        btnLogin = new JButton("LOGIN");
        btnLogin.setBounds(180, 230, 120, 40);
        btnLogin.setBackground(new Color(25, 118, 210));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        panel.add(btnLogin);

        add(panel);

        btnLogin.addActionListener(e -> login());
        txtPassword.addActionListener(e -> login());
    }

    private void login() {

        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        try {

            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM users WHERE username=? AND password=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Login Successful ✅"
                );

                new DashboardForm().setVisible(true);
                dispose();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid Username or Password ❌"
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}