package com.zeytuun;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import com.zeytuun.UIUtils.ModernButton;
import com.zeytuun.UIUtils.RoundedPanel;
import com.zeytuun.UIUtils.DarkTextField;

public class AdminDashboard extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    
    // Overview components
    private JLabel lblSalesVal;
    private JLabel lblOrdersVal;
    private JLabel lblProductsVal;
    private SalesChartPanel chartPanel;
    
    // Cashiers CRUD components
    private JTable tblCashiers;
    private DefaultTableModel cashierModel;
    private DarkTextField txtCashierName;
    private DarkTextField txtCashierUsername;
    private DarkTextField txtCashierPassword;
    private JComboBox<String> cmbCashierRole;
    private int selectedCashierId = -1;
    
    // Products CRUD components
    private JTable tblProducts;
    private DefaultTableModel productModel;
    private DarkTextField txtProdName;
    private DarkTextField txtProdPrice;
    private JComboBox<String> cmbProdCategory;
    private DarkTextField txtProdImagePath;
    private JLabel lblImagePreview;
    private int selectedProductId = -1;
    
    // Categories CRUD components
    private JTable tblCategories;
    private DefaultTableModel categoryModel;
    private DarkTextField txtCategoryName;
    private String selectedCategoryName = null;
    
    // Sales Report components
    private JTable tblReports;
    private DefaultTableModel reportModel;
    private DarkTextField txtStartDate;
    private DarkTextField txtEndDate;
    private JLabel lblTotalReportSales;

    public AdminDashboard() {
        setTitle("Zeytuun POS - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));

        // Root container split into Sidebar and Main Content
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(UIUtils.BG_DARKEST);
        add(rootPanel);

        // --- SIDEBAR PANEL ---
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UIUtils.BG_DARKEST);
        sidebar.setPreferredSize(new Dimension(220, 700));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UIUtils.BORDER_COLOR));
        sidebar.setLayout(null);
        rootPanel.add(sidebar, BorderLayout.WEST);

        // Sidebar Brand Header
        JLabel lblBrand = UIUtils.createLabel("ZEYTUUN", new Font("Segoe UI", Font.BOLD, 22), UIUtils.ACCENT_OLIVE);
        lblBrand.setBounds(20, 25, 180, 30);
        lblBrand.setHorizontalAlignment(SwingConstants.CENTER);
        sidebar.add(lblBrand);

        JLabel lblAdminTitle = UIUtils.createLabel("ADMIN DASHBOARD", new Font("Segoe UI", Font.BOLD, 11), UIUtils.TEXT_DIM);
        lblAdminTitle.setBounds(20, 52, 180, 20);
        lblAdminTitle.setHorizontalAlignment(SwingConstants.CENTER);
        sidebar.add(lblAdminTitle);

        // Navigation Buttons
        String[] menuItems = {"Overview", "Manage Products", "Manage Categories", "Manage Cashiers", "Sales Report"};
        ModernButton[] navButtons = new ModernButton[menuItems.length];
        
        int startY = 120;
        for (int i = 0; i < menuItems.length; i++) {
            final String tabName = menuItems[i];
            navButtons[i] = new ModernButton(tabName.toUpperCase(), UIUtils.BG_DARKEST, UIUtils.BG_LIGHT, UIUtils.ACCENT_DARK);
            navButtons[i].setBounds(15, startY + (i * 50), 190, 40);
            navButtons[i].setCornerRadius(8);
            navButtons[i].setHorizontalAlignment(SwingConstants.LEFT);
            navButtons[i].setFont(new Font("Segoe UI", Font.BOLD, 12));
            sidebar.add(navButtons[i]);

            navButtons[i].addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    showTab(tabName);
                    // Update active button color styling
                    for (ModernButton btn : navButtons) {
                        if (btn.getText().equalsIgnoreCase(tabName)) {
                            btn.setForeground(UIUtils.ACCENT_OLIVE);
                        } else {
                            btn.setForeground(Color.WHITE);
                        }
                    }
                }
            });
        }
        // Set first tab active
        navButtons[0].setForeground(UIUtils.ACCENT_OLIVE);

        // Logout Button
        ModernButton btnLogout = new ModernButton("LOGOUT", UIUtils.COLOR_DANGER, UIUtils.COLOR_DANGER_HOVER, UIUtils.COLOR_DANGER);
        btnLogout.setBounds(15, 600, 190, 40);
        btnLogout.setCornerRadius(8);
        sidebar.add(btnLogout);
        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new LoginUI().setVisible(true);
            }
        });

        // --- MAIN CONTENT AREA ---
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIUtils.BG_DARKEST);
        rootPanel.add(contentPanel, BorderLayout.CENTER);

        // Initialize panels
        initOverviewPanel();
        initProductsPanel();
        initCategoriesPanel();
        initCashiersPanel();
        initReportsPanel();

        // Show default tab
        showTab("Overview");
    }

    private void showTab(String tabName) {
        cardLayout.show(contentPanel, tabName);
        if ("Overview".equalsIgnoreCase(tabName)) {
            refreshStats();
        } else if ("Manage Products".equalsIgnoreCase(tabName)) {
            refreshProductCategoriesDropdown();
            loadProductsData();
            clearProductFields();
        } else if ("Manage Categories".equalsIgnoreCase(tabName)) {
            loadCategoriesData();
            clearCategoryFields();
        } else if ("Manage Cashiers".equalsIgnoreCase(tabName)) {
            loadCashiersData();
            clearCashierFields();
        } else if ("Sales Report".equalsIgnoreCase(tabName)) {
            loadSalesReportData();
        }
    }

    // ==========================================
    // 1. OVERVIEW PANEL
    // ==========================================
    private void initOverviewPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIUtils.BG_DARKEST);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 20, 0); // vertical spacing between rows
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Header
        JLabel lblHeader = UIUtils.createLabel("Overview Dashboard", UIUtils.FONT_TITLE, UIUtils.TEXT_BRIGHT);
        panel.add(lblHeader, gbc);

        // Row of Cards
        gbc.gridy = 1;
        
        JPanel cardsRow = new JPanel(new GridLayout(1, 3, 20, 0)); // 1 row, 3 columns, 20px gap
        cardsRow.setOpaque(false);
        
        // Card 1: Today's Sales
        RoundedPanel cardSales = new RoundedPanel(15, UIUtils.BG_MEDIUM, UIUtils.BORDER_COLOR, 1);
        cardSales.setPreferredSize(new Dimension(220, 140));
        cardSales.setLayout(new BorderLayout(0, 10));
        cardSales.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblSalesTitle = UIUtils.createLabel("TODAY'S SALES", UIUtils.FONT_SUBTITLE, UIUtils.TEXT_MAIN);
        lblSalesVal = UIUtils.createLabel("$0.00", new Font("Segoe UI", Font.BOLD, 28), UIUtils.ACCENT_OLIVE);
        JLabel lblSalesDesc = UIUtils.createLabel("Gross revenue today", UIUtils.FONT_SMALL, UIUtils.TEXT_DIM);
        
        cardSales.add(lblSalesTitle, BorderLayout.NORTH);
        cardSales.add(lblSalesVal, BorderLayout.CENTER);
        cardSales.add(lblSalesDesc, BorderLayout.SOUTH);
        cardsRow.add(cardSales);

        // Card 2: Today's Orders
        RoundedPanel cardOrders = new RoundedPanel(15, UIUtils.BG_MEDIUM, UIUtils.BORDER_COLOR, 1);
        cardOrders.setPreferredSize(new Dimension(220, 140));
        cardOrders.setLayout(new BorderLayout(0, 10));
        cardOrders.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblOrdersTitle = UIUtils.createLabel("TODAY'S ORDERS", UIUtils.FONT_SUBTITLE, UIUtils.TEXT_MAIN);
        lblOrdersVal = UIUtils.createLabel("0", new Font("Segoe UI", Font.BOLD, 28), UIUtils.TEXT_BRIGHT);
        JLabel lblOrdersDesc = UIUtils.createLabel("Completed transactions", UIUtils.FONT_SMALL, UIUtils.TEXT_DIM);
        
        cardOrders.add(lblOrdersTitle, BorderLayout.NORTH);
        cardOrders.add(lblOrdersVal, BorderLayout.CENTER);
        cardOrders.add(lblOrdersDesc, BorderLayout.SOUTH);
        cardsRow.add(cardOrders);

        // Card 3: Total Products
        RoundedPanel cardProducts = new RoundedPanel(15, UIUtils.BG_MEDIUM, UIUtils.BORDER_COLOR, 1);
        cardProducts.setPreferredSize(new Dimension(220, 140));
        cardProducts.setLayout(new BorderLayout(0, 10));
        cardProducts.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblProductsTitle = UIUtils.createLabel("TOTAL PRODUCTS", UIUtils.FONT_SUBTITLE, UIUtils.TEXT_MAIN);
        lblProductsVal = UIUtils.createLabel("0", new Font("Segoe UI", Font.BOLD, 28), UIUtils.TEXT_BRIGHT);
        JLabel lblProductsDesc = UIUtils.createLabel("Active items in menu", UIUtils.FONT_SMALL, UIUtils.TEXT_DIM);
        
        cardProducts.add(lblProductsTitle, BorderLayout.NORTH);
        cardProducts.add(lblProductsVal, BorderLayout.CENTER);
        cardProducts.add(lblProductsDesc, BorderLayout.SOUTH);
        cardsRow.add(cardProducts);

        panel.add(cardsRow, gbc);

        // Weekly Revenue Chart Card (stretches both ways)
        gbc.gridy = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 0);

        RoundedPanel cardChart = new RoundedPanel(15, UIUtils.BG_MEDIUM, UIUtils.BORDER_COLOR, 1);
        cardChart.setLayout(new BorderLayout(0, 15));
        cardChart.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblChartTitle = UIUtils.createLabel("WEEKLY REVENUE TREND (LAST 7 DAYS)", UIUtils.FONT_HEADER, UIUtils.ACCENT_OLIVE);
        cardChart.add(lblChartTitle, BorderLayout.NORTH);
        
        chartPanel = new SalesChartPanel();
        cardChart.add(chartPanel, BorderLayout.CENTER);
        panel.add(cardChart, gbc);

        contentPanel.add(panel, "Overview");
    }

    private void refreshStats() {
        lblSalesVal.setText(String.format("$%.2f", DatabaseHelper.getTodaySales()));
        lblOrdersVal.setText(String.valueOf(DatabaseHelper.getTodayOrdersCount()));
        lblProductsVal.setText(String.valueOf(DatabaseHelper.getProductsCount()));
        chartPanel.setData(DatabaseHelper.getLast7DaysSales());
    }

    // ==========================================
    // 2. PRODUCTS PANEL
    // ==========================================
    private void initProductsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIUtils.BG_DARKEST);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 0);

        JLabel lblHeader = UIUtils.createLabel("Product Catalog Management", UIUtils.FONT_TITLE, UIUtils.TEXT_BRIGHT);
        panel.add(lblHeader, gbc);

        // Body Panel
        gbc.gridy = 1;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 0);

        JPanel bodyPanel = new JPanel(new BorderLayout(20, 0));
        bodyPanel.setOpaque(false);

        // Left Table
        productModel = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Category", "Image Path"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 2) return Double.class;
                return super.getColumnClass(columnIndex);
            }
        };
        tblProducts = new JTable(productModel);
        UIUtils.styleTable(tblProducts);
        JScrollPane scrollTable = new JScrollPane(tblProducts);
        scrollTable.getViewport().setBackground(UIUtils.BG_MEDIUM);
        scrollTable.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER_COLOR));
        bodyPanel.add(scrollTable, BorderLayout.CENTER);

        // Right Form Panel
        RoundedPanel formPanel = new RoundedPanel(15, UIUtils.BG_MEDIUM, UIUtils.BORDER_COLOR, 1);
        formPanel.setPreferredSize(new Dimension(260, 540));
        formPanel.setLayout(null);
        bodyPanel.add(formPanel, BorderLayout.EAST);

        JLabel lblFormTitle = UIUtils.createLabel("PRODUCT DETAILS", UIUtils.FONT_HEADER, UIUtils.ACCENT_OLIVE);
        lblFormTitle.setBounds(20, 20, 220, 25);
        formPanel.add(lblFormTitle);

        // Fields
        JLabel lblName = UIUtils.createLabel("Product Name", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblName.setBounds(20, 55, 220, 20);
        formPanel.add(lblName);
        txtProdName = new DarkTextField(20);
        txtProdName.setBounds(20, 75, 220, 35);
        formPanel.add(txtProdName);

        JLabel lblPrice = UIUtils.createLabel("Price ($)", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblPrice.setBounds(20, 120, 220, 20);
        formPanel.add(lblPrice);
        txtProdPrice = new DarkTextField(20);
        txtProdPrice.setBounds(20, 140, 220, 35);
        formPanel.add(txtProdPrice);

        JLabel lblCat = UIUtils.createLabel("Category", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblCat.setBounds(20, 185, 220, 20);
        formPanel.add(lblCat);
        cmbProdCategory = new JComboBox<>();
        UIUtils.styleComboBox(cmbProdCategory);
        cmbProdCategory.setBounds(20, 205, 220, 35);
        formPanel.add(cmbProdCategory);

        JLabel lblImg = UIUtils.createLabel("Product Image", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblImg.setBounds(20, 250, 220, 20);
        formPanel.add(lblImg);
        txtProdImagePath = new DarkTextField(20);
        txtProdImagePath.setBounds(20, 270, 140, 35);
        txtProdImagePath.setEditable(false);
        formPanel.add(txtProdImagePath);

        ModernButton btnBrowse = new ModernButton("BROWSE", UIUtils.BG_LIGHT, UIUtils.BORDER_COLOR, UIUtils.ACCENT_OLIVE);
        btnBrowse.setBounds(165, 270, 75, 35);
        btnBrowse.setFont(UIUtils.FONT_SMALL);
        formPanel.add(btnBrowse);

        // Preview Area
        lblImagePreview = new JLabel("No Image Preview", SwingConstants.CENTER);
        lblImagePreview.setOpaque(true);
        lblImagePreview.setBackground(UIUtils.BG_DARKEST);
        lblImagePreview.setForeground(UIUtils.TEXT_DIM);
        lblImagePreview.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER_COLOR));
        lblImagePreview.setBounds(20, 315, 100, 100);
        formPanel.add(lblImagePreview);

        // Form Buttons
        ModernButton btnAdd = new ModernButton("ADD", UIUtils.ACCENT_OLIVE, UIUtils.ACCENT_HOVER, UIUtils.ACCENT_DARK);
        btnAdd.setBounds(20, 430, 105, 35);
        formPanel.add(btnAdd);

        ModernButton btnUpdate = new ModernButton("UPDATE", UIUtils.BG_LIGHT, UIUtils.BORDER_COLOR, UIUtils.ACCENT_OLIVE);
        btnUpdate.setBounds(135, 430, 105, 35);
        formPanel.add(btnUpdate);

        ModernButton btnDelete = new ModernButton("DELETE", UIUtils.COLOR_DANGER, UIUtils.COLOR_DANGER_HOVER, UIUtils.COLOR_DANGER);
        btnDelete.setBounds(20, 480, 105, 35);
        formPanel.add(btnDelete);

        ModernButton btnClear = new ModernButton("CLEAR", UIUtils.BG_LIGHT, UIUtils.BORDER_COLOR, UIUtils.ACCENT_OLIVE);
        btnClear.setBounds(135, 480, 105, 35);
        formPanel.add(btnClear);

        panel.add(bodyPanel, gbc);

        // Listeners
        btnBrowse.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Select Food Image");
                chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
                int res = chooser.showOpenDialog(AdminDashboard.this);
                if (res == JFileChooser.APPROVE_OPTION) {
                    File srcFile = chooser.getSelectedFile();
                    File imgDir = new File("images");
                    if (!imgDir.exists()) {
                        imgDir.mkdirs();
                    }
                    String extension = "";
                    String name = srcFile.getName();
                    int lastDot = name.lastIndexOf('.');
                    if (lastDot > 0) {
                        extension = name.substring(lastDot);
                    }
                    String newFileName = "images/img_" + System.currentTimeMillis() + extension;
                    File destFile = new File(newFileName);
                    try {
                        Files.copy(srcFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        txtProdImagePath.setText(newFileName);
                        updateImagePreview(newFileName);
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Error copying image file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = txtProdName.getText().trim();
                String priceStr = txtProdPrice.getText().trim();
                String category = (String) cmbProdCategory.getSelectedItem();
                String imgPath = txtProdImagePath.getText().trim();

                if (name.isEmpty() || priceStr.isEmpty()) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please enter name and price.", "Input Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                try {
                    double price = Double.parseDouble(priceStr);
                    if (DatabaseHelper.addProduct(name, price, category, imgPath)) {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Product added successfully!");
                        loadProductsData();
                        clearProductFields();
                    } else {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Could not add product.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Invalid price format.", "Input Error", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        btnUpdate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedProductId == -1) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please select a product from the table first.", "Selection Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String name = txtProdName.getText().trim();
                String priceStr = txtProdPrice.getText().trim();
                String category = (String) cmbProdCategory.getSelectedItem();
                String imgPath = txtProdImagePath.getText().trim();

                if (name.isEmpty() || priceStr.isEmpty()) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please enter name and price.", "Input Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                try {
                    double price = Double.parseDouble(priceStr);
                    if (DatabaseHelper.updateProduct(selectedProductId, name, price, category, imgPath)) {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Product updated successfully!");
                        loadProductsData();
                        clearProductFields();
                    } else {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Could not update product.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Invalid price format.", "Input Error", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        btnDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedProductId == -1) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please select a product from the table first.", "Selection Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this, "Are you sure you want to delete this product?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (DatabaseHelper.deleteProduct(selectedProductId)) {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Product deleted successfully!");
                        loadProductsData();
                        clearProductFields();
                    } else {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Could not delete product.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        btnClear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearProductFields();
            }
        });

        // Table Selection Listener
        tblProducts.getSelectionModel().addListSelectionListener(e -> {
            int row = tblProducts.getSelectedRow();
            if (row >= 0) {
                selectedProductId = (Integer) tblProducts.getValueAt(row, 0);
                txtProdName.setText((String) tblProducts.getValueAt(row, 1));
                txtProdPrice.setText(String.valueOf(tblProducts.getValueAt(row, 2)));
                cmbProdCategory.setSelectedItem(tblProducts.getValueAt(row, 3));
                String imgPath = (String) tblProducts.getValueAt(row, 4);
                txtProdImagePath.setText(imgPath != null ? imgPath : "");
                updateImagePreview(imgPath);
            }
        });

        contentPanel.add(panel, "Manage Products");
    }

    private void loadProductsData() {
        productModel.setRowCount(0);
        List<DatabaseHelper.Product> list = DatabaseHelper.getAllProducts();
        for (DatabaseHelper.Product p : list) {
            productModel.addRow(new Object[]{p.id, p.name, p.price, p.category, p.imagePath});
        }
    }

    private void clearProductFields() {
        selectedProductId = -1;
        txtProdName.setText("");
        txtProdPrice.setText("");
        cmbProdCategory.setSelectedIndex(0);
        txtProdImagePath.setText("");
        lblImagePreview.setIcon(null);
        lblImagePreview.setText("No Image Preview");
        tblProducts.clearSelection();
    }

    private void updateImagePreview(String path) {
        if (path == null || path.isEmpty()) {
            lblImagePreview.setIcon(null);
            lblImagePreview.setText("No Image Preview");
            return;
        }
        File f = new File(path);
        if (!f.exists()) {
            lblImagePreview.setIcon(null);
            lblImagePreview.setText("Not Found");
            return;
        }
        ImageIcon icon = new ImageIcon(path);
        Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        lblImagePreview.setIcon(new ImageIcon(img));
        lblImagePreview.setText("");
    }

    // ==========================================
    // 3. CASHIERS PANEL
    // ==========================================
    private void initCashiersPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIUtils.BG_DARKEST);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 0);

        JLabel lblHeader = UIUtils.createLabel("Cashier User Accounts", UIUtils.FONT_TITLE, UIUtils.TEXT_BRIGHT);
        panel.add(lblHeader, gbc);

        // Body Panel
        gbc.gridy = 1;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 0);

        JPanel bodyPanel = new JPanel(new BorderLayout(20, 0));
        bodyPanel.setOpaque(false);

        // Left Table
        cashierModel = new DefaultTableModel(new String[]{"ID", "Full Name", "Username", "Password", "Role"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblCashiers = new JTable(cashierModel);
        UIUtils.styleTable(tblCashiers);
        JScrollPane scrollTable = new JScrollPane(tblCashiers);
        scrollTable.getViewport().setBackground(UIUtils.BG_MEDIUM);
        scrollTable.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER_COLOR));
        bodyPanel.add(scrollTable, BorderLayout.CENTER);

        // Right Form Panel
        RoundedPanel formPanel = new RoundedPanel(15, UIUtils.BG_MEDIUM, UIUtils.BORDER_COLOR, 1);
        formPanel.setPreferredSize(new Dimension(260, 540));
        formPanel.setLayout(null);
        bodyPanel.add(formPanel, BorderLayout.EAST);

        JLabel lblFormTitle = UIUtils.createLabel("CASHIER DETAILS", UIUtils.FONT_HEADER, UIUtils.ACCENT_OLIVE);
        lblFormTitle.setBounds(20, 20, 220, 25);
        formPanel.add(lblFormTitle);

        // Fields
        JLabel lblName = UIUtils.createLabel("Full Name", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblName.setBounds(20, 60, 220, 20);
        formPanel.add(lblName);
        txtCashierName = new DarkTextField(20);
        txtCashierName.setBounds(20, 80, 220, 35);
        formPanel.add(txtCashierName);

        JLabel lblUser = UIUtils.createLabel("Username", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblUser.setBounds(20, 130, 220, 20);
        formPanel.add(lblUser);
        txtCashierUsername = new DarkTextField(20);
        txtCashierUsername.setBounds(20, 150, 220, 35);
        formPanel.add(txtCashierUsername);

        JLabel lblPass = UIUtils.createLabel("Password", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblPass.setBounds(20, 200, 220, 20);
        formPanel.add(lblPass);
        txtCashierPassword = new DarkTextField(20);
        txtCashierPassword.setBounds(20, 220, 220, 35);
        formPanel.add(txtCashierPassword);

        JLabel lblRole = UIUtils.createLabel("System Role", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblRole.setBounds(20, 270, 220, 20);
        formPanel.add(lblRole);
        cmbCashierRole = new JComboBox<>(new String[]{"cashier", "admin"});
        UIUtils.styleComboBox(cmbCashierRole);
        cmbCashierRole.setBounds(20, 290, 220, 35);
        formPanel.add(cmbCashierRole);

        // Form Buttons
        ModernButton btnAdd = new ModernButton("ADD", UIUtils.ACCENT_OLIVE, UIUtils.ACCENT_HOVER, UIUtils.ACCENT_DARK);
        btnAdd.setBounds(20, 420, 105, 35);
        formPanel.add(btnAdd);

        ModernButton btnUpdate = new ModernButton("UPDATE", UIUtils.BG_LIGHT, UIUtils.BORDER_COLOR, UIUtils.ACCENT_OLIVE);
        btnUpdate.setBounds(135, 420, 105, 35);
        formPanel.add(btnUpdate);

        ModernButton btnDelete = new ModernButton("DELETE", UIUtils.COLOR_DANGER, UIUtils.COLOR_DANGER_HOVER, UIUtils.COLOR_DANGER);
        btnDelete.setBounds(20, 470, 105, 35);
        formPanel.add(btnDelete);

        ModernButton btnClear = new ModernButton("CLEAR", UIUtils.BG_LIGHT, UIUtils.BORDER_COLOR, UIUtils.ACCENT_OLIVE);
        btnClear.setBounds(135, 470, 105, 35);
        formPanel.add(btnClear);

        panel.add(bodyPanel, gbc);

        // Listeners
        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = txtCashierName.getText().trim();
                String username = txtCashierUsername.getText().trim();
                String password = txtCashierPassword.getText().trim();
                String role = (String) cmbCashierRole.getSelectedItem();

                if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please fill in all details.", "Input Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (DatabaseHelper.addUser(name, username, password, role)) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Cashier account added successfully!");
                    loadCashiersData();
                    clearCashierFields();
                } else {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Could not add account. Username might be taken.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnUpdate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedCashierId == -1) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please select an account from the table first.", "Selection Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String name = txtCashierName.getText().trim();
                String username = txtCashierUsername.getText().trim();
                String password = txtCashierPassword.getText().trim();
                String role = (String) cmbCashierRole.getSelectedItem();

                if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please fill in all details.", "Input Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (DatabaseHelper.updateUser(selectedCashierId, name, username, password, role)) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Account updated successfully!");
                    loadCashiersData();
                    clearCashierFields();
                } else {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Could not update account.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedCashierId == -1) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please select an account from the table first.", "Selection Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this, "Are you sure you want to delete this account?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (DatabaseHelper.deleteUser(selectedCashierId)) {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Account deleted successfully!");
                        loadCashiersData();
                        clearCashierFields();
                    } else {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Could not delete account.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        btnClear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearCashierFields();
            }
        });

        // Table Selection Listener
        tblCashiers.getSelectionModel().addListSelectionListener(e -> {
            int row = tblCashiers.getSelectedRow();
            if (row >= 0) {
                selectedCashierId = (Integer) tblCashiers.getValueAt(row, 0);
                txtCashierName.setText((String) tblCashiers.getValueAt(row, 1));
                txtCashierUsername.setText((String) tblCashiers.getValueAt(row, 2));
                txtCashierPassword.setText((String) tblCashiers.getValueAt(row, 3));
                cmbCashierRole.setSelectedItem(tblCashiers.getValueAt(row, 4));
            }
        });

        contentPanel.add(panel, "Manage Cashiers");
    }

    private void loadCashiersData() {
        cashierModel.setRowCount(0);
        List<DatabaseHelper.User> list = DatabaseHelper.getAllUsers();
        for (DatabaseHelper.User u : list) {
            cashierModel.addRow(new Object[]{u.id, u.fullname, u.username, u.password, u.role});
        }
    }

    private void clearCashierFields() {
        selectedCashierId = -1;
        txtCashierName.setText("");
        txtCashierUsername.setText("");
        txtCashierPassword.setText("");
        cmbCashierRole.setSelectedIndex(0);
        tblCashiers.clearSelection();
    }

    // ==========================================
    // 4. SALES REPORT PANEL
    // ==========================================
    private void initReportsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIUtils.BG_DARKEST);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 0);

        JLabel lblHeader = UIUtils.createLabel("Date Range Sales Reports", UIUtils.FONT_TITLE, UIUtils.TEXT_BRIGHT);
        panel.add(lblHeader, gbc);

        // Filter Bar Panel
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 15, 0);
        RoundedPanel filterBar = new RoundedPanel(12, UIUtils.BG_MEDIUM, UIUtils.BORDER_COLOR, 1);
        filterBar.setPreferredSize(new Dimension(760, 65));
        filterBar.setLayout(null);
        panel.add(filterBar, gbc);

        JLabel lblStart = UIUtils.createLabel("Start Date (YYYY-MM-DD)", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblStart.setBounds(15, 10, 150, 15);
        filterBar.add(lblStart);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String todayStr = sdf.format(new Date());

        txtStartDate = new DarkTextField(12);
        txtStartDate.setText(todayStr);
        txtStartDate.setBounds(15, 27, 150, 28);
        filterBar.add(txtStartDate);

        JLabel lblEnd = UIUtils.createLabel("End Date (YYYY-MM-DD)", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblEnd.setBounds(185, 10, 150, 15);
        filterBar.add(lblEnd);

        txtEndDate = new DarkTextField(12);
        txtEndDate.setText(todayStr);
        txtEndDate.setBounds(185, 27, 150, 28);
        filterBar.add(txtEndDate);

        ModernButton btnFilter = new ModernButton("FILTER SALES", UIUtils.ACCENT_OLIVE, UIUtils.ACCENT_HOVER, UIUtils.ACCENT_DARK);
        btnFilter.setBounds(360, 20, 140, 35);
        filterBar.add(btnFilter);

        // Summary Label on Right of Filter
        lblTotalReportSales = UIUtils.createLabel("Total Sales: $0.00", UIUtils.FONT_HEADER, UIUtils.ACCENT_OLIVE);
        lblTotalReportSales.setBounds(530, 20, 210, 35);
        lblTotalReportSales.setHorizontalAlignment(SwingConstants.RIGHT);
        filterBar.add(lblTotalReportSales);

        // Report Table
        gbc.gridy = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 0);

        reportModel = new DefaultTableModel(new String[]{"Order ID", "Receipt No", "Subtotal", "Tax (5%)", "Total Amount", "Order Date", "Cashier"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 2 || columnIndex == 3 || columnIndex == 4) return Double.class;
                return super.getColumnClass(columnIndex);
            }
        };
        tblReports = new JTable(reportModel);
        UIUtils.styleTable(tblReports);
        JScrollPane scrollTable = new JScrollPane(tblReports);
        scrollTable.getViewport().setBackground(UIUtils.BG_MEDIUM);
        scrollTable.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER_COLOR));
        panel.add(scrollTable, gbc);

        // Listener
        btnFilter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadSalesReportData();
            }
        });

        contentPanel.add(panel, "Sales Report");
    }

    private void loadSalesReportData() {
        String start = txtStartDate.getText().trim();
        String end = txtEndDate.getText().trim();

        if (start.isEmpty() || end.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter start and end dates.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        reportModel.setRowCount(0);
        List<DatabaseHelper.Order> list = DatabaseHelper.getOrdersReport(start, end);
        double grandTotal = 0;
        for (DatabaseHelper.Order o : list) {
            reportModel.addRow(new Object[]{o.id, o.orderNo, o.subtotal, o.tax, o.totalAmount, o.orderDate, o.cashierName});
            grandTotal += o.totalAmount;
        }
        lblTotalReportSales.setText(String.format("Total Sales: $%.2f", grandTotal));
    }

    // ==========================================
    // 5. CATEGORIES PANEL (NEW)
    // ==========================================
    private void initCategoriesPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIUtils.BG_DARKEST);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 0);

        JLabel lblHeader = UIUtils.createLabel("Category Management", UIUtils.FONT_TITLE, UIUtils.TEXT_BRIGHT);
        panel.add(lblHeader, gbc);

        // Body Panel
        gbc.gridy = 1;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 0);

        JPanel bodyPanel = new JPanel(new BorderLayout(20, 0));
        bodyPanel.setOpaque(false);

        // Left Table
        categoryModel = new DefaultTableModel(new String[]{"Category Name"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblCategories = new JTable(categoryModel);
        UIUtils.styleTable(tblCategories);
        JScrollPane scrollTable = new JScrollPane(tblCategories);
        scrollTable.getViewport().setBackground(UIUtils.BG_MEDIUM);
        scrollTable.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER_COLOR));
        bodyPanel.add(scrollTable, BorderLayout.CENTER);

        // Right Form Panel
        RoundedPanel formPanel = new RoundedPanel(15, UIUtils.BG_MEDIUM, UIUtils.BORDER_COLOR, 1);
        formPanel.setPreferredSize(new Dimension(260, 540));
        formPanel.setLayout(null);
        bodyPanel.add(formPanel, BorderLayout.EAST);

        JLabel lblFormTitle = UIUtils.createLabel("CATEGORY DETAILS", UIUtils.FONT_HEADER, UIUtils.ACCENT_OLIVE);
        lblFormTitle.setBounds(20, 20, 220, 25);
        formPanel.add(lblFormTitle);

        // Fields
        JLabel lblName = UIUtils.createLabel("Category Name", UIUtils.FONT_SMALL, UIUtils.TEXT_MAIN);
        lblName.setBounds(20, 60, 220, 20);
        formPanel.add(lblName);
        txtCategoryName = new DarkTextField(20);
        txtCategoryName.setBounds(20, 80, 220, 35);
        formPanel.add(txtCategoryName);

        // Form Buttons
        ModernButton btnAdd = new ModernButton("ADD", UIUtils.ACCENT_OLIVE, UIUtils.ACCENT_HOVER, UIUtils.ACCENT_DARK);
        btnAdd.setBounds(20, 150, 105, 35);
        formPanel.add(btnAdd);

        ModernButton btnUpdate = new ModernButton("UPDATE", UIUtils.BG_LIGHT, UIUtils.BORDER_COLOR, UIUtils.ACCENT_OLIVE);
        btnUpdate.setBounds(135, 150, 105, 35);
        formPanel.add(btnUpdate);

        ModernButton btnDelete = new ModernButton("DELETE", UIUtils.COLOR_DANGER, UIUtils.COLOR_DANGER_HOVER, UIUtils.COLOR_DANGER);
        btnDelete.setBounds(20, 200, 105, 35);
        formPanel.add(btnDelete);

        ModernButton btnClear = new ModernButton("CLEAR", UIUtils.BG_LIGHT, UIUtils.BORDER_COLOR, UIUtils.ACCENT_OLIVE);
        btnClear.setBounds(135, 200, 105, 35);
        formPanel.add(btnClear);

        panel.add(bodyPanel, gbc);

        // Listeners
        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = txtCategoryName.getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please enter a category name.", "Input Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (DatabaseHelper.addCategory(name)) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Category added successfully!");
                    loadCategoriesData();
                    clearCategoryFields();
                } else {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Could not add category. It might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnUpdate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedCategoryName == null) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please select a category from the table first.", "Selection Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String name = txtCategoryName.getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please enter a category name.", "Input Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (DatabaseHelper.updateCategory(selectedCategoryName, name)) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Category updated successfully!");
                    loadCategoriesData();
                    clearCategoryFields();
                } else {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Could not update category.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedCategoryName == null) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please select a category from the table first.", "Selection Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this, 
                        "Deleting this category will set all products in it to 'Uncategorized'. Are you sure?", 
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (DatabaseHelper.deleteCategory(selectedCategoryName)) {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Category deleted successfully!");
                        loadCategoriesData();
                        clearCategoryFields();
                    } else {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Could not delete category.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        btnClear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearCategoryFields();
            }
        });

        // Table Selection
        tblCategories.getSelectionModel().addListSelectionListener(e -> {
            int row = tblCategories.getSelectedRow();
            if (row >= 0) {
                selectedCategoryName = (String) tblCategories.getValueAt(row, 0);
                txtCategoryName.setText(selectedCategoryName);
            }
        });

        contentPanel.add(panel, "Manage Categories");
    }

    private void loadCategoriesData() {
        categoryModel.setRowCount(0);
        List<String> list = DatabaseHelper.getAllCategories();
        for (String cat : list) {
            categoryModel.addRow(new Object[]{cat});
        }
    }

    private void clearCategoryFields() {
        selectedCategoryName = null;
        txtCategoryName.setText("");
        tblCategories.clearSelection();
    }

    private void refreshProductCategoriesDropdown() {
        cmbProdCategory.removeAllItems();
        List<String> list = DatabaseHelper.getAllCategories();
        for (String cat : list) {
            cmbProdCategory.addItem(cat);
        }
    }

    // Custom Bar Chart Panel
    private static class SalesChartPanel extends JPanel {
        private java.util.Map<String, Double> data = new java.util.LinkedHashMap<>();

        public SalesChartPanel() {
            setBackground(UIUtils.BG_MEDIUM);
        }

        public void setData(java.util.Map<String, Double> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int paddingLeft = 60;
            int paddingBottom = 40;
            int paddingTop = 30;
            int paddingRight = 20;

            int w = getWidth();
            int h = getHeight();

            int chartW = w - paddingLeft - paddingRight;
            int chartH = h - paddingTop - paddingBottom;

            // Draw border
            g2.setColor(UIUtils.BORDER_COLOR);
            g2.drawRect(paddingLeft, paddingTop, chartW, chartH);

            // Find max value
            double maxVal = 0.0;
            for (double val : data.values()) {
                if (val > maxVal) maxVal = val;
            }
            if (maxVal == 0.0) maxVal = 10.0;

            // Round to a clean upper limit
            maxVal = Math.ceil(maxVal / 10.0) * 10.0;
            if (maxVal == 0) maxVal = 10.0;

            // Draw Y-axis divisions
            int divisions = 4;
            g2.setFont(UIUtils.FONT_SMALL);
            for (int i = 0; i <= divisions; i++) {
                double ratio = (double) i / divisions;
                int y = h - paddingBottom - (int) (chartH * ratio);
                
                if (i > 0 && i < divisions) {
                    g2.setColor(new Color(62, 68, 82, 70));
                    g2.drawLine(paddingLeft, y, w - paddingRight, y);
                }
                
                g2.setColor(UIUtils.TEXT_MAIN);
                double gridVal = maxVal * ratio;
                String label = String.format("$%.0f", gridVal);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, paddingLeft - fm.stringWidth(label) - 8, y + fm.getAscent() / 2 - 2);
            }

            // Draw Bars
            if (data.isEmpty()) return;
            int numBars = data.size();
            int barWidth = (chartW / numBars) - 24;
            if (barWidth < 10) barWidth = 10;

            int i = 0;
            for (java.util.Map.Entry<String, Double> entry : data.entrySet()) {
                String dateStr = entry.getKey();
                double val = entry.getValue();

                String label = dateStr;
                if (dateStr.length() == 10) {
                    label = dateStr.substring(5); // get MM-dd
                }

                int barX = paddingLeft + (chartW / numBars) * i + (chartW / numBars - barWidth) / 2;
                int barHeight = (int) (chartH * (val / maxVal));
                int barY = h - paddingBottom - barHeight;

                // Draw bar using gradient
                if (barHeight > 0) {
                    GradientPaint gp = new GradientPaint(barX, barY, UIUtils.ACCENT_HOVER, barX, h - paddingBottom, UIUtils.ACCENT_DARK);
                    g2.setPaint(gp);
                    g2.fillRoundRect(barX, barY, barWidth, barHeight, 8, 8);
                    
                    // Flatten bottom corners
                    if (barHeight > 4) {
                        g2.fillRect(barX, h - paddingBottom - 4, barWidth, 4);
                    }

                    g2.setColor(UIUtils.ACCENT_OLIVE);
                    g2.drawRoundRect(barX, barY, barWidth, barHeight, 8, 8);
                }

                // Draw value on top of bar
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                String valText = String.format("$%.2f", val);
                FontMetrics fmVal = g2.getFontMetrics();
                int valX = barX + (barWidth - fmVal.stringWidth(valText)) / 2;
                int valY = barY - 5;
                if (valY < paddingTop + 15) valY = barY + 15;
                g2.drawString(valText, valX, valY);

                // Draw date
                g2.setColor(UIUtils.TEXT_MAIN);
                g2.setFont(UIUtils.FONT_SMALL);
                FontMetrics fmLbl = g2.getFontMetrics();
                int lblX = barX + (barWidth - fmLbl.stringWidth(label)) / 2;
                int lblY = h - paddingBottom + fmLbl.getAscent() + 8;
                g2.drawString(label, lblX, lblY);

                i++;
            }
            g2.dispose();
        }
    }
}
