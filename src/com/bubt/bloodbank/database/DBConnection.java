package com.bubt.bloodbank.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "blood_bank_db";
    private static final String PARAMS = "?useSSL=false&allowPublicKeyRetrieval=true";

    private static final String SERVER_URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + PARAMS;
    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + PARAMS;

    private static final String USER = "root";
    private static final String PASSWORD = "";

    private DBConnection() {
    }

    public static String getDatabaseName() {
        return DB_NAME;
    }

    public static Connection getServerConnection() throws SQLException {
        return DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
    }

    static Connection getDirectConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static Connection getConnection() throws SQLException {
        if (!DatabaseInitializer.isInitialized()) {
            DatabaseInitializer.initializeDatabase();
        }
        return getDirectConnection();
    }
}
