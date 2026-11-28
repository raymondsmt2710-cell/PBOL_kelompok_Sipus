package view.panel;

import exception.ValidasiException;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Anggota;
import service.AnggotaService;
import util.FormatUtil;
import util.Konstanta;
import view.Refreshable;
import view.UIStyle;

public class AnggotaPanel extends JPanel implements Refreshable {

    private final AnggotaService service = new AnggotaService();
    private final boolean bisaHapus;

    private final DefaultTableModel model = UIStyle.model("ID", "No Induk", "Nama", "Jenis", "Kontak");
    private final JTable tabel = UIStyle.tabel(model);
    private final JTextField txtNoInduk = new JTextField(14);
    private final JTextField txtNama = new JTextField(14);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{Konstanta.JENIS_SISWA, Konstanta.JENIS_GURU});
    private final JTextField txtKontak = new JTextField(14);
    private final JTextField txtCari = UIStyle.fieldFilter(tabel);
    private final JLabel lblMode = new JLabel();
    private final JLabel lblJumlah = new JLabel();
    private List<Anggota> data = List.of();
    private int idEdit = 0;

    public AnggotaPanel(boolean bisaHapus) {
        this.bisaHapus = bisaHapus;
        setLayout(new BorderLayout(14, 14));
        setBorder(UIStyle.padding(20));
        add(UIStyle.header("Master Anggota", "Data siswa dan guru yang terdaftar sebagai anggota"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        lblMode.setFont(UIStyle.FONT_TEBAL);
        int b = 0;
        UIStyle.barisPenuh(form, b++, lblMode);
        UIStyle.barisForm(form, b++, "No. induk (NIS/NIP)", txtNoInduk);
        UIStyle.barisForm(form, b++, "Nama", txtNama);
        UIStyle.barisForm(form, b++, "Jenis", cmbJenis);
        UIStyle.barisForm(form, b++, "Kontak", txtKontak);
        JButton btnSimpan = UIStyle.tombolPrimary("Simpan");
        JButton btnBaru = UIStyle.tombolNetral("Baru");
        JButton btnHapus = UIStyle.tombolBahaya("Hapus");
        btnHapus.setVisible(bisaHapus);
        UIStyle.barisPenuh(form, b++, UIStyle.barisTombol(btnSimpan, btnBaru, btnHapus));
        UIStyle.pengisi(form, b);
        JPanel kartuForm = UIStyle.kartu("Form Anggota");
        kartuForm.add(form, BorderLayout.CENTER);
        kartuForm.setPreferredSize(new Dimension(360, 0));

        UIStyle.sembunyikanKolom(tabel, 0);
        JPanel cari = new JPanel(new BorderLayout(6, 0));
        cari.add(new JLabel("Cari:"), BorderLayout.WEST);
        cari.add(txtCari, BorderLayout.CENTER);
        cari.add(lblJumlah, BorderLayout.EAST);
        JPanel kartuTabel = UIStyle.kartu("Daftar Anggota");
        kartuTabel.add(UIStyle.scroll(tabel), BorderLayout.CENTER);
        kartuTabel.add(cari, BorderLayout.SOUTH);

        add(kartuForm, BorderLayout.WEST);
        add(kartuTabel, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpan());
        btnBaru.addActionListener(e -> bersihkan());
        btnHapus.addActionListener(e -> hapus());
        UIStyle.klikGanda(tabel, this::muatKeForm);
        JPopupMenu popup = new JPopupMenu();
        popup.add(UIStyle.itemMenu("Ubah", this::muatKeForm));
        popup.add(UIStyle.itemMenu("Lihat status pinjam", this::lihatStatus));
        if (bisaHapus) {
            popup.addSeparator();
            popup.add(UIStyle.itemMenu("Hapus", this::hapus));
        }
        UIStyle.pasangPopup(tabel, popup);
        UIStyle.shortcutStandar(this, this::simpan, txtCari);
        bersihkan();
    }

    @Override
    public void refresh() {
        try {
            data = service.getAll();
            model.setRowCount(0);
            for (Anggota a : data) {
                model.addRow(new Object[]{a.getId(), a.getNoInduk(), a.getNama(), a.getJenis(), a.getKontak()});
            }
            lblJumlah.setText("  " + data.size() + " anggota");
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    private Anggota terpilih() {
        int id = UIStyle.idTerpilih(tabel);
        return data.stream().filter(a -> a.getId() == id).findFirst().orElse(null);
    }

    private void muatKeForm() {
        Anggota a = terpilih();
        if (a == null) {
            return;
        }
        idEdit = a.getId();
        txtNoInduk.setText(a.getNoInduk());
        txtNama.setText(a.getNama());
        cmbJenis.setSelectedItem(a.getJenis());
        txtKontak.setText(a.getKontak());
        lblMode.setText("Ubah anggota " + a.getNoInduk());
    }

    private void lihatStatus() {
        Anggota a = terpilih();
        if (a == null) {
            return;
        }
        try {
            int aktif = service.getBukuSedangDipinjam(a.getId());
            long denda = service.getDendaBelumLunas(a.getId());
            UIStyle.info(this, a.getNama() + "\n\nSedang meminjam: " + aktif + " / " + Konstanta.MAX_PINJAM_AKTIF
                    + " buku\nDenda belum lunas: " + FormatUtil.rupiah(denda)
                    + "\n\nStatus: " + (denda > 0 || aktif >= Konstanta.MAX_PINJAM_AKTIF
                    ? "TIDAK BISA meminjam" : "Boleh meminjam"));
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    private void simpan() {
        Anggota a = new Anggota(idEdit, txtNoInduk.getText(), txtNama.getText(),
                (String) cmbJenis.getSelectedItem(), txtKontak.getText());
        try {
            service.simpan(a);
            UIStyle.info(this, "Data anggota berhasil disimpan.");
            bersihkan();
            refresh();
        } catch (ValidasiException e) {
            UIStyle.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    private void hapus() {
        if (!bisaHapus) {
            return;
        }
        Anggota a = terpilih();
        if (a == null) {
            UIStyle.peringatan(this, "Pilih anggota yang akan dihapus.");
            return;
        }
        if (!UIStyle.konfirmasi(this, "Hapus anggota " + a.getNama() + "?")) {
            return;
        }
        try {
            service.hapus(a.getId());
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
        txtNoInduk.setText("");
        txtNama.setText("");
        txtKontak.setText("");
        cmbJenis.setSelectedIndex(0);
        lblMode.setText("Tambah anggota baru");
        tabel.clearSelection();
    }
}
