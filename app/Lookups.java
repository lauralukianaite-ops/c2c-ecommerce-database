import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Lookups {

    public static void printCategories(Connection connection) {
        String sql = "SELECT category_id, name FROM categories ORDER BY category_id";

        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            boolean found = false;
            while (result.next()) {
                found = true;
                int id = result.getInt("category_id");
                String name = result.getString("name");
                System.out.println(id + " - " + name);
            }
            if (!found)
                System.out.println("Categories not found.");
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public static void printUsers(Connection connection) {
        String sql = "SELECT user_id, username FROM users ORDER BY user_id";

        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            boolean found = false;
            while (result.next()) {
                found = true;
                int id = result.getInt("user_id");
                String name = result.getString("username");
                System.out.println(id + " - " + name);
            }
            if (!found)
                System.out.println("Users not found.");
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public static void printItemsForSale(Connection connection) {
        String sql = "SELECT i.item_id, i.title, i.price, i.status, u.username AS seller "
                + "FROM items i "
                + "JOIN users u ON i.seller_id = u.user_id "
                + "WHERE i.status <> 'sold' "
                + "ORDER BY i.price";

        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            boolean found = false;
            while (result.next()) {
                found = true;
                int id = result.getInt("item_id");
                String title = result.getString("title");
                BigDecimal price = result.getBigDecimal("price");
                String seller = result.getString("seller");
                String status = result.getString("status");
                System.out.println(id + " | " + title + " | " + price + " | " + status + " | seller: " + seller);
            }
            if (!found)
                System.out.println("Items not found.");
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public static void printShippingMethods(Connection connection) {
        String sql = "SELECT shipping_method_id, name, price FROM shipping_methods ORDER BY shipping_method_id";

        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            boolean found = false;
            while (result.next()) {
                found = true;
                int id = result.getInt("shipping_method_id");
                String name = result.getString("name");
                BigDecimal price = result.getBigDecimal("price");
                System.out.println(id + " | " + name + " | " + price);
            }
            if (!found)
                System.out.println("Shipping methods not found.");
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public static void printOrders(Connection connection) {
        String sql = "SELECT o.order_id, u.username AS buyer, o.created_at, o.total_amount "
                + "FROM orders o "
                + "JOIN users u ON o.buyer_id = u.user_id "
                + "ORDER BY o.order_id";

        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            boolean found = false;
            while (result.next()) {
                found = true;
                int id = result.getInt("order_id");
                String buyer = result.getString("buyer");
                String createdAt = result.getString("created_at");
                BigDecimal total = result.getBigDecimal("total_amount");
                System.out.println(id + " | buyer: " + buyer + " | " + createdAt + " | " + total);
            }
            if (!found)
                System.out.println("Orders not found.");
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}