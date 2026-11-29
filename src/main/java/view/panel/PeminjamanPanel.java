package view.panel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import model.Anggota;
import model.Buku;
import model.DetailPeminjaman;
import service.AnggotaService;
import service.BukuService;
import service.PeminjamanService;
import util.Konstanta;
import view.Refreshable;

public class PeminjamanPanel extends JPanel implements Refreshable {

    private final AnggotaService anggotaService = new AnggotaService();
    private final BukuService bukuService = new BukuService();
    private final PeminjamanService peminjamanService = new PeminjamanService();

    private final JTextField txtCariAnggota = new JTextField(15);
    private final JComboBox<Anggota> cbAnggota = new JComboBox<>();

    private final JTextField txtCariBuku = new JTextField(15);
    private final JComboBox<Buku> cbBuku = new JComboBox<>();

    private final JComboBox<String> cbKondisi =
            new JComboBox<>(new String[]{"BAIK", "RUSAK RINGAN"});

    private final JSpinner spLamaHari = new JSpinner(
            new SpinnerNumberModel(7, 1, Konstanta.MAX_HARI_PINJAM, 1)
    );

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new Object[]{"Kode Buku", "Judul Buku", "Kondisi Saat Dipinjam"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabelKeranjang = new JTable(modelTabel);
    private final List<DetailPeminjaman> keranjang = new ArrayList<>();

    public PeminjamanPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        buatTampilan();
        refresh();
    }

    private void buatTampilan() {
        JLabel judul = new JLabel("TRANSAKSI PEMINJAMAN BUKU");
        judul.setFont(judul.getFont().deriveFont(20f));

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(judul, BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridLayout(4, 1, 5, 5));
        panelForm.setBorder(BorderFactory.createTitledBorder("Data Peminjaman"));

        JPanel barisAnggota = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCariAnggota = new JButton("Cari Anggota");
        barisAnggota.add(new JLabel("Cari Anggota:"));
        barisAnggota.add(txtCariAnggota);
        barisAnggota.add(btnCariAnggota);
        barisAnggota.add(new JLabel("Pilih Anggota:"));
        barisAnggota.add(cbAnggota);

        JPanel barisBuku = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCariBuku = new JButton("Cari Buku");
        barisBuku.add(new JLabel("Cari Buku:"));
        barisBuku.add(txtCariBuku);
        barisBuku.add(btnCariBuku);
        barisBuku.add(new JLabel("Pilih Buku:"));
        barisBuku.add(cbBuku);

        JPanel barisKondisi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barisKondisi.add(new JLabel("Kondisi Buku:"));
        barisKondisi.add(cbKondisi);
        JButton btnTambah = new JButton("Tambah ke Keranjang");
        barisKondisi.add(btnTambah);

        JPanel barisLama = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barisLama.add(new JLabel("Lama Peminjaman (hari):"));
        barisLama.add(spLamaHari);

        panelForm.add(barisAnggota);
        panelForm.add(barisBuku);
        panelForm.add(barisKondisi);
        panelForm.add(barisLama);

        panelAtas.add(panelForm, BorderLayout.CENTER);
        add(panelAtas, BorderLayout.NORTH);

        tabelKeranjang.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(tabelKeranjang);
        scroll.setBorder(BorderFactory.createTitledBorder("Keranjang Buku"));
        add(scroll, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnHapus = new JButton("Hapus dari Keranjang");
        JButton btnSimpan = new JButton("Simpan Peminjaman");
        JButton btnBersihkan = new JButton("Bersihkan");

        panelBawah.add(btnHapus);
        panelBawah.add(btnBersihkan);
        panelBawah.add(btnSimpan);
        add(panelBawah, BorderLayout.SOUTH);

        btnCariAnggota.addActionListener(e -> cariAnggota());
        btnCariBuku.addActionListener(e -> cariBuku());
        btnTambah.addActionListener(e -> tambahBuku());
        btnHapus.addActionListener(e -> hapusBuku());
        btnBersihkan.addActionListener(e -> bersihkanKeranjang());
        btnSimpan.addActionListener(e -> simpanPeminjaman());
    }

    private void cariAnggota() {
        try {
            String keyword = txtCariAnggota.getText().trim();
            List<Anggota> hasil = anggotaService.cari(keyword);

            DefaultComboBoxModel<Anggota> comboModel = new DefaultComboBoxModel<>();
            for (Anggota anggota : hasil) {
                comboModel.addElement(anggota);
            }

            cbAnggota.setModel(comboModel);

            if (hasil.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Anggota tidak ditemukan.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mencari anggota: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cariBuku() {
        try {
            String keyword = txtCariBuku.getText().trim();
            List<Buku> hasil = bukuService.cari(keyword);

            DefaultComboBoxModel<Buku> comboModel = new DefaultComboBoxModel<>();
            for (Buku buku : hasil) {
                if (buku.getStokTersedia() > 0) {
                    comboModel.addElement(buku);
                }
            }

            cbBuku.setModel(comboModel);

            if (comboModel.getSize() == 0) {
                JOptionPane.showMessageDialog(this,
                        "Buku tersedia tidak ditemukan.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mencari buku: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tambahBuku() {
        Buku buku = (Buku) cbBuku.getSelectedItem();

        if (buku == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih buku terlebih dahulu.");
            return;
        }

        for (DetailPeminjaman detail : keranjang) {
            if (detail.getIdBuku() == buku.getId()) {
                JOptionPane.showMessageDialog(this,
                        "Buku tersebut sudah ada di keranjang.");
                return;
            }
        }

        String kondisi = (String) cbKondisi.getSelectedItem();
        DetailPeminjaman detail = new DetailPeminjaman(buku, kondisi);

        keranjang.add(detail);
        modelTabel.addRow(new Object[]{
                detail.getKodeBuku(),
                detail.getJudul(),
                detail.getKondisiSaatPinjam()
        });
    }

    private void hapusBuku() {
        int baris = tabelKeranjang.getSelectedRow();

        if (baris < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih buku di keranjang yang ingin dihapus.");
            return;
        }

        keranjang.remove(baris);
        modelTabel.removeRow(baris);
    }

    private void bersihkanKeranjang() {
        keranjang.clear();
        modelTabel.setRowCount(0);
    }

    private void simpanPeminjaman() {
        Anggota anggota = (Anggota) cbAnggota.getSelectedItem();

        if (anggota == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih anggota yang akan meminjam.");
            return;
        }

        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Keranjang buku masih kosong.");
            return;
        }

        int lamaHari = (Integer) spLamaHari.getValue();

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Simpan transaksi peminjaman untuk "
                        + anggota.getNama() + "?",
                "Konfirmasi Peminjaman",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            peminjamanService.simpan(anggota, new ArrayList<>(keranjang), lamaHari);

            JOptionPane.showMessageDialog(this,
                    "Peminjaman berhasil disimpan.");

            bersihkanKeranjang();
            refresh();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Peminjaman gagal: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void refresh() {
        try {
            List<Anggota> daftarAnggota = anggotaService.cari("");
            DefaultComboBoxModel<Anggota> modelAnggota =
                    new DefaultComboBoxModel<>();

            for (Anggota anggota : daftarAnggota) {
                modelAnggota.addElement(anggota);
            }

            cbAnggota.setModel(modelAnggota);

            List<Buku> daftarBuku = bukuService.getTersedia();
            DefaultComboBoxModel<Buku> modelBuku =
                    new DefaultComboBoxModel<>();

            for (Buku buku : daftarBuku) {
                modelBuku.addElement(buku);
            }

            cbBuku.setModel(modelBuku);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data peminjaman: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
}