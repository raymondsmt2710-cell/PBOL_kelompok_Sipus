package view;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import model.User;
import service.AuthService;
import util.Konstanta;
import view.panel.*;

/**
 * Jendela utama: JMenuBar + sidebar + CardLayout.
 * Menu yang muncul berasal dari user.getMenuDiizinkan() (polymorphism).
 */
public class MainFrame extends JFrame {

    private final User user;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel konten = new JPanel(cardLayout);
    private final Map<String, JPanel> halaman = new LinkedHashMap<>();
    private final Map<String, JLabel> itemSidebar = new LinkedHashMap<>();
    private String menuAktif;

    public MainFrame(User user) {
        this.user = user;
        setTitle(Konstanta.APP_NAME + " - " + Konstanta.APP_FULL + "  |  " + user);
        setIconImage(UIStyle.ikonAplikasi());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setSize(1280, 760);
        setLocationRelativeTo(null);

        for (String menu : user.getMenuDiizinkan()) {
            JPanel p = buatHalaman(menu);
            halaman.put(menu, p);
            konten.add(p, menu);
        }

        setLayout(new BorderLayout());
        add(buatSidebar(), BorderLayout.WEST);
        add(konten, BorderLayout.CENTER);
        setJMenuBar(buatMenuBar());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keluar();
            }
        });
        tampilkan(Konstanta.MENU_DASHBOARD);
    }

    private JPanel buatHalaman(String menu) {
        switch (menu) {
            case Konstanta.MENU_DASHBOARD:
                return new DashboardPanel(this::tampilkan);
            case Konstanta.MENU_KATEGORI:
                return new KategoriPanel();
            case Konstanta.MENU_BUKU:
                return new BukuPanel(user.bisaKelolaMaster());
            case Konstanta.MENU_ANGGOTA:
                return new AnggotaPanel(user.bisaKelolaMaster());
            case Konstanta.MENU_USER:
                return new UserPanel();
            case Konstanta.MENU_PEMINJAMAN:
                return new PeminjamanPanel();
            case Konstanta.MENU_PENGEMBALIAN:
                return new PengembalianPanel();
            case Konstanta.MENU_LAPORAN:
                return new LaporanPanel();
            case Konstanta.MENU_LOG:
                return new LogPanel();
            default:
                return new JPanel();
        }
    }

    /** Pindah halaman CardLayout; dipanggil sidebar, menu bar, dan dashboard. */
    public void tampilkan(String menu) {
        if (!halaman.containsKey(menu)) {
            return;
        }
        menuAktif = menu;
        cardLayout.show(konten, menu);
        JPanel p = halaman.get(menu);
        if (p instanceof Refreshable) {
            ((Refreshable) p).refresh();
        }
        itemSidebar.forEach((nama, label) -> {
            label.setOpaque(nama.equals(menu));
            label.setBackground(UIStyle.SIDEBAR_AKTIF);
            label.setForeground(nama.equals(menu) ? Color.WHITE : UIStyle.SIDEBAR_TEKS);
            label.repaint();
        });
    }

    // ===================== Sidebar =====================

    private JPanel buatSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(UIStyle.SIDEBAR);
        side.setPreferredSize(new Dimension(220, 0));

        JLabel brand = new JLabel(" " + Konstanta.APP_NAME, new ImageIcon(
                UIStyle.ikonAplikasi().getScaledInstance(32, 32, Image.SCALE_SMOOTH)), SwingConstants.LEFT);
        brand.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        brand.setForeground(Color.WHITE);
        brand.setBorder(BorderFactory.createEmptyBorder(20, 18, 20, 10));
        side.add(brand, BorderLayout.NORTH);

        JPanel daftar = new JPanel();
        daftar.setLayout(new BoxLayout(daftar, BoxLayout.Y_AXIS));
        daftar.setOpaque(false);
        for (String menu : user.getMenuDiizinkan()) {
            daftar.add(buatItemSidebar(menu));
        }
        side.add(daftar, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new GridLayout(0, 1));
        bawah.setOpaque(false);
        bawah.setBorder(BorderFactory.createEmptyBorder(12, 18, 16, 10));
        JLabel nama = new JLabel(user.getNama());
        nama.setForeground(Color.WHITE);
        nama.setFont(UIStyle.FONT_TEBAL);
        JLabel role = new JLabel(user.getRole());
        role.setForeground(UIStyle.SIDEBAR_TEKS);
        role.setFont(UIStyle.FONT_KECIL);
        JLabel logout = new JLabel("← Logout");
        logout.setForeground(new Color(248, 113, 113));
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                logout();
            }
        });
        bawah.add(nama);
        bawah.add(role);
        bawah.add(logout);
        side.add(bawah, BorderLayout.SOUTH);
        return side;
    }

    /** Item sidebar dengan efek hover dan klik (MouseAdapter, Materi 09). */
    private JLabel buatItemSidebar(String menu) {
        JLabel l = new JLabel(menu);
        l.setFont(UIStyle.FONT_BIASA);
        l.setForeground(UIStyle.SIDEBAR_TEKS);
        l.setBorder(BorderFactory.createEmptyBorder(11, 22, 11, 10));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!menu.equals(menuAktif)) {
                    l.setOpaque(true);
                    l.setBackground(UIStyle.SIDEBAR_HOVER);
                    l.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!menu.equals(menuAktif)) {
                    l.setOpaque(false);
                    l.repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                tampilkan(menu);
            }
        });
        itemSidebar.put(menu, l);
        return l;
    }

    // ===================== Menu bar =====================

    private JMenuBar buatMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        file.setMnemonic(KeyEvent.VK_F);
        file.add(itemNavigasi("Dashboard", Konstanta.MENU_DASHBOARD));
        file.addSeparator();
        JMenuItem logout = UIStyle.itemMenu("Logout", this::logout);
        logout.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        file.add(logout);
        JMenuItem keluar = UIStyle.itemMenu("Keluar", this::keluar);
        keluar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        file.add(keluar);
        bar.add(file);

        JMenu master = new JMenu("Master");
        master.setMnemonic(KeyEvent.VK_M);
        master.add(itemNavigasi("Kategori Buku", Konstanta.MENU_KATEGORI));
        master.add(itemNavigasi("Buku", Konstanta.MENU_BUKU));
        master.add(itemNavigasi("Anggota", Konstanta.MENU_ANGGOTA));
        master.add(itemNavigasi("User", Konstanta.MENU_USER));
        bar.add(master);

        JMenu transaksi = new JMenu("Transaksi");
        transaksi.setMnemonic(KeyEvent.VK_T);
        transaksi.add(itemNavigasi("Peminjaman", Konstanta.MENU_PEMINJAMAN));
        transaksi.add(itemNavigasi("Pengembalian", Konstanta.MENU_PENGEMBALIAN));
        bar.add(transaksi);

        JMenu laporan = new JMenu("Laporan");
        laporan.setMnemonic(KeyEvent.VK_L);
        laporan.add(itemNavigasi("Laporan & Ekspor", Konstanta.MENU_LAPORAN));
        laporan.add(itemNavigasi("Log Aktivitas", Konstanta.MENU_LOG));
        bar.add(laporan);

        if (UIStyle.flatLafTersedia()) {
            JMenu tampilan = new JMenu("Tampilan");
            JCheckBoxMenuItem gelap = new JCheckBoxMenuItem("Tema gelap", UIStyle.isTemaGelap());
            gelap.addActionListener(e -> UIStyle.gantiTema(gelap.isSelected()));
            tampilan.add(gelap);
            bar.add(tampilan);
        }

        JMenu bantuan = new JMenu("Bantuan");
        bantuan.setMnemonic(KeyEvent.VK_B);
        bantuan.add(UIStyle.itemMenu("Pintasan Keyboard", () -> UIStyle.info(this,
                "Ctrl+S  : Simpan form\nCtrl+F  : Fokus ke kolom cari\nCtrl+L  : Logout\nCtrl+Q  : Keluar\n"
                + "Klik ganda baris tabel : ubah data\nKlik kanan baris tabel : menu aksi")));
        bantuan.add(UIStyle.itemMenu("Tentang", () -> UIStyle.info(this,
                Konstanta.APP_NAME + " v" + Konstanta.APP_VERSION + "\n" + Konstanta.APP_FULL
                + "\n\nTugas Besar Praktikum PBOL 2026")));
        bar.add(bantuan);
        return bar;
    }

    /** Item menu hanya aktif bila role user diizinkan membuka halamannya. */
    private JMenuItem itemNavigasi(String teks, String menu) {
        JMenuItem item = UIStyle.itemMenu(teks, () -> tampilkan(menu));
        item.setEnabled(user.bolehAkses(menu));
        return item;
    }

    private void logout() {
        if (UIStyle.konfirmasi(this, "Logout dari " + Konstanta.APP_NAME + "?")) {
            new AuthService().logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private void keluar() {
        if (UIStyle.konfirmasi(this, "Tutup aplikasi?")) {
            new AuthService().logout();
            dispose();
            System.exit(0);
        }
    }
}
