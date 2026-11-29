
package view.panel;

import exception.ValidasiException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.DetailPeminjaman;
import model.Peminjaman;
import model.Pengembalian;
import service.PengembalianService;
import util.FormatUtil;~
import view.Refreshable;

public class PengembalianPanel extends JPanel implements Refreshable {

    private final PengembalianService service = new PengembalianService();

    private final List<Peminjaman> daftarAktif = new ArrayList<>();
    private final List<DetailPeminjaman> daftarDetail = new ArrayList<>();
    private final List<Pengembalian> daftarDenda = new ArrayList<>();
    private final List<Pengembalian> daftarRiwayat = new ArrayList<>();

    private final DefaultTableModel modelAktif = new DefaultTableModel(
            new Object[]{"ID", "Kode Pinjam", "No. Induk", "Nama Anggota",
                    "Rencana Kembali", "Buku Aktif", "Terlambat", "Estimasi Denda"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel modelDetail = new DefaultTableModel(
            new Object[]{"Kembali?", "ID Detail", "Kode Buku", "Judul Buku",
                    "Kondisi Saat Pinjam", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 0;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 0 ? Boolean.class : Object.class;
        }
    };

    private final DefaultTableModel modelDenda = new DefaultTableModel(
            new Object[]{"ID", "Kode Pinjam", "No. Induk", "Nama Anggota",
                    "Tanggal Kembali", "Hari Terlambat", "Jumlah Buku",
                    "Denda", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel modelRiwayat = new DefaultTableModel(
            new Object[]{"ID", "Kode Pinjam", "Nama Anggota",
                    "Tanggal Kembali", "Jumlah Buku", "Hari Terlambat",
                    "Denda", "Status Denda", "Petugas"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabelAktif = new JTable(modelAktif);
    private final JTable tabelDetail = new JTable(modelDetail);
    private final JTable tabelDenda = new JTable(modelDenda);
    private final JTable tabelRiwayat = new JTable(modelRiwayat);

    private final JTextArea txtCatatan = new JTextArea(3, 30);

    public PengembalianPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        buatTampilan();
        refresh();
    }

    private void buatTampilan() {
        JLabel judul = new JLabel("TRANSAKSI PENGEMBALIAN BUKU");
        judul.setFont(judul.getFont().deriveFont(20f));
        add(judul, BorderLayout.NORTH);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Proses Pengembalian", buatTabPengembalian());
        tab.addTab("Denda Belum Lunas", buatTabDenda());
        tab.addTab("Riwayat Pengembalian", buatTabRiwayat());

        add(tab, BorderLayout.CENTER);
    }

    private JPanel buatTabPengembalian() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        aturTabel(tabelAktif);
        aturTabel(tabelDetail);

        tabelAktif.getSelectionModel().setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabelAktif.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                muatDetailTerpilih();
            }
        });

        JPanel atas = new JPanel(new BorderLayout(5, 5));
        atas.setBorder(BorderFactory.createTitledBorder(
                "Daftar Peminjaman Aktif"));

        atas.add(new JScrollPane(tabelAktif), BorderLayout.CENTER);

        JButton btnMuat = new JButton("Muat Ulang");
        JPanel barisTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        barisTombol.add(btnMuat);
        atas.add(barisTombol, BorderLayout.SOUTH);

        JPanel bawah = new JPanel(new BorderLayout(5, 5));
        bawah.setBorder(BorderFactory.createTitledBorder(
                "Pilih Buku yang Dikembalikan"));

        bawah.add(new JScrollPane(tabelDetail), BorderLayout.CENTER);

        JPanel panelCatatan = new JPanel(new BorderLayout(5, 5));
        panelCatatan.add(new JLabel("Catatan kondisi buku:"), BorderLayout.NORTH);
        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);
        panelCatatan.add(new JScrollPane(txtCatatan), BorderLayout.CENTER);

        JButton btnProses = new JButton("Proses Pengembalian");
        JButton btnPilihSemua = new JButton("Pilih Semua Buku");

        JPanel tombolBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombolBawah.add(btnPilihSemua);
        tombolBawah.add(btnProses);

        JPanel bagianBawah = new JPanel(new BorderLayout(5, 5));
        bagianBawah.add(panelCatatan, BorderLayout.CENTER);
        bagianBawah.add(tombolBawah, BorderLayout.SOUTH);

        bawah.add(bagianBawah, BorderLayout.SOUTH);

        panel.add(atas, BorderLayout.NORTH);
        panel.add(bawah, BorderLayout.CENTER);

        btnMuat.addActionListener(e -> refresh());

        btnPilihSemua.addActionListener(e -> {
            for (int i = 0; i < modelDetail.getRowCount(); i++) {
                modelDetail.setValueAt(true, i, 0);
            }
        });

        btnProses.addActionListener(e -> prosesPengembalian());

        return panel;
    }

    private JPanel buatTabDenda() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        aturTabel(tabelDenda);
        panel.add(new JScrollPane(tabelDenda), BorderLayout.CENTER);

        JButton btnMuat = new JButton("Muat Ulang");
        JButton btnLunasi = new JButton("Lunasi Denda");

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(btnMuat);
        tombol.add(btnLunasi);

        panel.add(tombol, BorderLayout.SOUTH);

        btnMuat.addActionListener(e -> muatDenda());
        btnLunasi.addActionListener(e -> lunasiDenda());

        return panel;
    }

    private JPanel buatTabRiwayat() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        aturTabel(tabelRiwayat);
        panel.add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);

        JButton btnMuat = new JButton("Muat Ulang");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(btnMuat);

        panel.add(tombol, BorderLayout.SOUTH);

        btnMuat.addActionListener(e -> muatRiwayat());

        return panel;
    }

    private void aturTabel(JTable tabel) {
        tabel.setRowHeight(25);
        tabel.setAutoCreateRowSorter(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void muatDetailTerpilih() {
        modelDetail.setRowCount(0);
        daftarDetail.clear();

        int baris = tabelAktif.getSelectedRow();
        if (baris < 0) {
            return;
        }

        int indeks = tabelAktif.convertRowIndexToModel(baris);
        Peminjaman pinjam = daftarAktif.get(indeks);

        try {
            List<DetailPeminjaman> hasil =
                    service.getDetail(pinjam.getId());

            for (DetailPeminjaman detail : hasil) {
                if (detail.isDipinjam()) {
                    daftarDetail.add(detail);

                    modelDetail.addRow(new Object[]{
                            false,
                            detail.getId(),
                            detail.getKodeBuku(),
                            detail.getJudul(),
                            detail.getKondisiSaatPinjam(),
                            detail.getStatusItem()
                    });
                }
            }

            if (daftarDetail.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Tidak ada buku yang masih dipinjam.");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat detail: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesPengembalian() {
        int baris = tabelAktif.getSelectedRow();

        if (baris < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih transaksi peminjaman terlebih dahulu.");
            return;
        }

        List<DetailPeminjaman> dipilih = new ArrayList<>();

        for (int i = 0; i < modelDetail.getRowCount(); i++) {
            if (Boolean.TRUE.equals(modelDetail.getValueAt(i, 0))) {
                dipilih.add(daftarDetail.get(i));
            }
        }

        if (dipilih.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Centang minimal satu buku yang akan dikembalikan.");
            return;
        }

        int indeks = tabelAktif.convertRowIndexToModel(baris);
        Peminjaman pinjam = daftarAktif.get(indeks);

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Kembalikan " + dipilih.size()
                        + " buku dari transaksi " + pinjam.getKodePinjam() + "?",
                "Konfirmasi Pengembalian",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Pengembalian hasil = service.kembalikan(
                    pinjam.getId(),
                    dipilih,
                    txtCatatan.getText()
            );

            JOptionPane.showMessageDialog(this,
                    "Pengembalian berhasil.\n"
                            + "Jumlah buku: " + hasil.getJumlahBuku()
                            + "\nHari terlambat: " + hasil.getHariTerlambat()
                            + "\nDenda: " + FormatUtil.rupiah(hasil.getDenda())
                            + "\nStatus denda: " + hasil.getStatusDenda(),
                    "Pengembalian Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);

            txtCatatan.setText("");
            refresh();

        } catch (ValidasiException | SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Pengembalian gagal: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void lunasiDenda() {
        int baris = tabelDenda.getSelectedRow();

        if (baris < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data denda yang akan dilunasi.");
            return;
        }

        int indeks = tabelDenda.convertRowIndexToModel(baris);
        Pengembalian data = daftarDenda.get(indeks);

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Lunasi denda sebesar "
                        + FormatUtil.rupiah(data.getDenda())
                        + " untuk " + data.getNamaAnggota() + "?",
                "Konfirmasi Pelunasan",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.lunasiDenda(data.getId());

            JOptionPane.showMessageDialog(this,
                    "Denda berhasil dilunasi.");

            refresh();

        } catch (ValidasiException | SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Pelunasan gagal: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatDenda() {
        try {
            daftarDenda.clear();
            daftarDenda.addAll(service.getDendaBelumLunas());

            modelDenda.setRowCount(0);

            for (Pengembalian p : daftarDenda) {
                modelDenda.addRow(new Object[]{
                        p.getId(),
                        p.getKodePinjam(),
                        p.getNoInduk(),
                        p.getNamaAnggota(),
                        p.getTglKembali(),
                        p.getHariTerlambat(),
                        p.getJumlahBuku(),
                        FormatUtil.rupiah(p.getDenda()),
                        p.getStatusDenda()
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat denda: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatRiwayat() {
        try {
            daftarRiwayat.clear();
            daftarRiwayat.addAll(service.getRiwayat());

            modelRiwayat.setRowCount(0);

            for (Pengembalian p : daftarRiwayat) {
                modelRiwayat.addRow(new Object[]{
                        p.getId(),
                        p.getKodePinjam(),
                        p.getNamaAnggota(),
                        p.getTglKembali(),
                        p.getJumlahBuku(),
                        p.getHariTerlambat(),
                        FormatUtil.rupiah(p.getDenda()),
                        p.getStatusDenda(),
                        p.getNamaUser()
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat riwayat: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void refresh() {
        try {
            daftarAktif.clear();
            daftarAktif.addAll(service.getPeminjamanAktif());

            modelAktif.setRowCount(0);
            modelDetail.setRowCount(0);
            daftarDetail.clear();

            for (Peminjaman p : daftarAktif) {
                modelAktif.addRow(new Object[]{
                        p.getId(),
                        p.getKodePinjam(),
                        p.getNoInduk(),
                        p.getNamaAnggota(),
                        p.getTglRencanaKembali(),
                        p.getJumlahBukuAktif(),
                        p.getHariTerlambat(),
                        FormatUtil.rupiah(p.hitungDenda())
                });
            }

            muatDenda();
            muatRiwayat();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data pengembalian: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
}
