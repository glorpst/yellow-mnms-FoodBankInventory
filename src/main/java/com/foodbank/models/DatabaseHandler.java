package com.foodbank.models;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseHandler {
    private static final String DB_URL = "jdbc:sqlite:foodbank.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        String ingredientsSql = """
                CREATE TABLE IF NOT EXISTS ingredients (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    category TEXT NOT NULL,
                    quantity_available INTEGER NOT NULL
                )
                """;
        String inventorySql = """
                CREATE TABLE IF NOT EXISTS inventory (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    item_name TEXT NOT NULL,
                    category TEXT NOT NULL,
                    quantity INTEGER NOT NULL,
                    expiration_date TEXT,
                    calories INTEGER DEFAULT 0,
                    protein_g INTEGER DEFAULT 0,
                    carbs_g INTEGER DEFAULT 0,
                    fat_g INTEGER DEFAULT 0
                )
                """;
        String distributionsSql = """
                CREATE TABLE IF NOT EXISTS distributions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    item_name TEXT NOT NULL,
                    category TEXT NOT NULL,
                    quantity INTEGER NOT NULL,
                    distributed_date TEXT NOT NULL,
                    recipient_name TEXT NOT NULL
                )
                """;
        String recipientsSql = """
                CREATE TABLE IF NOT EXISTS recipients (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    recipient_name TEXT NOT NULL,
                    date TEXT NOT NULL,
                    item_name TEXT NOT NULL,
                    category TEXT NOT NULL,
                    quantity INTEGER NOT NULL
                )
                """;

        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(ingredientsSql);
            statement.execute(inventorySql);
            statement.execute(distributionsSql);
            statement.execute(recipientsSql);
            migrateRecipientsSchema(connection);
            normalizeIngredientCategories(connection);
            normalizeInventoryCategories(connection);
            seedIngredients(connection);
            seedInventory(connection);
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to initialize database", exception);
        }
    }

    public static List<Ingredient> getAllIngredients() {
        List<Ingredient> ingredients = new ArrayList<>();
        String sql = """
                SELECT id, name, category, quantity_available
                FROM ingredients
                WHERE quantity_available > 0
                ORDER BY category ASC, name ASC
                """;
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                ingredients.add(new Ingredient(
                        resultSet.getInt("id"),
                        resultSet.getString("name"),
                        resultSet.getString("category"),
                        resultSet.getInt("quantity_available")
                ));
            }
            return ingredients;
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to fetch ingredients", exception);
        }
    }

    public static List<Ingredient> getAvailableInventoryIngredients() {
        List<Ingredient> ingredients = new ArrayList<>();
        String sql = """
                SELECT id, item_name, category, quantity
                FROM inventory
                WHERE quantity > 0
                ORDER BY category ASC, item_name ASC
                """;
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                ingredients.add(new Ingredient(
                        resultSet.getInt("id"),
                        resultSet.getString("item_name"),
                        resultSet.getString("category"),
                        resultSet.getInt("quantity")
                ));
            }
            return ingredients;
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to fetch inventory ingredients", exception);
        }
    }

    public static void insertFoodItem(FoodItem item) {
        String sql = """
                INSERT INTO inventory(item_name, category, quantity, expiration_date, calories, protein_g, carbs_g, fat_g)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        NutritionProfile profile = getNutritionProfile(item.getCategory());
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getItemName());
            statement.setString(2, item.getCategory());
            statement.setInt(3, item.getQuantity());
            statement.setString(4, item.getExpirationDate());
            statement.setInt(5, profile.getCalories());
            statement.setInt(6, profile.getProteinG());
            statement.setInt(7, profile.getCarbsG());
            statement.setInt(8, profile.getFatG());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to insert food item", exception);
        }
    }

    public static List<FoodItem> getAllInventory() {
        List<FoodItem> items = new ArrayList<>();
        String sql = """
                SELECT id, item_name, category, quantity, expiration_date, calories, protein_g, carbs_g, fat_g
                FROM inventory
                ORDER BY CASE
                    WHEN expiration_date IS NULL OR expiration_date = '' THEN 1
                    ELSE 0
                END,
                expiration_date ASC
                """;
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                FoodItem item = new FoodItem(
                        resultSet.getInt("id"),
                        resultSet.getString("item_name"),
                        resultSet.getString("category"),
                        resultSet.getInt("quantity"),
                        resultSet.getString("expiration_date")
                );
                item.setCalories(resultSet.getInt("calories"));
                item.setProteinG(resultSet.getInt("protein_g"));
                item.setCarbsG(resultSet.getInt("carbs_g"));
                item.setFatG(resultSet.getInt("fat_g"));
                items.add(item);
            }
            return items;
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to fetch inventory", exception);
        }
    }

    public static Map<String, Integer> getInventoryTotalsByCategory() {
        Map<String, Integer> totals = createCategoryMap();
        String sql = "SELECT category, SUM(quantity) AS total_quantity FROM inventory GROUP BY category";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                totals.put(resultSet.getString("category"), resultSet.getInt("total_quantity"));
            }
            return totals;
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to fetch inventory totals", exception);
        }
    }

    public static int getWasteRiskCount() {
        return getExpiringWithinDaysCount(7);
    }

    public static int getExpiringWithinDaysCount(int days) {
        LocalDate limit = LocalDate.now().plusDays(days);
        String sql = """
                SELECT COUNT(*) FROM inventory
                WHERE expiration_date IS NOT NULL
                  AND expiration_date <> ''
                  AND date(expiration_date) <= date(?)
                  AND date(expiration_date) >= date(?)
                """;
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, limit.toString());
            statement.setString(2, LocalDate.now().toString());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to fetch expiring count", exception);
        }
    }

    public static int getTotalInventoryQuantity() {
        return queryTotal("SELECT COALESCE(SUM(quantity), 0) FROM inventory");
    }

    public static int getTotalDistributedQuantity() {
        return queryTotal("SELECT COALESCE(SUM(quantity), 0) FROM distributions");
    }

    public static int getTotalDonatedQuantity() {
        return getTotalInventoryQuantity() + getTotalDistributedQuantity();
    }

    public static void insertDistribution(DistributionRecord record) {
        String insertSql = """
                INSERT INTO distributions(item_name, category, quantity, distributed_date, recipient_name)
                VALUES (?, ?, ?, ?, ?)
                """;
        String updateInventorySql = """
                UPDATE inventory
                SET quantity = quantity - ?
                WHERE id = ?
                  AND quantity >= ?
                """;
        String deleteZeroSql = "DELETE FROM inventory WHERE id = ? AND quantity <= 0";
        String insertRecipientSql = """
                INSERT INTO recipients(recipient_name, date, item_name, category, quantity)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql);
                 PreparedStatement updateStatement = connection.prepareStatement(updateInventorySql);
                 PreparedStatement deleteStatement = connection.prepareStatement(deleteZeroSql);
                 PreparedStatement recipientStatement = connection.prepareStatement(insertRecipientSql)) {
                insertStatement.setString(1, record.getItemName());
                insertStatement.setString(2, record.getCategory());
                insertStatement.setInt(3, record.getQuantity());
                insertStatement.setString(4, record.getDistributedDate());
                insertStatement.setString(5, record.getRecipientName());
                insertStatement.executeUpdate();

                updateStatement.setInt(1, record.getQuantity());
                updateStatement.setInt(2, record.getInventoryItemId());
                updateStatement.setInt(3, record.getQuantity());
                if (updateStatement.executeUpdate() == 0) {
                    throw new SQLException("Unable to update inventory for selected item.");
                }

                deleteStatement.setInt(1, record.getInventoryItemId());
                deleteStatement.executeUpdate();

                recipientStatement.setString(1, record.getRecipientName());
                recipientStatement.setString(2, record.getDistributedDate());
                recipientStatement.setString(3, record.getItemName());
                recipientStatement.setString(4, record.getCategory());
                recipientStatement.setInt(5, record.getQuantity());
                recipientStatement.executeUpdate();
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to insert distribution", exception);
        }
    }

    public static List<DistributionRecord> getAllDistributions() {
        List<DistributionRecord> records = new ArrayList<>();
        String sql = """
                SELECT id, item_name, category, quantity, distributed_date, recipient_name
                FROM distributions
                ORDER BY distributed_date DESC
                """;
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                records.add(new DistributionRecord(
                        resultSet.getInt("id"),
                        resultSet.getString("item_name"),
                        resultSet.getString("category"),
                        resultSet.getInt("quantity"),
                        resultSet.getString("distributed_date"),
                        resultSet.getString("recipient_name")
                ));
            }
            return records;
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to fetch distributions", exception);
        }
    }

    public static List<RecipientRecord> searchRecipients(String recipientName, LocalDate date) {
        List<RecipientRecord> records = new ArrayList<>();
        String sql = """
                SELECT id, recipient_name, date, item_name, category, quantity
                FROM recipients
                WHERE (? = '' OR LOWER(recipient_name) LIKE LOWER(?))
                  AND (? IS NULL OR date = ?)
                ORDER BY date DESC, recipient_name ASC
                """;
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String searchTerm = recipientName == null ? "" : recipientName.trim();
            String likeTerm = "%" + searchTerm + "%";
            statement.setString(1, searchTerm);
            statement.setString(2, likeTerm);
            if (date == null) {
                statement.setNull(3, java.sql.Types.VARCHAR);
                statement.setNull(4, java.sql.Types.VARCHAR);
            } else {
                statement.setString(3, date.toString());
                statement.setString(4, date.toString());
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    records.add(new RecipientRecord(
                            resultSet.getInt("id"),
                            resultSet.getString("recipient_name"),
                            resultSet.getString("date"),
                            resultSet.getString("item_name"),
                            resultSet.getString("category"),
                            resultSet.getInt("quantity")
                    ));
                }
            }
            return records;
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to search recipients", exception);
        }
    }

    public static void decreaseInventoryQuantity(int inventoryId, int amount) {
        String updateSql = """
                UPDATE inventory
                SET quantity = quantity - ?
                WHERE id = ?
                  AND quantity >= ?
                """;
        String deleteSql = "DELETE FROM inventory WHERE id = ? AND quantity <= 0";
        try (Connection connection = getConnection();
             PreparedStatement updateStatement = connection.prepareStatement(updateSql);
             PreparedStatement deleteStatement = connection.prepareStatement(deleteSql)) {
            updateStatement.setInt(1, amount);
            updateStatement.setInt(2, inventoryId);
            updateStatement.setInt(3, amount);
            if (updateStatement.executeUpdate() == 0) {
                throw new RuntimeException("Unable to decrease inventory quantity.");
            }
            deleteStatement.setInt(1, inventoryId);
            deleteStatement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to decrease inventory quantity", exception);
        }
    }

    public static void removeInventoryItem(int inventoryId) {
        String sql = "DELETE FROM inventory WHERE id = ?";
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to remove inventory item", exception);
        }
    }

    public static List<FoodItem> getRecentInventoryItems(int limit) {
        List<FoodItem> items = new ArrayList<>();
        String sql = """
                SELECT id, item_name, category, quantity, expiration_date, calories, protein_g, carbs_g, fat_g
                FROM inventory
                ORDER BY id DESC
                LIMIT ?
                """;
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    FoodItem item = new FoodItem(
                            resultSet.getInt("id"),
                            resultSet.getString("item_name"),
                            resultSet.getString("category"),
                            resultSet.getInt("quantity"),
                            resultSet.getString("expiration_date")
                    );
                    item.setCalories(resultSet.getInt("calories"));
                    item.setProteinG(resultSet.getInt("protein_g"));
                    item.setCarbsG(resultSet.getInt("carbs_g"));
                    item.setFatG(resultSet.getInt("fat_g"));
                    items.add(item);
                }
            }
            return items;
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to fetch recent inventory items", exception);
        }
    }

    public static List<FoodItem> getExpiringSoonItems(int days) {
        List<FoodItem> items = new ArrayList<>();
        LocalDate limit = LocalDate.now().plusDays(days);
        String sql = """
                SELECT id, item_name, category, quantity, expiration_date, calories, protein_g, carbs_g, fat_g
                FROM inventory
                WHERE expiration_date IS NOT NULL
                  AND expiration_date <> ''
                  AND date(expiration_date) <= date(?)
                ORDER BY expiration_date ASC
                """;
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, limit.toString());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    FoodItem item = new FoodItem(
                            resultSet.getInt("id"),
                            resultSet.getString("item_name"),
                            resultSet.getString("category"),
                            resultSet.getInt("quantity"),
                            resultSet.getString("expiration_date")
                    );
                    item.setCalories(resultSet.getInt("calories"));
                    item.setProteinG(resultSet.getInt("protein_g"));
                    item.setCarbsG(resultSet.getInt("carbs_g"));
                    item.setFatG(resultSet.getInt("fat_g"));
                    items.add(item);
                }
            }
            return items;
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to fetch expiring items", exception);
        }
    }

    public static NutritionProfile getNutritionProfile(String category) {
        return switch (CategoryCatalog.normalized(category)) {
            case "vegetable", "fruit" -> new NutritionProfile(80, 2, 19, 0);
            case "dairy" -> new NutritionProfile(150, 8, 12, 8);
            case "grain", "canned goods" -> new NutritionProfile(180, 6, 34, 2);
            case "beverage" -> new NutritionProfile(90, 1, 21, 0);
            case "prepared food" -> new NutritionProfile(240, 10, 28, 8);
            case "protein" -> new NutritionProfile(210, 18, 8, 9);
            default -> new NutritionProfile(210, 9, 24, 6);
        };
    }

    private static int queryTotal(String sql) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getInt(1) : 0;
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to query total", exception);
        }
    }

    private static Map<String, Integer> createCategoryMap() {
        Map<String, Integer> categories = new HashMap<>();
        categories.put("Protein", 0);
        categories.put("Grain", 0);
        categories.put("Vegetable", 0);
        categories.put("Fruit", 0);
        categories.put("Dairy", 0);
        categories.put("Beverage", 0);
        categories.put("Prepared Food", 0);
        categories.put("Canned Goods", 0);
        return categories;
    }

    private static void seedIngredients(Connection connection) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM ingredients";
        try (PreparedStatement countStatement = connection.prepareStatement(countSql);
             ResultSet resultSet = countStatement.executeQuery()) {
            if (resultSet.next() && resultSet.getInt(1) > 0) {
                return;
            }
        }

        String insertSql = "INSERT INTO ingredients(name, category, quantity_available) VALUES (?, ?, ?)";
        String[][] seedData = {
                {"Baked Chicken", "Protein", "75"},
                {"Turkey Meatballs", "Protein", "60"},
                {"Black Beans", "Protein", "80"},
                {"Brown Rice", "Grain", "90"},
                {"Whole Grain Pasta", "Grain", "70"},
                {"Roasted Carrots", "Vegetable", "65"},
                {"Green Beans", "Vegetable", "55"},
                {"Apple Slices", "Fruit", "85"},
                {"Banana Cups", "Fruit", "80"},
                {"Orange Wedges", "Fruit", "78"},
                {"Milk", "Dairy", "90"},
                {"Apple Juice", "Beverage", "88"},
                {"Vegetable Soup", "Prepared Food", "42"},
                {"Canned Corn", "Canned Goods", "55"}
        };

        try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
            for (String[] row : seedData) {
                insertStatement.setString(1, row[0]);
                insertStatement.setString(2, row[1]);
                insertStatement.setInt(3, Integer.parseInt(row[2]));
                insertStatement.addBatch();
            }
            insertStatement.executeBatch();
        }
    }

    private static void seedInventory(Connection connection) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM inventory";
        try (PreparedStatement countStatement = connection.prepareStatement(countSql);
             ResultSet resultSet = countStatement.executeQuery()) {
            if (resultSet.next() && resultSet.getInt(1) > 0) {
                return;
            }
        }

        String insertSql = """
                INSERT INTO inventory(item_name, category, quantity, expiration_date, calories, protein_g, carbs_g, fat_g)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
            for (FoodItem item : buildSampleInventoryItems()) {
                NutritionProfile profile = getNutritionProfile(item.getCategory());
                insertStatement.setString(1, item.getItemName());
                insertStatement.setString(2, item.getCategory());
                insertStatement.setInt(3, item.getQuantity());
                insertStatement.setString(4, item.getExpirationDate());
                insertStatement.setInt(5, profile.getCalories());
                insertStatement.setInt(6, profile.getProteinG());
                insertStatement.setInt(7, profile.getCarbsG());
                insertStatement.setInt(8, profile.getFatG());
                insertStatement.addBatch();
            }
            insertStatement.executeBatch();
        }
    }

    private static void migrateRecipientsSchema(Connection connection) throws SQLException {
        String pragmaSql = "PRAGMA table_info(recipients)";
        boolean hasRecipientName = false;
        try (PreparedStatement statement = connection.prepareStatement(pragmaSql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                if ("recipient_name".equalsIgnoreCase(resultSet.getString("name"))) {
                    hasRecipientName = true;
                }
            }
        }

        if (hasRecipientName) {
            return;
        }

        try (Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS recipients");
            statement.execute("""
                    CREATE TABLE recipients (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        recipient_name TEXT NOT NULL,
                        date TEXT NOT NULL,
                        item_name TEXT NOT NULL,
                        category TEXT NOT NULL,
                        quantity INTEGER NOT NULL
                    )
                    """);
        }
    }

    private static void normalizeIngredientCategories(Connection connection) throws SQLException {
        String[][] updates = {
                {"protein", "Protein"},
                {"grain", "Grain"},
                {"vegetable", "Vegetable"},
                {"fruit", "Fruit"},
                {"dairy", "Dairy"},
                {"drink", "Beverage"},
                {"beverage", "Beverage"},
                {"prepared food", "Prepared Food"},
                {"canned goods", "Canned Goods"}
        };

        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE ingredients SET category = ? WHERE LOWER(category) = ?")) {
            for (String[] update : updates) {
                statement.setString(1, update[1]);
                statement.setString(2, update[0]);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void normalizeInventoryCategories(Connection connection) throws SQLException {
        String[][] updates = {
                {"produce", "Vegetable"},
                {"grains", "Grain"},
                {"hygiene", "Prepared Food"},
                {"protein", "Protein"},
                {"grain", "Grain"},
                {"vegetable", "Vegetable"},
                {"fruit", "Fruit"},
                {"dairy", "Dairy"},
                {"beverage", "Beverage"},
                {"prepared food", "Prepared Food"},
                {"canned goods", "Canned Goods"}
        };

        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE inventory SET category = ? WHERE LOWER(category) = ?")) {
            for (String[] update : updates) {
                statement.setString(1, update[1]);
                statement.setString(2, update[0]);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static List<FoodItem> buildSampleInventoryItems() {
        List<FoodItem> sampleItems = new ArrayList<>();
        sampleItems.add(new FoodItem("Chicken Breast", "Protein", 25, "2026-04-30"));
        sampleItems.add(new FoodItem("Ground Beef", "Protein", 18, "2026-04-29"));
        sampleItems.add(new FoodItem("Canned Tuna", "Canned Goods", 60, "2027-02-15"));
        sampleItems.add(new FoodItem("White Rice (5 lb)", "Grain", 40, "2027-01-10"));
        sampleItems.add(new FoodItem("Pasta (Spaghetti)", "Grain", 50, "2027-03-05"));
        sampleItems.add(new FoodItem("Whole Wheat Bread", "Grain", 30, "2026-04-28"));
        sampleItems.add(new FoodItem("Apples", "Fruit", 45, "2026-05-03"));
        sampleItems.add(new FoodItem("Bananas", "Fruit", 35, "2026-04-28"));
        sampleItems.add(new FoodItem("Frozen Broccoli", "Vegetable", 20, "2026-06-15"));
        sampleItems.add(new FoodItem("Fresh Carrots", "Vegetable", 28, "2026-05-06"));
        sampleItems.add(new FoodItem("Milk (1 gallon)", "Dairy", 22, "2026-04-29"));
        sampleItems.add(new FoodItem("Cheddar Cheese", "Dairy", 15, "2026-05-12"));
        sampleItems.add(new FoodItem("Yogurt Cups", "Dairy", 40, "2026-05-01"));
        sampleItems.add(new FoodItem("Orange Juice", "Beverage", 25, "2026-05-08"));
        sampleItems.add(new FoodItem("Bottled Water", "Beverage", 100, "2028-01-01"));
        sampleItems.add(new FoodItem("Canned Green Beans", "Canned Goods", 55, "2027-04-20"));
        sampleItems.add(new FoodItem("Peanut Butter", "Canned Goods", 20, "2027-06-30"));
        sampleItems.add(new FoodItem("Eggs (dozen cartons)", "Protein", 18, "2026-05-02"));
        sampleItems.add(new FoodItem("Deli Turkey Slices", "Protein", 16, "2026-04-28"));
        sampleItems.add(new FoodItem("Frozen Chicken Nuggets", "Prepared Food", 30, "2026-07-10"));
        sampleItems.add(new FoodItem("Mac and Cheese", "Prepared Food", 35, "2027-02-01"));
        sampleItems.add(new FoodItem("Fresh Spinach", "Vegetable", 12, "2026-04-29"));
        sampleItems.add(new FoodItem("Potatoes", "Vegetable", 50, "2026-05-20"));
        sampleItems.add(new FoodItem("Canned Soup", "Canned Goods", 45, "2027-05-14"));
        sampleItems.add(new FoodItem("Granola Bars", "Prepared Food", 70, "2027-03-22"));
        return sampleItems;
    }
}
