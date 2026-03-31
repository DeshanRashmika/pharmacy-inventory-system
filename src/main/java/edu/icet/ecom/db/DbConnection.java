package edu.icet.ecom.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DbConnection {

    private static DbConnection instance;

    private static final String DB_NAME = "pharmacy_inventory";
    private static final String ROOT_URL = "jdbc:mysql://localhost:3306/";

    private final String appUrl;
    private final String username;
    private final String password;

    private DbConnection() {
        this.appUrl = ROOT_URL + DB_NAME;
        this.username = "root";
        this.password = "1234";
        ensureDatabaseAndSchema();
    }

    public static DbConnection getInstance() {
        if (instance == null) {
            instance = new DbConnection();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(appUrl, username, password);
    }

    private void ensureDatabaseAndSchema() {
        try (Connection rootConnection = DriverManager.getConnection(ROOT_URL, username, password);
             Statement rootStatement = rootConnection.createStatement()) {
            rootStatement.execute("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
        } catch (SQLException e) {
            System.err.println("Database initialization warning: " + e.getMessage());
            return;
        }

        String[] ddl = new String[] {
                "CREATE TABLE IF NOT EXISTS medicines (medicine_id INT PRIMARY KEY, name VARCHAR(150) NOT NULL, brand VARCHAR(150) NOT NULL, category VARCHAR(80) NOT NULL, expiry_date DATE NOT NULL, quantity INT NOT NULL, unit_price DECIMAL(10,2) NOT NULL)",
                "CREATE TABLE IF NOT EXISTS suppliers (supplier_id INT PRIMARY KEY, supplier_name VARCHAR(150) NOT NULL, contact_person VARCHAR(150) NOT NULL, phone VARCHAR(30) NOT NULL, email VARCHAR(150), address VARCHAR(255), status VARCHAR(20) NOT NULL DEFAULT 'Active', created_at DATE NOT NULL)",
                "CREATE TABLE IF NOT EXISTS purchase_orders (po_number VARCHAR(40) PRIMARY KEY, supplier_id INT NULL, order_date DATE NOT NULL, amount DECIMAL(12,2) NOT NULL DEFAULT 0, status VARCHAR(30) NOT NULL DEFAULT 'Pending')",
                "CREATE TABLE IF NOT EXISTS sales (sale_id INT PRIMARY KEY, bill_number VARCHAR(40) NOT NULL UNIQUE, patient_name VARCHAR(150), sale_date DATE NOT NULL, sale_time VARCHAR(20) NOT NULL, item_count INT NOT NULL, total_amount DECIMAL(12,2) NOT NULL, payment_method VARCHAR(30) NOT NULL, user_id INT NOT NULL)",
                "CREATE TABLE IF NOT EXISTS sale_details (detail_id INT PRIMARY KEY, sale_id INT NOT NULL, medicine_id INT NOT NULL, quantity_sold INT NOT NULL, unit_price DECIMAL(10,2) NOT NULL, sub_total DECIMAL(12,2) NOT NULL)",
                "ALTER TABLE sale_details ADD CONSTRAINT fk_sale_details_sale FOREIGN KEY (sale_id) REFERENCES sales(sale_id)",
                "ALTER TABLE sale_details ADD CONSTRAINT fk_sale_details_medicine FOREIGN KEY (medicine_id) REFERENCES medicines(medicine_id)",
                "ALTER TABLE purchase_orders ADD CONSTRAINT fk_purchase_orders_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)"
        };

        try (Connection appConnection = DriverManager.getConnection(appUrl, username, password);
             Statement appStatement = appConnection.createStatement()) {
            for (String sql : ddl) {
                try {
                    appStatement.execute(sql);
                } catch (SQLException ignored) {
                    // Ignore duplicate/exists cases during repeated startup.
                }
            }
        } catch (SQLException e) {
            System.err.println("Schema initialization warning: " + e.getMessage());
        }
    }
}
