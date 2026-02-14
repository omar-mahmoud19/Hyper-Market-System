package GUI;
// Admin imports
import Admin.Admin;
import Admin.AdminController;
// Marketing imports
import Marketing.MarketingController;
// User imports
import User.User;
import User.UserManager;
// Sales imports
import sales.*;
import sales.SalesManager;
// GUI imports
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

public class MainMenuFrame extends JFrame {

    private final UserManager userManager;
    private final User currentUser;

    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color ADMIN_COLOR = new Color(139, 92, 246);      
    private static final Color INVENTORY_COLOR = new Color(16, 185, 129);  
    private static final Color MARKETING_COLOR = new Color(245, 158, 11);  
    private static final Color SALES_COLOR = new Color(239, 68, 68);       
    private static final Color BG = new Color(249, 250, 251);
    private static final Color CARD = Color.WHITE;
    private static final Color BORDER = new Color(229, 231, 235);
    private static final Color TEXT = new Color(17, 24, 39);
    private static final Color SUBTEXT = new Color(107, 114, 128);

    public MainMenuFrame(UserManager userManager) {
        this.userManager = userManager;
        this.currentUser = userManager.getCurrentUser();
        initComponents();
    }

    private void initComponents() {
        setTitle("Hyper Market System - Main Menu");
        setSize(920, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG);

        mainPanel.add(createHeader(), BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(createMenuPanel());
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setPreferredSize(new Dimension(920, 140));
        header.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JPanel textPanel = new JPanel(new BorderLayout(0, 8));
        textPanel.setOpaque(false);

        JLabel title = new JLabel("Hyper Market System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Complete Business Management Solution");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(255, 255, 255, 180));

        textPanel.add(title, BorderLayout.NORTH);
        textPanel.add(subtitle, BorderLayout.CENTER);

        JPanel userPanel = new JPanel(new BorderLayout(0, 5));
        userPanel.setOpaque(false);

        JLabel userName = new JLabel("Welcome back, " + currentUser.getName());
        userName.setFont(new Font("Segoe UI", Font.BOLD, 15));
        userName.setForeground(Color.WHITE);
        userName.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel userRole = new JLabel("Role: " + currentUser.getRole().toUpperCase());
        userRole.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userRole.setForeground(new Color(255, 255, 255, 200));
        userRole.setHorizontalAlignment(SwingConstants.RIGHT);

        userPanel.add(userName, BorderLayout.NORTH);
        userPanel.add(userRole, BorderLayout.CENTER);

        header.add(textPanel, BorderLayout.WEST);
        header.add(userPanel, BorderLayout.EAST);

        return header;
    }

    private JPanel createMenuPanel() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(BG);
        container.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        String role = currentUser.getRole().toUpperCase();

        if (role.equals("ADMIN")) {
            container.add(createAdminMenu(), BorderLayout.CENTER);
        } else {
            container.add(createStandardMenu(role), BorderLayout.CENTER);
        }

        return container;
    }

    private JPanel createAdminMenu() {
        JPanel panel = new JPanel(new BorderLayout(0, 25));
        panel.setBackground(BG);

        JLabel mainModulesLabel = new JLabel("Main Modules");
        mainModulesLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        mainModulesLabel.setForeground(TEXT);
        mainModulesLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JPanel mainModulesGrid = new JPanel(new GridLayout(2, 2, 20, 20));
        mainModulesGrid.setBackground(BG);

        mainModulesGrid.add(createLargeModuleCard(
            "Admin Dashboard",
            "Manage system users and permissions",
            ADMIN_COLOR,
            this::openAdminModule
        ));

        mainModulesGrid.add(createLargeModuleCard(
            "Inventory Module",
            "Products, stock levels & alerts",
            INVENTORY_COLOR,
            this::openInventoryModule
        ));

        mainModulesGrid.add(createLargeModuleCard(
            "Marketing Module",
            "Offers, campaigns & analytics",
            MARKETING_COLOR,
            this::openMarketingModule
        ));

        mainModulesGrid.add(createLargeModuleCard(
            "Sales Module",
            "Orders, transactions & reports",
            SALES_COLOR,
            this::openSalesModule
        ));

        JPanel mainSection = new JPanel(new BorderLayout(0, 15));
        mainSection.setBackground(BG);
        mainSection.add(mainModulesLabel, BorderLayout.NORTH);
        mainSection.add(mainModulesGrid, BorderLayout.CENTER);

        JLabel accountLabel = new JLabel("Account Settings");
        accountLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        accountLabel.setForeground(TEXT);
        accountLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JPanel accountGrid = new JPanel(new GridLayout(1, 3, 15, 0));
        accountGrid.setBackground(BG);

        accountGrid.add(createSmallCard(
            "Update Profile",
            "Edit personal information",
            () -> new UpdateProfileFrame(userManager).setVisible(true)
        ));

        accountGrid.add(createSmallCard(
            "Change Password",
            "Secure your account",
            () -> new ChangePasswordFrame(userManager).setVisible(true)
        ));

        accountGrid.add(createSmallCard(
            "View History",
            "Activity logs",
            () -> new HistoryFrame(userManager).setVisible(true)
        ));

        JPanel accountSection = new JPanel(new BorderLayout(0, 15));
        accountSection.setBackground(BG);
        accountSection.add(accountLabel, BorderLayout.NORTH);
        accountSection.add(accountGrid, BorderLayout.CENTER);

        // زر Logout
        JButton logoutBtn = createLogoutButton();

        panel.add(mainSection, BorderLayout.NORTH);
        panel.add(accountSection, BorderLayout.CENTER);
        panel.add(logoutBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStandardMenu(String role) {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(BG);

        JPanel mainModule = new JPanel(new BorderLayout());
        mainModule.setBackground(BG);

        switch (role) {
            case "INVENTORY" -> mainModule.add(createLargeModuleCard(
                        "Inventory Management",
                        "Manage products and stock levels",
                        INVENTORY_COLOR,
                        this::openInventoryModule
                ));
            case "MARKETING" -> mainModule.add(createLargeModuleCard(
                        "Marketing Tools",
                        "Create offers and view reports",
                        MARKETING_COLOR,
                        this::openMarketingModule
                ));
            case "SELLER" -> mainModule.add(createLargeModuleCard(
                        "Sales Tools",
                        "Process orders and manage sales",
                        SALES_COLOR,
                        this::openSalesModule
                ));
            default -> {
            }
        }

        JLabel accountLabel = new JLabel("Account Settings");
        accountLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        accountLabel.setForeground(TEXT);
        accountLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 15, 0));

        JPanel accountGrid = new JPanel(new GridLayout(1, 3, 15, 0));
        accountGrid.setBackground(BG);

        accountGrid.add(createSmallCard(
            "Update Profile",
            "Edit information",
            () -> new UpdateProfileFrame(userManager).setVisible(true)
        ));

        accountGrid.add(createSmallCard(
            "Change Password",
            "Secure account",
            () -> new ChangePasswordFrame(userManager).setVisible(true)
        ));

        accountGrid.add(createSmallCard(
            "View History",
            "Activity logs",
            () -> new HistoryFrame(userManager).setVisible(true)
        ));

        JPanel accountSection = new JPanel(new BorderLayout(0, 15));
        accountSection.setBackground(BG);
        accountSection.add(accountLabel, BorderLayout.NORTH);
        accountSection.add(accountGrid, BorderLayout.CENTER);

        JButton logoutBtn = createLogoutButton();

        panel.add(mainModule, BorderLayout.NORTH);
        panel.add(accountSection, BorderLayout.CENTER);
        panel.add(logoutBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createLargeModuleCard(String title, String description, Color color, Runnable action) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(25, 25, 25, 25)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setPreferredSize(new Dimension(400, 140));

        JPanel colorBar = new JPanel();
        colorBar.setBackground(color);
        colorBar.setPreferredSize(new Dimension(5, 140));

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));
        titleLabel.setForeground(TEXT);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setForeground(SUBTEXT);

        content.add(titleLabel, BorderLayout.NORTH);
        content.add(descLabel, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(colorBar, BorderLayout.WEST);
        wrapper.add(content, BorderLayout.CENTER);

        card.add(wrapper, BorderLayout.CENTER);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                action.run();
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(249, 250, 251));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 2),
                    new EmptyBorder(24, 24, 24, 24)
                ));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(CARD);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1),
                    new EmptyBorder(25, 25, 25, 25)
                ));
            }
        });

        return card;
    }

    private JPanel createSmallCard(String title, String description, Runnable action) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(18, 20, 18, 20)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setPreferredSize(new Dimension(0, 90));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(TEXT);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(SUBTEXT);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(descLabel, BorderLayout.CENTER);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                action.run();
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(243, 244, 246));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(CARD);
            }
        });

        return card;
    }

    private JButton createLogoutButton() {
        JButton btn = new JButton("Logout");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(239, 68, 68));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 50));
        btn.setBorder(new EmptyBorder(12, 0, 12, 0));

        btn.addActionListener(e -> logout());

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(220, 38, 38));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(239, 68, 68));
            }
        });

        return btn;
    }

    private void openAdminModule() {
        try {
            Admin admin = new Admin(
                String.valueOf(currentUser.getId()),
                currentUser.getUsername(),
                currentUser.getPassword(),
                currentUser.getName(),
                currentUser.getEmail()
            );

            AdminController controller = new AdminController(admin);
            controller.showView();
            this.dispose();

        } catch (Exception e) {
            showError("Admin", e);
        }
    }

   private void openInventoryModule() {
        try {
            InventoryView inventoryView = new InventoryView(userManager);
            inventoryView.setVisible(true);
            this.dispose();
        } catch (Exception e) {
            showError("Inventory", e);
        }
    }

private void openMarketingModule() {
    try {
        MarketingController marketingController = new MarketingController();
        ArrayList<Product> allProducts = marketingController.getAllProducts();
        MarketingPanel marketingPanel = new MarketingPanel(marketingController, allProducts, userManager);
        
        JFrame frame = new JFrame("Marketing Module");
        frame.setContentPane(marketingPanel);
        frame.setSize(900, 650);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        this.dispose();

    } catch (Exception e) {
        showError("Marketing", e);
    }
}

private void openSalesModule() {
    try {
        SalesManager salesManager = new SalesManager();
        Seller seller = new Seller(currentUser);
        ArrayList<Product> allProducts = salesManager.getAllProducts();
        SalesPanel salesPanel = new SalesPanel(salesManager, seller, allProducts, userManager);
        
        JFrame frame = new JFrame("Sales Module");
        frame.setContentPane(salesPanel);
        frame.setSize(900, 650);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        this.dispose();

    } catch (Exception e) {
        showError("Sales", e);
    }
}

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            userManager.logout();
            this.dispose();
            new UnifiedLoginFrame().setVisible(true);
        }
    }

    private void showError(String module, Exception e) {
        JOptionPane.showMessageDialog(this,
            "Error opening " + module + " module:\n" + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}