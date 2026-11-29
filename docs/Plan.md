# Plan — Tugas Besar PBOL SIPUS

Rencana kerja kelompok sampai pengumpulan. Kode program sudah selesai dan lulus 77 tes otomatis.
Yang tersisa untuk setiap anggota: memasukkan file miliknya ke repository dari akun GitHub sendiri,
memahami file itu, dan membawakan bagiannya saat demo.

- **Repository:** `https://github.com/raymondsmt2710-cell/PBOL_kelompok_Sipus` (public)
- **Batas waktu:** push terakhir paling lambat **Senin, 30 November 2026 pukul 21:00 WIB**
- Satu push dari anggota mana pun pada atau setelah **Selasa, 1 Desember 2026 pukul 09:00 WIB**
  membuat seluruh kelompok dianggap terlambat.

## Pembagian role

Pembagian ini mengikuti Ketentuan Role di dokumen tugas: setiap anggota memegang **tepat 2 role**,
setiap anggota memegang **minimal satu role yang menulis kode** (Database Engineer, Backend Developer,
atau Frontend Developer), dan ketujuh role terisi. File dibagi sesuai role, sehingga setiap orang
menjelaskan kode yang memang sesuai role-nya saat demo.

| No | Nama | Role 1 | Role 2 | Memegang |
|---|---|---|---|---|
| 1 | RemonPatri | Project Manager | Frontend Developer | Jendela utama, login, dashboard, panel Laporan dan Log; repo, task board, review PR |
| 2 | Pedrik valo | Database Engineer | Backend Developer | schema, seed, koneksi; backend Buku dan Kategori |
| 3 | Charles | UI/UX Designer | Frontend Developer | `UIStyle`; panel Buku, Kategori, Anggota, User |
| 4 | Alpin gitaris | System Analyst | Backend Developer | Aturan bisnis, util, exception; backend Peminjaman dan Anggota |
| 5 | Chef cinta | Backend Developer | Frontend Developer | Pengembalian utuh (model sampai panel); panel Peminjaman |
| 6 | Dani begal | Quality Assurance | Backend Developer | Backend login dan user, backend Laporan dan ekspor; tes otomatis |

Ringkasan role: Frontend dipegang 3 orang (RemonPatri, Charles, Chef cinta), Backend 4 orang
(Pedrik valo, Alpin gitaris, Chef cinta, Dani begal), dan PM, System Analyst, Database Engineer,
UI/UX, serta QA masing-masing satu orang.

Daftar file lengkap dan urutan commit ada di [`pembagian-commit.md`](pembagian-commit.md).
Daftar task siap dimasukkan ke GitHub Projects ada di [`task-board.md`](task-board.md).
Kolom Nama/NIM di `README.md` diisi dengan **nama asli dan NIM**.

## Struktur repository

Repository memakai layout Maven (`pom.xml`, `src/main/java/...`), tetapi **dijalankan tanpa Maven CLI**:
driver JDBC ada di `lib/` dan dipakai lewat `javac`/`java` biasa (`run.bat` / `run.sh`).
Karena itu setiap `*.java` berada di `src/main/java/<package>/`.

## Status pengerjaan

Seluruh file gelombang 1–6 **sudah berada di `main`**, kecuali file milik RemonPatri yang sedang disiapkan
di branch `feature/frontend-utama-2`. Artinya semua modul backend dan panel milik anggota lain
(`UIStyle`, 4 panel master, `PeminjamanPanel`, `PengembalianPanel`, `AuthService`, `LaporanService`,
`IntegrationTest`) sudah tersedia dan siap dirangkai oleh `MainFrame`.

| Bagian | Status |
|---|---|
| Backend (model, DAO, service, exception, export, util) | selesai di `main` |
| Panel master + `UIStyle` (Charles) | selesai di `main` |
| Panel Peminjaman & Pengembalian (Chef cinta) | selesai di `main` |
| Tes otomatis + skenario uji (Dani begal) | selesai di `main` |
| Jendela utama, login, dashboard, panel Laporan & Log (RemonPatri) | **menunggu commit** |
| README + dokumentasi (RemonPatri) | **menunggu commit** |

Ada satu bug lintas-anggota yang perlu diselesaikan **Chef cinta**: baris 25
`src/main/java/view/panel/PengembalianPanel.java` berisi karakter sampah (`import util.FormatUtil;~`)
sehingga kompilasi seluruh proyek gagal sampai karakter itu dihapus.

## Jadwal bersama

| Waktu | Semua anggota |
|---|---|
| Sabtu 28 Nov, gelombang 1 | RemonPatri membuat repo dan task board; semua anggota terima undangan, clone, pasang JDK 17+ dan PostgreSQL, jalankan aplikasi; commit file dasar yang tidak bergantung pada file lain |
| Sabtu 28 Nov, gelombang 2–4 | Commit backend sesuai urutan di `pembagian-commit.md` (login dan user dulu, lalu master, lalu transaksi) |
| Minggu 29 Nov, gelombang 5–6 | Commit panel GUI, lalu jendela utama; Dani begal menjalankan tes dan membuka issue bila ada bug |
| Senin 30 Nov | Perbaikan, lengkapi README, latihan demo bersama; **push terakhir paling lambat 21:00** |
| Selasa 1 Des, sebelum 09:00 | Tidak ada push; RemonPatri mengumpulkan link lewat Google Form |

## Aturan kerja

- Commit hanya file sendiri, **dari akun GitHub sendiri**. Anggota tanpa commit mendapat nilai 0.
- Kerjakan di branch, buka Pull Request, minta minimal satu anggota lain me-review, baru merge ke `main`.
- `main` hanya berisi kode yang sudah bisa dikompilasi dan dijalankan, jadi ikuti urutan gelombang commit.
- Pesan commit memakai awalan: `feat:` (fitur), `fix:` (perbaikan), `refactor:` (merapikan), `docs:` (dokumentasi).
  Contoh: `feat: tambah validasi kuota 3 buku pada peminjaman`.
- Commit kecil dan rutin, bukan satu commit besar di akhir.
- Task board (GitHub Projects): kolom To Do, In Progress, Review, Done; setiap task punya PIC, deadline,
  dan deskripsi.
- `db.properties` jangan pernah di-commit (sudah ada di `.gitignore`).
- Jangan commit bahan pribadi (materi kuliah, arsip zip, salinan folder) — sudah diabaikan di `.gitignore`.

## Alur demo

Setiap bagian dibawakan oleh pemegang tampilan (Frontend) dan pemegang logikanya (Backend),
sehingga hubungan antarbagian terlihat jelas.

| Urutan | Bagian | Tampilan | Logika dan data |
|---|---|---|---|
| 1 | Latar belakang: masalah yang diselesaikan dan siapa penggunanya | RemonPatri | — |
| 2 | Login sebagai Admin dan Petugas, perbedaan menunya | RemonPatri | Dani begal (hash password, `wajibAdmin`) |
| 3 | Tambah, ubah, cari, hapus buku dan kategori | Charles | Pedrik valo (query, aturan stok) |
| 4 | Tambah, ubah, cari anggota; Petugas tidak bisa menghapus | Charles | Alpin gitaris (validasi anggota) |
| 5 | Transaksi peminjaman, lalu bukti di pgAdmin | Chef cinta | Alpin gitaris (aturan bisnis, commit/rollback); Pedrik valo membuka pgAdmin |
| 6 | Pengembalian sebagian, denda, kasus gagal (stok habis, kuota penuh, masih punya denda) | Chef cinta | Chef cinta |
| 7 | Laporan dengan filter dan hasil ekspor CSV/TXT | RemonPatri | Dani begal (query JOIN, exporter) |
| 8 | Hasil pengujian (77 tes otomatis dan skenario uji) | — | Dani begal |
| 9 | Tanya jawab: setiap anggota menjawab tentang kode miliknya | Semua | Semua |

Sebelum demo, reset database (`schema.sql` lalu `seed.sql`) supaya data contoh kembali seperti awal.
Bahan penjelasan kode untuk bagian 1, 2, dan 7 ada di [`Penjelasan-Kode-Frontend.md`](Penjelasan-Kode-Frontend.md).

## Tugas per anggota

### 1. RemonPatri — Project Manager + Frontend Developer

- [x] Gelombang 1: repository `PBOL_kelompok_Sipus` (public) dan pengaturan proyek
- [x] Gelombang 1: file dasar `.gitignore`, `README.md`, `.github/`, `run.bat`, `run.sh`, `docs/Plan.md`,
      `docs/pembagian-commit.md`, `docs/task-board.md`
- [ ] Gelombang 1: undang 5 anggota sebagai collaborator *(aksi di akun GitHub)*
- [ ] Gelombang 1: buat task board di GitHub Projects, isi task per anggota dengan PIC dan deadline
      *(salin dari [`task-board.md`](task-board.md))*
- [x] Gelombang 5: `BarChartPanel`, `DashboardPanel`, `LaporanPanel`, `LogPanel`
- [x] Gelombang 6: `LoginFrame`, `MainFrame`, `Main` (setelah semua panel masuk)
- [x] Review dan merge Pull Request anggota lain (PR #1–#10 sudah di-merge)
- [ ] Lengkapi README (NIM asli, link task board), cek checklist pengumpulan
- [ ] Selasa sebelum 09:00: kumpulkan link repository lewat Google Form

Yang harus bisa dijelaskan: CardLayout di `MainFrame`, sidebar dengan MouseAdapter, JMenuBar
dan menu yang dinonaktifkan sesuai role, layar login, dua grafik Graphics2D di dashboard
(constructor overloading `BarChartPanel`), serta filter dan tombol ekspor di panel Laporan.

### 2. Pedrik valo — Database Engineer + Backend Developer

- [x] Gelombang 1: `database/schema.sql`, `database/seed.sql`, `lib/`, `db.properties.example`,
      `DatabaseConnection`, `CrudDao`
- [x] Gelombang 3: `KategoriBuku`, `Buku`, `KategoriDao`, `BukuDao`, `KategoriService`, `BukuService`
- [ ] Senin: reset database (schema lalu seed) di laptop yang dipakai demo, siapkan pgAdmin

Yang harus bisa dijelaskan: desain 8 tabel dan 9 foreign key di PostgreSQL, CHECK dan UNIQUE,
reset sequence di seed, interface generik `CrudDao<T>`, overloading `cari()`, query `ILIKE`,
pengurangan stok yang aman, dan validasi buku di `BukuService`.

### 3. Charles — UI/UX Designer + Frontend Developer

- [x] Gelombang 1: `UIStyle`, `ActionListenerGuard`
- [x] Gelombang 5: `KategoriPanel`, `BukuPanel`, `AnggotaPanel`, `UserPanel`, `docs/screenshots/`
- [ ] Senin: cek semua halaman sesuai prinsip tampilan (font minimal 12 pt, format Rupiah dan tanggal,
      tombol Hapus merah, konfirmasi sebelum hapus)

Yang harus bisa dijelaskan: helper tampilan di `UIStyle` (warna, font, TableRowSorter, popup menu,
shortcut), form dan JTable di panel master, warna kuning untuk stok menipis, tombol Hapus yang
disembunyikan untuk Petugas, dan bagaimana panel memanggil service milik anggota lain.

### 4. Alpin gitaris — System Analyst + Backend Developer

- [x] Gelombang 1: `Konstanta`, `FormatUtil`, `ValidasiException`, `BukuTidakTersediaException`, `Transaksi`
- [x] Gelombang 3: `Anggota`, `AnggotaDao`, `AnggotaService`, `Peminjaman`, `DetailPeminjaman`, `PeminjamanDao`
- [x] Gelombang 4: `PeminjamanService`, `StrukPeminjaman`
- [ ] Senin: latih penjelasan 8 aturan bisnis bersama demo peminjaman

Yang harus bisa dijelaskan: 8 aturan bisnis dan di mana masing-masing dicek, transaksi commit/rollback,
kuota 3 buku yang dihitung per buku, pembuatan kode PJ-yyyyMMdd-NNN, custom exception,
abstract class `Transaksi`, dan validasi nomor induk anggota.

### 5. Chef cinta — Backend Developer + Frontend Developer

- [x] Gelombang 4: `Pengembalian`, `PengembalianDao`, `PengembalianService`
- [x] Gelombang 5: `PeminjamanPanel`, `PengembalianPanel`
- [ ] **Perbaiki `PengembalianPanel.java` baris 25** — hapus karakter `~` di akhir
      `import util.FormatUtil;~` yang membuat seluruh proyek gagal dikompilasi
- [ ] Senin: latih demo peminjaman, pengembalian sebagian (PJ-SEED-007), dan kasus gagal (stok BK-014 habis,
      kuota anggota penuh, anggota yang masih punya denda)

Yang harus bisa dijelaskan: keranjang peminjaman di panel, pengembalian sebagian per buku dan
`tandaiKembali` yang menolak buku yang sudah kembali, `hitungDetailAktif`, perhitungan denda per buku,
override `hitungDenda()`, `SELECT ... FOR UPDATE`, pelunasan denda, dan baris merah untuk yang terlambat.

### 6. Dani begal — Quality Assurance + Backend Developer

- [x] Gelombang 1: `PasswordUtil`, `LogAktivitas`
- [x] Gelombang 2: `User`, `Admin`, `Petugas`, `LogDao`, `UserDao`, `AuthService`
- [x] Gelombang 3: `UserService`, `LaporanDao`, `LaporanExporter`, `CsvExporter`, `TxtExporter`
- [x] Gelombang 4: `LaporanService`
- [x] Minggu: `test/IntegrationTest.java`, `docs/skenario-uji.md`
- [ ] Setelah bug `PengembalianPanel` diperbaiki: jalankan tes di `main` lengkap dan isi kolom Hasil;
      buka issue untuk bug yang ditemukan
- [ ] Senin: uji ulang setelah semua perbaikan masuk

Yang harus bisa dijelaskan: PBKDF2 dengan salt dan alasan password tidak disimpan polos, proses login di
`AuthService`, polymorphism `getMenuDiizinkan()` pada `Admin` dan `Petugas`, `wajibAdmin()` yang menolak
aksi Petugas, query JOIN untuk laporan, interface `LaporanExporter` (polymorphism CSV/TXT),
dan hasil skenario uji termasuk kasus gagal.

## Checklist pengumpulan

- [ ] Nama anggota diisi di link Pembentukan Kelompok
- [ ] Repository `PBOL_kelompok_Sipus` bersifat public
- [ ] Semua anggota tercatat sebagai collaborator dan sudah commit/push dari akunnya sendiri
- [x] `database/schema.sql` dan `database/seed.sql` tersedia
- [x] `db.properties` tidak ikut ter-commit; `db.properties.example` disertakan
- [x] `lib/` berisi driver JDBC PostgreSQL
- [ ] `README.md` lengkap, termasuk nama asli, NIM, dan link task board
- [ ] Task board dapat diakses asisten
- [ ] Tidak ada push setelah Senin 30 November pukul 21:00
- [ ] Link repository dikumpulkan lewat Google Form sebelum Selasa 1 Desember pukul 09:00
