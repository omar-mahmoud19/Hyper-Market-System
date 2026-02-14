package GUI;
// Sales imports
import sales.*;
// User imports
import User.UserManager;
// GUI imports
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class SalesPanel extends JPanel {

    private SalesManager salesManager;
    private Seller currentSeller;
    private UserManager userManager;

    private JTable productsTable;
    private DefaultTableModel productsModel;

    private JTable orderTable;
    private DefaultTableModel orderModel;

    private JTextField searchField;
    private JSpinner qtySpinner;
    private JLabel totalLabel;

    private ArrayList<Product> allProducts;
    private SalesOrder currentOrder;

    public SalesPanel(SalesManager manager, Seller seller, ArrayList<Product> products) {
        this(manager, seller, products, null);
    }

    public SalesPanel(SalesManager manager, Seller seller, ArrayList<Product> products, UserManager userManager) {
        this.salesManager = manager;
        this.currentSeller = seller;
        this.allProducts = products;
        this.userManager = userManager;
        this.currentOrder = new SalesOrder("O" + System.currentTimeMillis(), seller.getId());

        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(new Color(240, 248, 255));
        topPanel.setBorder(BorderFactory.createTitledBorder("Sales Operations"));

        topPanel.add(new JLabel("Search Product:"));
        searchField = new JTextField(15);
        topPanel.add(searchField);
        
        JButton searchBtn = new JButton("Search");
        styleButton(searchBtn, new Color(37, 99, 235));
        topPanel.add(searchBtn);
        
        JButton showAllBtn = new JButton("Show All");
        styleButton(showAllBtn, new Color(107, 114, 128));
        topPanel.add(showAllBtn);

        topPanel.add(Box.createHorizontalStrut(20));
        
        topPanel.add(new JLabel("Quantity:"));
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        qtySpinner.setPreferredSize(new Dimension(80, 30));
        topPanel.add(qtySpinner);
        
        JButton addToOrderBtn = new JButton("Add to Order");
        styleButton(addToOrderBtn, new Color(16, 185, 129));
        topPanel.add(addToOrderBtn);

        topPanel.add(Box.createHorizontalStrut(20));

        add(topPanel, BorderLayout.NORTH);

        productsModel = new DefaultTableModel(new Object[]{"ID", "Name", "Price", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productsTable = new JTable(productsModel);
        productsTable.setRowHeight(30);
        productsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        productsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        productsTable.getTableHeader().setBackground(new Color(243, 244, 246));
        productsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane productsScroll = new JScrollPane(productsTable);
        productsScroll.setBorder(BorderFactory.createTitledBorder("Available Products"));

        orderModel = new DefaultTableModel(new Object[]{"Product", "Quantity", "Price", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        orderTable = new JTable(orderModel);
        orderTable.setRowHeight(30);
        orderTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        orderTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        orderTable.getTableHeader().setBackground(new Color(243, 244, 246));
        JScrollPane orderScroll = new JScrollPane(orderTable);
        orderScroll.setBorder(BorderFactory.createTitledBorder("Current Order"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, productsScroll, orderScroll);
        splitPane.setDividerLocation(450);
        splitPane.setResizeWeight(0.5);

        add(splitPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        bottomPanel.setBackground(new Color(249, 250, 251));
        bottomPanel.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(229, 231, 235)));

        totalLabel = new JLabel("Total: EGP 0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalLabel.setForeground(new Color(17, 24, 39));
        bottomPanel.add(totalLabel);

        bottomPanel.add(Box.createHorizontalStrut(20));

        JButton removeBtn = new JButton("Remove Item");
        styleButton(removeBtn, new Color(239, 68, 68));
        bottomPanel.add(removeBtn);

        JButton clearBtn = new JButton("Clear Order");
        styleButton(clearBtn, new Color(245, 158, 11));
        bottomPanel.add(clearBtn);

        JButton placeOrderBtn = new JButton("Place Order");
        styleButton(placeOrderBtn, new Color(16, 185, 129));
        placeOrderBtn.setPreferredSize(new Dimension(140, 40));
        bottomPanel.add(placeOrderBtn);
        
        JButton backBtn = new JButton("← Back to Menu");
        styleButton(backBtn, new Color(37, 99, 235));
        bottomPanel.add(backBtn);  
        backBtn.setPreferredSize(new Dimension(140, 40));

backBtn.addActionListener(e -> backToMenu());


        add(bottomPanel, BorderLayout.SOUTH);

        refreshProductsTable(allProducts);

        searchBtn.addActionListener(e -> searchProducts());
        showAllBtn.addActionListener(e -> refreshProductsTable(allProducts));
        addToOrderBtn.addActionListener(e -> addToOrder());
        removeBtn.addActionListener(e -> removeFromOrder());
        clearBtn.addActionListener(e -> clearOrder());
        placeOrderBtn.addActionListener(e -> placeOrder());
        backBtn.addActionListener(e -> backToMenu());
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 35));
        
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
    }

    private Color darkenColor(Color color) {
        return new Color(
            Math.max((int)(color.getRed() * 0.85), 0),
            Math.max((int)(color.getGreen() * 0.85), 0),
            Math.max((int)(color.getBlue() * 0.85), 0)
        );
    }

    private void refreshProductsTable(ArrayList<Product> products) {
        productsModel.setRowCount(0);
        for (Product p : products) {
            productsModel.addRow(new Object[]{
                p.getId(), 
                p.getName(), 
                String.format("EGP %.2f", p.getPrice()),
                p.getQuantity()
            });
        }
    }

private void searchProducts() {
    String keyword = searchField.getText().trim().toLowerCase();
    if (keyword.isEmpty()) {
        JOptionPane.showMessageDialog(this, 
            "Please enter a search keyword", 
            "Search", 
            JOptionPane.INFORMATION_MESSAGE);
        return;
    }

    ArrayList<Product> results = new ArrayList<>();
    for (Product p : allProducts) {
        if (p.getId().toLowerCase().contains(keyword) || p.getName().toLowerCase().contains(keyword)) {
            results.add(p);
        }
    }

    if (results.isEmpty()) {
        JOptionPane.showMessageDialog(this, 
            "No products found matching: " + keyword, 
            "Search Results", 
            JOptionPane.INFORMATION_MESSAGE);
        refreshProductsTable(allProducts);
    } else {
        refreshProductsTable(results);
        JOptionPane.showMessageDialog(this, 
            "Found " + results.size() + " product(s)", 
            "Search Results", 
            JOptionPane.INFORMATION_MESSAGE);
    }
}


    private void addToOrder() {
        int selectedRow = productsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a product from the table!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String productId = productsModel.getValueAt(selectedRow, 0).toString();
            Product selectedProduct = null;
            
            for (Product p : allProducts) {
                if (p.getId().equals(productId)) {
                    selectedProduct = p;
                    break;
                }
            }

            if (selectedProduct == null) {
                JOptionPane.showMessageDialog(this, "Product not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int qty = (Integer) qtySpinner.getValue();
            
            // Check stock availability
            if (qty > selectedProduct.getQuantity()) {
                JOptionPane.showMessageDialog(this, 
                    "Insufficient stock! Available: " + selectedProduct.getQuantity(), 
                    "Stock Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            OrderItem item = new OrderItem(selectedProduct, qty);
            currentOrder.addItem(item);

            orderModel.addRow(new Object[]{
                selectedProduct.getName(), 
                qty,
                String.format("EGP %.2f", selectedProduct.getPrice()),
                String.format("EGP %.2f", item.getSubtotal())
            });

            updateTotal();
            qtySpinner.setValue(1); 

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error adding item: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void removeFromOrder() {
        int selectedRow = orderTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select an item to remove!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            currentOrder.getItems().remove(selectedRow);
            orderModel.removeRow(selectedRow);
            updateTotal();
            JOptionPane.showMessageDialog(this, "Item removed from order", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error removing item: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearOrder() {
        if (currentOrder.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Order is already empty!", 
                "Info", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Clear all items from current order?", 
            "Confirm Clear", 
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            currentOrder = new SalesOrder("O" + System.currentTimeMillis(), currentSeller.getId());
            orderModel.setRowCount(0);
            updateTotal();
            JOptionPane.showMessageDialog(this, "Order cleared", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void updateTotal() {
        double total = currentOrder.getTotalPrice();
        totalLabel.setText(String.format("Total: EGP %.2f", total));
    }

    private void placeOrder() {
        if (currentOrder.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please add items to the order first!", 
                "Empty Order", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            String.format("Place order for EGP %.2f?", currentOrder.getTotalPrice()), 
            "Confirm Order", 
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                salesManager.addOrder(currentOrder);
                
                JOptionPane.showMessageDialog(this, 
                    String.format("Order placed successfully!\nOrder ID: %s\nTotal: EGP %.2f", 
                        currentOrder.getOrderId(), 
                        currentOrder.getTotalPrice()), 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);

                currentOrder = new SalesOrder("O" + System.currentTimeMillis(), currentSeller.getId());
                orderModel.setRowCount(0);
                updateTotal();
                qtySpinner.setValue(1);
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Error placing order: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void backToMenu() {
        try {
            if (!currentOrder.getItems().isEmpty()) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "You have items in your current order. Discard and return to menu?",
                    "Unsaved Order",
                    JOptionPane.YES_NO_OPTION);
                    
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            
            if (userManager == null) {
                int choice = JOptionPane.showConfirmDialog(this,
                    "No user session found. Return to login?",
                    "Session Error",
                    JOptionPane.YES_NO_OPTION);
                    
                if (choice == JOptionPane.YES_OPTION) {
                    Window window = SwingUtilities.getWindowAncestor(this);
                    if (window != null) {
                        window.dispose();
                    }
                    new UnifiedLoginFrame().setVisible(true);
                }
                return;
            }

            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.dispose();
            }

            MainMenuFrame mainMenu = new MainMenuFrame(userManager);
            mainMenu.setVisible(true);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error returning to menu: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}