package view.panel;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntFunction;
import javax.swing.JPanel;
import javax.swing.UIManager;
import view.UIStyle;

/** Grafik batang horizontal yang digambar manual dengan Graphics2D. */
public class BarChartPanel extends JPanel {

    private final String judul;
    private final String pesanKosong;
    /** Cara menampilkan angka di ujung batang, misalnya "5" atau "Rp 5.000". */
    private final IntFunction<String> formatNilai;
    private Map<String, Integer> data = new LinkedHashMap<>();

    public BarChartPanel(String judul) {
        this(judul, "Belum ada data peminjaman.", String::valueOf);
    }

    /** Constructor overloading: grafik dengan pesan kosong dan format angka sendiri. */
    public BarChartPanel(String judul, String pesanKosong, IntFunction<String> formatNilai) {
        this.judul = judul;
        this.pesanKosong = pesanKosong;
        this.formatNilai = formatNilai;
        setOpaque(false);
        setPreferredSize(new Dimension(400, 280));
    }

    public void setData(Map<String, Integer> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Color teks = UIManager.getColor("Label.foreground");
        if (teks == null) {
            teks = UIStyle.TEKS_GELAP;
        }

        g.setFont(UIStyle.FONT_TEBAL);
        g.setColor(teks);
        g.drawString(judul, 4, 18);

        if (data == null || data.isEmpty()) {
            g.setFont(UIStyle.FONT_BIASA);
            g.setColor(UIStyle.NETRAL);
            g.drawString(pesanKosong, 4, 48);
            g.dispose();
            return;
        }

        int max = Math.max(1, data.values().stream().mapToInt(Integer::intValue).max().orElse(1));
        int labelW = Math.min(280, getWidth() / 3);
        int kiri = labelW + 12;
        int kanan = lebarNilaiTerpanjang(g) + 16;
        int atas = 36;
        int tinggiBatang = Math.max(18, Math.min(34, (getHeight() - atas - 10) / data.size() - 10));
        int jarak = tinggiBatang + 10;
        int lebarArea = Math.max(10, getWidth() - kiri - kanan);

        g.setFont(UIStyle.FONT_BIASA);
        FontMetrics fm = g.getFontMetrics();
        int i = 0;
        for (Map.Entry<String, Integer> e : data.entrySet()) {
            int y = atas + i * jarak;
            String label = potong(e.getKey(), fm, labelW);
            g.setColor(teks);
            g.drawString(label, kiri - 10 - fm.stringWidth(label), y + tinggiBatang / 2 + fm.getAscent() / 2 - 2);

            int w = (int) Math.round((double) e.getValue() / max * lebarArea);
            g.setColor(new Color(219, 234, 254));
            g.fillRoundRect(kiri, y, lebarArea, tinggiBatang, 8, 8);
            if (e.getValue() > 0) { // nilai 0 tidak digambar batangnya
                g.setPaint(new GradientPaint(kiri, 0, UIStyle.PRIMARY, kiri + w, 0, new Color(96, 165, 250)));
                g.fillRoundRect(kiri, y, Math.max(w, 6), tinggiBatang, 8, 8);
            }

            g.setColor(teks);
            g.setFont(UIStyle.FONT_TEBAL);
            g.drawString(formatNilai.apply(e.getValue()), kiri + lebarArea + 8, y + tinggiBatang / 2 + fm.getAscent() / 2 - 2);
            g.setFont(UIStyle.FONT_BIASA);
            i++;
        }
        g.dispose();
    }

    private int lebarNilaiTerpanjang(Graphics2D g) {
        FontMetrics fm = g.getFontMetrics(UIStyle.FONT_TEBAL);
        int lebar = 0;
        for (int v : data.values()) {
            lebar = Math.max(lebar, fm.stringWidth(formatNilai.apply(v)));
        }
        return lebar;
    }

    private String potong(String s, FontMetrics fm, int max) {
        if (fm.stringWidth(s) <= max) {
            return s;
        }
        while (s.length() > 1 && fm.stringWidth(s + "...") > max) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "...";
    }
}
