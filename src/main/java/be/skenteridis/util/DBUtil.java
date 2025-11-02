package be.skenteridis.util;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DBUtil {
    private static final BasicDataSource dataSource = new BasicDataSource();
    static {
        dataSource.setUrl(ConfigManager.get("db.url"));
        dataSource.setUsername(ConfigManager.get("db.user"));
        dataSource.setPassword(ConfigManager.get("db.password"));
        dataSource.setMaxIdle(5);
        dataSource.setMinIdle(2);
        dataSource.setMaxTotal(10);
    }
    public static void closeConnection() {
        try {
            dataSource.close();
        } catch (SQLException e) {
            System.out.println("Can't close connection: " + e.getMessage());
        }
    }
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
