package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Satu-satunya pintu ke database. Konfigurasi dibaca dari file db.properties
 * di folder proyek (tidak di-commit; contoh ada di db.properties.example).
 */
public final class DatabaseConnection {

    private static final String FILE_CONFIG = "db.properties";
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = new FileInputStream(FILE_CONFIG)) {
            PROPS.load(in);
        } catch (IOException e) {
            System.err.println("[SIPUS] " + FILE_CONFIG + " tidak ditemukan, memakai nilai default.");
        }
        try {
            Class.forName(PROPS.getProperty("db.driver", "org.postgresql.Driver"));
        } catch (ClassNotFoundException e) {
            System.err.println("[SIPUS] Driver JDBC tidak ditemukan. Pastikan jar ada di folder lib/.");
        }
    }

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = PROPS.getProperty("db.url", "jdbc:postgresql://localhost:5432/sipus");
        String user = PROPS.getProperty("db.user", "postgres");
        String pass = PROPS.getProperty("db.password", "");
        return DriverManager.getConnection(url, user, pass);
    }

    /** Dipanggil saat aplikasi start untuk memberi pesan yang jelas bila DB belum siap. */
    public static void tesKoneksi() throws SQLException {
        try (Connection c = getConnection()) {
            c.isValid(2);
        }
    }
}
