package app;

import config.DatabaseConnection;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import view.LoginFrame;
import view.UIStyle;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UIStyle.pasangLookAndFeel();
            try {
                DatabaseConnection.tesKoneksi();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Tidak bisa terhubung ke database.\n\n" + e.getMessage()
                        + "\n\nPeriksa:\n1. PostgreSQL sudah berjalan dan database sipus sudah dibuat\n"
                        + "2. database/schema.sql dan seed.sql sudah dijalankan\n"
                        + "3. Isi db.properties (salin dari db.properties.example)\n"
                        + "4. Driver JDBC ada di folder lib/",
                        "SIPUS - Koneksi Gagal", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new LoginFrame().setVisible(true);
        });
    }
}
