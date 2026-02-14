package GUI;
// User imports
import User.*;
// GUI imports
import javax.swing.*;
import java.awt.*;

public class UnifiedLoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton exitButton;
    private final UserManager userManager;

    private static final Color PRIMARY_COLOR = new Color(37, 99, 235);
    private static final Color DANGER_COLOR = new Color(239, 68, 68);
    private static final Color BACKGROUND = new Color(249, 250, 251);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);

    public UnifiedLoginFrame() {
        userManager = new UserManager();
        initComponents();
    }

    private void initComponents() {
        setTitle("Hyper Market System - Login");
        setSize(500, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND);

        JPanel headerPanel = createHeaderPanel();

        JPanel formCard = createFormPanel();

        JPanel footerPanel = createFooterPanel();

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formCard, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);

        passwordField.addActionListener(e -> handleLogin());
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setPreferredSize(new Dimension(500, 160));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(35, 30, 35, 30));

        JPanel titleContainer = new JPanel(new BorderLayout(0, 12));
        titleContainer.setOpaque(false);

        JLabel titleLabel = new JLabel("Hyper Market System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Management Dashboard", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));

        JLabel versionLabel = new JLabel("Version 1.0", SwingConstants.CENTER);
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        versionLabel.setForeground(new Color(255, 255, 255, 150));

        JPanel textPanel = new JPanel(new BorderLayout(0, 5));
        textPanel.setOpaque(false);
        textPanel.add(subtitleLabel, BorderLayout.CENTER);
        textPanel.add(versionLabel, BorderLayout.SOUTH);

        titleContainer.add(titleLabel, BorderLayout.CENTER);
        titleContainer.add(textPanel, BorderLayout.SOUTH);
        headerPanel.add(titleContainer, BorderLayout.CENTER);

        return headerPanel;
    }

    private JPanel createFormPanel() {
        JPanel cardWrapper = new JPanel(new BorderLayout());
        cardWrapper.setBackground(BACKGROUND);
        cardWrapper.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_BG);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 3, 3, new Color(0, 0, 0, 8)),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(40, 50, 40, 50)
            )
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 0, 12, 0);
        gbc.gridx = 0;

        JLabel loginTitle = new JLabel("Sign In to Continue", SwingConstants.CENTER);
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        loginTitle.setForeground(TEXT_PRIMARY);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 30, 0);
        formPanel.add(loginTitle, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        usernameField = new JTextField();
        formPanel.add(createStyledInputField("Username", usernameField), gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 25, 0);
        passwordField = new JPasswordField();
        formPanel.add(createStyledInputField("Password", passwordField), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        loginButton = createStyledButton("Login", PRIMARY_COLOR);
        loginButton.addActionListener(e -> handleLogin());
        formPanel.add(loginButton, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        exitButton = createStyledButton("Exit Application", DANGER_COLOR);
        exitButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        formPanel.add(exitButton, gbc);

        cardWrapper.add(formPanel, BorderLayout.CENTER);
        return cardWrapper;
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(BACKGROUND);
        footerPanel.setPreferredSize(new Dimension(500, 50));

        JLabel footerLabel = new JLabel("© 2024 Hyper Market System. All rights reserved.");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setForeground(TEXT_SECONDARY);

        footerPanel.add(footerLabel);
        return footerPanel;
    }

    private JPanel createStyledInputField(String label, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_SECONDARY);

        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(320, 45));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    BorderFactory.createEmptyBorder(9, 14, 9, 14)
                ));
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
        });

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(320, 48));
        button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(darkenColor(bgColor));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private Color darkenColor(Color color) {
        return new Color(
            Math.max((int)(color.getRed() * 0.85), 0),
            Math.max((int)(color.getGreen() * 0.85), 0),
            Math.max((int)(color.getBlue() * 0.85), 0)
        );
    }

   private void handleLogin() {
    String username = usernameField.getText().trim();
    String password = new String(passwordField.getPassword());

    if (username.isEmpty() || password.isEmpty()) {
        showError("Please enter username and password!");
        return;
    }

    loginButton.setEnabled(false);
    loginButton.setText("Logging in...");

    if (userManager.login(username, password)) {
        User currentUser = userManager.getCurrentUser();

        JOptionPane.showMessageDialog(this,
            "Welcome " + currentUser.getName() + "!\nRole: " + currentUser.getRole(),
            "Login Successful",
            JOptionPane.INFORMATION_MESSAGE
        );

        new MainMenuFrame(userManager).setVisible(true);
        this.dispose();

    } else {
        showError("Invalid username or password!");
        passwordField.setText("");
        loginButton.setEnabled(true);
        loginButton.setText("Login");
    }
}


    private void showError(String message) {
        JOptionPane.showMessageDialog(this,
            message,
            "Login Error",
            JOptionPane.ERROR_MESSAGE);
    }

}