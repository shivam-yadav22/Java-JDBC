import java.sql.*;
import java.util.Scanner;

public class ECommerceApp {

    private static final String URL = "jdbc:mysql://localhost:3306/ecommerce_db";
    private static final String USER = "root";  // change if needed
    private static final String PASSWORD = "shivam@123";  // change if needed

    private Connection conn;

    public ECommerceApp() throws SQLException {
        conn = DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Show all products
    public void showProducts() throws SQLException {
        String sql = "SELECT * FROM products";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("\n--- Product Catalog ---");
        while (rs.next()) {
            System.out.printf("ID: %d | %s | ₹%.2f | Stock: %d\n",
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("stock"));
        }
    }

    // Search product by name
    public void searchProduct(String keyword) throws SQLException {
        String sql = "SELECT * FROM products WHERE name LIKE ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, "%" + keyword + "%");
        ResultSet rs = stmt.executeQuery();

        System.out.println("\n--- Search Results ---");
        while (rs.next()) {
            System.out.printf("ID: %d | %s | ₹%.2f | Stock: %d\n",
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("stock"));
        }
    }

    // Add to cart
    public void addToCart(int productId, int quantity) throws SQLException {
        // Check stock
        String checkSql = "SELECT stock FROM products WHERE id=?";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        checkStmt.setInt(1, productId);
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next()) {
            int stock = rs.getInt("stock");
            if (stock >= quantity) {
                // Insert into cart
                String insertSql = "INSERT INTO cart (product_id, quantity) VALUES (?, ?)";
                PreparedStatement stmt = conn.prepareStatement(insertSql);
                stmt.setInt(1, productId);
                stmt.setInt(2, quantity);
                stmt.executeUpdate();

                // Update stock
                String updateSql = "UPDATE products SET stock = stock - ? WHERE id=?";
                PreparedStatement updStmt = conn.prepareStatement(updateSql);
                updStmt.setInt(1, quantity);
                updStmt.setInt(2, productId);
                updStmt.executeUpdate();

                System.out.println("✅ Added to cart.");
            } else {
                System.out.println("⚠️ Not enough stock.");
            }
        } else {
            System.out.println("⚠️ Product not found.");
        }
    }

    // Remove from cart
    public void removeFromCart(int cartId) throws SQLException {
        String sql = "SELECT product_id, quantity FROM cart WHERE id=?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, cartId);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            int productId = rs.getInt("product_id");
            int qty = rs.getInt("quantity");

            // Delete from cart
            String delSql = "DELETE FROM cart WHERE id=?";
            PreparedStatement delStmt = conn.prepareStatement(delSql);
            delStmt.setInt(1, cartId);
            delStmt.executeUpdate();

            // Restore stock
            String updSql = "UPDATE products SET stock = stock + ? WHERE id=?";
            PreparedStatement updStmt = conn.prepareStatement(updSql);
            updStmt.setInt(1, qty);
            updStmt.setInt(2, productId);
            updStmt.executeUpdate();

            System.out.println("✅ Removed from cart.");
        } else {
            System.out.println("⚠️ Cart item not found.");
        }
    }

    // Show cart
    public void showCart() throws SQLException {
        String sql = "SELECT c.id, p.name, p.price, c.quantity, (p.price*c.quantity) AS total " +
                "FROM cart c JOIN products p ON c.product_id = p.id";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        double grandTotal = 0;
        System.out.println("\n--- Cart ---");
        while (rs.next()) {
            System.out.printf("CartID: %d | %s | ₹%.2f x %d = ₹%.2f\n",
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getDouble("total"));
            grandTotal += rs.getDouble("total");
        }
        System.out.println("Grand Total: ₹" + grandTotal);
    }
    // Add new product
    public void addNewProduct(String name, double price, int stock) throws SQLException {
        String sql = "INSERT INTO products (name, price, stock) VALUES (?, ?, ?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, name);
        stmt.setDouble(2, price);
        stmt.setInt(3, stock);
        stmt.executeUpdate();
        System.out.println("✅ Product added successfully!");
    }

    // Checkout
    public void checkout() throws SQLException {
        showCart();

        // Empty cart after checkout
        String sql = "DELETE FROM cart";
        Statement stmt = conn.createStatement();
        stmt.executeUpdate(sql);

        System.out.println("✅ Checkout complete. Thank you for shopping!");
    }

    public void close() throws SQLException {
        if (conn != null) conn.close();
    }

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            ECommerceApp app = new ECommerceApp();

            while (true) {
                System.out.println("\n=== E-Commerce App ===");
                System.out.println("1. Show Products");
                System.out.println("2. Search Product");
                System.out.println("3. Add to Cart");
                System.out.println("4. Remove from Cart");
                System.out.println("5. Show Cart");
                System.out.println("6. Checkout");
                System.out.println("7. Exit");
                System.out.println("8. Add New Product (Admin)");
                System.out.print("Enter choice: ");

                int choice = sc.nextInt();

                switch (choice) {
                    case 1 -> app.showProducts();
                    case 2 -> {
                        System.out.print("Enter keyword: ");
                        String kw = sc.next();
                        app.searchProduct(kw);
                    }
                    case 3 -> {
                        System.out.print("Enter Product ID: ");
                        int pid = sc.nextInt();
                        System.out.print("Enter quantity: ");
                        int qty = sc.nextInt();
                        app.addToCart(pid, qty);
                    }
                    case 4 -> {
                        System.out.print("Enter Cart ID: ");
                        int cid = sc.nextInt();
                        app.removeFromCart(cid);
                    }
                    case 5 -> app.showCart();
                    case 6 -> app.checkout();
                    case 7 -> {
                        app.close();
                        System.out.println("👋 Goodbye!");
                        return;
                    }
                    case 8 -> {
                        System.out.print("Enter product name: ");
                        String name = sc.next();
                        System.out.print("Enter price: ");
                        double price = sc.nextDouble();
                        System.out.print("Enter stock quantity: ");
                        int stock = sc.nextInt();
                        app.addNewProduct(name, price, stock);
                    }

                    default -> System.out.println("⚠️ Invalid choice!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
