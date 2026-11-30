# Deskripsi Pengerjaan dan Kesesuaian dengan Materi

**Nama:** Raymond Ganda Pasaoran Simarmata
**NIM:** 251402078
**Role:** Project Manager + Frontend Developer
**Proyek:** SIPUS — Sistem Informasi Perpustakaan Sekolah

Dokumen ini menjelaskan bagian yang saya kerjakan beserta pembuktian kesesuaiannya dengan materi
perkuliahan, disertai lokasi kode (nama file dan nomor baris) agar dapat ditelusuri langsung.

---

## 1. Ringkasan Bagian yang Dikerjakan

Saya memegang **8 berkas** yang membentuk kerangka tampilan aplikasi:

| No | Berkas | Baris | Peran |
|---|---|---|---|
| 1 | `src/main/java/app/Main.java` | 30 | Titik masuk aplikasi |
| 2 | `src/main/java/view/LoginFrame.java` | 94 | Layar login |
| 3 | `src/main/java/view/MainFrame.java` | 264 | Jendela utama (menu, sidebar, navigasi) |
| 4 | `src/main/java/view/Refreshable.java` | 7 | Antarmuka penyegar data panel |
| 5 | `src/main/java/view/panel/DashboardPanel.java` | 120 | Kartu ringkasan + dua grafik |
| 6 | `src/main/java/view/panel/BarChartPanel.java` | 114 | Grafik batang digambar manual |
| 7 | `src/main/java/view/panel/LaporanPanel.java` | 193 | Filter, tabel, dan ekspor laporan |
| 8 | `src/main/java/view/panel/LogPanel.java` | 66 | Riwayat aktivitas |

Selain itu saya mengerjakan bagian **manajerial**: menyiapkan repositori, menetapkan urutan
commit antarangota, menyusun dokumen rencana kerja, menulis README, dan melakukan review serta
merge Pull Request anggota lain.

---

## 2. Kesesuaian dengan Materi 01 — OOP & Java Basics

### 2.1 Struktur program Java dan method `main`

Materi 01 menjelaskan empat bagian utama program Java: package, import, class, dan method `main`.
Berkas `app/Main.java` memuat keempatnya:

```java
package app;                                    // (1) package

import config.DatabaseConnection;               // (2) import
import javax.swing.SwingUtilities;
import view.LoginFrame;

public class Main {                             // (3) class

    public static void main(String[] args) {    // (4) method main
        ...
    }
}
```
**Lokasi:** `src/main/java/app/Main.java` baris 1–12.

### 2.2 Package

Materi 01 menerangkan bahwa package mengelompokkan kelas dan mencegah bentrok nama.
Saya memakai tiga package:

| Package | Isi | Lokasi |
|---|---|---|
| `app` | `Main` | `src/main/java/app/` |
| `view` | `LoginFrame`, `MainFrame`, `Refreshable`, `UIStyle` | `src/main/java/view/` |
| `view.panel` | 11 panel halaman | `src/main/java/view/panel/` |

Kelas dalam package lain diakses lewat `import`, misalnya `import view.panel.*;` pada
`MainFrame.java` baris 15.

### 2.3 Objek dan pemanggilan method

```java
new LoginFrame().setVisible(true);      // membuat objek lalu memanggil method-nya
```
**Lokasi:** `Main.java` baris 27.

---

## 3. Kesesuaian dengan Materi 02 — Constructor & Access Modifier

### 3.1 Constructor tanpa parameter dan dengan parameter

| Kelas | Constructor | Jenis |
|---|---|---|
| `LoginFrame` | `public LoginFrame()` | tanpa parameter |
| `MainFrame` | `public MainFrame(User user)` | dengan parameter |
| `DashboardPanel` | `public DashboardPanel(Consumer<String> navigasi)` | dengan parameter |
| `BarChartPanel` | `public BarChartPanel(String judul)` | dengan parameter |

**Lokasi:** `LoginFrame.java:18`, `MainFrame.java:30`, `DashboardPanel.java:30`, `BarChartPanel.java:20`.

### 3.2 Keyword `this` dan pemanggilan constructor lain (`this(...)`)

Materi 02 menerangkan `this` untuk merujuk objek saat ini dan `this(...)` untuk memanggil
constructor lain di kelas yang sama. Saya menerapkannya di `BarChartPanel`:

```java
public BarChartPanel(String judul) {
    this(judul, "Belum ada data peminjaman.", String::valueOf);   // memanggil constructor kedua
}

public BarChartPanel(String judul, String pesanKosong, IntFunction<String> formatNilai) {
    this.judul = judul;                    // "this." merujuk field objek
    this.pesanKosong = pesanKosong;
    this.formatNilai = formatNilai;
    setOpaque(false);
    setPreferredSize(new Dimension(400, 280));
}
```
**Lokasi:** `BarChartPanel.java` baris 20–31.

Pada `MainFrame` pun dipakai `this` untuk meneruskan referensi method:

```java
private final User user;
...
public MainFrame(User user) {
    this.user = user;                      // membedakan field dengan parameter
    ...
    itemMenu("Logout", this::logout);       // method reference ke objek ini
}
```
**Lokasi:** `MainFrame.java` baris 23, 31, 194.

### 3.3 Access modifier dan enkapsulasi (private + getter/setter)

Materi 02 menekankan penyembunyian data dengan `private` dan akses melalui method.
Pada `MainFrame` seluruh state disembunyikan:

```java
private final User user;
private final CardLayout cardLayout = new CardLayout();
private final JPanel konten = new JPanel(cardLayout);
private final Map<String, JPanel> halaman = new LinkedHashMap<>();
private final Map<String, JLabel> itemSidebar = new LinkedHashMap<>();
private String menuAktif;
```
**Lokasi:** `MainFrame.java` baris 23–28.

Hanya method `tampilkan(String)` yang dibuat `public`, karena panel lain (Dashboard) perlu
memanggilnya:

```java
public void tampilkan(String menu) { ... }
```
**Lokasi:** `MainFrame.java` baris 85. Sisanya `private` (`buatHalaman`, `buatSidebar`,
`buatItemSidebar`, `buatMenuBar`, `itemNavigasi`, `logout`, `keluar`).

---

## 4. Kesesuaian dengan Materi 03 — Array, String, dan List

### 4.1 Array of object

Materi 03 menerangkan array dapat menampung objek. Semester kartu dashboard memakai array `JLabel`:

```java
private final JLabel[] nilai = new JLabel[4];
private final JLabel[] keterangan = new JLabel[4];
...
nilai[i] = new JLabel("-");            // instansiasi tiap elemen array
```
**Lokasi:** `DashboardPanel.java` baris 23–24, 79.

### 4.2 Array sebagai kumpulan baris tabel

Panel Laporan menampung hasil query sebagai list berisi array `String`, lalu memasukkannya
ke tabel baris demi baris:

```java
private List<String[]> hasil = new ArrayList<>();
...
for (String[] r : hasil) {
    model.addRow(r);                   // satu array = satu baris tabel
}
```
**Lokasi:** `LaporanPanel.java` baris 41, 144–146.

### 4.3 Method String

Materi 03 membahas `substring`, `equals`, dan `toLowerCase`. Penerapannya:

```java
fc.setFileFilter(new FileNameExtensionFilter(
        exporter.getDeskripsi(), exporter.getEkstensi().substring(1)));   // ".csv" -> "csv"
...
String status = (String) cmbStatus.getSelectedItem();
SEMUA.equals(status) ? null : status        // perbandingan String memakai equals
```
**Lokasi:** `LaporanPanel.java` baris 177 dan 140.

Pemotongan String berulang juga dipakai saat label grafik terlalu panjang:

```java
while (s.length() > 1 && fm.stringWidth(s + "...") > max) {
    s = s.substring(0, s.length() - 1);
}
return s + "...";
```
**Lokasi:** `BarChartPanel.java` baris 105–113.

---

## 5. Kesesuaian dengan Materi 04 — Exception Handling

Materi 04 membahas `try–catch`, multiple catch, `finally`, dan perbedaan checked/unchecked exception.
Bagian saya memakai pola tersebut secara konsisten.

### 5.1 `try–catch` dengan checked exception

```java
try {
    DatabaseConnection.tesKoneksi();
} catch (SQLException e) {
    JOptionPane.showMessageDialog(null, "Tidak bisa terhubung ke database...");
    System.exit(1);
}
```
**Lokasi:** `Main.java` baris 16–26.
`SQLException` adalah **checked exception** sehingga wajib ditangani atau dideklarasikan.

### 5.2 Multiple catch (menangani jenis berbeda secara berbeda)

```java
try {
    User user = authService.login(...);
    new MainFrame(user).setVisible(true);
    dispose();
} catch (ValidasiException e) {              // kesalahan input pengguna
    UIStyle.peringatan(this, e.getMessage());
    txtPassword.setText("");
} catch (SQLException e) {                   // kesalahan database
    UIStyle.errorDb(this, e);
} finally {                                  // selalu dijalankan
    btnLogin.setEnabled(true);
}
```
**Lokasi:** `LoginFrame.java` baris 80–92.
Di sini terlihat tiga hal yang ditekankan materi: **dua catch berbeda**, dan **`finally`** yang
memastikan tombol login aktif kembali apa pun hasilnya.

### 5.3 Multi-catch dan `try–catch` pada operasi berkas

```java
} catch (ValidasiException e) {
    UIStyle.peringatan(this, e.getMessage());
} catch (IOException e) {
    JOptionPane.showMessageDialog(this, "Gagal menulis file: " + e.getMessage(), ...);
}
```
**Lokasi:** `LaporanPanel.java` baris 186–191.
`IOException` muncul karena ekspor menulis berkas — contoh checked exception dari operasi I/O.

### 5.4 Rekap penanganan exception pada berkas saya

| Berkas | Jumlah `catch` | Jenis yang ditangani |
|---|---|---|
| `LoginFrame.java` | 2 + 1 `finally` | `ValidasiException`, `SQLException` |
| `LaporanPanel.java` | 3 | `ValidasiException`, `SQLException`, `IOException` |
| `LogPanel.java` | 2 | `ValidasiException`, `SQLException` |
| `DashboardPanel.java` | 1 | `SQLException` |
| `Main.java` | 1 | `SQLException` |

---

## 6. Kesesuaian dengan Materi 05 — Inheritance & Overriding

### 6.1 Pewarisan class (`extends`)

Materi 05 menerangkan pewarisan agar kelas anak mewarisi kemampuan kelas induk tanpa menulis
ulang. Jendela aplikasi mewarisi `JFrame`:

```java
public class MainFrame extends JFrame { ... }
public class LoginFrame extends JFrame { ... }
```
**Lokasi:** `MainFrame.java` baris 21, `LoginFrame.java` baris 11.

Karena mewarisi `JFrame`, saya dapat memanggil `setTitle`, `setSize`, `dispose`, `pack`, dan
`setJMenuBar` tanpa mendefinisikannya sendiri.

Panel halaman mewarisi `JPanel`:

```java
public class DashboardPanel extends JPanel implements Refreshable { ... }
public class LaporanPanel extends JPanel implements Refreshable { ... }
public class BarChartPanel extends JPanel { ... }
public class LogPanel extends JPanel implements Refreshable { ... }
```

### 6.2 Overriding dengan `@Override`

Materi 05 menekankan anotasi `@Override` untuk memastikan method benar-benar menimpa method
kelas induk. Saya memakainya di enam tempat:

| Method yang ditimpa | Kelas asal | Lokasi |
|---|---|---|
| `paintComponent(Graphics)` | `JPanel` | `BarChartPanel.java:38` |
| `windowClosing(WindowEvent)` | `WindowAdapter` | `MainFrame.java:51` |
| `mouseClicked(MouseEvent)` | `MouseAdapter` | `MainFrame.java:138, 176` |
| `mouseEntered(MouseEvent)` | `MouseAdapter` | `MainFrame.java:159` |
| `mouseExited(MouseEvent)` | `MouseAdapter` | `MainFrame.java:168` |
| `mouseClicked(MouseEvent)` (kartu) | `MouseAdapter` | `DashboardPanel.java:90` |
| `refresh()` | `Refreshable` | `DashboardPanel.java:98`, `LaporanPanel.java:98`, `LogPanel.java:51` |

---

## 7. Kesesuaian dengan Materi 06 — Polymorphism, Abstract Class, Interface

Materi 06 adalah materi yang paling banyak saya terapkan. Berikut tiga bentuknya.

### 7.1 Interface sebagai kontrak — `Refreshable`

```java
public interface Refreshable {
    void refresh();
}
```
**Lokasi:** `src/main/java/view/Refreshable.java`.

Sepuluh panel mengimplementasikannya (`BukuPanel`, `AnggotaPanel`, `KategoriPanel`,
`UserPanel`, `DashboardPanel`, `LaporanPanel`, `LogPanel`, `PeminjamanPanel`,
`PengembalianPanel`, dan seterusnya). `MainFrame` tidak perlu mengetahui kelas panel satu per
satu — cukup memeriksa antarmuka:

```java
JPanel p = halaman.get(menu);
if (p instanceof Refreshable) {
    ((Refreshable) p).refresh();       // pemanggilan sama, perilaku berbeda per panel
}
```
**Lokasi:** `MainFrame.java` baris 91–94.

### 7.2 Interface + dua implementasi — polimorfisme eksportir laporan

`LaporanExporter` adalah antarmuka; `CsvExporter` dan `TxtExporter` implementasinya.
Panel hanya mengetahui tipe antarmukanya:

```java
btnCsv.addActionListener(e -> ekspor(new CsvExporter()));
btnTxt.addActionListener(e -> ekspor(new TxtExporter()));

private void ekspor(LaporanExporter exporter) {          // parameter bertipe antarmuka
    fc.setDialogTitle("Simpan laporan sebagai " + exporter.getDeskripsi());
    fc.setFileFilter(new FileNameExtensionFilter(
            exporter.getDeskripsi(), exporter.getEkstensi().substring(1)));
    File f = service.ekspor(exporter, jenisTampil, keterangan(), hasil, fc.getSelectedFile());
}
```
**Lokasi:** `LaporanPanel.java` baris 93–94 dan 170–192.

**Satu method, dua perilaku.** Menambah format baru (misalnya PDF) cukup membuat satu kelas baru
dan satu tombol, tanpa mengubah method `ekspor()` sama sekali. Inilah manfaat polimorfisme yang
dijelaskan pada materi.

### 7.3 Polimorfisme melalui method abstract — `getMenuDiizinkan()`

`User` mendeklarasikan method abstract; `Admin` dan `Petugas` mengembalikan daftar berbeda.
`MainFrame` memanggilnya tanpa peduli objek apa yang sedang aktif:

```java
for (String menu : user.getMenuDiizinkan()) {   // Admin = 9 menu, Petugas = 5 menu
    JPanel p = buatHalaman(menu);
    halaman.put(menu, p);
    konten.add(p, menu);
}
```
**Lokasi:** `MainFrame.java` baris 39–43, juga baris 120 untuk sidebar.

```java
private JMenuItem itemNavigasi(String teks, String menu) {
    JMenuItem item = UIStyle.itemMenu(teks, () -> tampilkan(menu));
    item.setEnabled(user.bolehAkses(menu));      // hasil berbeda per jenis user
    return item;
}
```
**Lokasi:** `MainFrame.java` baris 243–247.

### 7.4 Polimorfisme melalui functional interface (lambda)

Materi 06 juga menyebut antarmuka dengan satu method sebagai dasar lambda. Saya memakainya
sebagai parameter agar satu kelas grafik punya dua perilaku:

```java
// Grafik 1: angka biasa ("5")
private final BarChartPanel grafik = new BarChartPanel("Buku terpopuler (jumlah dipinjam)");

// Grafik 2: format rupiah ("Rp 5.000"), memakai constructor kedua
private final BarChartPanel grafikDenda = new BarChartPanel(
        "Denda tercatat " + Konstanta.HARI_GRAFIK_DENDA + " hari terakhir",
        "Belum ada pengembalian.",
        nilai -> FormatUtil.rupiah(nilai));      // IntFunction<String>
```
**Lokasi:** `DashboardPanel.java` baris 25–28; pemakaian `formatNilai.apply(...)` di
`BarChartPanel.java` baris 89 dan 100.

Hal serupa dipakai untuk navigasi kartu dashboard:

```java
public DashboardPanel(Consumer<String> navigasi) {
    this.navigasi = navigasi;
    ...
    p.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            navigasi.accept(tujuan);      // Consumer<String> dari MainFrame
        }
    });
}
```
**Lokasi:** `DashboardPanel.java` baris 30, 89–94.

### 7.5 Abstract class (penerapan lintas bagian)

Meski `Transaksi` (abstract class dengan `hitungDenda()` abstract) dikerjakan anggota lain,
bagian saya ikut memakainya: `DashboardPanel` dan `LaporanPanel` menampilkan nilai denda hasil
`hitungDenda()` tanpa membedakan apakah objeknya `Peminjaman` (estimasi) atau `Pengembalian`
(nilai final). Ini contoh nyata bahwa pemanggilan yang sama menghasilkan perilaku berbeda.

---

## 8. Kesesuaian dengan Materi 07 — Database & GUI

Materi 07 membahas JDBC dan penghubungan database ke antarmuka. Alur yang saya pakai seragam
untuk semua halaman: **View → Service → DAO → Database**.

```java
// View (DashboardPanel.java:104-115)
Map<String, Long> r = service.ringkasanDashboard();
nilai[0].setText(String.valueOf(r.get("judul")));
...
grafik.setData(service.bukuTerpopulerDashboard(7));
grafikDenda.setData(service.dendaHarianDashboard());
```

```java
// Main.java:16 — uji koneksi sebelum GUI dibuka
DatabaseConnection.tesKoneksi();
```

**Penerapan khas materi ini pada bagian saya:**

| Konsep Materi 07 | Penerapan |
|---|---|
| Uji koneksi database | `Main.java:16` `DatabaseConnection.tesKoneksi()` |
| Menampilkan hasil query ke tabel | `LaporanPanel.java:142-146` `model.setRowCount(0)` lalu `addRow` |
| Menampilkan hasil query ke komponen lain | `DashboardPanel.java:106-115` mengisi label dan grafik |
| Menangani kegagalan database | `UIStyle.errorDb(this, e)` di semua panel |
| Pemisahan lapisan | Panel tidak menulis SQL; SQL ada di package `dao` |

Contoh bahwa panel **tidak** menyentuh SQL langsung (sesuai prinsip pemisahan tanggung jawab):

```java
hasil = service.tampilkan(j, UIStyle.getTanggal(spnDari), UIStyle.getTanggal(spnSampai),
        kat == null ? 0 : kat.getId(), SEMUA.equals(status) ? null : status);
```
**Lokasi:** `LaporanPanel.java` baris 139–140.

---

## 9. Kesesuaian dengan Materi 08 — Frame & Layout

Materi 08 membahas penyetelan jendela dan Layout Manager. Bagian saya menerapkan keduanya
secara menyeluruh.

### 9.1 Properti dasar frame

| Properti | `LoginFrame` | `MainFrame` |
|---|---|---|
| `setTitle(...)` | baris 19 | baris 32 |
| `setIconImage(...)` | baris 20 | baris 33 |
| `setDefaultCloseOperation(...)` | `EXIT_ON_CLOSE` (baris 21) | `DO_NOTHING_ON_CLOSE` (baris 34) |
| `setSize(...)` | `760 × 420` (baris 33) | `1280 × 760` (baris 36) |
| `setMinimumSize(...)` | – | `1100 × 680` (baris 35) |
| `setLocationRelativeTo(null)` | baris 34 | baris 37 |
| `pack()` | baris 32 | – |
| `setResizable(false)` | baris 22 | – |

**Catatan yang sesuai materi:** `MainFrame` memakai `DO_NOTHING_ON_CLOSE` supaya tombol X tidak
langsung menutup aplikasi, melainkan memunculkan konfirmasi lebih dahulu:

```java
setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
...
addWindowListener(new WindowAdapter() {
    @Override
    public void windowClosing(WindowEvent e) {
        keluar();                       // memunculkan dialog konfirmasi
    }
});
```
**Lokasi:** `MainFrame.java` baris 34, 50–55.

Dan `dispose()` vs `System.exit(0)` — materi 08 membedakan keduanya secara khusus. Saya memakai
keduanya sesuai konteksnya:

```java
private void logout() {
    if (UIStyle.konfirmasi(this, "Logout dari " + Konstanta.APP_NAME + "?")) {
        new AuthService().logout();
        dispose();                              // hanya menutup jendela, aplikasi tetap hidup
        new LoginFrame().setVisible(true);
    }
}

private void keluar() {
    if (UIStyle.konfirmasi(this, "Tutup aplikasi?")) {
        new AuthService().logout();
        dispose();
        System.exit(0);                         // mengakhiri seluruh aplikasi
    }
}
```
**Lokasi:** `MainFrame.java` baris 249–263.

### 9.2 Layout Manager

Materi 08 membahas bermacam Layout Manager. Saya memakai **lima** jenis dalam satu aplikasi:

| Layout | Kegunaan | Lokasi |
|---|---|---|
| **CardLayout** | Menampung seluruh halaman, satu tampil pada satu waktu | `MainFrame.java:24-25, 90` |
| **BorderLayout** | Membagi jendela utama jadi sidebar (WEST) + isi (CENTER) | `MainFrame.java:45-47` |
| **BoxLayout (Y_AXIS)** | Menyusun item sidebar dari atas ke bawah | `MainFrame.java:118` |
| **GridLayout** | Blok nama/role/logout di bawah sidebar; empat kartu dashboard | `MainFrame.java:125`; `DashboardPanel.java:41, 64` |
| **GridBagLayout** | Form login dan deretan filter laporan | `LoginFrame.java:60`; `LaporanPanel.java:49` |
| **FlowLayout** | Baris tombol "Cari" dan "Muat ulang" di panel Log | `LogPanel.java:38` |

Kode kuncinya:

```java
// CardLayout — panel penampung, tiap halaman didaftarkan dengan nama unik
private final CardLayout cardLayout = new CardLayout();
private final JPanel konten = new JPanel(cardLayout);
...
konten.add(p, menu);              // mendaftarkan halaman
cardLayout.show(konten, menu);    // menampilkan satu halaman
```
**Lokasi:** `MainFrame.java` baris 24–25, 42, 90.

```java
// BorderLayout — sidebar di kiri, isi halaman memenuhi sisa ruang
setLayout(new BorderLayout());
add(buatSidebar(), BorderLayout.WEST);
add(konten, BorderLayout.CENTER);
```
**Lokasi:** `MainFrame.java` baris 45–47.

```java
// GridBagLayout — baris form login disusun dengan GridBagConstraints
UIStyle.barisForm(p, baris++, "Username", txtUsername);
UIStyle.barisForm(p, baris++, "Password", txtPassword);
UIStyle.barisPenuh(p, baris++, btnLogin);
```
**Lokasi:** `LoginFrame.java` baris 69–74, dengan panel `GridBagLayout` di baris 60.

---

## 10. Kesesuaian dengan Materi 09 — Menu & Mouse Events

Materi 09 adalah materi terakhir dan paling padat saya terapkan.

### 10.1 Menu System: `JMenuBar` → `JMenu` → `JMenuItem`

Materi 09 menerangkan hierarki tiga tingkat dan langkah perakitannya. Saya membuat **6 menu**
dengan **1 submenu checkbox**:

```java
private JMenuBar buatMenuBar() {
    JMenuBar bar = new JMenuBar();

    JMenu file = new JMenu("File");
    file.setMnemonic(KeyEvent.VK_F);
    file.add(itemNavigasi("Dashboard", Konstanta.MENU_DASHBOARD));
    file.addSeparator();
    JMenuItem logout = UIStyle.itemMenu("Logout", this::logout);
    logout.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ...));
    file.add(logout);
    ...
    bar.add(file);                  // merakit JMenu ke JMenuBar
    return bar;
}
```
**Lokasi:** `MainFrame.java` baris 187–240, dipasang lewat `setJMenuBar(buatMenuBar())` di baris 48.

Struktur menu yang saya buat:

| Menu | Isi |
|---|---|
| File | Dashboard, — , Logout (Ctrl+L), Keluar (Ctrl+Q) |
| Master | Kategori Buku, Buku, Anggota, User |
| Transaksi | Peminjaman, Pengembalian |
| Laporan | Laporan & Ekspor, Log Aktivitas |
| Tampilan | Tema gelap (JCheckBoxMenuItem, muncul bila pustaka FlatLaf tersedia) |
| Bantuan | Pintasan Keyboard, Tentang |

### 10.2 `setMnemonic` dan `setAccelerator`

Materi 09 membedakan keduanya: mnemonic untuk membuka menu lewat keyboard (Alt + huruf),
accelerator untuk menjalankan item tanpa membuka menu.

```java
file.setMnemonic(KeyEvent.VK_F);       // Alt+F membuka menu File
master.setMnemonic(KeyEvent.VK_M);
transaksi.setMnemonic(KeyEvent.VK_T);
laporan.setMnemonic(KeyEvent.VK_L);
bantuan.setMnemonic(KeyEvent.VK_B);

logout.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, shortcutMask));   // Ctrl+L
keluar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, shortcutMask));   // Ctrl+Q
```
**Lokasi:** `MainFrame.java` baris 191, 195, 198, 203, 211, 217, 231.

### 10.3 Menu nonaktif sesuai hak akses

Materi 09 menyebut `setEnabled(false)` untuk menonaktifkan item. Saya memakainya agar menu yang
tidak berhak diakses tampil abu-abu:

```java
private JMenuItem itemNavigasi(String teks, String menu) {
    JMenuItem item = UIStyle.itemMenu(teks, () -> tampilkan(menu));
    item.setEnabled(user.bolehAkses(menu));       // Petugas: Kategori & User jadi abu-abu
    return item;
}
```
**Lokasi:** `MainFrame.java` baris 243–247.

### 10.4 Mouse Events — `MouseListener` vs `MouseAdapter`

Materi 09 menjelaskan dua cara menangani event mouse. Saya memakai **`MouseAdapter`** di tiga
tempat karena hanya butuh sebagian method:

**a) Hover dan klik item sidebar** (`MainFrame.java:158–180`)

```java
l.addMouseListener(new MouseAdapter() {
    @Override
    public void mouseEntered(MouseEvent e) {      // kursor masuk
        if (!menu.equals(menuAktif)) {
            l.setOpaque(true);
            l.setBackground(UIStyle.SIDEBAR_HOVER);
            l.repaint();
        }
    }
    @Override
    public void mouseExited(MouseEvent e) {       // kursor keluar
        if (!menu.equals(menuAktif)) {
            l.setOpaque(false);
            l.repaint();
        }
    }
    @Override
    public void mouseClicked(MouseEvent e) {      // klik -> pindah halaman
        tampilkan(menu);
    }
});
```

**b) Klik label Logout** (`MainFrame.java:137–142`)

**c) Klik kartu ringkasan dashboard** (`DashboardPanel.java:89–94`) — kartu bisa diklik untuk
berpindah ke halaman terkait.

### 10.5 `ActionListener` pada tombol dan menu

Selain mouse, saya memasang `ActionListener` di semua tombol. Jumlahnya:

| Berkas | `addActionListener` |
|---|---|
| `LaporanPanel.java` | 4 |
| `LoginFrame.java` | 2 |
| `LogPanel.java` | 1 |
| `MainFrame.java` | 1 |

Contoh di panel Laporan:

```java
cmbJenis.addActionListener(e -> aturFilter());
btnTampil.addActionListener(e -> tampilkan());
btnCsv.addActionListener(e -> ekspor(new CsvExporter()));
btnTxt.addActionListener(e -> ekspor(new TxtExporter()));
```
**Lokasi:** `LaporanPanel.java` baris 90–94.

---

## 11. Ringkasan Kesesuaian

| Materi | Topik | Penerapan pada bagian saya | Status |
|---|---|---|---|
| 01 | OOP dasar, package, `main` | `Main.java`, 3 package | ✔ |
| 02 | Constructor, `this`, access modifier | `BarChartPanel` (2 constructor + `this()`), `MainFrame` (field `private final`) | ✔ |
| 03 | Array, String, List | `JLabel[]` di dashboard, `List<String[]>` di laporan, `substring`/`equals` | ✔ |
| 04 | Exception handling | 2 `catch` + `finally` di login, `IOException` di ekspor, multi-catch | ✔ |
| 05 | Inheritance & overriding | `extends JFrame`/`JPanel`, 7 `@Override` | ✔ |
| 06 | Polymorphism, abstract, interface | `Refreshable`, `LaporanExporter`, `getMenuDiizinkan()`, lambda `IntFunction`/`Consumer` | ✔ |
| 07 | Database & GUI | View → Service → DAO, uji koneksi, tampil ke tabel/grafik | ✔ |
| 08 | Frame & layout | 8 properti frame, 5 Layout Manager, `dispose()` vs `System.exit()` | ✔ |
| 09 | Menu & mouse events | 6 menu, mnemonic + accelerator, `setEnabled`, 3 `MouseAdapter`, 8 `ActionListener` | ✔ |

---

## 12. Hal yang Dapat Ditunjukkan Saat Demo

1. **Login `admin` lalu `petugas`** → tunjukkan jumlah menu berbeda (9 vs 5) dan menu Master
   yang menjadi abu-abu. Ini membuktikan polimorfisme `getMenuDiizinkan()` dan `setEnabled`.
2. **Klik antarmenu** → tunjukkan CardLayout berpindah tanpa jendela baru.
3. **Arahkan kursor ke sidebar** → tunjukkan efek hover lewat `mouseEntered`/`mouseExited`.
4. **Klik kartu dashboard** → tunjukkan navigasi lewat `Consumer<String>`.
5. **Buka Laporan, pilih jenis berbeda** → tunjukkan filter menyesuaikan, lalu **Ekspor CSV**
   dan **Ekspor TXT** untuk memperagakan polimorfisme `LaporanExporter`.
6. **Tekan tombol X** → tunjukkan konfirmasi keluar (`DO_NOTHING_ON_CLOSE` + `WindowAdapter`).
7. **Tekan Ctrl+L** → tunjukkan `setAccelerator` bekerja.
