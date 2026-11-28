package view.panel;

import exception.ValidasiException;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.KategoriBuku;
import service.KategoriService;
import view.Refreshable;
import view.UIStyle;

public class KategoriPanel extends JPanel implements Refreshable {

    private final KategoriService service = new KategoriService();
    private final DefaultTableModel model = UIStyle.model("ID", "Nama Kategori");
    private final JTable tabel = UIStyle.tabel(model);
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtCari = UIStyle.fieldFilter(tabel);
    private final JLabel lblMode = new JLabel();
    private int idEdit = 0;

    public KategoriPanel() {
        setLayout(new BorderLayout(14, 14));
        setBorder(UIStyle.padding(20));
        add(UIStyle.header("Master Kategori", "Kelola kategori koleksi buku (khusus Admin)"), BorderLayout.NORTH);

        // ----- Form -----
        JPanel form = new JPanel(new GridBagLayout());
        lblMode.setFont(UIStyle.FONT_TEBAL);
        UIStyle.barisPenuh(form, 0, lblMode);
        UIStyle.barisForm(form, 1, "Nama kategori", txtNama);
        JButton btnSimpan = UIStyle.tombolPrimary("Simpan");
        JButton btnBaru = UIStyle.tombolNetral("Baru");
        JButton btnHapus = UIStyle.tombolBahaya("Hapus");
        UIStyle.barisPenuh(form, 2, UIStyle.barisTombol(btnSimpan, btnBaru, btnHapus));
        UIStyle.pengisi(form, 3);
        JPanel kartuForm = UIStyle.kartu("Form Kategori");
        kartuForm.add(form, BorderLayout.CENTER);
        kartuForm.setPreferredSize(new Dimension(340, 0));

        // ----- Tabel -----
        UIStyle.sembunyikanKolom(tabel, 0);
        JPanel cari = new JPanel(new BorderLayout(6, 0));
        cari.add(new JLabel("Cari:"), BorderLayout.WEST);
        cari.add(txtCari, BorderLayout.CENTER);
        JPanel kartuTabel = UIStyle.kartu("Daftar Kategori");
        kartuTabel.add(cari, BorderLayout.SOUTH);
        kartuTabel.add(UIStyle.scroll(tabel), BorderLayout.CENTER);

        add(kartuForm, BorderLayout.WEST);
        add(kartuTabel, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpan());
        btnBaru.addActionListener(e -> bersihkan());
        btnHapus.addActionListener(e -> hapus());
        txtNama.addActionListener(e -> simpan());
        UIStyle.klikGanda(tabel, this::muatKeForm);
        JPopupMenu popup = new JPopupMenu();
        popup.add(UIStyle.itemMenu("Ubah", this::muatKeForm));
        popup.add(UIStyle.itemMenu("Hapus", this::hapus));
        UIStyle.pasangPopup(tabel, popup);
        UIStyle.shortcutStandar(this, this::simpan, txtCari);

        bersihkan();
    }

    @Override
    public void refresh() {
        try {
            model.setRowCount(0);
            for (KategoriBuku k : service.getAll()) {
                model.addRow(new Object[]{k.getId(), k.getNamaKategori()});
            }
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    private void muatKeForm() {
        int id = UIStyle.idTerpilih(tabel);
        if (id < 0) {
            return;
        }
        idEdit = id;
        txtNama.setText((String) model.getValueAt(tabel.convertRowIndexToModel(tabel.getSelectedRow()), 1));
        lblMode.setText("Ubah kategori #" + id);
        txtNama.requestFocusInWindow();
    }

    private void simpan() {
        try {
            service.simpan(new KategoriBuku(idEdit, txtNama.getText()));
            UIStyle.info(this, "Kategori berhasil disimpan.");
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
            UIStyle.peringatan(this, "Pilih kategori yang akan dihapus.");
            return;
        }
        if (!UIStyle.konfirmasi(this, "Hapus kategori terpilih?")) {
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
        txtNama.setText("");
        lblMode.setText("Tambah kategori baru");
        tabel.clearSelection();
    }
}
