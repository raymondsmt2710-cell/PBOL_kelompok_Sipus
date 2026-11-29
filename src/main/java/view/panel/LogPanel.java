package view.panel;

import exception.ValidasiException;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.LogAktivitas;
import service.LaporanService;
import util.FormatUtil;
import view.Refreshable;
import view.UIStyle;

/** Riwayat aktivitas (login, tambah, ubah, hapus, transaksi) - khusus Admin. */
public class LogPanel extends JPanel implements Refreshable {

    private static final int BATAS = 500;

    private final LaporanService service = new LaporanService();
    private final DefaultTableModel model = UIStyle.model("ID", "Waktu", "User", "Aksi", "Keterangan");
    private final JTable tabel = UIStyle.tabel(model);
    private final JTextField txtCari = UIStyle.fieldFilter(tabel);
    private final JLabel lblInfo = new JLabel();

    public LogPanel() {
        setLayout(new BorderLayout(14, 14));
        setBorder(UIStyle.padding(20));
        add(UIStyle.header("Log Aktivitas", BATAS + " aktivitas terbaru di sistem"), BorderLayout.NORTH);

        UIStyle.sembunyikanKolom(tabel, 0);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(140);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(140);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(480);

        JButton btnMuat = UIStyle.tombolPrimary("Muat ulang");
        btnMuat.addActionListener(e -> refresh());
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        atas.add(new JLabel("Cari:"));
        atas.add(txtCari);
        atas.add(btnMuat);

        JPanel kartu = UIStyle.kartu(null);
        kartu.add(atas, BorderLayout.NORTH);
        kartu.add(UIStyle.scroll(tabel), BorderLayout.CENTER);
        kartu.add(lblInfo, BorderLayout.SOUTH);
        add(kartu, BorderLayout.CENTER);
        UIStyle.shortcutStandar(this, null, txtCari);
    }

    @Override
    public void refresh() {
        try {
            model.setRowCount(0);
            for (LogAktivitas l : service.getLog(BATAS)) {
                model.addRow(new Object[]{l.getId(), FormatUtil.tanggalJam(l.getWaktu()),
                    l.getNamaUser(), l.getAksi(), l.getKeterangan()});
            }
            lblInfo.setText(model.getRowCount() + " baris");
        } catch (ValidasiException e) {
            UIStyle.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            UIStyle.errorDb(this, e);
        }
    }
}
