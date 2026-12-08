package com.bubt.bloodbank.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // লোকাল MySQL কনফিগারেশন (ক্লাউড DB ব্যবহার করলে শুধু HOST, PORT, USER, PASS বদলাবেন)
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    public static final String DB_NAME = "bubt_bloodbank";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static final String PARAMS = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Dhaka";
    private static final String SERVER_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + PARAMS;
    private static final String DB_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + PARAMS;

    public static Connection getServerConnection() throws SQLException {
        return DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASSWORD);
    }

    public static boolean isDatabaseConnected() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}