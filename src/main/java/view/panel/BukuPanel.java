package view.panel;

import exception.ValidasiException;
import java.awt.*;
import java.sql.SQLException;
import java.time.Year;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Buku;
import model.KategoriBuku;
import service.BukuService;
import service.KategoriService;
import util.Konstanta;
import view.Refreshable;
import view.UIStyle;

public class BukuPanel extends JPanel implements Refreshable {

    private static final int KOLOM_TERSEDIA = 7;

    private final BukuService service = new BukuService();
    private final KategoriService kategoriService = new KategoriService();
    private final boolean bisaKelola;

    private final DefaultTableModel model = UIStyle.model(
            "ID", "Kode", "Judul", "Pengarang", "Penerbit", "Kategori", "Stok Total", "Tersedia");
    private final JTable tabel = UIStyle.tabel(model);

    private final JTextField txtKode = new JTextField(14);
    private final JTextField txtJudul = new JTextField(14);
    private final JTextField txtPengarang = new JTextField(14);
    private final JTextField txtPenerbit = new JTextField(14);
    private final JSpinner spnTahun = new JSpinner(new SpinnerNumberModel(Year.now().getValue(), 1900, Year.now().getValue(), 1));
    private final JSpinner spnStok = new JSpinner(new SpinnerNumberModel(1, 0, 1000, 1));
    private final JComboBox<KategoriBuku> cmbKategori = new JComboBox<>();

    private final JTextField txtCari = new JTextField(16);
    private final JComboBox<KategoriBuku> cmbFilter = new JComboBox<>();
    private final JLabel lblMode = new JLabel();
    private final JLabel lblJumlah = new JLabel();
    private int idEdit = 0;
    private List<Buku> dataTabel = List.of();

    public BukuPanel(boolean bisaKelola) {
        this.bisaKelola = bisaKelola;
        setLayout(new BorderLayout(14, 14));
        setBorder(UIStyle.padding(20));
        add(UIStyle.header("Master Buku", bisaKelola
                ? "Kelola koleksi buku, stok, dan kategori"
                : "Daftar koleksi buku (mode lihat - hanya Admin yang dapat mengubah)"), BorderLayout.NORTH);

        spnTahun.setEditor(new JSpinner.NumberEditor(spnTahun, "#"));

        if (bisaKelola) {
            add(buatForm(), BorderLayout.WEST);
        }
        add(buatTabel(), BorderLayout.CENTER);
        UIStyle.shortcutStandar(this, bisaKelola ? this::simpan : null, txtCari);
        bersihkan();
    }

    private JPanel buatForm() {
        JPanel form = new JPanel(new GridBagLayout());
        lblMode.setFont(UIStyle.FONT_TEBAL);
        int b = 0;
        UIStyle.barisPenuh(form, b++, lblMode);
        UIStyle.barisForm(form, b++, "Kode buku", txtKode);
        UIStyle.barisForm(form, b++, "Judul", txtJudul);
        UIStyle.barisForm(form, b++, "Pengarang", txtPengarang);
        UIStyle.barisForm(form, b++, "Penerbit", txtPenerbit);
        UIStyle.barisForm(form, b++, "Tahun terbit", spnTahun);
        UIStyle.barisForm(form, b++, "Kategori", cmbKategori);
        UIStyle.barisForm(form, b++, "Stok total", spnStok);
        JButton btnSimpan = UIStyle.tombolPrimary("Simpan");
        JButton btnBaru = UIStyle.tombolNetral("Baru");
        JButton btnHapus = UIStyle.tombolBahaya("Hapus");
        UIStyle.barisPenuh(form, b++, UIStyle.barisTombol(btnSimpan, btnBaru, btnHapus));
        JLabel catatan = new JLabel("<html><small>Stok tersedia otomatis menyesuaikan selisih stok total.</small></html>");
        catatan.setForeground(UIStyle.NETRAL);
        UIStyle.barisPenuh(form, b++, catatan);
        UIStyle.pengisi(form, b);

        btnSimpan.addActionListener(e -> simpan());
        btnBaru.addActionListener(e -> bersihkan());
        btnHapus.addActionListener(e -> hapus());

        JPanel kartu = UIStyle.kartu("Form Buku");
        kartu.add(form, BorderLayout.CENTER);
        kartu.setPreferredSize(new Dimension(360, 0));
        return kartu;
    }

    private JPanel buatTabel() {
        UIStyle.sembunyikanKolom(tabel, 0);
        tabel.setDefaultRenderer(Object.class, new StokRenderer());
        tabel.setDefaultRenderer(Integer.class, new StokRenderer());

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filter.add(new JLabel("Cari:"));
        filter.add(txtCari);
        filter.add(new JLabel("Kategori:"));
        filter.add(cmbFilter);
        JButton btnCari = UIStyle.tombolPrimary("Cari");
        filter.add(btnCari);
        txtCari.putClientProperty("JTextField.placeholderText", "kode / judul / pengarang");

        JLabel legenda = new JLabel("  ■ Stok menipis (≤ " + Konstanta.BATAS_STOK_MENIPIS + ")");
        legenda.setForeground(UIStyle.WARNING);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblJumlah, BorderLayout.WEST);
        bawah.add(legenda, BorderLayout.EAST);

        JPanel kartu = UIStyle.kartu("Daftar Buku");
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(filter, BorderLayout.CENTER);
        kartu.add(atas, BorderLayout.NORTH);
        kartu.add(UIStyle.scroll(tabel), BorderLayout.CENTER);
        kartu.add(bawah, BorderLayout.SOUTH);

        btnCari.addActionListener(e -> muatTabel());
        txtCari.addActionListener(e -> muatTabel());
        cmbFilter.addActionListener(e -> muatTabel());

        if (bisaKelola) {
            UIStyle.klikGanda(tabel, this::muatKeForm);
            JPopupMenu popup = new JPopupMenu();
            popup.add(UIStyle.itemMenu("Ubah", this::muatKeForm));
            popup.add(UIStyle.itemMenu("Hapus", this::hapus));
            UIStyle.pasangPopup(tabel, popup);
        }
        return kartu;
    }

    @Override
    public void refresh() {
        try {
            List<KategoriBuku> daftar = kategoriService.getAll();
            Object pilihFilter = cmbFilter.getSelectedItem();
            ActionListenerGuard.tanpaEvent(cmbFilter, () -> {
                cmbFilter.removeAllItems();
                cmbFilter.addItem(new KategoriBuku(0, "Semua"));
                daftar.forEach(cmbFilter::addItem);
                pilihKategori(cmbFilter, pilihFilter instanceof KategoriBuku ? ((KategoriBuku) pilihFilter).getId() : 0);
            });
            cmbKategori.removeAllItems();
            daftar.forEach(cmbKategori::addItem);
            muatTabel();
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    private void muatTabel() {
        KategoriBuku kat = (KategoriBuku) cmbFilter.getSelectedItem();
        try {
            List<Buku> data = (kat == null || kat.getId() == 0)
                    ? service.cari(txtCari.getText())
                    : service.cari(txtCari.getText(), kat.getId());
            dataTabel = data;
            model.setRowCount(0);
            int menipis = 0;
            for (Buku b : data) {
                model.addRow(new Object[]{b.getId(), b.getKodeBuku(), b.getJudul(), b.getPengarang(),
                    b.getPenerbit(), b.getNamaKategori(), b.getStokTotal(), b.getStokTersedia()});
                if (b.isStokMenipis()) {
                    menipis++;
                }
            }
            lblJumlah.setText(data.size() + " judul, " + menipis + " stok menipis");
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    private void muatKeForm() {
        int id = UIStyle.idTerpilih(tabel);
        Buku b = dataTabel.stream().filter(x -> x.getId() == id).findFirst().orElse(null);
        if (b == null) {
            return;
        }
        idEdit = b.getId();
        txtKode.setText(b.getKodeBuku());
        txtJudul.setText(b.getJudul());
        txtPengarang.setText(b.getPengarang());
        txtPenerbit.setText(b.getPenerbit());
        spnTahun.setValue(b.getTahunTerbit());
        spnStok.setValue(b.getStokTotal());
        pilihKategori(cmbKategori, b.getIdKategori());
        lblMode.setText("Ubah buku " + b.getKodeBuku() + " (" + b.getSedangDipinjam() + " sedang dipinjam)");
        txtJudul.requestFocusInWindow();
    }

    private void simpan() {
        KategoriBuku kat = (KategoriBuku) cmbKategori.getSelectedItem();
        Buku b = new Buku(idEdit, txtKode.getText(), txtJudul.getText(), txtPengarang.getText(),
                txtPenerbit.getText(), (Integer) spnTahun.getValue(), kat == null ? 0 : kat.getId(),
                (Integer) spnStok.getValue(), 0);
        try {
            service.simpan(b);
            UIStyle.info(this, "Buku " + b.getKodeBuku() + " berhasil disimpan.");
            bersihkan();
            muatTabel();
        } catch (ValidasiException e) {
            UIStyle.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    private void hapus() {
        int id = UIStyle.idTerpilih(tabel);
        if (id < 0) {
            UIStyle.peringatan(this, "Pilih buku yang akan dihapus.");
            return;
        }
        if (!UIStyle.konfirmasi(this, "Hapus buku terpilih?")) {
            return;
        }
        try {
            service.hapus(id);
            bersihkan();
            muatTabel();
        } catch (ValidasiException e) {
            UIStyle.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    private void bersihkan() {
        idEdit = 0;
        txtKode.setText("");
        txtJudul.setText("");
        txtPengarang.setText("");
        txtPenerbit.setText("");
        spnTahun.setValue(Year.now().getValue());
        spnStok.setValue(1);
        lblMode.setText("Tambah buku baru");
        tabel.clearSelection();
    }

    private static void pilihKategori(JComboBox<KategoriBuku> cmb, int id) {
        for (int i = 0; i < cmb.getItemCount(); i++) {
            if (cmb.getItemAt(i).getId() == id) {
                cmb.setSelectedIndex(i);
                return;
            }
        }
    }

    private class StokRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            if (!sel) {
                Object tersedia = model.getValueAt(t.convertRowIndexToModel(row), KOLOM_TERSEDIA);
                boolean menipis = tersedia instanceof Integer && (Integer) tersedia <= Konstanta.BATAS_STOK_MENIPIS;
                c.setBackground(menipis ? UIStyle.BARIS_KUNING : t.getBackground());
                c.setForeground(menipis ? UIStyle.TEKS_GELAP : t.getForeground());
            }
            setHorizontalAlignment(v instanceof Integer ? CENTER : LEFT);
            return c;
        }
    }
}
