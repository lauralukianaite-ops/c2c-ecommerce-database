import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class OrderService {

    public static void buyItem(Connection connection, Scanner scanner) {
        int buyerId;
        int itemId;
        int shippingId;

        try {
            Lookups.printUsers(connection);
            System.out.print("Enter buyer ID: ");
            buyerId = Integer.parseInt(scanner.nextLine().trim());

            Lookups.printItemsForSale(connection);
            System.out.print("Enter item ID: ");
            itemId = Integer.parseInt(scanner.nextLine().trim());

            Lookups.printShippingMethods(connection);
            System.out.print("Shipping method ID: ");
            shippingId = Integer.parseInt(scanner.nextLine().trim());

        } catch (NumberFormatException ex) {
            System.out.println("Invalid number.");
            return;
        }

        try {
            connection.setAutoCommit(false);

            String insertOrder = "INSERT INTO orders (buyer_id, shipping_method_id) VALUES (?, ?) RETURNING order_id";
            // Create order and get its id
            int orderId;
            try (PreparedStatement statement = connection.prepareStatement(insertOrder)) {
                statement.setInt(1, buyerId);
                statement.setInt(2, shippingId);
                try (ResultSet result = statement.executeQuery()) {
                    result.next();
                    orderId = result.getInt("order_id");
                }
            }

            String insertItem = "INSERT INTO order_items (order_id, item_id, sold_price) " +
                    "SELECT " + orderId + ", item_id, price FROM items WHERE item_id = ?";
            // Insert item into the order
            try (PreparedStatement statement = connection.prepareStatement(insertItem)) {
                statement.setInt(1, itemId);
                int rows = statement.executeUpdate();
                if (rows == 0) {
                    connection.rollback();
                    System.out.println("Item not found.");
                    return;
                }
            }

            String updateTotal = "UPDATE orders SET total_amount = "
                    + "(SELECT SUM(sold_price) FROM order_items WHERE order_id = ?) "
                    + "+ (SELECT price FROM shipping_methods s WHERE s.shipping_method_id = orders.shipping_method_id) "
                    + "WHERE order_id = ?";
            // Recalculate total order price
            try (PreparedStatement statement = connection.prepareStatement(updateTotal)) {
                statement.setInt(1, orderId);
                statement.setInt(2, orderId);
                statement.executeUpdate();
            }

            connection.commit();
            System.out.println("Order created. Order ID: " + orderId);

        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.out.println("Rollback failed: " + rollbackEx.getMessage());
            }
            System.out.println("Purchase failed: " + ex.getMessage());
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    public static void cancelOrder(Connection connection, Scanner scanner) {
        int orderId;

        try {
            Lookups.printOrders(connection);
            System.out.print("Enter order ID: ");
            orderId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException ex) {
            System.out.println("Invalid number.");
            return;
        }

        String releaseItems = "UPDATE items SET status = 'available' WHERE item_id IN (SELECT item_id FROM order_items WHERE order_id = ?)";
        String deleteOrder = "DELETE FROM orders WHERE order_id = ?";

        try {
            connection.setAutoCommit(false);

            // Bring items back to 'available'
            try (PreparedStatement statement = connection.prepareStatement(releaseItems)) {
                statement.setInt(1, orderId);
                statement.executeUpdate();
            }

            // Delete order
            try (PreparedStatement statement = connection.prepareStatement(deleteOrder)) {
                statement.setInt(1, orderId);
                int rows = statement.executeUpdate();
                if (rows == 0) {
                    connection.rollback();
                    System.out.println("Order not found.");
                    return;
                }
            }

            connection.commit();
            System.out.println("Order " + orderId + " cancelled. Items are available again.");

        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.out.println("Rollback failed: " + rollbackEx.getMessage());
            }
            System.out.println("Cancel failed: " + ex.getMessage());
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }
}