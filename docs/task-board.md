# Task board (GitHub Projects) — isi siap salin

Cara pakai: buat Project baru di repository `PBOL_kelompok_Sipus` (template **Board**), buat 4 kolom
**To Do · In Progress · Review · Done**, lalu salin setiap baris di bawah menjadi satu card/issue.
Isi kolom **PIC** dan **Tenggat**, dan pakai template issue `Task fitur` (`.github/ISSUE_TEMPLATE/task.md`).
Setelah dibuat, isi link board di `README.md` dan `docs/Plan.md`.

Aturan singkat: satu card = satu pekerjaan yang bisa ditutup dalam sekali kerja; setiap card punya PIC
(satu orang), tenggat, dan deskripsi. PR yang menutup card ditulis `Closes #<nomor issue>`.

---

## Gelombang 1 — fondasi

| Task | PIC | Tenggat | Deskripsi |
|---|---|---|---|
| Buat repo public + undang collaborator | RemonPatri | Sab 28 Nov 16.00 | Repo `PBOL_kelompok_Sipus` public, 5 anggota diundang sebagai collaborator, branch protection `main` |
| Buat task board GitHub Projects | RemonPatri | Sab 28 Nov 16.00 | 4 kolom, isi semua task dari dokumen ini, link ditempel di README |
| Commit file dasar repo | RemonPatri | Sab 28 Nov 16.00 | `.gitignore`, `README.md`, `.github/`, `run.bat`, `run.sh`, `docs/Plan.md`, `docs/pembagian-commit.md`, `docs/task-board.md` |
| Commit database + lib + koneksi | Pedrik valo | Sab 28 Nov 16.00 | `database/schema.sql`, `database/seed.sql`, `lib/postgresql-42.7.2.jar`, `db.properties.example`, `DatabaseConnection`, `CrudDao` |
| Commit `UIStyle` + `ActionListenerGuard` | Charles | Sab 28 Nov 16.00 | Helper tampilan (warna, font, tombol, tabel, popup, shortcut) dan pelindung ActionListener dari klik ganda |
| Commit util + exception + `Transaksi` | Alpin gitaris | Sab 28 Nov 16.00 | `Konstanta`, `FormatUtil`, `ValidasiException`, `BukuTidakTersediaException`, abstract `Transaksi` |
| Commit `PasswordUtil` + `LogAktivitas` | Dani begal | Sab 28 Nov 16.00 | Hash PBKDF2 + salt, model log aktivitas |
| Semua anggota: pasang JDK 17+ & PostgreSQL, jalankan aplikasi | Semua | Sab 28 Nov 18.00 | Clone, salin `db.properties`, jalankan `schema.sql` lalu `seed.sql`, `run.bat` sampai layar login muncul |

## Gelombang 2 — autentikasi

| Task | PIC | Tenggat | Deskripsi |
|---|---|---|---|
| Backend user & login | Dani begal | Sab 28 Nov 14.00 | `User` (abstract), `Admin`, `Petugas`, `LogDao`, `UserDao`, `AuthService` (login, logout, `wajibAdmin`). **Prioritas**: dibutuhkan hampir semua service |

## Gelombang 3 — master & transaksi dasar

| Task | PIC | Tenggat | Deskripsi |
|---|---|---|---|
| Backend Buku & Kategori | Pedrik valo | Sab 28 Nov 18.00 | `KategoriBuku`, `Buku`, `KategoriDao`, `BukuDao` (cari ILIKE, kurangi stok atomic), `KategoriService`, `BukuService` |
| Backend Anggota & Peminjaman | Alpin gitaris | Sab 28 Nov 18.00 | `Anggota`, `AnggotaDao`, `AnggotaService`, `Peminjaman`, `DetailPeminjaman`, `PeminjamanDao` (kode PJ-yyyyMMdd-NNN, `tandaiKembali`) |
| Backend user service, laporan, exporter | Dani begal | Sab 28 Nov 18.00 | `UserService`, `LaporanDao` (query JOIN), `LaporanExporter` + `CsvExporter` + `TxtExporter` |

## Gelombang 4 — transaksi & pengembalian

| Task | PIC | Tenggat | Deskripsi |
|---|---|---|---|
| `PeminjamanService` + struk | Alpin gitaris | Sab 28 Nov 21.00 | 8 aturan bisnis, transaksi commit/rollback, `StrukPeminjaman` |
| Pengembalian (model → service) | Chef cinta | Sab 28 Nov 21.00 | `Pengembalian`, `PengembalianDao`, `PengembalianService` (sebagian, denda per buku, `SELECT ... FOR UPDATE`, pelunasan) |
| `LaporanService` | Dani begal | Sab 28 Nov 21.00 | `JenisLaporan` (header JTable), filter tanggal, ekspor, log ekspor |

## Gelombang 5 — tampilan

| Task | PIC | Tenggat | Deskripsi |
|---|---|---|---|
| Panel master (Kategori, Buku, Anggota, User) + screenshot | Charles | Min 29 Nov 15.00 | Form + JTable, hapus disembunyikan untuk Petugas, stok menipis kuning, `docs/screenshots/` |
| Panel Peminjaman + Pengembalian | Chef cinta | Min 29 Nov 15.00 | Keranjang pinjam, validasi kuota/denda/stok, baris terlambat merah, centang buku, pelunasan denda |
| Panel Dashboard, BarChart, Laporan, Log | RemonPatri | Min 29 Nov 15.00 | Dua grafik Graphics2D, filter + tombol ekspor CSV/TXT |

## Gelombang 6 — jendela utama, tes, demo

| Task | PIC | Tenggat | Deskripsi |
|---|---|---|---|
| `LoginFrame`, `MainFrame`, `Main` | RemonPatri | Min 29 Nov 18.00 | CardLayout, sidebar MouseAdapter, JMenuBar nonaktif sesuai role, konfirmasi keluar |
| Tes otomatis + `docs/skenario-uji.md` | Dani begal | Min 29 Nov 21.00 | `test/IntegrationTest.java` 77 skenario, isi kolom Hasil, buka issue untuk setiap bug |
| Review + merge semua PR | RemonPatri | Min 29 Nov 21.00 | Minimal satu reviewer lain per PR; `main` selalu bisa dikompilasi |
| **Perbaiki `PengembalianPanel.java` baris 25** | Chef cinta | **Segera** | Hapus karakter `~` di akhir `import util.FormatUtil;~` — saat ini seluruh proyek gagal dikompilasi |
| Perbaikan dari hasil QA | Semua | Sen 30 Nov 15.00 | Kerjakan setiap issue `bug` yang dibuka QA |
| Lengkapi README (nama, NIM, link task board) | RemonPatri | Sen 30 Nov 18.00 | Isi semua `_isi_` di README + Plan |
| Latihan demo bersama | Semua | Sen 30 Nov 19.00 | Urutan demo 1–9, masing-masing menyiapkan bagiannya |
| Reset database + cek checklist pengumpulan | Pedrik valo & RemonPatri | Sen 30 Nov 20.00 | `schema.sql` lalu `seed.sql`, siapkan pgAdmin, cek checklist di `docs/Plan.md` |
| Push terakhir + kumpulkan link Google Form | RemonPatri | Sen 30 Nov 21.00 / Sel 1 Des 09.00 | **Tidak ada push setelah Senin 21.00**; link dikumpulkan Selasa sebelum 09.00 |

---

## Saran alur pindah kolom

1. **To Do** → card yang belum mulai.
2. **In Progress** → saat branch `feature/...` dibuat. Satu orang maksimal 2 card sekaligus.
3. **Review** → saat Pull Request dibuka. Reviewer = minimal satu anggota lain.
4. **Done** → setelah PR di-merge ke `main`.

## Status saat ini

Semua card gelombang 1–6 sudah **Done** karena file-nya sudah ada di `main`, kecuali:

- File milik RemonPatri (gelombang 1 dasar, 5, 6) → **Review**, tinggal commit dan buka PR.
- **Perbaikan `PengembalianPanel.java` baris 25** (Chef cinta) → **To Do**, paling mendesak karena memblokir
  kompilasi seluruh proyek.
