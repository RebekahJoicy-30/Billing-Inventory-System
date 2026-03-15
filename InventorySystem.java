import java.sql.*;
import java.util.Scanner;

public class InventorySystem {

    static Connection conn;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            conn = DriverManager.getConnection(
                    "jdbc:oracle:thin:@localhost:1521:xe",
                      "username",
		"password"
            );

            while (true) {
                System.out.println("\n===== INVENTORY SYSTEM =====");
                System.out.println("1. Add Product");
                System.out.println("2. View Products");
                System.out.println("3. Generate Bill");
                System.out.println("4. Exit");
                System.out.print("Enter Choice: ");

                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        addProduct();
                        break;
                    case 2:
                        viewProducts();
                        break;
                    case 3:
                        generateBill();
                        break;
                    case 4:
                        System.out.println("Thank You!");
                        System.exit(0);
                    default:
                        System.out.println("Invalid Choice!");
                }
            }

        } catch (Exception e) {
            System.out.println("Connection Error: " + e);
        }
    }

    static void addProduct() {
        try {
            System.out.print("Enter Product ID: ");
            int id = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Product Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Price: ");
            double price = sc.nextDouble();

            System.out.print("Enter Stock: ");
            int stock = sc.nextInt();

            String sql = "INSERT INTO PRODUCTS VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setDouble(3, price);
            ps.setInt(4, stock);
            ps.executeUpdate();

            System.out.println("Product Added Successfully!");

        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
    }

    static void viewProducts() {
        try {
            String sql = "SELECT * FROM PRODUCTS";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);

            System.out.println("ID | Name | Price | Stock");
            while (rs.next()) {
                System.out.println(
                        rs.getInt("product_id") + " | " +
                        rs.getString("product_name") + " | " +
                        rs.getDouble("price") + " | " +
                        rs.getInt("stock")
                );
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    static void generateBill() {
        try {
            conn.setAutoCommit(false);
            double totalAmount = 0;

            PreparedStatement billStmt = conn.prepareStatement(
                    "INSERT INTO BILLS VALUES (bill_seq.NEXTVAL, SYSDATE, ?)"
            );
            billStmt.setDouble(1, 0);
            billStmt.executeUpdate();

            Statement stmt = conn.createStatement();
            ResultSet rsBill = stmt.executeQuery("SELECT bill_seq.CURRVAL FROM dual");
            rsBill.next();
            int billId = rsBill.getInt(1);

            while (true) {
                System.out.print("Enter Product ID (0 to finish): ");
                int pid = sc.nextInt();
                if (pid == 0) break;

                System.out.print("Enter Quantity: ");
                int qty = sc.nextInt();

                PreparedStatement check = conn.prepareStatement(
                        "SELECT price, stock FROM PRODUCTS WHERE product_id=?"
                );
                check.setInt(1, pid);
                ResultSet rs = check.executeQuery();

                if (rs.next()) {
                    double price = rs.getDouble("price");
                    int stock = rs.getInt("stock");

                    if (stock >= qty) {
                        double amount = price * qty;
                        totalAmount += amount;

                        PreparedStatement insertItem = conn.prepareStatement(
                                "INSERT INTO BILL_ITEMS VALUES (bill_item_seq.NEXTVAL, ?, ?, ?, ?)"
                        );
                        insertItem.setInt(1, billId);
                        insertItem.setInt(2, pid);
                        insertItem.setInt(3, qty);
                        insertItem.setDouble(4, amount);
                        insertItem.executeUpdate();

                        PreparedStatement updateStock = conn.prepareStatement(
                                "UPDATE PRODUCTS SET stock = stock - ? WHERE product_id=?"
                        );
                        updateStock.setInt(1, qty);
                        updateStock.setInt(2, pid);
                        updateStock.executeUpdate();

                        System.out.println("Item Added!");
                    } else {
                        System.out.println("Insufficient Stock!");
                    }
                } else {
                    System.out.println("Product Not Found!");
                }
            }

            PreparedStatement updateBill = conn.prepareStatement(
                    "UPDATE BILLS SET total_amount=? WHERE bill_id=?"
            );
            updateBill.setDouble(1, totalAmount);
            updateBill.setInt(2, billId);
            updateBill.executeUpdate();

            conn.commit();

            System.out.println("Bill Generated Successfully!");
            System.out.println("Total Amount: " + totalAmount);

        } catch (Exception e) {
            try { conn.rollback(); } catch (Exception ex) {}
            System.out.println("Bill Failed!");
        }
    }
}