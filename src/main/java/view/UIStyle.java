package view;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

public final class UIStyle {
    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color WARNING = new Color(217, 119, 6);
    public static final Color NETRAL = new Color(100, 116, 139);
    public static final Color SIDEBAR = new Color(15, 23, 42);
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);
    public static final Color SIDEBAR_AKTIF = new Color(37, 99, 235);
    public static final Color SIDEBAR_TEKS = new Color(203, 213, 225);
    public static final Color GARIS = new Color(203, 213, 225);
    public static final Color BARIS_MERAH = new Color(254, 202, 202);
    public static final Color BARIS_KUNING = new Color(254, 240, 138);
    public static final Color TEKS_GELAP = new Color(15, 23, 42);

    public static final Font FONT_JUDUL = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    public static final Font FONT_SUBJUDUL = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font FONT_BIASA = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font FONT_TEBAL = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    public static final Font FONT_ANGKA = new Font(Font.SANS_SERIF, Font.BOLD, 26);
    public static final Font FONT_KECIL = new Font(Font.SANS_SERIF, Font.PLAIN, 11);

    private static boolean temaGelap = false;

    private UIStyle() {
    }

    public static void pasangLookAndFeel() {
        if (!setFlatLaf("com.formdev.flatlaf.FlatLightLaf")) {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            }
        }
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
    }

    public static boolean flatLafTersedia() {
        try {
            Class.forName("com.formdev.flatlaf.FlatLightLaf");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static boolean isTemaGelap() {
        return temaGelap;
    }

    public static void gantiTema(boolean gelap) {
        String kelas = gelap ? "com.formdev.flatlaf.FlatDarkLaf" : "com.formdev.flatlaf.FlatLightLaf";
        if (setFlatLaf(kelas)) {
            temaGelap = gelap;
            for (Window w : Window.getWindows()) {
                SwingUtilities.updateComponentTreeUI(w);
            }
        }
    }

    private static boolean setFlatLaf(String kelas) {
        try {
            Class.forName(kelas).getMethod("setup").invoke(null);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    public static Image ikonAplikasi() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(PRIMARY);
        g.fillRoundRect(0, 0, 64, 64, 18, 18);
        g.setColor(Color.WHITE);
        g.fillRect(14, 16, 16, 34);
        g.fillRect(34, 16, 16, 34);
        g.setColor(PRIMARY);
        g.fillRect(30, 14, 4, 38);
        g.dispose();
        return img;
    }

    public static Border padding(int px) {
        return BorderFactory.createEmptyBorder(px, px, px, px);
    }

    public static JPanel header(String judul, String subjudul) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setOpaque(false);
        JLabel j = new JLabel(judul);
        j.setFont(FONT_JUDUL);
        JLabel s = new JLabel(subjudul);
        s.setFont(FONT_SUBJUDUL);
        s.setForeground(NETRAL);
        p.add(j);
        p.add(s);
        return p;
    }

    public static JPanel kartu(String judul) {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS, 1, true), padding(12)));
        if (judul != null) {
            JLabel l = new JLabel(judul);
            l.setFont(FONT_TEBAL);
            p.add(l, BorderLayout.NORTH);
        }
        return p;
    }

    public static JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(FONT_TEBAL);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(6, 14, 6, 14));
        return b;
    }

    public static JButton tombolPrimary(String teks) {
        return tombol(teks, PRIMARY);
    }

    public static JButton tombolSukses(String teks) {
        return tombol(teks, SUCCESS);
    }

    public static JButton tombolBahaya(String teks) {
        return tombol(teks, DANGER);
    }

    public static JButton tombolNetral(String teks) {
        return tombol(teks, NETRAL);
    }

    public static JPanel barisTombol(JButton... tombol) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        for (JButton b : tombol) {
            p.add(b);
        }
        return p;
    }

    public static void barisForm(JPanel panel, int baris, String label, JComponent input) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = baris;
        g.insets = new Insets(4, 0, 4, 8);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        JLabel l = new JLabel(label);
        l.setFont(FONT_BIASA);
        panel.add(l, g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 4, 0);
        panel.add(input, g);
    }

    public static void barisPenuh(JPanel panel, int baris, JComponent komponen) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = baris;
        g.gridx = 0;
        g.gridwidth = 2;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 0, 4, 0);
        panel.add(komponen, g);
    }

    public static void pengisi(JPanel panel, int baris) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = baris;
        g.weighty = 1;
        panel.add(Box.createVerticalGlue(), g);
    }

    public static DefaultTableModel model(String... header) {
        return new DefaultTableModel(header, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int col) {
                for (int r = 0; r < getRowCount(); r++) {
                    Object v = getValueAt(r, col);
                    if (v != null) {
                        return v.getClass();
                    }
                }
                return Object.class;
            }
        };
    }

    public static JTable tabel(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(28);
        t.setFont(FONT_BIASA);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setShowVerticalLines(false);
        t.setRowSorter(new TableRowSorter<TableModel>(model));
        JTableHeader h = t.getTableHeader();
        h.setFont(FONT_TEBAL);
        h.setReorderingAllowed(false);
        return t;
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(GARIS));
        return sp;
    }

    public static void sembunyikanKolom(JTable t, int indexModel) {
        t.removeColumn(t.getColumnModel().getColumn(indexModel));
    }

    public static int idTerpilih(JTable t) {
        int row = t.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        Object v = t.getModel().getValueAt(t.convertRowIndexToModel(row), 0);
        return v instanceof Integer ? (Integer) v : Integer.parseInt(v.toString());
    }

    @SuppressWarnings("unchecked")
    public static JTextField fieldFilter(JTable t) {
        JTextField f = new JTextField(18);
        f.putClientProperty("JTextField.placeholderText", "Cari... (Ctrl+F)");
        f.setToolTipText("Ketik untuk menyaring isi tabel");
        TableRowSorter<TableModel> sorter = (TableRowSorter<TableModel>) t.getRowSorter();
        f.getDocument().addDocumentListener(new DocumentListener() {
            private void saring() {
                String teks = f.getText().trim();
                sorter.setRowFilter(teks.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(teks)));
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                saring();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                saring();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                saring();
            }
        });
        return f;
    }

    public static void pasangPopup(JTable t, JPopupMenu menu) {
        t.addMouseListener(new MouseAdapter() {
            private void cek(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = t.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        t.setRowSelectionInterval(row, row);
                        menu.show(t, e.getX(), e.getY());
                    }
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                cek(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                cek(e);
            }
        });
    }

    public static void klikGanda(JTable t, Runnable aksi) {
        t.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && t.getSelectedRow() >= 0) {
                    aksi.run();
                }
            }
        });
    }

    public static JMenuItem itemMenu(String teks, Runnable aksi) {
        JMenuItem m = new JMenuItem(teks);
        m.addActionListener(e -> aksi.run());
        return m;
    }

    public static void shortcut(JComponent c, int keyCode, Runnable aksi) {
        String nama = "aksi-" + keyCode;
        KeyStroke ks = KeyStroke.getKeyStroke(keyCode, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());
        c.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, nama);
        c.getActionMap().put(nama, new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (c.isShowing()) {
                    aksi.run();
                }
            }
        });
    }

    public static void shortcutStandar(JComponent c, Runnable simpan, JTextField cari) {
        if (simpan != null) {
            shortcut(c, KeyEvent.VK_S, simpan);
        }
        if (cari != null) {
            shortcut(c, KeyEvent.VK_F, cari::requestFocusInWindow);
        }
    }

    public static JSpinner spinnerTanggal(LocalDate awal) {
        JSpinner s = new JSpinner(new SpinnerDateModel());
        s.setEditor(new JSpinner.DateEditor(s, "dd-MM-yyyy"));
        setTanggal(s, awal);
        return s;
    }

    public static void setTanggal(JSpinner s, LocalDate tgl) {
        s.setValue(Date.from(tgl.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }

    public static LocalDate getTanggal(JSpinner s) {
        return ((Date) s.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void peringatan(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    public static void errorDb(Component parent, SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(parent,
                "Terjadi kesalahan database:\n" + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        return JOptionPane.showConfirmDialog(parent, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}