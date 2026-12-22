package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Koneksi {
    private static final String FILE = "db.properties";

    private Koneksi() {}

    public static Connection getConnection() throws SQLException {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(FILE)) {
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("File " + FILE + " tidak ditemukan", e);
        }
        return DriverManager.getConnection(p.getProperty("url"), p.getProperty("user"), p.getProperty("password"));
    }
}
