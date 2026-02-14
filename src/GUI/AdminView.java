package GUI;
// Admin imports
import Admin.AdminController;
import Admin.Employee;
// User imports
import User.UserManager;
// GUI imports
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.TableCellRenderer;

public class AdminView extends JFrame {
    private final AdminController controller;
    
    private static final Color PRIMARY_COLOR = new Color(37, 99, 235);      
    private static final Color SECONDARY_COLOR = new Color(16, 185, 129);   
    private static final Color DANGER_COLOR = new Color(239, 68, 68);       
    private static final Color WARNING_COLOR = new Color(245, 158, 11);     
    private static final Color BACKGROUND = new Color(249, 250, 251);       
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(229, 231, 235);    
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);        
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);   

    private JTable employeeTable;
    private DefaultTableModel tableModel;

    private JTextField txtId, txtUsername, txtName, txtEmail, txtSearch;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbType;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnShowAll;

    public AdminView(AdminController controller) {
        this.controller = controller;
        initializeUI();
        setLocationRelativeTo(null);
    }

    private void initializeUI() {
        setTitle("Admin Dashboard - Employee Management System");
        setSize(1450, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND);
        
        JPanel headerPanel = createHeaderPanel();
        
        JPanel contentPanel = createEmployeeManagementPanel();
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        setContentPane(mainPanel);
        
        refreshEmployeeTable();
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JPanel titlePanel = new JPanel(new BorderLayout(10, 5));
        titlePanel.setOpaque(false);
        
        JLabel lblTitle = new JLabel("Employee Management System");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        
        JLabel lblSubtitle = new JLabel("Admin Dashboard");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(255, 255, 255, 180));
        
        titlePanel.add(lblTitle, BorderLayout.NORTH);
        titlePanel.add(lblSubtitle, BorderLayout.CENTER);
        
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        userPanel.setOpaque(false);
        
        JPanel userInfoBox = new JPanel(new BorderLayout(10, 0));
        userInfoBox.setBackground(new Color(255, 255, 255, 15));
        userInfoBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 30), 1),
            new EmptyBorder(8, 15, 8, 15)
        ));
        
        JLabel lblUser = new JLabel("Admin: " + controller.getAdmin().getName());
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userInfoBox.add(lblUser, BorderLayout.CENTER);
        
        JButton btnLogout = new JButton("Logout");
        styleButton(btnLogout, DANGER_COLOR);
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to logout?", 
                "Confirm Logout", 
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new UnifiedLoginFrame().setVisible(true);
            }
        });
        
        userPanel.add(userInfoBox);
        userPanel.add(btnLogout);
        
        panel.add(titlePanel, BorderLayout.WEST);
        panel.add(userPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createEmployeeManagementPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(BACKGROUND);
        
        JPanel formCard = new JPanel(new BorderLayout());
        formCard.setBackground(CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            new EmptyBorder(25, 25, 25, 25)
        ));
        
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 2, new Color(0, 0, 0, 10)),
            formCard.getBorder()
        ));
        
        formCard.add(createInputPanel(), BorderLayout.CENTER);
        
        JPanel tableCard = new JPanel(new BorderLayout(0, 15));
        tableCard.setBackground(CARD_BG);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 2, new Color(0, 0, 0, 10)),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(20, 25, 25, 25)
            )
        ));
        
        JLabel tableTitle = new JLabel("Employee List");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(TEXT_PRIMARY);
        
        JPanel tableTitlePanel = new JPanel(new BorderLayout());
        tableTitlePanel.setOpaque(false);
        tableTitlePanel.add(tableTitle, BorderLayout.WEST);
        tableTitlePanel.add(createSearchPanel(), BorderLayout.EAST);
        
        tableCard.add(tableTitlePanel, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(createEmployeeTable()), BorderLayout.CENTER);
        
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonWrapper.setOpaque(false);
        
        JButton btnBackToMenu = createStyledButton("← Back to Menu", PRIMARY_COLOR, e -> backToMenu());
        btnBackToMenu.setPreferredSize(new Dimension(160, 42));
        buttonWrapper.add(btnBackToMenu);
        
        footerPanel.add(buttonWrapper, BorderLayout.EAST);
        
        mainPanel.add(formCard, BorderLayout.NORTH);
        mainPanel.add(tableCard, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        return mainPanel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        
        JLabel sectionTitle = new JLabel("Employee Information");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(sectionTitle, gbc);
        
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledInputField("Employee ID", txtId = new JTextField()), gbc);

        gbc.gridx = 1;
        panel.add(createStyledInputField("Username", txtUsername = new JTextField()), gbc);

        gbc.gridx = 2;
        txtPassword = new JPasswordField();
        panel.add(createStyledInputField("Password", txtPassword), gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledInputField("Full Name", txtName = new JTextField()), gbc);

        gbc.gridx = 1;
        panel.add(createStyledInputField("Email Address", txtEmail = new JTextField()), gbc);

        gbc.gridx = 2;
        cmbType = new JComboBox<>(new String[]{"admin", "marketing", "inventory", "seller"});
        cmbType.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(createStyledInputField("Role", cmbType), gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(25, 0, 0, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttonPanel.setOpaque(false);
        
        btnAdd = createStyledButton("Add Employee", SECONDARY_COLOR, e -> handleAdd());
        btnUpdate = createStyledButton("Update", PRIMARY_COLOR, e -> handleUpdate());
        btnDelete = createStyledButton("Delete", DANGER_COLOR, e -> handleDelete());
        btnClear = createStyledButton("Clear Form", WARNING_COLOR, e -> clearFields());
        
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        
        panel.add(buttonPanel, gbc);

        return panel;
    }
    
    private JPanel createStyledInputField(String label, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_SECONDARY);
        
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(250, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            new EmptyBorder(8, 12, 8, 12)
        ));

        if (field instanceof JTextField) {
            field.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent evt) {
                    field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        new EmptyBorder(7, 11, 7, 11)
                    ));
                }
                @Override
                public void focusLost(java.awt.event.FocusEvent evt) {
                    field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        new EmptyBorder(8, 12, 8, 12)
                    ));
                }
            });
        }
        
        panel.add(lbl, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color bgColor, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        styleButton(button, bgColor);
        button.addActionListener(listener);
        return button;
    }
    
    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 42));
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(darkenColor(bgColor, 0.85));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
    }
    
    private Color darkenColor(Color color, double factor) {
        return new Color(
            Math.max((int)(color.getRed() * factor), 0),
            Math.max((int)(color.getGreen() * factor), 0),
            Math.max((int)(color.getBlue() * factor), 0)
        );
    }

    private JTable createEmployeeTable() {
        String[] columns = {"ID", "Username", "Name", "Email", "Role"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        employeeTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 251));
                } else {
                    c.setBackground(new Color(219, 234, 254));
                    c.setForeground(TEXT_PRIMARY);
                }
                return c;
            }
        };
        
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        employeeTable.setRowHeight(45);
        employeeTable.setShowGrid(false);
        employeeTable.setIntercellSpacing(new Dimension(0, 0));
        employeeTable.setFillsViewportHeight(true);
        employeeTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        JTableHeader header = employeeTable.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(new Color(243, 244, 246));
        header.setForeground(TEXT_PRIMARY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 45));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_COLOR));
        
        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = employeeTable.getSelectedRow();
                if (selectedRow >= 0) {
                    loadEmployeeData(selectedRow);
                }
            }
        });
        
        return employeeTable;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setOpaque(false);
        
        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(300, 38));
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        txtSearch.addActionListener(e -> handleSearch());
        
        btnSearch = createStyledButton("Search", PRIMARY_COLOR, e -> handleSearch());
        btnSearch.setPreferredSize(new Dimension(100, 38));
        
        btnShowAll = createStyledButton("Show All", WARNING_COLOR, e -> {
            txtSearch.setText("");
            refreshEmployeeTable();
        });
        btnShowAll.setPreferredSize(new Dimension(100, 38));
        
        panel.add(txtSearch);
        panel.add(btnSearch);
        panel.add(btnShowAll);
        
        return panel;
    }

    private void handleAdd() {
        try {
            String id = txtId.getText().trim();
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            String name = txtName.getText().trim();
            String email = txtEmail.getText().trim();
            String type = (String) cmbType.getSelectedItem();
            
            if (id.isEmpty() || username.isEmpty() || password.isEmpty() || name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please fill in all required fields.", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter a valid email address.", 
                    "Invalid Email", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (controller.handleAddEmployee(id, username, password, name, email, type)) {
                clearFields();
                refreshEmployeeTable();
            }
        } catch (HeadlessException e) {
            JOptionPane.showMessageDialog(this, 
                "Error adding employee: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdate() {
        try {
            String id = txtId.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please select an employee to update.", 
                    "No Selection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            String name = txtName.getText().trim();
            String email = txtEmail.getText().trim();
            String type = (String) cmbType.getSelectedItem();
            
            if (username.isEmpty() || name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please fill in all required fields.", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter a valid email address.", 
                    "Invalid Email", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (controller.handleUpdateEmployee(id, username, password, name, email, type)) {
                clearFields();
                refreshEmployeeTable();
            }
        } catch (HeadlessException e) {
            JOptionPane.showMessageDialog(this, 
                "Error updating employee: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSearch() {
        try {
            String keyword = txtSearch.getText().trim();
            if (keyword.isEmpty()) {
                refreshEmployeeTable();
                return;
            }
            
            List<Employee> results = controller.handleSearchEmployee(keyword);
            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No employees found matching: " + keyword, 
                    "No Results", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                updateTable(new ArrayList<>(results));
            }
        } catch (HeadlessException e) {
            JOptionPane.showMessageDialog(this, 
                "Error searching employees: " + e.getMessage(), 
                "Search Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        try {
            String id = txtId.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please select an employee to delete.", 
                    "No Selection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (controller.handleDeleteEmployee(id)) {
                clearFields();
                refreshEmployeeTable();
            }
        } catch (HeadlessException e) {
            JOptionPane.showMessageDialog(this, 
                "Error deleting employee: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtName.setText("");
        txtEmail.setText("");
        cmbType.setSelectedIndex(0);
        employeeTable.clearSelection();
        txtId.setEnabled(true);
        txtId.requestFocus();
    }

    private void loadEmployeeData(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= employeeTable.getRowCount()) {
            return;
        }
        
        try {
            String id = (String) employeeTable.getValueAt(rowIndex, 0);
            String username = (String) employeeTable.getValueAt(rowIndex, 1);
            String name = (String) employeeTable.getValueAt(rowIndex, 2);
            String email = (String) employeeTable.getValueAt(rowIndex, 3);
            String type = (String) employeeTable.getValueAt(rowIndex, 4);
            
            txtId.setText(id);
            txtUsername.setText(username);
            txtName.setText(name);
            txtEmail.setText(email);
            cmbType.setSelectedItem(type);
            txtPassword.setText("");
            txtId.setEnabled(false);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading employee data: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshEmployeeTable() {
        try {
            List<Employee> employees = controller.handleListEmployees();
            updateTable(employees);
            txtSearch.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error refreshing employee table: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable(List<Employee> employees) {
        try {
            DefaultTableModel model = (DefaultTableModel) employeeTable.getModel();
            model.setRowCount(0);
            
            for (Employee emp : employees) {
                model.addRow(new Object[]{
                    emp.getId(),
                    emp.getUsername(),
                    emp.getName(),
                    emp.getEmail(),
                    emp.getType()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error updating table: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void backToMenu() {
        try {
            Admin.Admin admin = controller.getAdmin();
            
            int userId;
            try {
                String numericPart = admin.getId().replaceAll("[^0-9]", "");
                userId = numericPart.isEmpty() ? admin.getId().hashCode() : Integer.parseInt(numericPart);
            } catch (NumberFormatException e) {
                userId = admin.getId().hashCode();
            }
            
            UserManager userManager = new UserManager();
            userManager.login(admin.getUsername(), admin.getPassword());
            MainMenuFrame mainMenu = new MainMenuFrame(userManager);
            mainMenu.setVisible(true);
            this.dispose();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error returning to menu: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}