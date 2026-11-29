package view.panel;

import exception.ValidasiException;
import export.CsvExporter;
import export.LaporanExporter;
import export.TxtExporter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import model.KategoriBuku;
import service.KategoriService;
import service.LaporanService;
import service.LaporanService.JenisLaporan;
import util.FormatUtil;
import util.Konstanta;
import view.Refreshable;
import view.UIStyle;

public class LaporanPanel extends JPanel implements Refreshable {

    private static final String SEMUA = "Semua";

    private final LaporanService service = new LaporanService();
    private final KategoriService kategoriService = new KategoriService();

    private final JComboBox<JenisLaporan> cmbJenis = new JComboBox<>(JenisLaporan.values());
    private final JSpinner spnDari = UIStyle.spinnerTanggal(LocalDate.now().withDayOfMonth(1));
    private final JSpinner spnSampai = UIStyle.spinnerTanggal(LocalDate.now());
    private final JComboBox<KategoriBuku> cmbKategori = new JComboBox<>();
    private final JComboBox<String> cmbStatus = new JComboBox<>();
    private final DefaultTableModel model = UIStyle.model();
    private final JTable tabel = UIStyle.tabel(model);
    private final JLabel lblInfo = new JLabel(" ");
    private List<String[]> hasil = new ArrayList<>();
    private JenisLaporan jenisTampil;

    public LaporanPanel() {
        setLayout(new BorderLayout(14, 14));
        setBorder(UIStyle.padding(20));
        add(UIStyle.header("Laporan", "Filter data lalu ekspor ke .csv atau .txt"), BorderLayout.NORTH);

        JPanel filter = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        Object[][] isi = {
            {"Jenis laporan", cmbJenis}, {"Dari", spnDari}, {"Sampai", spnSampai},
            {"Kategori", cmbKategori}, {"Status", cmbStatus}};
        for (int i = 0; i < isi.length; i++) {
            g.gridx = i;
            g.gridy = 0;
            filter.add(new JLabel((String) isi[i][0]), g);
            g.gridy = 1;
            filter.add((Component) isi[i][1], g);
        }
        JButton btnTampil = UIStyle.tombolPrimary("Tampilkan");
        JButton btnCsv = UIStyle.tombolSukses("Ekspor CSV");
        JButton btnTxt = UIStyle.tombolNetral("Ekspor TXT");
        g.gridx = 0;
        g.gridy = 2;
        g.gridwidth = isi.length;
        g.insets = new Insets(10, 0, 0, 0);
        filter.add(UIStyle.barisTombol(btnTampil, btnCsv, btnTxt), g);
        g.gridx = isi.length;
        g.gridy = 0;
        g.gridwidth = 1;
        g.weightx = 1;
        filter.add(Box.createHorizontalGlue(), g);

        JPanel kartuFilter = UIStyle.kartu("Filter");
        kartuFilter.add(filter, BorderLayout.CENTER);

        JPanel kartuHasil = UIStyle.kartu("Hasil");
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        kartuHasil.add(UIStyle.scroll(tabel), BorderLayout.CENTER);
        kartuHasil.add(lblInfo, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 14));
        tengah.add(kartuFilter, BorderLayout.NORTH);
        tengah.add(kartuHasil, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        cmbJenis.addActionListener(e -> aturFilter());
        btnTampil.addActionListener(e -> tampilkan());
        // Polymorphism: tombol berbeda hanya memberi objek exporter berbeda
        btnCsv.addActionListener(e -> ekspor(new CsvExporter()));
        btnTxt.addActionListener(e -> ekspor(new TxtExporter()));
        aturFilter();
    }

    @Override
    public void refresh() {
        try {
            Object dipilih = cmbKategori.getSelectedItem();
            cmbKategori.removeAllItems();
            cmbKategori.addItem(new KategoriBuku(0, SEMUA));
            for (KategoriBuku k : kategoriService.getAll()) {
                cmbKategori.addItem(k);
                if (dipilih instanceof KategoriBuku && ((KategoriBuku) dipilih).getId() == k.getId()) {
                    cmbKategori.setSelectedItem(k);
                }
            }
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    /** Mengaktifkan filter yang relevan untuk tiap jenis laporan. */
    private void aturFilter() {
        JenisLaporan j = (JenisLaporan) cmbJenis.getSelectedItem();
        boolean pakaiTanggal = j != JenisLaporan.ANGGOTA_TERLAMBAT;
        spnDari.setEnabled(pakaiTanggal);
        spnSampai.setEnabled(pakaiTanggal);
        cmbKategori.setEnabled(j == JenisLaporan.BUKU_TERPOPULER);
        cmbStatus.removeAllItems();
        cmbStatus.addItem(SEMUA);
        if (j == JenisLaporan.PEMINJAMAN) {
            cmbStatus.addItem(Konstanta.STATUS_DIPINJAM);
            cmbStatus.addItem(Konstanta.STATUS_DIKEMBALIKAN);
        } else if (j == JenisLaporan.REKAP_DENDA) {
            cmbStatus.addItem(Konstanta.DENDA_BELUM_LUNAS);
            cmbStatus.addItem(Konstanta.DENDA_LUNAS);
        }
        cmbStatus.setEnabled(cmbStatus.getItemCount() > 1);
    }

    private void tampilkan() {
        JenisLaporan j = (JenisLaporan) cmbJenis.getSelectedItem();
        KategoriBuku kat = (KategoriBuku) cmbKategori.getSelectedItem();
        String status = (String) cmbStatus.getSelectedItem();
        try {
            hasil = service.tampilkan(j, UIStyle.getTanggal(spnDari), UIStyle.getTanggal(spnSampai),
                    kat == null ? 0 : kat.getId(), SEMUA.equals(status) ? null : status);
            jenisTampil = j;
            model.setColumnIdentifiers(j.getHeader());
            model.setRowCount(0);
            for (String[] r : hasil) {
                model.addRow(r);
            }
            lblInfo.setText(hasil.size() + " baris  •  " + keterangan());
        } catch (ValidasiException e) {
            UIStyle.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }

    private String keterangan() {
        if (jenisTampil == JenisLaporan.ANGGOTA_TERLAMBAT) {
            return "Per " + FormatUtil.tanggal(LocalDate.now());
        }
        String ket = "Periode " + FormatUtil.tanggal(UIStyle.getTanggal(spnDari)) + " s.d. "
                + FormatUtil.tanggal(UIStyle.getTanggal(spnSampai));
        if (cmbKategori.isEnabled() && cmbKategori.getSelectedIndex() > 0) {
            ket += ", kategori " + cmbKategori.getSelectedItem();
        }
        if (cmbStatus.isEnabled() && cmbStatus.getSelectedIndex() > 0) {
            ket += ", status " + cmbStatus.getSelectedItem();
        }
        return ket;
    }

    private void ekspor(LaporanExporter exporter) {
        if (jenisTampil == null || hasil.isEmpty()) {
            UIStyle.peringatan(this, "Tidak ada data untuk diekspor. Klik Tampilkan dulu.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan laporan sebagai " + exporter.getDeskripsi());
        fc.setFileFilter(new FileNameExtensionFilter(exporter.getDeskripsi(), exporter.getEkstensi().substring(1)));
        fc.setSelectedFile(new File("laporan-" + jenisTampil.name().toLowerCase().replace('_', '-')
                + "-" + LocalDate.now() + exporter.getEkstensi()));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            File f = service.ekspor(exporter, jenisTampil, keterangan(), hasil, fc.getSelectedFile());
            UIStyle.info(this, "Laporan tersimpan:\n" + f.getAbsolutePath());
        } catch (ValidasiException e) {
            UIStyle.peringatan(this, e.getMessage());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal menulis file: " + e.getMessage(),
                    "Ekspor Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}
