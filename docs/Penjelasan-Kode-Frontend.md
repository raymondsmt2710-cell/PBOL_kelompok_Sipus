# Penjelasan kode — bagian RemonPatri (PM + Frontend Developer)

Dokumen ini menyiapkan bagian demo **1 (latar belakang)**, **2 (login & menu per role)**, dan **7 (laporan &
ekspor)**. Untuk setiap file dijelaskan: perannya, kode kuncinya, dan pertanyaan yang mungkin muncul.

Semua file berada di `src/main/java/`.

---

## Peta file milik RemonPatri

| File | Peran | Dipanggil/dipanggil oleh |
|---|---|---|
| `app/Main.java` | Titik masuk aplikasi: pasang tema, tes koneksi DB, buka login | OS / `run.bat` |
| `view/LoginFrame.java` | Layar login: input username + password | `Main`, `MainFrame` (setelah logout) |
| `view/MainFrame.java` | Jendela utama: JMenuBar + sidebar + CardLayout | `LoginFrame` |
| `view/panel/DashboardPanel.java` | 4 kartu ringkasan + 2 grafik | `MainFrame` |
| `view/panel/BarChartPanel.java` | Grafik batang digambar manual dengan Graphics2D | `DashboardPanel` |
| `view/panel/LaporanPanel.java` | Filter laporan + tabel + tombol ekspor CSV/TXT | `MainFrame` |
| `view/panel/LogPanel.java` | Riwayat aktivitas (khusus Admin) | `MainFrame` |

Bagian logika yang dipanggil (bukan milik RemonPatri): `service/AuthService`, `model/User`/`Admin`/`Petugas`
(Dani begal), `service/LaporanService`, `dao/LaporanDao`, `export/CsvExporter`/`TxtExporter` (Dani begal),
`view/UIStyle` dan `view/Refreshable` (Charles / sudah di `main`).

---

## 1. `app/Main.java` — titik masuk

Alurnya tiga langkah di dalam `SwingUtilities.invokeLater` (semua komponen Swing dibuat di Event Dispatch Thread):

```java
UIStyle.pasangLookAndFeel();       // tema tampilan
DatabaseConnection.tesKoneksi();   // gagal? dialog panduan + exit(1)
new LoginFrame().setVisible(true);
```

Poin yang bisa ditanya:

- **Kenapa koneksi dites dulu?** Supaya pengguna mendapat pesan yang jelas (PostgreSQL belum jalan, schema belum
  dijalankan, `db.properties` salah) daripada `SQLException` mentah di tengah pemakaian. Ini skenario uji **F1**.
- **Kenapa `invokeLater`?** Swing tidak thread-safe; komponen GUI harus dibuat di EDT.

## 2. `view/LoginFrame.java` — layar login

Struktur: `BorderLayout` dengan panel kiri (branding di atas `GridBagLayout`) dan panel form.

```java
User user = authService.login(txtUsername.getText(), new String(txtPassword.getPassword()));
new MainFrame(user).setVisible(true);
dispose();
```

Poin yang bisa ditanya:

- **Password tidak disimpan sebagai `String`?** `JPasswordField.getPassword()` mengembalikan `char[]`; di sini
  langsung dikonversi ke `String` untuk dikirim ke `AuthService`. Yang disimpan di database tetap **hash PBKDF2 +
  salt** (`PasswordUtil`), bukan password asli.
- **Penanganan error:** `ValidasiException` → dialog peringatan + kolom password dikosongkan + fokus kembali
  (skenario **A3**, **A4**); `SQLException` → `UIStyle.errorDb` (pesan ramah, bukan stack trace).
- **Tombol default:** `getRootPane().setDefaultButton(btnLogin)` → tekan **Enter** = login.
- **Checkbox "Tampilkan password":** mengubah `setEchoChar` antara `'•'` dan `0` (tanpa echo).
- **`finally { btnLogin.setEnabled(true); }`** supaya tombol tidak "macet" nonaktif bila login gagal.

## 3. `view/MainFrame.java` — jendela utama (bagian paling sering ditanya)

### a. CardLayout — satu area konten, banyak halaman

```java
private final CardLayout cardLayout = new CardLayout();
private final JPanel konten = new JPanel(cardLayout);
...
for (String menu : user.getMenuDiizinkan()) {
    JPanel p = buatHalaman(menu);   // satu panel per menu yang diizinkan
    halaman.put(menu, p);
    konten.add(p, menu);            // nama card = label menu
}
```

`tampilkan(menu)` memanggil `cardLayout.show(konten, menu)` — tidak ada panel yang dibuat ulang, jadi perpindahan
halaman murah. Panel juga di-*refresh* setiap kali dibuka:

```java
if (p instanceof Refreshable) { ((Refreshable) p).refresh(); }
```

### b. Sidebar dengan MouseAdapter + efek hover

Item sidebar adalah `JLabel` biasa (bukan `JButton`) yang diberi `MouseAdapter`:

- `mouseEntered` → `setOpaque(true)` + warna hover (hanya jika item itu bukan menu aktif)
- `mouseExited` → kembali transparan
- `mouseClicked` → `tampilkan(menu)`

Label menu aktif disimpan di `Map<String, JLabel> itemSidebar`, lalu di `tampilkan()` diwarnai
`SIDEBAR_AKTIF` dengan teks putih. Ini penerapan **Materi 09 (Mouse Events)**.

### c. JMenuBar dengan menu yang dinonaktifkan sesuai role

```java
private JMenuItem itemNavigasi(String teks, String menu) {
    JMenuItem item = UIStyle.itemMenu(teks, () -> tampilkan(menu));
    item.setEnabled(user.bolehAkses(menu));   // Petugas: Kategori & User abu-abu
    return item;
}
```

`user.bolehAkses(menu)` menanyakan `getMenuDiizinkan()` milik objek `Admin`/`Petugas` (**polymorphism**, Materi 06).
Menu bar berisi File (Dashboard, Logout Ctrl+L, Keluar Ctrl+Q), Master, Transaksi, Laporan, Bantuan, dan
Tampilan (tema gelap, hanya bila jar FlatLaf tersedia).

### d. Konfirmasi keluar

`setDefaultCloseOperation(DO_NOTHING_ON_CLOSE)` + `WindowAdapter.windowClosing` → `keluar()` → dialog konfirmasi
(skenario **F6**). Logout memanggil `AuthService.logout()` (mencatat log **LOGOUT**) lalu membuka `LoginFrame` baru.

### Hubungan dengan anggota lain

`buatHalaman()` adalah titik temu seluruh kelompok: satu `switch` memanggil panel milik Charles
(`KategoriPanel`, `BukuPanel`, `AnggotaPanel`, `UserPanel`), Chef cinta (`PeminjamanPanel`, `PengembalianPanel`),
dan panel milik RemonPatri sendiri. `BukuPanel`/`AnggotaPanel` menerima `user.bisaKelolaMaster()` — inilah cara
"Petugas tidak boleh menghapus" sampai ke tampilan (aturan 8).

## 4. `view/Refreshable.java` — satu method

```java
public interface Refreshable { void refresh(); }
```

Alasan ada: `MainFrame` tidak perlu tahu kelas panel apa pun; cukup cek `instanceof Refreshable`. Panel yang
mengimplementasikannya memuat ulang data dari database saat dibuka, sehingga data selalu segar tanpa tombol
"Muat ulang".

## 5. `view/panel/BarChartPanel.java` — grafik Graphics2D dengan constructor overloading

```java
public BarChartPanel(String judul) {
    this(judul, "Belum ada data peminjaman.", String::valueOf);
}

public BarChartPanel(String judul, String pesanKosong, IntFunction<String> formatNilai) { ... }
```

Ini **constructor overloading** (Materi 02) yang dipakai untuk **polymorphism** ringan lewat lambda (Materi 06):
grafik buku memakai `String::valueOf` (angka biasa), grafik denda memakai `nilai -> FormatUtil.rupiah(nilai)`
(angka diformat Rupiah) — objeknya kelas yang sama, perilakunya berbeda.

Cara menggambar (`paintComponent`):

1. `Graphics2D g = (Graphics2D) g0.create()` lalu `g.dispose()` di akhir — supaya *hint* anti-aliasing tidak
   bocor ke komponen lain.
2. Judul digambar; bila `data` kosong, tampilkan `pesanKosong` lalu berhenti.
3. Skala: `max` = nilai terbesar; lebar batang = `nilai / max * lebarArea`.
4. Latar batang (track) biru muda `fillRoundRect`, lalu batang `GradientPaint` dari `PRIMARY` ke biru terang.
5. Nilai 0 tidak digambar batangnya (hanya track), label dipotong dengan `...` bila terlalu panjang.
6. Warna teks diambil dari `UIManager.getColor("Label.foreground")` agar tetap terbaca di tema gelap.

Karena grafik digambar manual, tidak ada dependensi library chart — cukup `java.awt.Graphics2D`.

## 6. `view/panel/DashboardPanel.java` — ringkasan + dua grafik

- Dua grafik berdampingan (`GridLayout(1, 2)`) di dalam kartu `UIStyle.kartu(null)`.
- Empat kartu dibuat oleh `buatKartu(i, judul, aksen, tujuan)`; tiap kartu punya `MouseAdapter` → klik kartu
  berpindah halaman lewat `Consumer<String> navigasi` (dikirim `MainFrame::tampilkan`). Ini contoh *callback*
  supaya panel tidak menyimpan referensi langsung ke `MainFrame`.
- `refresh()` mengambil data dari `LaporanService`: `ringkasanDashboard()`, `bukuTerpopulerDashboard(7)`,
  `dendaHarianDashboard()`.
- Sapaan memakai `AuthService.getCurrentUser()` — data sesi login yang diisi `LoginFrame` tadi.

Poin yang bisa ditanya: **kenapa dashboard ikut berubah setelah pengembalian?** Karena `refresh()` dipanggil
setiap halaman dibuka (skenario **DB2**).

## 7. `view/panel/LaporanPanel.java` — filter + ekspor (bagian demo 7)

### Filter yang menyesuaikan jenis laporan

`aturFilter()` menyalakan/mematikan kontrol sesuai jenis laporan (`JenisLaporan` enum milik Dani begal):

| Jenis laporan | Tanggal | Kategori | Status |
|---|---|---|---|
| Buku Terpopuler | aktif | aktif | – |
| Riwayat Peminjaman | aktif | – | DIPINJAM / DIKEMBALIKAN |
| Anggota Terlambat | nonaktif (data "per hari ini") | – | – |
| Rekap Denda | aktif | – | BELUM_LUNAS / LUNAS |

### Polymorphism exporter

```java
btnCsv.addActionListener(e -> ekspor(new CsvExporter()));
btnTxt.addActionListener(e -> ekspor(new TxtExporter()));
...
private void ekspor(LaporanExporter exporter) {
    ...
    fc.setFileFilter(new FileNameExtensionFilter(exporter.getDeskripsi(), exporter.getEkstensi().substring(1)));
    ...
    File f = service.ekspor(exporter, jenisTampil, keterangan(), hasil, fc.getSelectedFile());
}
```

Satu method, dua perilaku berbeda. `LaporanExporter` adalah **interface**; `CsvExporter` dan `TxtExporter`
adalah implementasinya (Materi 06). Menambah format baru (mis. PDF) cukup menambah satu kelas dan satu tombol.

Poin lain:

- `model.setColumnIdentifiers(j.getHeader())` — header tabel berasal dari `String[]` di enum, bukan hard-code
  (Materi 03).
- Ekspor sebelum menekan **Tampilkan** → peringatan "Tidak ada data untuk diekspor" (skenario **E9**), dicek di
  panel dan juga di `LaporanService`.
- Nama file default: `laporan-<jenis>-<tanggal>.csv/.txt`.
- Tanggal terbalik → `ValidasiException` dari `LaporanService` (skenario **E6**).
- Panel ini hanya untuk Admin; `LaporanService.tampilkan()` memanggil `AuthService.wajibAdmin()` sehingga aturan
  tidak bisa dilewati lewat GUI.

## 8. `view/panel/LogPanel.java` — log aktivitas

- `UIStyle.model("ID", "Waktu", "User", "Aksi", "Keterangan")`, kolom ID disembunyikan
  (`UIStyle.sembunyikanKolom`).
- `UIStyle.fieldFilter(tabel)` memberi `TableRowSorter` → kolom "Cari" menyaring langsung.
- `refresh()` memanggil `LaporanService.getLog(500)` (dibatasi 500 baris terbaru agar tabel tetap ringan) dan
  memformat waktu dengan `FormatUtil.tanggalJam`.
- `UIStyle.shortcutStandar(this, null, txtCari)` mendaftarkan **Ctrl+F** (fokus ke kolom cari); parameter simpan
  `null` karena halaman ini tidak punya form.

---

## Pertanyaan yang sering muncul saat tanya jawab

**Kenapa aturan bisnis tidak ditaruh di panel?**
Karena GUI bisa dilewati (mis. lewat pemanggilan service lain atau tes otomatis). Semua aturan ada di lapisan
`Service`, panel hanya menampilkan pesan hasilnya. Contoh: `LaporanService.tampilkan()` memanggil `wajibAdmin()`
walau tombolnya sudah disembunyikan.

**Apa perbedaan peran `Admin` dan `Petugas` terlihat di kode?**
Di tiga tempat: (1) sidebar dan menu hanya memuat `user.getMenuDiizinkan()`, (2) `itemNavigasi()` menonaktifkan
menu yang tidak diizinkan, (3) `BukuPanel`/`AnggotaPanel` menerima `bisaKelolaMaster()` untuk menyembunyikan
tombol hapus. Validasi terakhirnya tetap di service (`wajibAdmin`).

**Kalau tombol ekspor ditekan dua kali cepat?**
`UIStyle` menyediakan `ActionListenerGuard` (milik Charles) untuk mencegah aksi ganda; selain itu `LaporanService`
memvalidasi ulang data sebelum menulis file.

**Kenapa `MainFrame` dibuat paling akhir (gelombang 6)?**
Karena konstruktornya membuat semua panel; bila panel belum ada, kompilasi gagal. Urutan gelombang di
`docs/pembagian-commit.md` memastikan `main` selalu bisa dikompilasi setelah setiap gelombang di-merge.

**Apa yang terjadi bila database mati saat aplikasi berjalan?**
Operasi database melempar `SQLException`; panel menangkapnya dan menampilkan `UIStyle.errorDb` (pesan +
petunjuk), bukan stack trace. Bila mati saat start, `Main` menampilkan dialog panduan lalu berhenti (skenario F1).

---

## Bagian demo 1 — latar belakang (naskah singkat)

> Perpustakaan sekolah masih mencatat peminjaman di buku besar: sulit tahu siapa yang terlambat, denda dihitung
> manual, dan stok buku sering tidak cocok dengan catatan. SIPUS menyelesaikannya untuk dua pengguna:
> **Petugas** (mencatat peminjaman dan pengembalian sehari-hari, menambah anggota) dan **Admin/kepala**
> perpustakaan (mengelola buku, kategori, akun, melihat laporan dan log aktivitas). Aturan seperti kuota 3 buku,
> lama pinjam 7 hari, dan denda Rp1.000/buku/hari ditegakkan aplikasi, bukan dihafal petugas.

## Bagian demo 2 — login & perbedaan menu (naskah singkat)

> Login sebagai `admin` (password `admin123`): sidebar berisi 9 menu — Dashboard, Master Kategori, Master Buku,
> Master Anggota, Master User, Peminjaman, Pengembalian, Laporan, Log Aktivitas. Logout (Ctrl+L) lalu masuk
> sebagai `petugas` (`petugas123`): sidebar hanya 5 menu, dan menu Master → Kategori & User tampil abu-abu karena
> dinonaktifkan. Menu berbeda itu berasal dari pemanggilan `getMenuDiizinkan()` yang sama pada objek berbeda —
> polymorphism. Password disimpan sebagai hash PBKDF2 bersalt, dan aksi khusus Admin dijaga `wajibAdmin()`
> (dijelaskan oleh pemegang backend).

## Bagian demo 7 — laporan & ekspor (naskah singkat)

> Buka Laporan sebagai Admin. Pilih **Buku Terpopuler**, periode 60 hari terakhir, kategori Semua, klik
> **Tampilkan** → muncul peringkat buku dengan jumlah dipinjam, keterangan "N baris • Periode …".
> Pilih **Riwayat Peminjaman** dan status DIPINJAM → hanya yang belum kembali.
> Pilih **Rekap Denda** dan status BELUM_LUNAS → ada baris TOTAL.
> Klik **Ekspor CSV** → simpan `laporan-rekap-denda-<tanggal>.csv`, buka di Excel; ulangi dengan **Ekspor TXT**.
> Kedua tombol memakai kelas exporter berbeda lewat satu interface `LaporanExporter`.
> Coba ekspor tanpa menekan Tampilkan → ditolak dengan peringatan; coba tanggal terbalik → ditolak.
