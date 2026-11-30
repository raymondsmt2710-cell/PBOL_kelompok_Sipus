# SIPUS — Sistem Informasi Perpustakaan Sekolah

Tugas Besar Praktikum Pemrograman Berorientasi Objek Lanjutan (PBOL) 2026.

SIPUS adalah aplikasi desktop Java (Swing + JDBC) untuk mengelola operasional perpustakaan sekolah: data buku
dan kategori, anggota (siswa/guru), akun petugas, peminjaman, pengembalian, denda keterlambatan, laporan
koleksi, dan log aktivitas.

Repositori: `https://github.com/raymondsmt2710-cell/PBOL_kelompok_Sipus`

---

## Daftar isi

1. [Fitur](#fitur)
2. [Teknologi](#teknologi)
3. [Cara menjalankan dari nol](#cara-menjalankan-dari-nol)
4. [Akun contoh](#akun-contoh)
5. [Database & ERD](#database--erd)
6. [Aturan bisnis](#aturan-bisnis)
7. [Hak akses per role](#hak-akses-per-role)
8. [Struktur kode](#struktur-kode)
9. [Pemetaan materi Pertemuan 01–09](#pemetaan-materi-pertemuan-0109)
10. [Pembagian role per anggota](#pembagian-role-per-anggota)
11. [Pengujian](#pengujian)
12. [Tangkapan layar](#tangkapan-layar)

---

## Fitur

| Halaman | Isi |
|---|---|
| Login | Verifikasi username + password (hash PBKDF2) ke tabel `users` |
| Dashboard | Total buku, eksemplar dipinjam, anggota terlambat, denda belum lunas, grafik batang buku terpopuler dan denda tercatat 7 hari terakhir (Graphics2D). Kartu bisa diklik. |
| Master Kategori | Form + JTable, tambah/ubah/hapus, pencarian langsung |
| Master Buku | CRUD, filter kategori, pencarian, baris stok menipis berwarna kuning |
| Master Anggota | CRUD siswa/guru, cek status pinjam lewat klik kanan |
| Master User | Kelola akun & role, reset password |
| Peminjaman | Pilih anggota & buku (JComboBox), keranjang pinjam, validasi kuota/denda/stok, struk `.txt` otomatis |
| Pengembalian | Pilih peminjaman aktif (baris terlambat merah), centang buku yang dikembalikan (bisa sebagian), denda dihitung otomatis per buku, catat kondisi buku, pelunasan denda |
| Laporan | Buku terpopuler, riwayat peminjaman, anggota terlambat, rekap denda; filter tanggal/kategori/status; ekspor `.csv` dan `.txt` |
| Log Aktivitas | Riwayat login, tambah, ubah, hapus, pinjam, kembali, bayar denda, ekspor |

Nilai lebih yang dikerjakan: transaksi database commit/rollback, hash password PBKDF2 + salt, PreparedStatement
di semua query, grafik Graphics2D (buku terpopuler + denda 7 hari terakhir), log aktivitas, struk peminjaman,
TableRowSorter (sorting + pencarian langsung), penanda warna baris, JMenuBar + JPopupMenu + MouseAdapter,
pintasan keyboard (Ctrl+S, Ctrl+F, Ctrl+L, Ctrl+Q), index database, tema gelap opsional (FlatLaf), template
PR/issue, dan skenario uji QA.

## Teknologi

- Java 17 atau lebih baru (diuji dengan JDK 21)
- Java Swing (GUI), JDBC (database)
- PostgreSQL 13 atau lebih baru (diuji dengan PostgreSQL 16 dan 18), dengan pgAdmin atau psql
- Proyek memakai layout Maven (`pom.xml`, `src/main/java`), **tetapi dijalankan tanpa Maven CLI**:
  driver JDBC ada di folder `lib/` dan dipakai lewat `javac`/`java` biasa (`run.bat` / `run.sh`).

## Cara menjalankan dari nol

### 1. Siapkan database

Pastikan service PostgreSQL berjalan, lalu buat database `sipus` dan isi tabelnya.

Lewat terminal (`psql` ada di folder `bin` instalasi PostgreSQL, misalnya `C:\Program Files\PostgreSQL\18\bin`):

```bash
createdb -U postgres sipus
psql -U postgres -d sipus -f database/schema.sql
psql -U postgres -d sipus -f database/seed.sql
```

Lewat **pgAdmin**: klik kanan *Databases* → *Create* → *Database...* → nama `sipus` → Save. Lalu klik kanan
database `sipus` → *Query Tool* → buka (ikon folder) `database/schema.sql` → Execute (F5). Ulangi untuk
`database/seed.sql`.

Urutannya harus `schema.sql` dulu, baru `seed.sql`. Menjalankan ulang `schema.sql` menghapus dan membuat ulang
semua tabel, jadi bisa dipakai untuk mereset data sebelum demo.

### 2. Atur koneksi

Salin `db.properties.example` menjadi `db.properties` di folder proyek, lalu isi user/password database Anda.

- `lib/postgresql-42.7.2.jar` sudah berisi driver **PostgreSQL JDBC**, jadi tidak perlu mengunduh apa pun.
- Isi `db.user` dan `db.password` sesuai yang Anda buat saat instalasi PostgreSQL. Port bawaan PostgreSQL 5432.
- `db.properties` **tidak di-commit** (sudah ada di `.gitignore`).

### 3. Kompilasi & jalankan

**Windows** — klik dua kali `run.bat`, atau:

```bat
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -cp "lib/*" -d out @sources.txt
java -cp "out;lib/*" app.Main
```

**Linux/macOS**:

```bash
./run.sh
```

**IntelliJ / NetBeans / VS Code**: buka folder proyek, tandai `src/main/java` sebagai source root, tambahkan
semua jar di `lib/` ke Libraries/Dependencies, set working directory = folder proyek (agar `db.properties`
terbaca), lalu jalankan `app.Main`.

> `mvn` bersifat opsional dan memakai driver 42.7.4 dari `pom.xml`. Panduan utama memakai `run.bat`.

## Akun contoh

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Admin | `kepala` | `admin123` |
| Petugas | `petugas` | `petugas123` |
| Petugas | `sari`, `andi`, `dewi`, `joko`, `maria`, `rudi`, `lina` | `petugas123` |

Data seed sengaja berisi kasus untuk demo: anggota **Eko Saputra** dan **Fitri Handayani** masih punya denda
(tidak bisa meminjam), **Kevin Sinaga** sudah memakai kuota 3 buku, peminjaman **PJ-SEED-007/008** sudah
terlambat, **PJ-SEED-011** baru dikembalikan sebagian (1 dari 2 buku), dan buku **BK-014** stoknya 0. Tanggal
seed relatif terhadap hari dijalankan, jadi kasus ini selalu muncul.

## Database & ERD

8 tabel, 9 foreign key (PostgreSQL). CHECK `stok_tersedia >= 0` dan `stok_tersedia <= stok_total`; kolom
status/role/jenis berupa `VARCHAR` yang dibatasi CHECK (pengganti ENUM); UNIQUE pada `username`, `kode_buku`,
`no_induk`, `kode_pinjam`.

**Pengembalian sebagian:** status dicatat per buku di `detail_peminjaman` (`status_item`, `tgl_kembali`,
`id_pengembalian`). Satu peminjaman boleh punya beberapa baris `pengembalian`; `peminjaman.status` baru menjadi
`DIKEMBALIKAN` setelah semua bukunya kembali.

```mermaid
erDiagram
    users ||--o{ peminjaman : "mencatat"
    users ||--o{ pengembalian : "mencatat"
    users |o--o{ log_aktivitas : "melakukan"
    kategori_buku ||--o{ buku : "mengelompokkan"
    anggota ||--o{ peminjaman : "meminjam"
    peminjaman ||--|{ detail_peminjaman : "berisi"
    buku ||--o{ detail_peminjaman : "dipinjam di"
    peminjaman ||--o{ pengembalian : "dikembalikan lewat"
    pengembalian |o--o{ detail_peminjaman : "mengembalikan"

    users {
        int id PK
        varchar username UK
        varchar password_hash
        varchar nama
        varchar role
    }
    kategori_buku {
        int id PK
        varchar nama_kategori UK
    }
    buku {
        int id PK
        varchar kode_buku UK
        varchar judul
        varchar pengarang
        int id_kategori FK
        int stok_total
        int stok_tersedia
    }
    anggota {
        int id PK
        varchar no_induk UK
        varchar nama
        varchar jenis
        varchar kontak
    }
    peminjaman {
        int id PK
        varchar kode_pinjam UK
        int id_anggota FK
        int id_user FK
        date tgl_pinjam
        date tgl_rencana_kembali
        varchar status
    }
    detail_peminjaman {
        int id PK
        int id_peminjaman FK
        int id_buku FK
        varchar kondisi_saat_pinjam
        varchar status_item
        date tgl_kembali
        int id_pengembalian FK
    }
    pengembalian {
        int id PK
        int id_peminjaman FK
        int id_user FK
        date tgl_kembali
        int jumlah_buku
        int hari_terlambat
        int denda
        varchar status_denda
        varchar catatan_kondisi
    }
    log_aktivitas {
        int id PK
        int id_user FK
        varchar aksi
        varchar keterangan
        datetime waktu
    }
```

| Tabel | Jenis | Foreign key |
|---|---|---|
| users | Master | – |
| kategori_buku | Master | – |
| buku | Master | → kategori_buku |
| anggota | Master | – |
| peminjaman | Transaksi (header) | → anggota, → users |
| detail_peminjaman | Transaksi (detail) | → peminjaman, → buku, → pengembalian |
| pengembalian | Transaksi | → peminjaman, → users |
| log_aktivitas | Pendukung | → users |

## Aturan bisnis

Semua aturan ditempatkan di lapisan **Service**, bukan di GUI, sehingga tidak bisa dilewati. Angka-angkanya ada
di `util/Konstanta.java`.

| # | Aturan | Lokasi |
|---|---|---|
| 1 | Satu anggota maksimal **3 buku** yang belum dikembalikan | `PeminjamanService.simpan` |
| 2 | Buku dengan `stok_tersedia = 0` tidak bisa dipinjam (`BukuTidakTersediaException`) | `BukuDao.kurangiStok` (atomic) |
| 3 | Lama pinjam maksimal 7 hari | `PeminjamanService.validasiAwal` |
| 4 | Denda = hari terlambat × Rp1.000 × jumlah buku yang terlambat | `FormatUtil.hitungDenda` (overloading), `Pengembalian.hitungDenda` |
| 5 | Anggota dengan denda belum lunas tidak bisa meminjam | `PeminjamanService.simpan` |
| 6 | Peminjaman mengurangi stok, setiap buku yang dikembalikan menambahkannya kembali (dalam satu transaksi DB). Buku boleh dikembalikan sebagian. | `PeminjamanService`, `PengembalianService` |
| 7 | Data master yang sudah dipakai transaksi tidak bisa dihapus | `*Service.hapus` + FK `ON DELETE RESTRICT` |
| 8 | Hanya Admin yang bisa mengelola user dan menghapus data master | `AuthService.wajibAdmin()` |

Catatan aturan 1: batas dihitung per **eksemplar buku** aktif (bukan per transaksi), supaya satu transaksi
berisi banyak buku tidak bisa melewati batas.

## Hak akses per role

| Halaman | Admin | Petugas |
|---|---|---|
| Dashboard | ✔ | ✔ |
| Master Kategori | ✔ | – |
| Master Buku | kelola | lihat saja |
| Master Anggota | tambah/ubah/hapus | tambah/ubah |
| Master User | ✔ | – |
| Peminjaman | ✔ | ✔ |
| Pengembalian | ✔ | ✔ |
| Laporan | ✔ | – |
| Log Aktivitas | ✔ | – |

Menu yang tampil berasal dari `user.getMenuDiizinkan()`. Objek `Admin` dan `Petugas` mengembalikan daftar
berbeda dari pemanggilan yang sama (polymorphism).

## Struktur kode

```
src/main/java/
 |-- app/         Main.java
 |-- config/      DatabaseConnection.java
 |-- model/       User (abstract), Admin, Petugas, Buku, KategoriBuku, Anggota,
 |                Transaksi (abstract), Peminjaman, DetailPeminjaman, Pengembalian, LogAktivitas
 |-- dao/         CrudDao<T> (interface), KategoriDao, BukuDao, AnggotaDao, UserDao,
 |                PeminjamanDao, PengembalianDao, LaporanDao, LogDao
 |-- service/     AuthService, KategoriService, BukuService, AnggotaService, UserService,
 |                PeminjamanService, PengembalianService, LaporanService
 |-- exception/   ValidasiException, BukuTidakTersediaException
 |-- export/      LaporanExporter (interface), CsvExporter, TxtExporter, StrukPeminjaman
 |-- util/        FormatUtil, Konstanta, PasswordUtil
 '-- view/        LoginFrame, MainFrame, UIStyle, Refreshable,
                  panel/ (DashboardPanel, BarChartPanel, KategoriPanel, BukuPanel, AnggotaPanel,
                          UserPanel, PeminjamanPanel, PengembalianPanel, LaporanPanel, LogPanel)
database/   schema.sql, seed.sql
lib/        driver JDBC PostgreSQL (+ FlatLaf opsional)
test/       IntegrationTest.java (77 skenario otomatis)
docs/       Plan.md, pembagian-commit.md, task-board.md, skenario-uji.md, screenshots/
```

Alur setiap fitur: **View** (panel Swing) → **Service** (validasi & aturan bisnis) → **DAO** (SQL dengan
PreparedStatement) → database.

## Pemetaan materi Pertemuan 01–09

| Materi | Penerapan di SIPUS |
|---|---|
| 01 OOP & Java Basics | Class model `Buku`, `Anggota`, `Peminjaman`; package berlapis; method static di `FormatUtil` |
| 02 Constructor & Access Modifier | Constructor overloading dengan/tanpa id memakai `this(...)` di semua model; field `private` + getter/setter |
| 03 Array, String & List | `String[]` header JTable (`LaporanService.JenisLaporan`); `StringBuilder` di `CsvExporter`; kode `PJ-20261122-001`; `ArrayList<DetailPeminjaman>` keranjang pinjam |
| 04 Exception Handling | `ValidasiException`, `BukuTidakTersediaException`; try-with-resources di semua DAO; `throws SQLException`; rollback di catch |
| 05 Inheritance & Overriding | `Admin`/`Petugas` extends `User` dengan `super(...)`; overloading `cari(keyword)` & `cari(keyword, idKategori)` di `BukuDao`/`BukuService` |
| 06 Polymorphism, Abstract, Interface | `abstract Transaksi.hitungDenda()` di-override `Peminjaman` (estimasi) & `Pengembalian` (final); `User.getMenuDiizinkan()`; interface `CrudDao<T>` dan `LaporanExporter` (`CsvExporter`, `TxtExporter`) |
| 07 Database & GUI | JDBC via `DatabaseConnection`; CRUD semua master; JOIN di `LaporanDao`; ActionListener di semua tombol |
| 08 Frame & Layout | Judul, ikon (digambar Graphics2D), ukuran, posisi frame; `UIStyle`; BorderLayout, GridBagLayout, GridLayout, BoxLayout, FlowLayout, CardLayout |
| 09 Menu & Mouse Events | `JMenuBar` (File, Master, Transaksi, Laporan, Bantuan); `JPopupMenu` klik kanan di tabel; `MouseAdapter` untuk klik ganda, hover sidebar, kartu dashboard |

## Pembagian role per anggota

Setiap anggota memegang tepat 2 role (maksimal 2 sesuai ketentuan), minimal satu di antaranya role yang menulis
kode, dan file dibagi sesuai role. Jadwal, tugas, dan alur demo ada di [`docs/Plan.md`](docs/Plan.md). Daftar file
lengkap dan urutan commit ada di [`docs/pembagian-commit.md`](docs/pembagian-commit.md).

| Anggota | Nama / NIM | Role | Memegang |
|---|---|---|---|
| 1 | Raymond Ganda Pasaoran Simarmata / 251402078 | Project Manager + Frontend Developer | Jendela utama, login, dashboard, panel Laporan dan Log |
| 2 | Ryan Fredrick Ginting / 251402075 | Database Engineer + Backend Developer | schema, seed, koneksi; backend Buku dan Kategori |
| 3 | Charles / 251402081 | UI/UX Designer + Frontend Developer | `UIStyle`; panel Buku, Kategori, Anggota, User |
| 4 | Alvin Benjamin Sigalingging / 251402113 | System Analyst + Backend Developer | Aturan bisnis, util, exception; backend Peminjaman dan Anggota |
| 5 | Cinta Pardame Sihaloho / 251402090 | Backend Developer + Frontend Developer | Pengembalian utuh; panel Peminjaman |
| 6 | Ryan Dani Stephanus Girsang / 251402140 | Quality Assurance + Backend Developer | Backend login, user, laporan, ekspor; tes otomatis |

Task board: [PBOL_kelompok_Sipus](https://github.com/raymondsmt2710-cell/PBOL_kelompok_Sipus) — daftar task yang
harus dimasukkan ke GitHub Projects ada di [`docs/task-board.md`](docs/task-board.md).

## Pengujian

- Skenario uji manual (termasuk kasus gagal): [`docs/skenario-uji.md`](docs/skenario-uji.md)
- Uji integrasi otomatis terhadap database. Tes ini mengubah data, jadi sesudahnya jalankan ulang
  **`schema.sql` lalu `seed.sql`** (seed saja akan gagal karena data sudah ada):

```bat
REM Windows (cmd) - dari folder proyek
dir /s /b src\main\java\*.java > sources.txt
dir /s /b test\*.java >> sources.txt
javac -encoding UTF-8 -cp "lib/*" -d out @sources.txt
java -cp "out;lib/*" IntegrationTest
```

Hasil terakhir: **77 lulus, 0 gagal**.

## Tangkapan layar

Folder `docs/screenshots/` berisi tangkapan layar setiap halaman:

| File | Halaman |
|---|---|
| `01-login.png` | Login |
| `02-dashboard.png` | Dashboard (dua grafik) |
| `03-master-kategori.png` | Master Kategori |
| `04-master-buku.png` | Master Buku (admin) |
| `05-master-anggota.png` | Master Anggota |
| `06-master-user.png` | Master User |
| `07-peminjaman.png` | Peminjaman |
| `08-pengembalian.png` | Pengembalian |
| `09-laporan.png` | Laporan & ekspor |
| `10-log-aktivitas.png` | Log Aktivitas |
| `p-dashboard.png`, `p-master-buku.png` | Tampilan login sebagai Petugas |
