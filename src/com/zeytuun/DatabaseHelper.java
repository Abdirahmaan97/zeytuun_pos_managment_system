package com.zeytuun;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class DatabaseHelper {
    private static final String DB_URL_RAW = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/zeytuun_pos?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = "";

    // Models
    public static class User {
        public int id;
        public String fullname;
        public String username;
        public String password;
        public String role;

        public User(int id, String fullname, String username, String password, String role) {
            this.id = id;
            this.fullname = fullname;
            this.username = username;
            this.password = password;
            this.role = role;
        }
    }

    public static class Product {
        public int id;
        public String name;
        public double price;
        public String category;
        public String imagePath;

        public Product(int id, String name, double price, String category, String imagePath) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.category = category;
            this.imagePath = imagePath;
        }
    }

    public static class Order {
        public int id;
        public String orderNo;
        public double subtotal;
        public double tax;
        public double totalAmount;
        public String orderDate;
        public String cashierName;

        public Order(int id, String orderNo, double subtotal, double tax, double totalAmount, String orderDate, String cashierName) {
            this.id = id;
            this.orderNo = orderNo;
            this.subtotal = subtotal;
            this.tax = tax;
            this.totalAmount = totalAmount;
            this.orderDate = orderDate;
            this.cashierName = cashierName;
        }
    }

    // Connect to MySQL server (without database specified)
    public static Connection getRawConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            try {
                Class.forName("com.mysql.jdbc.Driver");
            } catch (ClassNotFoundException ex) {
                System.err.println("JDBC Driver not found!");
            }
        }
        return DriverManager.getConnection(DB_URL_RAW, USER, PASS);
    }

    // Connect to specific zeytuun_pos database
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            try {
                Class.forName("com.mysql.jdbc.Driver");
            } catch (ClassNotFoundException ex) {
                System.err.println("JDBC Driver not found!");
            }
        }
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    // Initialize Database and Tables
    public static void initializeDatabase() {
        try (Connection conn = getRawConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS zeytuun_pos");
            System.out.println("Database zeytuun_pos created or verified.");
            
        } catch (SQLException e) {
            System.err.println("Error creating database: " + e.getMessage());
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create Categories Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS categories ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "name VARCHAR(255) NOT NULL UNIQUE"
                    + ")");

            // Create Users Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "fullname VARCHAR(255) NOT NULL,"
                    + "username VARCHAR(255) NOT NULL UNIQUE,"
                    + "password VARCHAR(255) NOT NULL,"
                    + "role VARCHAR(50) NOT NULL"
                    + ")");

            // Create Products Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS products ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "name VARCHAR(255) NOT NULL,"
                    + "price DOUBLE NOT NULL,"
                    + "category VARCHAR(100) NOT NULL,"
                    + "image_path VARCHAR(255)"
                    + ")");

            // Create Orders Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS orders ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "order_no VARCHAR(100) NOT NULL UNIQUE,"
                    + "subtotal DOUBLE NOT NULL,"
                    + "tax DOUBLE NOT NULL,"
                    + "total_amount DOUBLE NOT NULL,"
                    + "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "cashier_name VARCHAR(255) NOT NULL"
                    + ")");

            // Create Order Items Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS order_items ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "order_id INT NOT NULL,"
                    + "product_name VARCHAR(255) NOT NULL,"
                    + "qty INT NOT NULL,"
                    + "price DOUBLE NOT NULL,"
                    + "subtotal DOUBLE NOT NULL"
                    + ")");

            System.out.println("Tables verified and initialized successfully.");
            
            // Seed Default Data
            seedDefaultData(conn);
            
        } catch (SQLException e) {
            System.err.println("Error initializing tables: " + e.getMessage());
        }
    }

    private static void seedDefaultData(Connection conn) throws SQLException {
        // Seed Categories
        String checkCatsSql = "SELECT COUNT(*) FROM categories";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkCatsSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertCat = "INSERT INTO categories (name) VALUES (?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertCat)) {
                    String[] defaultCats = {"Mains", "Grills", "Appetizers", "Drinks"};
                    for (String cat : defaultCats) {
                        pstmt.setString(1, cat);
                        pstmt.executeUpdate();
                    }
                    System.out.println("Default categories seeded.");
                }
            }
        }

        // Seed Users
        String checkUsersSql = "SELECT COUNT(*) FROM users";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkUsersSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertUser = "INSERT INTO users (fullname, username, password, role) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertUser)) {
                    // Admin
                    pstmt.setString(1, "System Administrator");
                    pstmt.setString(2, "admin");
                    pstmt.setString(3, "123");
                    pstmt.setString(4, "admin");
                    pstmt.executeUpdate();
                    
                    // Cashier
                    pstmt.setString(1, "Default Cashier");
                    pstmt.setString(2, "cashier1");
                    pstmt.setString(3, "123");
                    pstmt.setString(4, "cashier");
                    pstmt.executeUpdate();
                    
                    System.out.println("Default users seeded.");
                }
            }
        }

        // Seed Products
        String checkProductsSql = "SELECT COUNT(*) FROM products";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkProductsSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                // Ensure images folder exists
                File imgDir = new File("images");
                if (!imgDir.exists()) {
                    imgDir.mkdirs();
                }

                // Generate Placeholder Images
                generateMockImage("images/mandi.png", "Mandi Rice", new Color(176, 115, 37));
                generateMockImage("images/shish_tawook.png", "Shish Tawook", new Color(186, 75, 45));
                generateMockImage("images/hummus.png", "Hummus", new Color(210, 190, 150));
                generateMockImage("images/lemonade.png", "Mint Lemonade", new Color(130, 175, 80));

                String insertProduct = "INSERT INTO products (name, price, category, image_path) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertProduct)) {
                    // Item 1
                    pstmt.setString(1, "Zeytuun Special Mandi");
                    pstmt.setDouble(2, 18.50);
                    pstmt.setString(3, "Mains");
                    pstmt.setString(4, "images/mandi.png");
                    pstmt.executeUpdate();

                    // Item 2
                    pstmt.setString(1, "Shish Tawook Grills");
                    pstmt.setDouble(2, 14.00);
                    pstmt.setString(3, "Grills");
                    pstmt.setString(4, "images/shish_tawook.png");
                    pstmt.executeUpdate();

                    // Item 3
                    pstmt.setString(1, "Creamy Hummus Dip");
                    pstmt.setDouble(2, 7.50);
                    pstmt.setString(3, "Appetizers");
                    pstmt.setString(4, "images/hummus.png");
                    pstmt.executeUpdate();

                    // Item 4
                    pstmt.setString(1, "Fresh Mint Lemonade");
                    pstmt.setDouble(2, 4.50);
                    pstmt.setString(3, "Drinks");
                    pstmt.setString(4, "images/lemonade.png");
                    pstmt.executeUpdate();

                    System.out.println("Default products seeded.");
                }
            }
        }
    }

    private static void generateMockImage(String path, String label, Color bgColor) {
        File file = new File(path);
        if (file.exists()) return;
        try {
            BufferedImage img = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw background
            g.setColor(bgColor);
            g.fillRoundRect(0, 0, 200, 200, 30, 30);
            
            // Draw border
            g.setColor(new Color(255, 255, 255, 70));
            g.setStroke(new BasicStroke(4));
            g.drawRoundRect(4, 4, 192, 192, 26, 26);
            
            // Draw visual abstract representation
            g.setColor(new Color(255, 255, 255, 30));
            g.fillOval(50, 50, 100, 100);
            
            // Draw text label
            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.BOLD, 20));
            FontMetrics fm = g.getFontMetrics();
            int x = (200 - fm.stringWidth(label)) / 2;
            int y = 110;
            g.drawString(label, x, y);
            
            g.dispose();
            ImageIO.write(img, "png", file);
            System.out.println("Generated mock image: " + path);
        } catch (Exception e) {
            System.err.println("Failed to generate mock image " + path + ": " + e.getMessage());
        }
    }

    // User Operations
    public static boolean validateUser(String username, String password, String[] roleOut) {
        String sql = "SELECT role FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    roleOut[0] = rs.getString("role");
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Login validation error: " + e.getMessage());
        }
        return false;
    }

    public static List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id DESC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id"),
                        rs.getString("fullname"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching users: " + e.getMessage());
        }
        return list;
    }

    public static boolean addUser(String fullname, String username, String password, String role) {
        String sql = "INSERT INTO users (fullname, username, password, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, fullname);
            pstmt.setString(2, username);
            pstmt.setString(3, password);
            pstmt.setString(4, role);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding user: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateUser(int id, String fullname, String username, String password, String role) {
        String sql = "UPDATE users SET fullname = ?, username = ?, password = ?, role = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, fullname);
            pstmt.setString(2, username);
            pstmt.setString(3, password);
            pstmt.setString(4, role);
            pstmt.setInt(5, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
            return false;
        }
    }

    // Product Operations
    public static List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY id DESC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getString("category"),
                        rs.getString("image_path")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching products: " + e.getMessage());
        }
        return list;
    }

    public static boolean addProduct(String name, double price, String category, String imagePath) {
        String sql = "INSERT INTO products (name, price, category, image_path) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setDouble(2, price);
            pstmt.setString(3, category);
            pstmt.setString(4, imagePath);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding product: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateProduct(int id, String name, double price, String category, String imagePath) {
        String sql = "UPDATE products SET name = ?, price = ?, category = ?, image_path = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setDouble(2, price);
            pstmt.setString(3, category);
            pstmt.setString(4, imagePath);
            pstmt.setInt(5, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating product: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting product: " + e.getMessage());
            return false;
        }
    }

    // Order Operations
    public static int createOrder(String orderNo, double subtotal, double tax, double totalAmount, String cashierName) {
        String sql = "INSERT INTO orders (order_no, subtotal, tax, total_amount, cashier_name) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, orderNo);
            pstmt.setDouble(2, subtotal);
            pstmt.setDouble(3, tax);
            pstmt.setDouble(4, totalAmount);
            pstmt.setString(5, cashierName);
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating order: " + e.getMessage());
        }
        return -1;
    }

    public static boolean addOrderItem(int orderId, String productName, int qty, double price, double subtotal) {
        String sql = "INSERT INTO order_items (order_id, product_name, qty, price, subtotal) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            pstmt.setString(2, productName);
            pstmt.setInt(3, qty);
            pstmt.setDouble(4, price);
            pstmt.setDouble(5, subtotal);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding order item: " + e.getMessage());
            return false;
        }
    }

    public static List<Order> getOrdersReport(String startDate, String endDate) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE DATE(order_date) BETWEEN ? AND ? ORDER BY order_date DESC";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, startDate);
            pstmt.setString(2, endDate);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Order(
                            rs.getInt("id"),
                            rs.getString("order_no"),
                            rs.getDouble("subtotal"),
                            rs.getDouble("tax"),
                            rs.getDouble("total_amount"),
                            rs.getString("order_date"),
                            rs.getString("cashier_name")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error generating sales report: " + e.getMessage());
        }
        return list;
    }

    // Dashboard Statistics
    public static double getTodaySales() {
        String sql = "SELECT SUM(total_amount) FROM orders WHERE DATE(order_date) = CURDATE()";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching today sales: " + e.getMessage());
        }
        return 0.0;
    }

    public static int getTodayOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE DATE(order_date) = CURDATE()";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching today orders count: " + e.getMessage());
        }
        return 0;
    }

    public static int getProductsCount() {
        String sql = "SELECT COUNT(*) FROM products";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching products count: " + e.getMessage());
        }
        return 0;
    }

    // Category Operations
    public static List<String> getAllCategories() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT name FROM categories ORDER BY name ASC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching categories: " + e.getMessage());
        }
        return list;
    }

    public static boolean addCategory(String name) {
        String sql = "INSERT INTO categories (name) VALUES (?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding category: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateCategory(String oldName, String newName) {
        String sqlUpdateCat = "UPDATE categories SET name = ? WHERE name = ?";
        String sqlUpdateProd = "UPDATE products SET category = ? WHERE category = ?";
        
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            
            try (PreparedStatement pstmtCat = conn.prepareStatement(sqlUpdateCat);
                 PreparedStatement pstmtProd = conn.prepareStatement(sqlUpdateProd)) {
                
                pstmtCat.setString(1, newName);
                pstmtCat.setString(2, oldName);
                pstmtCat.executeUpdate();
                
                pstmtProd.setString(1, newName);
                pstmtProd.setString(2, oldName);
                pstmtProd.executeUpdate();
                
                conn.commit();
                return true;
            } catch (SQLException e) {
                if (conn != null) conn.rollback();
                throw e;
            } finally {
                if (conn != null) conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error updating category: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteCategory(String name) {
        String sqlDeleteCat = "DELETE FROM categories WHERE name = ?";
        String sqlUpdateProd = "UPDATE products SET category = 'Uncategorized' WHERE category = ?";
        
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            
            try (PreparedStatement pstmtCat = conn.prepareStatement(sqlDeleteCat);
                 PreparedStatement pstmtProd = conn.prepareStatement(sqlUpdateProd)) {
                
                // First ensure "Uncategorized" exists as a category
                addCategory("Uncategorized"); // ignore duplicate keys
                
                pstmtCat.setString(1, name);
                pstmtCat.executeUpdate();
                
                pstmtProd.setString(1, name);
                pstmtProd.executeUpdate();
                conn.commit();
                return true;
            } catch (SQLException e) {
                if (conn != null) conn.rollback();
                throw e;
            } finally {
                if (conn != null) conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting category: " + e.getMessage());
            return false;
        }
    }

    public static java.util.Map<String, Double> getLast7DaysSales() {
        java.util.Map<String, Double> map = new java.util.LinkedHashMap<>();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        for (int i = 6; i >= 0; i--) {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.add(java.util.Calendar.DATE, -i);
            map.put(sdf.format(cal.getTime()), 0.0);
        }

        String sql = "SELECT DATE(order_date) as d, SUM(total_amount) as s "
                   + "FROM orders "
                   + "WHERE order_date >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) "
                   + "GROUP BY DATE(order_date)";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String dateStr = rs.getString("d");
                // MySQL DATE format can match yyyy-MM-dd
                map.put(dateStr, rs.getDouble("s"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching last 7 days sales: " + e.getMessage());
        }
        return map;
    }
}
