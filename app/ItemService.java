import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class ItemService {

    public static void searchItemsByCategory(Connection connection, Scanner scanner) {
        Lookups.printCategories(connection);
        System.out.print("Enter category id: ");
        String choice = scanner.nextLine().trim();
        int categoryId;
        try {
            categoryId = Integer.parseInt(choice);
        } catch (NumberFormatException ex) {
            System.out.println("Please enter a number");
            return;
        }

        String sql = "SELECT i.item_id, i.title, i.price, i.condition, u.username AS seller "
                + "FROM items i "
                + "JOIN users u ON i.seller_id = u.user_id "
                + "WHERE i.category_id = ? AND i.status = 'available' "
                + "ORDER BY i.price";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, categoryId);
            try (ResultSet result = statement.executeQuery()) {
                boolean found = false;
                while (result.next()) {
                    found = true;
                    String id = result.getString("item_id");
                    String title = result.getString("title");
                    String price = result.getString("price");
                    String condition = result.getString("condition");
                    String seller = result.getString("seller");
                    System.out.println(id + " | " + title + " | " + price + " | " + condition + " | seller: " + seller);
                }
                if (!found)
                    System.out.println("No items in this category found.");
            } catch (SQLException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public static void uploadNewItemForSale(Connection connection, Scanner scanner) {
        int sellerId;
        int categoryId;
        BigDecimal price;
        String title;
        String condition;

        try {
            Lookups.printUsers(connection);
            System.out.print("Enter seller ID: ");
            sellerId = Integer.parseInt(scanner.nextLine().trim());

            Lookups.printCategories(connection);
            System.out.print("Enter category ID: ");
            categoryId = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Title: ");
            title = scanner.nextLine().trim();

            System.out.print("Price: ");
            price = new BigDecimal(scanner.nextLine().trim());

            System.out.print("Condition (new, like-new, good, fair): ");
            condition = scanner.nextLine().trim();

        } catch (NumberFormatException ex) {
            System.out.println("Invalid number.");
            return;
        }

        String sql = "INSERT INTO items (seller_id, category_id, title, price, condition) VALUES (?, ?, ?, ?, ?) RETURNING item_id";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, sellerId);
            statement.setInt(2, categoryId);
            statement.setString(3, title);
            statement.setBigDecimal(4, price);
            statement.setString(5, condition);

            try (ResultSet result = statement.executeQuery()) {
                result.next();
                int newId = result.getInt("item_id");
                System.out.println("Item uploaded. New item ID: " + newId);
            }
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public static void updateItemPrice(Connection connection, Scanner scanner) {
        int itemId;
        int sellerId;
        BigDecimal newPrice;

        try {
            Lookups.printUsers(connection);
            System.out.print("Enter your (seller) ID: ");
            sellerId = Integer.parseInt(scanner.nextLine().trim());

            Lookups.printItemsForSale(connection);
            System.out.print("Enter item ID: ");
            itemId = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("New price: ");
            newPrice = new BigDecimal(scanner.nextLine().trim());

        } catch (NumberFormatException ex) {
            System.out.println("Invalid number.");
            return;
        }

        String sql = "UPDATE items SET price = ? WHERE item_id = ? AND seller_id = ? AND status <> 'sold'";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, newPrice);
            statement.setInt(2, itemId);
            statement.setInt(3, sellerId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                System.out.println("Item not found, not yours, or already sold.");
            } else {
                System.out.println("Price updated.");
            }
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}