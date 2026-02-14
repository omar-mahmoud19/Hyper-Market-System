package GUI;
// Marketing imports
import Marketing.ProductReport;
import Marketing.MarketingController;
import Marketing.SpecialOffer;
// Sales imports
import sales.*;
// User imports
import User.UserManager;
// GUI imports
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class MarketingPanel extends JPanel {

    private MarketingController marketingController;
    private UserManager userManager;
    private JTable productsTable;
    private DefaultTableModel productsModel;
    private JTable offersTable;
    private DefaultTableModel offersModel;
    private JTextField searchField;
    private JTextField offerDescField;
    private JTextField reportTitleField;
    private ArrayList<Product> allProducts;

    public MarketingPanel(MarketingController controller, ArrayList<Product> products) {
        this(controller, products, null);
    }

    public MarketingPanel(MarketingController controller, ArrayList<Product> products, UserManager userManager) {
        this.marketingController = controller;
        this.allProducts = products;
        this.userManager = userManager;

        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(new Color(240, 248, 255));
        topPanel.setBorder(BorderFactory.createTitledBorder("Marketing Operations"));

        topPanel.add(new JLabel("Search Product:"));
        searchField = new JTextField(12);
        topPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        styleButton(searchBtn, new Color(37, 99, 235));
        topPanel.add(searchBtn);

        JButton showAllBtn = new JButton("Show All");
        styleButton(showAllBtn, new Color(107, 114, 128));
        topPanel.add(showAllBtn);

        topPanel.add(Box.createHorizontalStrut(20));

        topPanel.add(new JLabel("Offer Description:"));
        offerDescField = new JTextField(10);
        topPanel.add(offerDescField);
        JButton addOfferBtn = new JButton("Add Offer");
        styleButton(addOfferBtn, new Color(16, 185, 129));
        topPanel.add(addOfferBtn);

        topPanel.add(Box.createHorizontalStrut(20));

        topPanel.add(new JLabel("Report Title:"));
        reportTitleField = new JTextField(10);
        topPanel.add(reportTitleField);
        JButton generateReportBtn = new JButton("Generate Report");
        styleButton(generateReportBtn, new Color(245, 158, 11));
        topPanel.add(generateReportBtn);

        add(topPanel, BorderLayout.NORTH);

        productsModel = new DefaultTableModel(new Object[]{"ID", "Name", "Price", "Qty"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        productsTable = new JTable(productsModel);
        productsTable.setRowHeight(30);
        productsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        productsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        productsTable.getTableHeader().setBackground(new Color(243, 244, 246));
        productsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane productsScroll = new JScrollPane(productsTable);
        productsScroll.setBorder(BorderFactory.createTitledBorder("Products"));

        offersModel = new DefaultTableModel(new Object[]{"Product ID", "Discount %", "Expiry Date", "Description"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        offersTable = new JTable(offersModel);
        offersTable.setRowHeight(30);
        offersTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        offersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        offersTable.getTableHeader().setBackground(new Color(243, 244, 246));
        JScrollPane offersScroll = new JScrollPane(offersTable);
        offersScroll.setBorder(BorderFactory.createTitledBorder("Active Offers"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, productsScroll, offersScroll);
        splitPane.setDividerLocation(450);
        splitPane.setResizeWeight(0.6);
        add(splitPane, BorderLayout.CENTER);

        refreshProductsTable(allProducts);
        loadExistingOffers();

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        bottomPanel.setBackground(new Color(249, 250, 251));
        bottomPanel.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(229, 231, 235)));

        JButton backBtn = new JButton("← Back to Menu");
        styleButton(backBtn, new Color(37, 99, 235));
        backBtn.setPreferredSize(new Dimension(140, 40));
        bottomPanel.add(backBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> searchProducts());
        showAllBtn.addActionListener(e -> refreshProductsTable(allProducts));
        addOfferBtn.addActionListener(e -> addOffer());
        generateReportBtn.addActionListener(e -> generateReport());
        backBtn.addActionListener(e -> backToMenu());
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 32));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) { button.setBackground(darkenColor(bgColor)); }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) { button.setBackground(bgColor); }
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
            productsModel.addRow(new Object[]{p.getId(), p.getName(), String.format("%.2f", p.getPrice()), p.getQuantity()});
        }
    }

    private void loadExistingOffers() {
        offersModel.setRowCount(0);
    }

    private void searchProducts() {
    String keyword = searchField.getText().trim().toLowerCase();
    if (keyword.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter a search keyword", "Search", JOptionPane.INFORMATION_MESSAGE);
        return;
    }

    ArrayList<Product> results = new ArrayList<>();
    for (Product p : allProducts) {
        if (p.getId().toLowerCase().contains(keyword) || p.getName().toLowerCase().contains(keyword)) {
            results.add(p);
        }
    }

    if (results.isEmpty()) {
        JOptionPane.showMessageDialog(this, "No products found matching: " + keyword, "Search Results", JOptionPane.INFORMATION_MESSAGE);
        refreshProductsTable(allProducts);
    } else {
        refreshProductsTable(results);
        JOptionPane.showMessageDialog(this, "Found " + results.size() + " product(s)", "Search Results", JOptionPane.INFORMATION_MESSAGE);
    }
}

    private void addOffer() {
        int selectedRow = productsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table first!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String desc = offerDescField.getText().trim();
        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an offer description!", "Missing Description", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String productId = productsModel.getValueAt(selectedRow, 0).toString();
            Product selectedProduct = null;
            for (Product p : allProducts) { if (p.getId().equals(productId)) { selectedProduct = p; break; } }
            if (selectedProduct == null) { JOptionPane.showMessageDialog(this, "Product not found!", "Error", JOptionPane.ERROR_MESSAGE); return; }

            String discountStr = JOptionPane.showInputDialog(this, "Enter discount percentage (1-100):", "Discount", JOptionPane.QUESTION_MESSAGE);
            if (discountStr == null || discountStr.trim().isEmpty()) return;
            double discount = Double.parseDouble(discountStr);
            if (discount <= 0 || discount > 100) { JOptionPane.showMessageDialog(this, "Discount must be between 1 and 100!", "Invalid Discount", JOptionPane.ERROR_MESSAGE); return; }

            String expiryDate = JOptionPane.showInputDialog(this, "Enter expiry date (dd-MM-yyyy):", "Expiry Date", JOptionPane.QUESTION_MESSAGE);
            if (expiryDate == null || expiryDate.trim().isEmpty()) return;

            SpecialOffer offer = marketingController.makeSpecialOffer(selectedProduct, discount, expiryDate, desc);
            offersModel.addRow(new Object[]{offer.getProductId(), String.format("%.1f%%", offer.getDiscountPercent()), offer.getExpiryDate(), offer.getDescription()});
            offerDescField.setText("");
            JOptionPane.showMessageDialog(this, "Offer added successfully!\nProduct: " + selectedProduct.getName() + "\nDiscount: " + discount + "%", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid discount value. Please enter a number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error creating offer: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void generateReport() {
        String title = reportTitleField.getText().trim();
        if (title.isEmpty()) { JOptionPane.showMessageDialog(this, "Please enter a report title!", "Missing Title", JOptionPane.WARNING_MESSAGE); return; }
        try {
            ProductReport report = marketingController.makeProductReport(allProducts, title);
            StringBuilder summary = new StringBuilder();
            summary.append("Report Generated Successfully!\n\n");
            summary.append("Title: ").append(report.getTitle()).append("\n");
            summary.append("Total Products: ").append(allProducts.size()).append("\n");
            summary.append("Report saved to file system.\n");
            JOptionPane.showMessageDialog(this, summary.toString(), "Report Generated", JOptionPane.INFORMATION_MESSAGE);
            reportTitleField.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void backToMenu() {
        try {
            if (userManager == null) {
                int choice = JOptionPane.showConfirmDialog(this, "No user session found. Return to login?", "Session Error", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    Window window = SwingUtilities.getWindowAncestor(this);
                    if (window != null) { window.dispose(); }
                    new UnifiedLoginFrame().setVisible(true);
                }
                return;
            }
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) { window.dispose(); }
            MainMenuFrame mainMenu = new MainMenuFrame(userManager);
            mainMenu.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error returning to menu: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
