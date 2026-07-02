package com.zeytuun;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import com.zeytuun.UIUtils.*;

public class LoginUI extends JFrame {
    private DarkTextField txtUsername;
    private DarkPasswordField txtPassword;
    private ModernButton btnLogin;
    private JLabel lblError;

    public LoginUI() {
        setTitle("Zeytuun POS - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Main panel with dark background
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(UIUtils.BG_DARKEST);
        mainPanel.setLayout(new GridBagLayout());
        add(mainPanel);

        // Center Login Container Card
        RoundedPanel loginCard = new RoundedPanel(20, UIUtils.BG_MEDIUM, UIUtils.BORDER_COLOR, 1);
        loginCard.setPreferredSize(new Dimension(340, 420));
        loginCard.setLayout(null);
        
        // Logo / Title
        JLabel lblLogo = UIUtils.createLabel("ZEYTUUN", new Font("Segoe UI", Font.BOLD, 28), UIUtils.ACCENT_OLIVE);
        lblLogo.setBounds(30, 40, 280, 35);
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
        loginCard.add(lblLogo);
        
        JLabel lblSubtitle = UIUtils.createLabel("RESTAURANT POS SYSTEM", UIUtils.FONT_SUBTITLE, UIUtils.TEXT_MAIN);
        lblSubtitle.setBounds(30, 75, 280, 20);
        lblSubtitle.setHorizontalAlignment(SwingConstants.CENTER);
        loginCard.add(lblSubtitle);

        // Username Input
        JLabel lblUsername = UIUtils.createLabel("Username", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblUsername.setBounds(40, 120, 260, 20);
        loginCard.add(lblUsername);

        txtUsername = new DarkTextField(20);
        txtUsername.setBounds(40, 145, 260, 40);
        txtUsername.setText("admin"); // pre-fill for ease of testing
        loginCard.add(txtUsername);

        // Password Input
        JLabel lblPassword = UIUtils.createLabel("Password", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblPassword.setBounds(40, 200, 260, 20);
        loginCard.add(lblPassword);

        txtPassword = new DarkPasswordField(20);
        txtPassword.setBounds(40, 225, 215, 40); // slightly smaller width to accommodate toggle button
        txtPassword.setText("123"); // pre-fill for ease of testing
        loginCard.add(txtPassword);

        // Password visibility toggle button
        JButton btnTogglePass = new JButton("👁");
        btnTogglePass.setBounds(260, 225, 40, 40);
        btnTogglePass.setBackground(UIUtils.BG_LIGHT);
        btnTogglePass.setForeground(Color.WHITE);
        btnTogglePass.setFocusPainted(false);
        btnTogglePass.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER_COLOR, 1, true));
        btnTogglePass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginCard.add(btnTogglePass);
        
        btnTogglePass.addActionListener(new ActionListener() {
            private boolean showPass = false;
            @Override
            public void actionPerformed(ActionEvent e) {
                showPass = !showPass;
                if (showPass) {
                    txtPassword.setEchoChar((char) 0);
                    btnTogglePass.setText("🙈");
                } else {
                    txtPassword.setEchoChar('•');
                    btnTogglePass.setText("👁");
                }
            }
        });

        // Error Label
        lblError = UIUtils.createLabel("", UIUtils.FONT_SMALL, UIUtils.COLOR_DANGER);
        lblError.setBounds(40, 275, 260, 20);
        lblError.setHorizontalAlignment(SwingConstants.CENTER);
        loginCard.add(lblError);

        // Sign In Button
        btnLogin = new ModernButton("SIGN IN");
        btnLogin.setBounds(40, 310, 260, 45);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginCard.add(btnLogin);

        // GridBagConstraints to center the card
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(loginCard, gbc);

        // Action Listener
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        // Trigger login on Enter key
        txtPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
        txtUsername.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Please enter username and password.");
            return;
        }

        btnLogin.setEnabled(false);
        lblError.setText("Authenticating...");

        // Authenticate in a SwingWorker to prevent UI freezing
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            private String[] roleOut = new String[1];
            private boolean dbError = false;

            @Override
            protected Boolean doInBackground() {
                try {
                    return DatabaseHelper.validateUser(username, password, roleOut);
                } catch (Exception ex) {
                    dbError = true;
                    return false;
                }
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                try {
                    boolean success = get();
                    if (success) {
                        String role = roleOut[0];
                        lblError.setText("");
                        dispose(); // Close login window
                        
                        if ("admin".equalsIgnoreCase(role)) {
                            // Launch Admin Dashboard
                            AdminDashboard adminFrame = new AdminDashboard();
                            adminFrame.setVisible(true);
                        } else {
                            // Launch Cashier Terminal
                            CashierTerminal cashierFrame = new CashierTerminal(username);
                            cashierFrame.setVisible(true);
                        }
                    } else {
                        if (dbError) {
                            lblError.setText("Database error. Is MySQL running?");
                        } else {
                            lblError.setText("Invalid username or password!");
                        }
                    }
                } catch (Exception ex) {
                    lblError.setText("Error: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }
}
