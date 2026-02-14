package GUI;
// Inventory imports
import Inventory.DamageReport;
import Inventory.DamageReportManager;
import Inventory.NotificationManager;
import Inventory.Product;
import Inventory.ProductManager;
import Inventory.SalesReturnManager;
// User imports
import User.UserManager;
// GUI imports
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class InventoryView extends JFrame {

    private final ProductManager productManager;
    private final DamageReportManager damageManager;
    private final NotificationManager notificationManager;
    private final SalesReturnManager returnManager;
    private UserManager userManager;

    private JTable inventoryTable;
    private DefaultTableModel inventoryModel;

    public InventoryView() {
        this(null);
    }

    // Constructor with UserManager
    public InventoryView(UserManager userManager) {
        this.userManager = userManager;

        productManager = new ProductManager();
        damageManager = new DamageReportManager();
        notificationManager = new NotificationManager(productManager);
        returnManager = new SalesReturnManager(productManager);

        setTitle("Inventory Management System");
        setSize(1250, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createInventoryTab(), BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createInventoryTab() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(15);
        JComboBox<String> searchType = new JComboBox<>(new String[]{"By Name", "By ID"});
        JButton searchBtn = new JButton("Search");
        JButton refreshBtn = new JButton("Refresh");
        JButton backBtn = new JButton("← Back to Menu");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchType);
        searchPanel.add(searchBtn);
        searchPanel.add(refreshBtn);
        searchPanel.add(backBtn);
        panel.add(searchPanel, BorderLayout.NORTH);

        inventoryModel = new DefaultTableModel(new String[]{"ID", "Name", "Category", "Price", "Qty", "Expiry"}, 0);
        inventoryTable = new JTable(inventoryModel);
        inventoryTable.setFillsViewportHeight(true);
        inventoryTable.setRowHeight(28);
        inventoryTable.setBackground(new Color(255, 248, 220));
        inventoryTable.setFont(new Font("Verdana", Font.PLAIN, 14));
        inventoryTable.getTableHeader().setBackground(new Color(255, 160, 122));
        inventoryTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Product Actions"));
        form.setBackground(new Color(224, 255, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField qtyField = new JTextField();
        JTextField expiryField = new JTextField("dd/MM/yyyy");

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        form.add(idField, gbc);

        // Row 1 - Name
        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        form.add(nameField, gbc);

        // Row 2 - Category
        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        form.add(categoryField, gbc);

        // Row 3 - Price
        gbc.gridx = 0; gbc.gridy = 3;
        form.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1;
        form.add(priceField, gbc);

        // Row 4 - Quantity
        gbc.gridx = 0; gbc.gridy = 4;
        form.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        form.add(qtyField, gbc);

        // Row 5 - Expiry Date
        gbc.gridx = 0; gbc.gridy = 5;
        form.add(new JLabel("Expiry Date:"), gbc);
        gbc.gridx = 1;
        form.add(expiryField, gbc);

        // Row 6 - Buttons
        JButton addBtn = new JButton("Add Product");
        JButton updateBtn = new JButton("Update Quantity");
        JButton deleteBtn = new JButton("Delete Product");
        JButton salesReturnBtn = new JButton("Sales Return");
        JButton damageBtn = new JButton("Record Damage");

        JPanel btnPanel = new JPanel(new GridLayout(3,2,5,5));
        btnPanel.add(addBtn); btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn); btnPanel.add(salesReturnBtn);
        btnPanel.add(damageBtn);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        form.add(btnPanel, gbc);

        panel.add(form, BorderLayout.WEST);

        JPanel notifPanel = new JPanel(new BorderLayout());
        notifPanel.setBorder(BorderFactory.createTitledBorder("Notifications"));
        JTextArea notifArea = new JTextArea(6, 30);
        notifArea.setEditable(false);
        notifArea.setBackground(new Color(255, 250, 205));
        JScrollPane notifScroll = new JScrollPane(notifArea);
        JButton notifRefresh = new JButton("Refresh Notifications");
        notifPanel.add(notifScroll, BorderLayout.CENTER);
        notifPanel.add(notifRefresh, BorderLayout.SOUTH);
        panel.add(notifPanel, BorderLayout.SOUTH);


        addBtn.addActionListener(e -> {
            try {
                String id = idField.getText().isEmpty() ? String.valueOf(System.currentTimeMillis()) : idField.getText();
                addProduct(id, nameField.getText(), categoryField.getText(),
                        Double.parseDouble(priceField.getText()), Integer.parseInt(qtyField.getText()),
                        expiryField.getText());
                refreshInventoryTable();
                refreshNotifications(notifArea);
                clearFields(idField, nameField, categoryField, priceField, qtyField, expiryField);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid Input: " + ex.getMessage()); }
        });

        updateBtn.addActionListener(e -> {
            int row = inventoryTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a product from the table");
                return;
            }
            String id = inventoryModel.getValueAt(row, 0).toString();
            try {
                int newQty = Integer.parseInt(qtyField.getText());
                updateQuantity(id, newQty);
                refreshInventoryTable();
                refreshNotifications(notifArea);
                JOptionPane.showMessageDialog(this, "Quantity updated successfully!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid Quantity"); }
        });

        deleteBtn.addActionListener(e -> {
            int row = inventoryTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a product from the table");
                return;
            }
            String id = inventoryModel.getValueAt(row, 0).toString();
            String name = inventoryModel.getValueAt(row, 1).toString();
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete product: " + name + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
                
            if (confirm == JOptionPane.YES_OPTION) {
                deleteProduct(id);
                refreshInventoryTable();
                refreshNotifications(notifArea);
                JOptionPane.showMessageDialog(this, "Product deleted successfully!");
            }
        });

        salesReturnBtn.addActionListener(e -> {
            int row = inventoryTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a product from the table");
                return;
            }
            String id = inventoryModel.getValueAt(row, 0).toString();
            String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity to return:");
            if (qtyStr == null || qtyStr.trim().isEmpty()) return;
            
            try {
                int qty = Integer.parseInt(qtyStr);
                if (qty <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be positive");
                    return;
                }
                processSalesReturn(id, qty);
                refreshInventoryTable();
                refreshNotifications(notifArea);
                JOptionPane.showMessageDialog(this, "Sales return processed successfully!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid Quantity"); }
        });

        damageBtn.addActionListener(e -> {
            int row = inventoryTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a product from the table");
                return;
            }
            String id = inventoryModel.getValueAt(row, 0).toString();
            String qtyStr = JOptionPane.showInputDialog(this, "Enter damaged quantity:");
            if (qtyStr == null || qtyStr.trim().isEmpty()) return;
            
            try {
                int qty = Integer.parseInt(qtyStr);
                if (qty <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be positive");
                    return;
                }
                
                String reason = JOptionPane.showInputDialog(this, "Enter damage reason:");
                if (reason == null || reason.trim().isEmpty()) {
                    reason = "Manual Damage";
                }
                
                recordDamage(id, qty, reason);
                refreshInventoryTable();
                refreshNotifications(notifArea);
                JOptionPane.showMessageDialog(this, "Damage recorded successfully!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid Quantity"); }
        });

        searchBtn.addActionListener(e -> {
            String term = searchField.getText();
            if (term == null || term.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a search term");
                return;
            }
            
            String type = (String) searchType.getSelectedItem();
            List<Product> result;
            if (type.equals("By Name")) {
                result = productManager.searchByName(term);
            } else {
                Product p = productManager.searchProduct(term);
                result = p != null ? List.of(p) : List.of();
            }
            
            inventoryModel.setRowCount(0);
            if (result.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No products found");
            } else {
                for (Product p : result) {
                    inventoryModel.addRow(new Object[]{p.getProductID(), p.getName(), p.getCategory(),
                            p.getPrice(), p.getQuantity(), p.getExpiryDate()});
                }
            }
        });

        refreshBtn.addActionListener(e -> refreshInventoryTable());
        notifRefresh.addActionListener(e -> refreshNotifications(notifArea));
        backBtn.addActionListener(e -> backToMenu());

        inventoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = inventoryTable.getSelectedRow();
                if (row >= 0) {
                    idField.setText(inventoryModel.getValueAt(row, 0).toString());
                    nameField.setText(inventoryModel.getValueAt(row, 1).toString());
                    categoryField.setText(inventoryModel.getValueAt(row, 2).toString());
                    priceField.setText(inventoryModel.getValueAt(row, 3).toString());
                    qtyField.setText(inventoryModel.getValueAt(row, 4).toString());
                    expiryField.setText(inventoryModel.getValueAt(row, 5).toString());
                }
            }
        });

        refreshInventoryTable();
        refreshNotifications(notifArea);

        return panel;
    }

    private void clearFields(JTextField... fields) {
        for (JTextField field : fields) {
            if (!field.getText().equals("dd/MM/yyyy")) {
                field.setText("");
            }
        }
    }

    private void refreshInventoryTable() {
        inventoryModel.setRowCount(0);
        for (Product p : productManager.getAllProducts()) {
            inventoryModel.addRow(new Object[]{p.getProductID(), p.getName(), p.getCategory(),
                    p.getPrice(), p.getQuantity(), p.getExpiryDate()});
        }
    }

    private void refreshNotifications(JTextArea area) {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate today = LocalDate.now();

        for (Product p : productManager.getAllProducts()) {
            if (p.getQuantity() <= p.getAlertThreshold()) {
                sb.append(" Low Stock: ").append(p.getName())
                  .append(" (").append(p.getQuantity()).append(" left)\n");
            }

            try {
                LocalDate expiry = LocalDate.parse(p.getExpiryDate(), formatter);
                long monthsLeft = ChronoUnit.MONTHS.between(today.withDayOfMonth(1), expiry.withDayOfMonth(1));
                if (monthsLeft <= 2 && monthsLeft >= 0) {
                    sb.append(" Expiring Soon: ").append(p.getName())
                      .append(" (").append(p.getExpiryDate()).append(")\n");
                } else if (monthsLeft < 0) {
                    sb.append(" Expired: ").append(p.getName())
                      .append(" (").append(p.getExpiryDate()).append(")\n");
                }
            } catch (Exception e) { /* Ignore invalid dates */ }
        }

        if (sb.length() == 0) {
            sb.append(" No notifications. All products are in good condition.");
        }
        area.setText(sb.toString());
    }

    public void addProduct(String id, String name, String category, double price, int quantity, String expiry) {
        if (name == null || name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Product name is required");
            return;
        }
        if (category == null || category.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Category is required");
            return;
        }
        if (price <= 0) {
            JOptionPane.showMessageDialog(this, "Price must be positive");
            return;
        }
        if (quantity < 0) {
            JOptionPane.showMessageDialog(this, "Quantity cannot be negative");
            return;
        }
        
        Product p = new Product(name, id, category, price, quantity, expiry, 10, "System");
        productManager.addProduct(p);
        notificationManager.checkAllProducts();
        JOptionPane.showMessageDialog(this, "Product added successfully!");
    }

    public void updateQuantity(String id, int newQty) {
        if (newQty < 0) {
            JOptionPane.showMessageDialog(this, "Quantity cannot be negative");
            return;
        }
        
        Product p = productManager.searchProduct(id);
        if (p != null) {
            p.setQuantity(newQty);
            productManager.saveProducts();
            notificationManager.checkAllProducts();
        } else {
            JOptionPane.showMessageDialog(this, "Product not found");
        }
    }

    public void deleteProduct(String id) {
        productManager.deleteProduct(id);
    }

    public void recordDamage(String id, int qty, String reason) {
        Product p = productManager.searchProduct(id);
        if (p != null) {
            if (qty > p.getQuantity()) {
                JOptionPane.showMessageDialog(this, 
                    "Damage quantity (" + qty + ") cannot exceed available stock (" + p.getQuantity() + ")");
                return;
            }
            
            p.setQuantity(p.getQuantity() - qty);
            productManager.saveProducts();
            
            try {
                int idInt = Integer.parseInt(id.replaceAll("[^0-9]", ""));
                String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                DamageReport dr = new DamageReport(idInt, qty, reason, date);
                damageManager.addReport(dr);
            } catch (Exception e) {
                System.err.println("Error creating damage report: " + e.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, "Product not found");
        }
    }

    public void processSalesReturn(String id, int qty) {
        Product p = productManager.searchProduct(id);
        if (p != null) {
            p.setQuantity(p.getQuantity() + qty);
            productManager.saveProducts();
            
            try {
                String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                returnManager.addReturn(id, qty, "Sales Return", date, "System");
            } catch (Exception e) {
                System.err.println("Error creating return record: " + e.getMessage());
            }
            
            notificationManager.checkAllProducts();
        } else {
            JOptionPane.showMessageDialog(this, "Product not found");
        }
    }

    private void backToMenu() {
        try {
            if (userManager == null) {
                int choice = JOptionPane.showConfirmDialog(this,
                    "No user session found. Return to login?",
                    "Session Error",
                    JOptionPane.YES_NO_OPTION);
                    
                if (choice == JOptionPane.YES_OPTION) {
                    this.dispose();
                    new UnifiedLoginFrame().setVisible(true);
                }
                return;
            }

            MainMenuFrame mainMenu = new MainMenuFrame(userManager);
            mainMenu.setVisible(true);

            this.dispose();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error returning to menu: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}