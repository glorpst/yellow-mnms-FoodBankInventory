package com.foodbank.models;

import java.util.ArrayList;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseHandler {

	// the connection string via "DB_URL" tells JDBC to use the SQLite adapter,
	// alongside
	// what file to open (in this case, foodbank.db)
	//
	// if "foodbank.db" doesn't exist, SQLite will automatically create it in the
	// project root
	private static final String DB_URL = "jdbc:sqlite:foodbank.db";

	// this method establishes the connection to the database file
	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(DB_URL);
	}

	private ObservableList<FoodItem> sessionItems = FXCollections.observableArrayList();

	public ObservableList<FoodItem> getSessionItems() {
        return sessionItems;
    }

	

	// this method runs once when the app boots up to ensure the db tables exist
	public static void initializeDatabase() {
		String createSQLTable = """
				    CREATE TABLE IF NOT EXISTS inventory (
				        id INTEGER PRIMARY KEY AUTOINCREMENT,
				        item_name TEXT NOT NULL,
				        category TEXT NOT NULL,
				        quantity INTEGER NOT NULL,
				        expiration_date TEXT
				    );
				""";
				// SQL queries above to create db table with these specifications if not

		try (Connection conn = getConnection();
				Statement stmt = conn.createStatement()) {

			stmt.execute(createSQLTable);
			System.out.println("Database initialized successfully.");

		} catch (SQLException e) {
			System.out.println("Error: Could not initialize database.");
			e.printStackTrace();
		}
	}

	// inserts food item into the template database
	public static void insertFoodItem(FoodItem item) {
		String sql = "INSERT INTO inventory(item_name, category, quantity, expiration_date) VALUES(?,?,?,?)";

		try (Connection conn = getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, item.getItemName());
			pstmt.setString(2, item.getCategory());
			pstmt.setInt(3, item.getQuantity());
			pstmt.setString(4, item.getExpirationDate());

			pstmt.executeUpdate();
			System.out.println("Successfully inserted: " + item.getItemName());

		} catch (SQLException e) {
			System.out.println("Error inserting item.");
			e.printStackTrace();
		}
	}

	

	// reads all the data in the template database for now, mostly to test that things work
	public static List<FoodItem> getAllInventory() {
		String sql = "SELECT * FROM inventory";
		List<FoodItem> inventoryList = new ArrayList<>();

		try (Connection conn = getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				int id = rs.getInt("id");
				String name = rs.getString("item_name");
				String category = rs.getString("category");
				int qty = rs.getInt("quantity");
				String expDate = rs.getString("expiration_date");

				FoodItem item = new FoodItem(name, category, qty, expDate);
				inventoryList.add(item);
			}

		} catch (SQLException e) {
			System.out.println("Error reading from database.");
			e.printStackTrace();
		}

		return inventoryList;
	}

	public static ObservableList<FoodItem> getAllFoodItems() {
		ObservableList<FoodItem> items = FXCollections.observableArrayList();

		String sql = "SELECT * FROM inventory";

		try (Connection conn = getConnection();
			PreparedStatement pstmt = conn.prepareStatement(sql);
			ResultSet rs = pstmt.executeQuery()) {

			while (rs.next()) {
				FoodItem item = new FoodItem(
					rs.getString("item_name"),
					rs.getString("category"),
					rs.getInt("quantity"),
					rs.getString("expiration_date")
				);

				items.add(item);
			}

		} catch (SQLException e) {
			System.out.println("Error retrieving inventory.");
			e.printStackTrace();
		}

		return items;
	}

	public static void initializeRequestList() {
		String createSQLTable = """
				    CREATE TABLE IF NOT EXISTS need (
				        id INTEGER PRIMARY KEY AUTOINCREMENT,
				        item_name TEXT NOT NULL,
				        category TEXT NOT NULL,
				        quantity INTEGER NOT NULL,
				        expiration_date TEXT
				    );
				""";
				// SQL queries above to create db table with these specifications if not

		try (Connection conn = getConnection();
				Statement stmt = conn.createStatement()) {

			stmt.execute(createSQLTable);
			System.out.println("Database initialized successfully.");

		} catch (SQLException e) {
			System.out.println("Error: Could not initialize database.");
			e.printStackTrace();
		}
	}

	public static void insertNeed(FoodItem item) {
		String sql = "INSERT INTO need(item_name, category, quantity, expiration_date) VALUES(?,?,?,?)";

		try (Connection conn = getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, item.getItemName());
			pstmt.setString(2, item.getCategory());
			pstmt.setInt(3, item.getQuantity());
			pstmt.setString(4, item.getExpirationDate());

			pstmt.executeUpdate();
			System.out.println("Successfully inserted: " + item.getItemName());

		} catch (SQLException e) {
			System.out.println("Error inserting item.");
			e.printStackTrace();
		}
	}

	

	public static List<String> getItemNames(String tableName) {
		if (!tableName.matches("need") && !tableName.matches("inventory")) {
			throw new IllegalArgumentException("Invalid table name");
		}

        List<String> items = new ArrayList<>();

        String query = "SELECT item_name FROM " + tableName;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                items.add(rs.getString("item_name"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

	public static String findCategory(String what) {
		String query = "SELECT category FROM need WHERE item_name = ?";

		try (Connection conn = getConnection();
			PreparedStatement pstmt = conn.prepareStatement(query)) {

			pstmt.setString(1, what);
			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) {
				return rs.getString("category");
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return null; // or "Unknown"
	}

	public static boolean deleteNeedItem(String what) {
		String query = "DELETE FROM need WHERE item_name = ?";

		try (Connection conn = getConnection();
			PreparedStatement pstmt = conn.prepareStatement(query)) {

			pstmt.setString(1, what);
			int rowsAffected = pstmt.executeUpdate();

			return rowsAffected > 0; // true if something was deleted

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return false;
	}

	public static boolean deleteInventoryItem(String what) {
		String query = "DELETE FROM inventory WHERE item_name = ?";

		try (Connection conn = getConnection();
			PreparedStatement pstmt = conn.prepareStatement(query)) {

			pstmt.setString(1, what);
			int rowsAffected = pstmt.executeUpdate();

			return rowsAffected > 0; // true if something was deleted

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return false;
	}

	public static boolean clearNeedTable() {
		String query = "DELETE FROM need";

		try (Connection conn = getConnection();
			PreparedStatement pstmt = conn.prepareStatement(query)) {

			int rowsAffected = pstmt.executeUpdate();
			return rowsAffected >= 0; // valid execution

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return false;
	}

	public static boolean clearInventoryTable() {
		String query = "DELETE FROM inventory";

		try (Connection conn = getConnection();
			PreparedStatement pstmt = conn.prepareStatement(query)) {

			int rowsAffected = pstmt.executeUpdate();
			return rowsAffected >= 0; // valid execution

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return false;
	}


}

