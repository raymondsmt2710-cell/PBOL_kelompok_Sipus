package view.panel;

import exception.ValidasiException;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.User;
import service.UserService;
import util.Konstanta;
import view.Refreshable;
import view.UIStyle;

public class UserPanel extends JPanel implements Refreshable {

    private final UserService service = new UserService();
    private final DefaultTableModel model = UIStyle.model("ID", "Username", "Nama", "Role");
    private final JTable tabel = UIStyle.tabel(model);
    private final JTextField txtUsername = new JTextField(14);
    private final JTextField txtNama = new JTextField(14);
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{Konstanta.ROLE_PETUGAS, Konstanta.ROLE_ADMIN});
    private final JPasswordField txtPassword = new JPasswordField(14);
    private final JLabel lblPassword = new JLabel();
    private final JTextField txtCari = UIStyle.fieldFilter(tabel);
    private final JLabel lblMode = new JLabel();
    private List<User> data = List.of();
    private int idEdit = 0;

    public UserPanel() {
        setLayout(new BorderLayout(14, 14));
        setBorder(UIStyle.padding(20));
        add(UIStyle.header("Master User", "Kelola akun petugas dan admin (khusus Admin)"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        lblMode.setFont(UIStyle.FONT_TEBAL);
        lblPassword.setFont(UIStyle.FONT_KECIL);
        lblPassword.setForeground(UIStyle.NETRAL);
        int b = 0;
        UIStyle.barisPenuh(form, b++, lblMode);
        UIStyle.barisForm(form, b++, "Username", txtUsername);
        UIStyle.barisForm(form, b++, "Nama lengkap", txtNama);
        UIStyle.barisForm(form, b++, "Role", cmbRole);
        UIStyle.barisForm(form, b++, "Password", txtPassword);
        UIStyle.barisForm(form, b++, "", lblPassword);
        JButton btnSimpan = UIStyle.tombolPrimary("Simpan");
        JButton btnBaru = UIStyle.tombolNetral("Baru");
        JButton btnHapus = UIStyle.tombolBahaya("Hapus");
        UIStyle.barisPenuh(form, b++, UIStyle.barisTombol(btnSimpan, btnBaru, btnHapus));
        UIStyle.pengisi(form, b);
        JPanel kartuForm = UIStyle.kartu("Form User");
        kartuForm.add(form, BorderLayout.CENTER);
        kartuForm.setPreferredSize(new Dimension(360, 0));

        UIStyle.sembunyikanKolom(tabel, 0);
        JPanel cari = new JPanel(new BorderLayout(6, 0));
        cari.add(new JLabel("Cari:"), BorderLayout.WEST);
        cari.add(txtCari, BorderLayout.CENTER);
        JPanel kartuTabel = UIStyle.kartu("Daftar User");
        kartuTabel.add(UIStyle.scroll(tabel), BorderLayout.CENTER);
        kartuTabel.add(cari, BorderLayout.SOUTH);

        add(kartuForm, BorderLayout.WEST);
        add(kartuTabel, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpan());
        btnBaru.addActionListener(e -> bersihkan());
        btnHapus.addActionListener(e -> hapus());
        UIStyle.klikGanda(tabel, this::muatKeForm);
        JPopupMenu popup = new JPopupMenu();
        popup.add(UIStyle.itemMenu("Ubah / reset password", this::muatKeForm));
        popup.add(UIStyle.itemMenu("Hapus", this::hapus));
        UIStyle.pasangPopup(tabel, popup);
        UIStyle.shortcutStandar(this, this::simpan, txtCari);
        bersihkan();
    }

    @Override
    public void refresh() {
        try {
            data = service.cari("");
            model.setRowCount(0);
            for (User u : data) {
                model.addRow(new Object[]{u.getId(), u.getUsername(), u.getNama(), u.getRole()});
            }
        } catch (ValidasiException e) {
            UIStyle.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    private void muatKeForm() {
        int id = UIStyle.idTerpilih(tabel);
        User u = data.stream().filter(x -> x.getId() == id).findFirst().orElse(null);
        if (u == null) {
            return;
        }
        idEdit = u.getId();
        txtUsername.setText(u.getUsername());
        txtNama.setText(u.getNama());
        cmbRole.setSelectedItem(u.getRole());
        txtPassword.setText("");
        lblPassword.setText("Kosongkan jika password tidak diubah");
        lblMode.setText("Ubah user " + u.getUsername());
    }

    private void simpan() {
        try {
            service.simpan(idEdit, txtUsername.getText(), txtNama.getText(),
                    (String) cmbRole.getSelectedItem(), new String(txtPassword.getPassword()));
            UIStyle.info(this, "User berhasil disimpan.");
            bersihkan();
            refresh();
        } catch (ValidasiException e) {
            UIStyle.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    private void hapus() {
        int id = UIStyle.idTerpilih(tabel);
        if (id < 0) {
            UIStyle.peringatan(this, "Pilih user yang akan dihapus.");
            return;
        }
        if (!UIStyle.konfirmasi(this, "Hapus user terpilih?")) {
            return;
        }
        try {
            service.hapus(id);
            bersihkan();
            refresh();
        } catch (ValidasiException e) {
            UIStyle.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    private void bersihkan() {
        idEdit = 0;
        txtUsername.setText("");
        txtNama.setText("");
        txtPassword.setText("");
        cmbRole.setSelectedIndex(0);
        lblPassword.setText("Minimal " + Konstanta.MIN_PANJANG_PASSWORD + " karakter");
        lblMode.setText("Tambah user baru");
        tabel.clearSelection();
    }
}
