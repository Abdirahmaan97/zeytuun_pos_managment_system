package com.zeytuun;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import com.zeytuun.UIUtils.ModernButton;
import com.zeytuun.UIUtils.RoundedPanel;

public class CashierTerminal extends JFrame {
    private String cashierUsername;
    private List<CartItem> cart = new ArrayList<>();
    
    // UI Components
    private JPanel gridPanel;
    private JTable tblCart;
    private DefaultTableModel cartModel;
    private JLabel lblSubtotal;
    private JLabel lblTax;
    private JLabel lblTotal;
    
    // Category selection
    private String currentCategory = "ALL";

    private static class CartItem {
        DatabaseHelper.Product product;
        int qty;

        CartItem(DatabaseHelper.Product product, int qty) {
            this.product = product;
            this.qty = qty;
        }

        double getTotal() {
            return product.price * qty;
        }
    }

    public CashierTerminal(String username) {
        this.cashierUsername = username;
        setTitle("Zeytuun POS - Cashier Terminal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(950, 650));

        // Root Pane
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(UIUtils.BG_DARKEST);
        add(rootPanel);

        // --- TOP BAR ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UIUtils.BG_DARKEST);
        topBar.setPreferredSize(new Dimension(1100, 60));
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIUtils.BORDER_COLOR));
        rootPanel.add(topBar, BorderLayout.NORTH);

        JLabel lblBrand = UIUtils.createLabel("  ZEYTUUN RESTAURANT POS", new Font("Segoe UI", Font.BOLD, 18), UIUtils.ACCENT_OLIVE);
        topBar.add(lblBrand, BorderLayout.WEST);

        // Cashier Profile and Logout
        JPanel profilePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        profilePanel.setOpaque(false);
        JLabel lblCashier = UIUtils.createLabel("Cashier: " + cashierUsername, UIUtils.FONT_BODY, UIUtils.TEXT_BRIGHT);
        profilePanel.add(lblCashier);

        ModernButton btnLogout = new ModernButton("LOGOUT", UIUtils.COLOR_DANGER, UIUtils.COLOR_DANGER_HOVER, UIUtils.COLOR_DANGER);
        btnLogout.setPreferredSize(new Dimension(90, 32));
        btnLogout.setCornerRadius(6);
        btnLogout.setFont(UIUtils.FONT_SMALL);
        profilePanel.add(btnLogout);
        topBar.add(profilePanel, BorderLayout.EAST);

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginUI().setVisible(true);
        });

        // --- SPLIT PANE WORKSPACE ---
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(650);
        splitPane.setDividerSize(6);
        splitPane.setBorder(null);
        splitPane.setBackground(UIUtils.BG_DARKEST);
        rootPanel.add(splitPane, BorderLayout.CENTER);

        // --- LEFT PANEL: MENU CAT & GRID ---
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(UIUtils.BG_DARKEST);
        splitPane.setLeftComponent(leftPanel);

        // Category Filter Panel
        JPanel catPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        catPanel.setBackground(UIUtils.BG_DARKEST);
        leftPanel.add(catPanel, BorderLayout.NORTH);

        List<String> catList = new ArrayList<>();
        catList.add("ALL");
        catList.addAll(DatabaseHelper.getAllCategories());

        List<ModernButton> catButtons = new ArrayList<>();
        for (String cat : catList) {
            ModernButton btn = new ModernButton(cat.toUpperCase(), UIUtils.BG_MEDIUM, UIUtils.BG_LIGHT, UIUtils.ACCENT_DARK);
            btn.setPreferredSize(new Dimension(110, 36));
            btn.setCornerRadius(8);
            btn.setFont(UIUtils.FONT_SMALL);
            catPanel.add(btn);
            catButtons.add(btn);

            btn.addActionListener(e -> {
                currentCategory = cat;
                loadProductsMenu();
                for (ModernButton b : catButtons) {
                    if (b.getText().equalsIgnoreCase(cat)) {
                        b.setForeground(UIUtils.ACCENT_OLIVE);
                    } else {
                        b.setForeground(Color.WHITE);
                    }
                }
            });
        }
        if (!catButtons.isEmpty()) {
            catButtons.get(0).setForeground(UIUtils.ACCENT_OLIVE);
        }

        // Grid Scroll Pane
        gridPanel = new JPanel();
        gridPanel.setBackground(UIUtils.BG_DARKEST);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setBackground(UIUtils.BG_DARKEST);
        gridWrapper.add(gridPanel, BorderLayout.NORTH);

        JScrollPane scrollGrid = new JScrollPane(gridWrapper);
        scrollGrid.setBorder(null);
        scrollGrid.getVerticalScrollBar().setUnitIncrement(16);
        leftPanel.add(scrollGrid, BorderLayout.CENTER);

        // --- RIGHT PANEL: CART & CHECKOUT ---
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(UIUtils.BG_MEDIUM);
        rightPanel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, UIUtils.BORDER_COLOR));
        splitPane.setRightComponent(rightPanel);

        // Cart Title
        JPanel cartHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        cartHeader.setBackground(UIUtils.BG_MEDIUM);
        JLabel lblCartTitle = UIUtils.createLabel("CURRENT ORDER CART", UIUtils.FONT_HEADER, UIUtils.TEXT_BRIGHT);
        cartHeader.add(lblCartTitle);
        rightPanel.add(cartHeader, BorderLayout.NORTH);

        // Cart Table
        cartModel = new DefaultTableModel(new String[]{"Item Name", "Price", "Qty", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 1 || columnIndex == 3) return Double.class;
                if (columnIndex == 2) return Integer.class;
                return super.getColumnClass(columnIndex);
            }
        };
        tblCart = new JTable(cartModel);
        UIUtils.styleTable(tblCart);
        JScrollPane scrollCart = new JScrollPane(tblCart);
        scrollCart.getViewport().setBackground(UIUtils.BG_MEDIUM);
        scrollCart.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, UIUtils.BORDER_COLOR));
        rightPanel.add(scrollCart, BorderLayout.CENTER);

        // Cart Action Controls & Calculations Panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(UIUtils.BG_MEDIUM);
        bottomPanel.setPreferredSize(new Dimension(400, 240));
        bottomPanel.setLayout(null);
        rightPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Action Buttons: Increase, Decrease, Remove
        ModernButton btnPlus = new ModernButton("+", UIUtils.BG_LIGHT, UIUtils.BORDER_COLOR, UIUtils.ACCENT_OLIVE);
        btnPlus.setBounds(20, 15, 55, 32);
        btnPlus.setCornerRadius(6);
        btnPlus.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bottomPanel.add(btnPlus);

        ModernButton btnMinus = new ModernButton("-", UIUtils.BG_LIGHT, UIUtils.BORDER_COLOR, UIUtils.ACCENT_OLIVE);
        btnMinus.setBounds(85, 15, 55, 32);
        btnMinus.setCornerRadius(6);
        btnMinus.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bottomPanel.add(btnMinus);

        ModernButton btnRemove = new ModernButton("REMOVE", UIUtils.COLOR_DANGER, UIUtils.COLOR_DANGER_HOVER, UIUtils.COLOR_DANGER);
        btnRemove.setBounds(150, 15, 90, 32);
        btnRemove.setCornerRadius(6);
        btnRemove.setFont(UIUtils.FONT_SMALL);
        bottomPanel.add(btnRemove);

        // Calculations Labels
        JLabel lblSub = UIUtils.createLabel("Subtotal:", UIUtils.FONT_BODY, UIUtils.TEXT_MAIN);
        lblSub.setBounds(20, 65, 120, 20);
        bottomPanel.add(lblSub);
        lblSubtotal = UIUtils.createLabel("$0.00", UIUtils.FONT_HEADER, UIUtils.TEXT_BRIGHT);
        lblSubtotal.setBounds(220, 65, 160, 20);
        lblSubtotal.setHorizontalAlignment(SwingConstants.RIGHT);
        bottomPanel.add(lblSubtotal);

        JLabel lblTx = UIUtils.createLabel("Tax (5.0%):", UIUtils.FONT_BODY, UIUtils.TEXT_MAIN);
        lblTx.setBounds(20, 95, 120, 20);
        bottomPanel.add(lblTx);
        lblTax = UIUtils.createLabel("$0.00", UIUtils.FONT_HEADER, UIUtils.TEXT_BRIGHT);
        lblTax.setBounds(220, 95, 160, 20);
        lblTax.setHorizontalAlignment(SwingConstants.RIGHT);
        bottomPanel.add(lblTax);

        JLabel lblTot = UIUtils.createLabel("Grand Total:", UIUtils.FONT_HEADER, UIUtils.ACCENT_OLIVE);
        lblTot.setBounds(20, 130, 120, 25);
        bottomPanel.add(lblTot);
        lblTotal = UIUtils.createLabel("$0.00", new Font("Segoe UI", Font.BOLD, 22), UIUtils.ACCENT_OLIVE);
        lblTotal.setBounds(180, 130, 200, 25);
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        bottomPanel.add(lblTotal);

        // Checkout Button
        ModernButton btnCheckout = new ModernButton("PAY & PRINT RECEIPT", UIUtils.ACCENT_OLIVE, UIUtils.ACCENT_HOVER, UIUtils.ACCENT_DARK);
        btnCheckout.setBounds(20, 175, 230, 45);
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        bottomPanel.add(btnCheckout);

        ModernButton btnClear = new ModernButton("CLEAR ALL", UIUtils.BG_LIGHT, UIUtils.BORDER_COLOR, UIUtils.COLOR_DANGER);
        btnClear.setBounds(260, 175, 120, 45);
        btnClear.setFont(new Font("Segoe UI", Font.BOLD, 12));
        bottomPanel.add(btnClear);

        // Action Listeners for Cart controls
        btnPlus.addActionListener(e -> {
            int selected = tblCart.getSelectedRow();
            if (selected >= 0) {
                cart.get(selected).qty += 1;
                updateCartUI();
                tblCart.setRowSelectionInterval(selected, selected);
            }
        });

        btnMinus.addActionListener(e -> {
            int selected = tblCart.getSelectedRow();
            if (selected >= 0) {
                CartItem item = cart.get(selected);
                if (item.qty > 1) {
                    item.qty -= 1;
                } else {
                    cart.remove(selected);
                }
                updateCartUI();
                if (cart.size() > 0) {
                    int nextSelect = Math.min(selected, cart.size() - 1);
                    tblCart.setRowSelectionInterval(nextSelect, nextSelect);
                }
            }
        });

        btnRemove.addActionListener(e -> {
            int selected = tblCart.getSelectedRow();
            if (selected >= 0) {
                cart.remove(selected);
                updateCartUI();
            }
        });

        btnClear.addActionListener(e -> {
            cart.clear();
            updateCartUI();
        });

        btnCheckout.addActionListener(e -> handleCheckout());

        // Initialize food list
        loadProductsMenu();
    }

    private void loadProductsMenu() {
        gridPanel.removeAll();
        List<DatabaseHelper.Product> list = DatabaseHelper.getAllProducts();
        
        int count = 0;
        for (DatabaseHelper.Product p : list) {
            if ("ALL".equalsIgnoreCase(currentCategory) || p.category.equalsIgnoreCase(currentCategory)) {
                JPanel card = createProductCard(p);
                gridPanel.add(card);
                count++;
            }
        }

        int cols = 3;
        int rows = (int) Math.ceil((double) count / cols);
        if (rows == 0) rows = 1;
        gridPanel.setLayout(new GridLayout(rows, cols, 15, 15));
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JPanel createProductCard(DatabaseHelper.Product product) {
        RoundedPanel card = new RoundedPanel(12, UIUtils.BG_MEDIUM, UIUtils.BORDER_COLOR, 1);
        card.setPreferredSize(new Dimension(185, 220));
        card.setLayout(null);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Thumbnail Image Label
        JLabel lblImg = new JLabel("", SwingConstants.CENTER);
        lblImg.setBounds(15, 15, 155, 120);
        lblImg.setOpaque(true);
        lblImg.setBackground(UIUtils.BG_DARKEST);
        
        if (product.imagePath != null && !product.imagePath.isEmpty()) {
            File imgFile = new File(product.imagePath);
            if (imgFile.exists()) {
                ImageIcon icon = new ImageIcon(product.imagePath);
                Image imgScaled = icon.getImage().getScaledInstance(155, 120, Image.SCALE_SMOOTH);
                lblImg.setIcon(new ImageIcon(imgScaled));
            } else {
                lblImg.setText("No Image");
                lblImg.setForeground(UIUtils.TEXT_DIM);
            }
        } else {
            lblImg.setText("No Image");
            lblImg.setForeground(UIUtils.TEXT_DIM);
        }
        card.add(lblImg);

        // Product Details
        JLabel lblName = UIUtils.createLabel(product.name, UIUtils.FONT_SMALL, UIUtils.TEXT_BRIGHT);
        lblName.setBounds(15, 145, 155, 20);
        lblName.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(lblName);

        JLabel lblPrice = UIUtils.createLabel(String.format("$%.2f", product.price), UIUtils.FONT_BODY, UIUtils.ACCENT_OLIVE);
        lblPrice.setBounds(15, 170, 155, 20);
        lblPrice.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(lblPrice);
        
        JLabel lblCat = UIUtils.createLabel(product.category.toUpperCase(), new Font("Segoe UI", Font.BOLD, 9), UIUtils.TEXT_DIM);
        lblCat.setBounds(15, 192, 155, 15);
        lblCat.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(lblCat);

        // Click Action: Add product to cart
        card.addMouseListener(new MouseAdapter() {
            private boolean isOver = false;

            @Override
            public void mouseEntered(MouseEvent e) {
                isOver = true;
                card.setBackground(UIUtils.BG_LIGHT);
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isOver = false;
                card.setBackground(UIUtils.BG_MEDIUM);
                card.repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                addToCart(product);
            }
        });

        return card;
    }

    private void addToCart(DatabaseHelper.Product product) {
        for (CartItem item : cart) {
            if (item.product.id == product.id) {
                item.qty += 1;
                updateCartUI();
                return;
            }
        }
        cart.add(new CartItem(product, 1));
        updateCartUI();
    }

    private void updateCartUI() {
        cartModel.setRowCount(0);
        double subtotal = 0.0;
        for (CartItem item : cart) {
            double total = item.getTotal();
            cartModel.addRow(new Object[]{item.product.name, item.product.price, item.qty, total});
            subtotal += total;
        }

        double tax = subtotal * 0.05;
        double grandTotal = subtotal + tax;

        lblSubtotal.setText(String.format("$%.2f", subtotal));
        lblTax.setText(String.format("$%.2f", tax));
        lblTotal.setText(String.format("$%.2f", grandTotal));
    }

    private void handleCheckout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Order cart is empty!", "Checkout Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double subtotal = 0.0;
        for (CartItem item : cart) {
            subtotal += item.getTotal();
        }
        double tax = subtotal * 0.05;
        double grandTotal = subtotal + tax;
        
        long timestamp = System.currentTimeMillis();
        String orderNo = "ZEY-" + timestamp;

        // Insert into Database
        int orderId = DatabaseHelper.createOrder(orderNo, subtotal, tax, grandTotal, cashierUsername);
        if (orderId == -1) {
            JOptionPane.showMessageDialog(this, "Error logging order to database.", "Checkout Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean itemsLogged = true;
        for (CartItem item : cart) {
            if (!DatabaseHelper.addOrderItem(orderId, item.product.name, item.qty, item.product.price, item.getTotal())) {
                itemsLogged = false;
            }
        }

        if (!itemsLogged) {
            JOptionPane.showMessageDialog(this, "Some order items failed to log, but order header was saved.", "Warning", JOptionPane.WARNING_MESSAGE);
        }

        // Show Receipt Popup Dialog
        showReceiptDialog(orderNo, subtotal, tax, grandTotal);

        // Reset Cart
        cart.clear();
        updateCartUI();
    }

    private void showReceiptDialog(String orderNo, double subtotal, double tax, double grandTotal) {
        JDialog dialog = new JDialog(this, "Order Receipt", true);
        dialog.setSize(380, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        // Receipt Content Generator
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dateStr = sdf.format(new Date());

        sb.append("========================================\n");
        sb.append("          ZEYTUUN RESTAURANT            \n");
        sb.append("          Point of Sale System          \n");
        sb.append("========================================\n");
        sb.append("Date/Time : ").append(dateStr).append("\n");
        sb.append("Receipt No: ").append(orderNo).append("\n");
        sb.append("Cashier   : ").append(cashierUsername).append("\n");
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-18s %3s   %-8s %8s\n", "Item Name", "Qty", "Price", "Total"));
        sb.append("----------------------------------------\n");
        for (CartItem item : cart) {
            String name = item.product.name;
            if (name.length() > 17) name = name.substring(0, 15) + "..";
            sb.append(String.format("%-18s %3d  $%7.2f $%7.2f\n", 
                    name, item.qty, item.product.price, item.getTotal()));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-25s $%12.2f\n", "Subtotal:", subtotal));
        sb.append(String.format("%-25s $%12.2f\n", "Tax (5.0%):", tax));
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-25s $%12.2f\n", "GRAND TOTAL:", grandTotal));
        sb.append("========================================\n");
        sb.append("         Thank you for dining!          \n");
        sb.append("          Please visit again!           \n");
        sb.append("========================================\n");

        JTextArea txtReceipt = new JTextArea();
        txtReceipt.setEditable(false);
        txtReceipt.setFont(new Font("Courier New", Font.PLAIN, 12));
        txtReceipt.setText(sb.toString());
        txtReceipt.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scroll = new JScrollPane(txtReceipt);
        scroll.setBorder(null);
        dialog.add(scroll, BorderLayout.CENTER);

        // Control Panel
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        controls.setBackground(Color.WHITE);
        dialog.add(controls, BorderLayout.SOUTH);

        ModernButton btnPrint = new ModernButton("PRINT", UIUtils.ACCENT_OLIVE, UIUtils.ACCENT_HOVER, UIUtils.ACCENT_DARK);
        btnPrint.setPreferredSize(new Dimension(90, 35));
        btnPrint.setCornerRadius(6);
        controls.add(btnPrint);

        ModernButton btnClose = new ModernButton("CLOSE", UIUtils.BG_LIGHT, UIUtils.BORDER_COLOR, UIUtils.ACCENT_OLIVE);
        btnClose.setPreferredSize(new Dimension(90, 35));
        btnClose.setCornerRadius(6);
        controls.add(btnClose);

        btnClose.addActionListener(e -> dialog.dispose());
        
        btnPrint.addActionListener(e -> {
            try {
                txtReceipt.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Printing failed: " + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }
}
