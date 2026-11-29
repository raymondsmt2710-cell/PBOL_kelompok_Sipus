package view.panel;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.*;
import service.AuthService;
import service.LaporanService;
import util.FormatUtil;
import util.Konstanta;
import view.Refreshable;
import view.UIStyle;

public class DashboardPanel extends JPanel implements Refreshable {

    private final LaporanService service = new LaporanService();
    private final Consumer<String> navigasi;
    private final JLabel lblSapaan = new JLabel();
    private final JLabel[] nilai = new JLabel[4];
    private final JLabel[] keterangan = new JLabel[4];
    private final BarChartPanel grafik = new BarChartPanel("Buku terpopuler (jumlah dipinjam)");
    private final BarChartPanel grafikDenda = new BarChartPanel(
            "Denda tercatat " + Konstanta.HARI_GRAFIK_DENDA + " hari terakhir",
            "Belum ada pengembalian.", nilai -> FormatUtil.rupiah(nilai));

    public DashboardPanel(Consumer<String> navigasi) {
        this.navigasi = navigasi;
        setLayout(new BorderLayout(16, 16));
        setBorder(UIStyle.padding(20));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(UIStyle.header("Dashboard", "Ringkasan operasional perpustakaan hari ini"), BorderLayout.WEST);
        lblSapaan.setFont(UIStyle.FONT_TEBAL);
        atas.add(lblSapaan, BorderLayout.EAST);

        JPanel kartu = new JPanel(new GridLayout(1, 4, 14, 0));
        kartu.setOpaque(false);
        kartu.add(buatKartu(0, "Total Buku", UIStyle.PRIMARY, Konstanta.MENU_BUKU));
        kartu.add(buatKartu(1, "Sedang Dipinjam", UIStyle.SUCCESS, Konstanta.MENU_PENGEMBALIAN));
        kartu.add(buatKartu(2, "Anggota Terlambat", UIStyle.DANGER, Konstanta.MENU_PENGEMBALIAN));
        kartu.add(buatKartu(3, "Denda Belum Lunas", UIStyle.WARNING, Konstanta.MENU_PENGEMBALIAN));

        JPanel utara = new JPanel(new BorderLayout(0, 16));
        utara.setOpaque(false);
        utara.add(atas, BorderLayout.NORTH);
        utara.add(kartu, BorderLayout.CENTER);

        add(utara, BorderLayout.NORTH);
        add(buatAreaGrafik(), BorderLayout.CENTER);
    }

    /** Dua grafik Graphics2D berdampingan: buku terpopuler dan denda harian. */
    private JPanel buatAreaGrafik() {
        JPanel kiri = UIStyle.kartu(null);
        kiri.add(grafik, BorderLayout.CENTER);
        JPanel kanan = UIStyle.kartu(null);
        kanan.add(grafikDenda, BorderLayout.CENTER);
        kanan.setToolTipText("Total denda dari pengembalian per tanggal kembali (lunas maupun belum)");
        JPanel area = new JPanel(new GridLayout(1, 2, 14, 0));
        area.setOpaque(false);
        area.add(kiri);
        area.add(kanan);
        return area;
    }

    private JPanel buatKartu(int i, String judul, Color aksen, String tujuan) {
        JPanel p = UIStyle.kartu(null);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, aksen),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIStyle.GARIS), UIStyle.padding(14))));
        JLabel j = new JLabel(judul);
        j.setForeground(UIStyle.NETRAL);
        nilai[i] = new JLabel("-");
        nilai[i].setFont(UIStyle.FONT_ANGKA);
        nilai[i].setForeground(aksen);
        keterangan[i] = new JLabel(" ");
        keterangan[i].setFont(UIStyle.FONT_KECIL);
        p.add(j, BorderLayout.NORTH);
        p.add(nilai[i], BorderLayout.CENTER);
        p.add(keterangan[i], BorderLayout.SOUTH);
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.setToolTipText("Klik untuk membuka " + tujuan);
        p.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                navigasi.accept(tujuan);
            }
        });
        return p;
    }

    @Override
    public void refresh() {
        if (AuthService.getCurrentUser() != null) {
            lblSapaan.setText("Halo, " + AuthService.getCurrentUser().getNama() + "  •  "
                    + FormatUtil.tanggal(LocalDate.now()));
        }
        try {
            Map<String, Long> r = service.ringkasanDashboard();
            nilai[0].setText(String.valueOf(r.get("judul")));
            keterangan[0].setText(r.get("eksemplar") + " eksemplar, " + r.get("anggota") + " anggota");
            nilai[1].setText(String.valueOf(r.get("dipinjam")));
            keterangan[1].setText("eksemplar belum kembali");
            nilai[2].setText(String.valueOf(r.get("terlambat")));
            keterangan[2].setText("melewati batas " + Konstanta.MAX_HARI_PINJAM + " hari");
            nilai[3].setText(FormatUtil.rupiah(r.get("denda")));
            keterangan[3].setText(FormatUtil.rupiah(Konstanta.TARIF_DENDA_PER_HARI) + " per buku per hari");
            grafik.setData(service.bukuTerpopulerDashboard(7));
            grafikDenda.setData(service.dendaHarianDashboard());
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }
}
