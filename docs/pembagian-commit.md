# Pembagian file & urutan commit

Aturan dokumen tugas: anggota tanpa kontribusi di commit history mendapat nilai 0, dan satu push pada/setelah
**Selasa 1 Desember 2026 pukul 09:00 WIB** membuat seluruh kelompok terlambat. Karena itu:

- Setiap anggota commit & push **dari akun GitHub sendiri**, hanya file miliknya.
- Setiap anggota **membaca dan memahami** file miliknya. Saat demo, asisten bisa meminta Anda menjelaskan kode
  sesuai role Anda dan hubungannya dengan bagian anggota lain.
- Commit kecil dan sering (bukan satu commit raksasa), dengan pesan berawalan `feat:`, `fix:`, `refactor:`,
  atau `docs:`.
- Kerjakan di branch → buka Pull Request → direview minimal satu anggota lain → merge ke `main`.
- **Target push terakhir: Senin 30 November pukul 21:00.** Setelah itu jangan push apa pun.

Repository memakai layout Maven, jadi semua `*.java` berada di `src/main/java/<package>/`.

Nama, role, jadwal, dan alur demo ada di [`Plan.md`](Plan.md).
Setiap anggota memegang tepat 2 role, dan file di bawah dibagi sesuai role tersebut.

## File per anggota

### 1. RemonPatri — Project Manager + Frontend Developer

```
README.md  .gitignore  .github/  run.bat  run.sh
docs/Plan.md  docs/pembagian-commit.md  docs/task-board.md  docs/Penjelasan-Kode-Frontend.md
src/main/java/app/Main.java
src/main/java/view/LoginFrame.java  MainFrame.java
src/main/java/view/panel/DashboardPanel.java  BarChartPanel.java  LaporanPanel.java  LogPanel.java
docs/screenshots/p-dashboard.png  docs/screenshots/p-master-buku.png
```

Catatan: `src/main/java/view/Refreshable.java` sudah di-commit anggota lain, jadi **tidak perlu** dibuat ulang.

### 2. Pedrik valo — Database Engineer + Backend Developer

```
database/schema.sql  database/seed.sql
db.properties.example  lib/
src/main/java/config/DatabaseConnection.java
src/main/java/dao/CrudDao.java  KategoriDao.java  BukuDao.java
src/main/java/model/KategoriBuku.java  Buku.java
src/main/java/service/KategoriService.java  BukuService.java
```

### 3. Charles — UI/UX Designer + Frontend Developer

```
src/main/java/view/UIStyle.java
src/main/java/view/panel/ActionListenerGuard.java
src/main/java/view/panel/KategoriPanel.java  BukuPanel.java  AnggotaPanel.java  UserPanel.java
docs/screenshots/01-login.png .. 10-log-aktivitas.png
```

### 4. Alpin gitaris — System Analyst + Backend Developer

```
src/main/java/util/Konstanta.java  FormatUtil.java
src/main/java/exception/ValidasiException.java  BukuTidakTersediaException.java
src/main/java/model/Transaksi.java  Anggota.java  Peminjaman.java  DetailPeminjaman.java
src/main/java/dao/AnggotaDao.java  PeminjamanDao.java
src/main/java/service/AnggotaService.java  PeminjamanService.java
src/main/java/export/StrukPeminjaman.java
```

### 5. Chef cinta — Backend Developer + Frontend Developer

```
src/main/java/model/Pengembalian.java
src/main/java/dao/PengembalianDao.java
src/main/java/service/PengembalianService.java
src/main/java/view/panel/PeminjamanPanel.java  PengembalianPanel.java
```

### 6. Dani begal — Quality Assurance + Backend Developer

```
src/main/java/util/PasswordUtil.java
src/main/java/model/User.java  Admin.java  Petugas.java  LogAktivitas.java
src/main/java/dao/UserDao.java  LogDao.java  LaporanDao.java
src/main/java/service/AuthService.java  UserService.java  LaporanService.java
src/main/java/export/LaporanExporter.java  CsvExporter.java  TxtExporter.java
test/IntegrationTest.java
docs/skenario-uji.md
```

## Urutan commit (gelombang)

Kode saling bergantung. Urutan di bawah sudah diuji: setelah setiap gelombang di-merge, semua file di `main`
bisa dikompilasi. Satu gelombang baru dimulai setelah Pull Request gelombang sebelumnya di-merge.

| Gelombang | Kapan | Siapa | File | Status |
|---|---|---|---|---|
| 1 | Sabtu pagi | RemonPatri | `.gitignore`, `README.md`, `.github/`, `run.bat`, `run.sh`, `docs/Plan.md`, `docs/pembagian-commit.md`, `docs/task-board.md` | **menunggu commit** |
| 1 | Sabtu pagi | Pedrik valo | `database/`, `lib/`, `db.properties.example`, `DatabaseConnection`, `CrudDao` | sudah |
| 1 | Sabtu pagi | Charles | `UIStyle`, `ActionListenerGuard` | sudah |
| 1 | Sabtu pagi | Alpin gitaris | `Konstanta`, `FormatUtil`, `ValidasiException`, `BukuTidakTersediaException`, `Transaksi` | sudah |
| 1 | Sabtu pagi | Dani begal | `PasswordUtil`, `LogAktivitas` | sudah |
| 2 | Sabtu siang | Dani begal | `User`, `Admin`, `Petugas`, `LogDao`, `UserDao`, `AuthService` | sudah |
| 3 | Sabtu sore | Pedrik valo | `KategoriBuku`, `Buku`, `KategoriDao`, `BukuDao`, `KategoriService`, `BukuService` | sudah |
| 3 | Sabtu sore | Alpin gitaris | `Anggota`, `AnggotaDao`, `AnggotaService`, `Peminjaman`, `DetailPeminjaman`, `PeminjamanDao` | sudah |
| 3 | Sabtu sore | Dani begal | `UserService`, `LaporanDao`, `LaporanExporter`, `CsvExporter`, `TxtExporter` | sudah |
| 4 | Sabtu malam | Alpin gitaris | `PeminjamanService`, `StrukPeminjaman` | sudah |
| 4 | Sabtu malam | Chef cinta | `Pengembalian`, `PengembalianDao`, `PengembalianService` | sudah |
| 4 | Sabtu malam | Dani begal | `LaporanService` | sudah |
| 5 | Minggu | Charles | `KategoriPanel`, `BukuPanel`, `AnggotaPanel`, `UserPanel`, `docs/screenshots/` | sudah |
| 5 | Minggu | Chef cinta | `PeminjamanPanel`, `PengembalianPanel` | sudah |
| 5 | Minggu | RemonPatri | `BarChartPanel`, `DashboardPanel`, `LaporanPanel`, `LogPanel` | **menunggu commit** |
| 6 | Minggu sore | RemonPatri | `LoginFrame`, `MainFrame`, `Main` | **menunggu commit** |
| 6 | Minggu sore | Dani begal | `test/IntegrationTest.java`, `docs/skenario-uji.md`; jalankan tes, buka issue untuk bug | sudah |
| — | Senin | Semua | Perbaikan dari hasil QA; RemonPatri melengkapi README (NIM, link task board) | — |
| — | Senin 21:00 | RemonPatri | Cek checklist pengumpulan, push terakhir | — |
| — | Selasa sebelum 09:00 | RemonPatri | Kumpulkan link lewat Google Form, tanpa push | — |

Gelombang 2 hanya berisi Dani begal karena hampir semua service membutuhkan `AuthService`.

## Kondisi repository saat ini

Seluruh file gelombang **1–6 sudah masuk `main`**, kecuali milik RemonPatri. `MainFrame` (RemonPatri) memanggil
`UIStyle` dan 6 panel milik Charles dan Chef cinta — semuanya kini sudah ada, jadi file RemonPatri tinggal
di-commit dan aplikasi langsung bisa dikompilasi penuh.

Hasil verifikasi (branch `feature/frontend-utama-2`):

- Kompilasi `src/main/java` (54 file) → **70 class, 0 error**, diuji langsung dari repo tanpa file pinjaman.
- `app.Main` berjalan dan menampilkan dialog "Tidak bisa terhubung ke database" bila DB belum siap
  (jalur error skenario F1 bekerja).
- Semua API `UIStyle`, `LaporanService`, `KategoriService`, `AuthService`, dan `LaporanExporter` yang dipanggil
  file RemonPatri tersedia dengan signature yang cocok.
- Seluruh file teks lolos validasi UTF-8 ketat; tidak ada marker konflik.

### Satu bug yang memblokir kompilasi

`src/main/java/view/panel/PengembalianPanel.java` baris 25 (milik Chef cinta, commit `f20f824`) berisi karakter
sampah di akhir baris:

```java
import util.FormatUtil;~
```

Akibatnya seluruh proyek gagal dikompilasi dengan pesan
`error: class, interface, enum, or record expected`. Perbaikan dilakukan: karakter `~` dihapus.

### Ketidakcocokan API pengembalian (sudah diperbaiki)

`test/IntegrationTest.java` (Dani begal) memanggil API yang tidak ada pada `PengembalianService` (Chef cinta):
`pgs.proses(peminjaman, tanggal, catatan, bayarSekarang)` dan `lunasiDenda(Pengembalian)`. Service yang ada
memakai `kembalikan(int idPeminjaman, List<DetailPeminjaman>, String)` dan `lunasiDenda(int)`.

Tes sudah disesuaikan ke API service (kode produksi tidak diubah). Diuji pada database bersih:
**HASIL: 77 lulus, 0 gagal.**

Catatan penting: tes mengubah data, jadi **setiap kali** dijalankan harus didahului `schema.sql` lalu
`seed.sql`. Bila dijalankan dua kali tanpa reset, 3 cek akan gagal karena data seed sudah berubah — itu
perilaku normal, bukan bug.

Setelah semua file masuk dan bug diperbaiki, jalankan ulang `run.bat`/`run.sh` dan `IntegrationTest` untuk
memastikan tes lulus di `main` yang sudah lengkap.
