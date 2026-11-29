package view;

import exception.ValidasiException;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import model.User;
import service.AuthService;
import util.Konstanta;

public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JButton btnLogin = UIStyle.tombolPrimary("Masuk");

    public LoginFrame() {
        setTitle(Konstanta.APP_NAME + " - Login");
        setIconImage(UIStyle.ikonAplikasi());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.add(panelKiri(), BorderLayout.WEST);
        root.add(panelForm(), BorderLayout.CENTER);
        setContentPane(root);

        getRootPane().setDefaultButton(btnLogin); // Enter = login
        btnLogin.addActionListener(e -> login());

        pack();
        setSize(760, 420);
        setLocationRelativeTo(null);
    }

    private JPanel panelKiri() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UIStyle.SIDEBAR);
        p.setPreferredSize(new Dimension(320, 0));
        JPanel isi = new JPanel(new GridLayout(0, 1, 0, 6));
        isi.setOpaque(false);
        JLabel ikon = new JLabel(new ImageIcon(UIStyle.ikonAplikasi()));
        JLabel nama = new JLabel(Konstanta.APP_NAME);
        nama.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
        nama.setForeground(Color.WHITE);
        JLabel sub = new JLabel(Konstanta.APP_FULL);
        sub.setForeground(UIStyle.SIDEBAR_TEKS);
        isi.add(ikon);
        isi.add(nama);
        isi.add(sub);
        for (Component c : isi.getComponents()) {
            ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
        }
        p.add(isi);
        return p;
    }

    private JPanel panelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(UIStyle.padding(32));
        int baris = 0;
        JLabel judul = new JLabel("Selamat datang");
        judul.setFont(UIStyle.FONT_JUDUL);
        UIStyle.barisPenuh(p, baris++, judul);
        JLabel sub = new JLabel("Masuk dengan akun petugas perpustakaan");
        sub.setForeground(UIStyle.NETRAL);
        UIStyle.barisPenuh(p, baris++, sub);
        UIStyle.barisForm(p, baris++, "Username", txtUsername);
        UIStyle.barisForm(p, baris++, "Password", txtPassword);
        JCheckBox chkLihat = new JCheckBox("Tampilkan password");
        chkLihat.addActionListener(e -> txtPassword.setEchoChar(chkLihat.isSelected() ? (char) 0 : '•'));
        UIStyle.barisForm(p, baris++, "", chkLihat);
        UIStyle.barisPenuh(p, baris++, btnLogin);
        return p;
    }

    private void login() {
        btnLogin.setEnabled(false);
        try {
            User user = authService.login(txtUsername.getText(), new String(txtPassword.getPassword()));
            new MainFrame(user).setVisible(true);
            dispose();
        } catch (ValidasiException e) {
            UIStyle.peringatan(this, e.getMessage());
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        } finally {
            btnLogin.setEnabled(true);
        }
    }
}
