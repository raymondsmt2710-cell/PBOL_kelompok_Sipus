# Skenario Uji SIPUS

Disusun oleh QA (Anggota 6). Jalankan ulang `schema.sql` + `seed.sql` sebelum menguji. Kolom **Hasil** diisi saat pengujian (Lulus/Gagal + catatan).

## A. Autentikasi & hak akses

| ID | Skenario | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|---|
| A1 | Login benar (admin) | `admin` / `admin123` | Masuk MainFrame, 9 menu sidebar | Lulus: 9 menu |
| A2 | Login benar (petugas) | `petugas` / `petugas123` | 5 menu: Dashboard, Master Buku, Master Anggota, Peminjaman, Pengembalian | Lulus: 5 menu |
| A3 | Password salah | `admin` / `salah` | Pesan "Username atau password salah", password dikosongkan | Lulus |
| A4 | Field kosong | Klik Masuk tanpa isi | Pesan "Username dan password wajib diisi" | Lulus |
| A5 | Petugas buka Master Buku | Login petugas → Master Buku | Tabel tampil, form & tombol ubah/hapus tidak ada | Lulus sebagian: ubah/hapus ditolak; tombol belum diuji |
| A6 | Menu bar sesuai role | Login petugas → menu Master | Item Kategori & User nonaktif (abu-abu) | Lulus sebagian: `bolehAkses()` false; tampilan belum diuji |
| A7 | Logout | File → Logout (Ctrl+L) | Kembali ke LoginFrame, tercatat di log | Lulus sebagian: log `LOGOUT` tercatat; frame belum diuji |

## B. Master data

| ID | Skenario | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|---|
| B1 | Tambah kategori | Isi "Komik" → Simpan | Muncul di tabel | Lulus |
| B2 | Kategori duplikat | Isi "Fiksi" → Simpan | Ditolak: sudah ada | Lulus |
| B3 | Hapus kategori terpakai | Pilih Fiksi → Hapus | Ditolak: masih dipakai buku (aturan 7) | Lulus |
| B4 | Tambah buku | Isi semua field → Simpan | Tersimpan, stok tersedia = stok total | Lulus: stok 3/3 |
| B5 | Kode buku duplikat | Kode `BK-001` | Ditolak | Lulus |
| B6 | Field wajib kosong | Judul kosong | Ditolak | Lulus |
| B7 | Kurangi stok di bawah yang dipinjam | BK-001 (2 dipinjam) stok total → 1 | Ditolak | Lulus |
| B8 | Filter kategori | Pilih "Teknologi Informasi" | Hanya 3 buku TI | Lulus: 3 buku |
| B9 | Stok menipis | Lihat tabel buku | Baris stok tersedia ≤ 2 berwarna kuning | Belum diuji: perlu `BukuPanel` |
| B10 | Hapus buku pernah dipinjam | Pilih BK-001 → Hapus | Ditolak (aturan 7) | Lulus |
| B11 | Tambah anggota (petugas) | Login petugas → isi anggota → Simpan | Tersimpan; tombol Hapus tidak tampil untuk petugas | Lulus sebagian: tersimpan; tombol belum diuji |
| B12 | No. induk duplikat | `2324001` | Ditolak | Lulus |
| B13 | Kontak tidak valid | Kontak `abc` | Ditolak | Lulus |
| B14 | Status pinjam | Klik kanan Eko Saputra → Lihat status pinjam | Denda Rp 5.000, "TIDAK BISA meminjam" | Lulus dengan koreksi: denda sebenarnya Rp 10.000 (5 hari x 2 buku x Rp 1.000) |
| B15 | Tambah user | Username `uji`, password `123` | Ditolak: minimal 6 karakter | Lulus |
| B16 | Hapus akun sendiri | Login admin → hapus `admin` | Ditolak | Lulus |
| B17 | Ubah user tanpa ganti password | Ubah nama, password kosong | Tersimpan, password lama tetap berlaku | Lulus: hash tidak berubah |
| B18 | Pencarian langsung | Ketik "ahmad" di kolom cari anggota | Tabel tersaring seketika | Belum diuji: perlu `AnggotaPanel` |
| B19 | Sorting | Klik header kolom | Urut naik/turun | Belum diuji: perlu `TableRowSorter` |

## C. Peminjaman

| ID | Skenario | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|---|
| C1 | Pinjam normal | Anggota Larasati, 2 buku → Simpan | Tersimpan, kode `PJ-yyyyMMdd-001`, struk di `struk/`, stok berkurang | Lulus sebagian: kode sesuai pola, stok berkurang; struk belum diuji |
| C2 | Denda belum lunas | Anggota Eko Saputra | Label merah; simpan ditolak (aturan 5) | Lulus sebagian: simpan ditolak; label belum diuji |
| C3 | Kuota penuh | Anggota Kevin Sinaga | Label merah "3/3"; tambah ke keranjang ditolak (aturan 1) | Lulus sebagian: 3 buku aktif; label belum diuji |
| C4 | Melebihi sisa kuota | Ahmad (1 aktif) tambah 3 buku | Buku ke-3 ditolak | Lulus |
| C5 | Buku stok 0 | BK-014 tidak muncul di daftar buku tersedia (aturan 2) | | Lulus |
| C6 | Buku dobel di keranjang | Tambah buku sama dua kali | Ditolak | Lulus |
| C7 | Keranjang kosong | Simpan tanpa buku | Ditolak | Lulus |
| C8 | Lama pinjam | Spinner tidak bisa > 7 (aturan 3) | | Lulus sebagian: validasi 1-7 hari; spinner belum diuji |
| C9 | Rollback | (otomatis di IntegrationTest) keranjang berisi buku stok habis | Tidak ada header/stok yang berubah | Lulus |

## D. Pengembalian & denda

| ID | Skenario | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|---|
| D1 | Baris terlambat | Buka Pengembalian | PJ-SEED-007 & 008 berwarna merah | Lulus sebagian: 2 baris terlambat; pewarnaan belum diuji |
| D2 | Tepat waktu | Kembalikan PJ-SEED-009 hari ini | Denda Rp 0, stok bertambah | Belum diuji: perlu `PengembalianService` |
| D3 | Terlambat, belum bayar | PJ-SEED-007 (2 buku, terlambat 5 hari), tidak centang bayar | Denda Rp 10.000 BELUM LUNAS, muncul di tab Denda | Lulus |
| D4 | Terlambat, bayar langsung | PJ-SEED-008, centang bayar | Denda Rp 3.000 LUNAS | Belum diuji: perlu `PengembalianService` |
| D5 | Ubah tanggal kembali | Mundurkan tanggal | Hari terlambat & denda dihitung ulang otomatis | Belum diuji: perlu `PengembalianService` |
| D6 | Tanggal sebelum tgl pinjam | Pilih tanggal sebelum pinjam | Ditolak | Lulus |
| D7 | Tanggal masa depan | Pilih besok | Ditolak | Belum diuji: perlu `PengembalianService` |
| D8 | Lunasi denda | Tab Denda → pilih → Tandai Lunas | Hilang dari daftar, anggota bisa pinjam lagi | Lulus |
| D9 | Pengembalian sebagian | PJ-SEED-007, hapus centang salah satu buku → Proses | Denda dihitung untuk 1 buku; peminjaman tetap di daftar aktif dengan "1 dari 2" | Lulus |
| D10 | Sisa buku menyusul | Pilih lagi PJ-SEED-007 → Proses | Buku yang sudah kembali tidak bisa dicentang; setelah diproses, peminjaman hilang dari daftar aktif | Lulus |
| D11 | Tanpa buku dipilih | Hapus semua centang → Proses | Ditolak: "Centang minimal satu buku" | Lulus |
| D12 | Data seed sebagian | Pilih PJ-SEED-011 | 1 buku berstatus "Kembali", 1 buku masih "Dipinjam" | Lulus |

## D2. Dashboard

| ID | Skenario | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|---|
| DB1 | Grafik denda 7 hari | Login, buka Dashboard | Grafik kanan berisi 7 tanggal; 4 hari lalu Rp 10.000, 6 hari lalu Rp 3.000, kemarin Rp 2.000 | Lulus sebagian: data 7 hari sesuai; penggambaran batang belum diuji |
| DB2 | Grafik ikut berubah | Proses pengembalian terlambat, kembali ke Dashboard | Denda hari ini bertambah sesuai denda yang baru dicatat | Belum diuji: perlu `PengembalianPanel` dan `BarChartPanel` |

## E. Laporan

| ID | Skenario | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|---|
| E1 | Buku terpopuler | Periode 60 hari | Laskar Pelangi teratas | Lulus |
| E2 | Filter kategori | Kategori Sains | Hanya buku Sains | Lulus: 2 baris |
| E3 | Peminjaman per status | Status DIPINJAM | Hanya yang belum kembali | Lulus: 6 baris |
| E4 | Anggota terlambat | Pilih jenis ini | Filter tanggal nonaktif, PJ-SEED-007/008 muncul | Lulus sebagian: 2 baris; filter belum diuji |
| E5 | Rekap denda | Status BELUM_LUNAS | Ada baris TOTAL | Lulus |
| E6 | Tanggal terbalik | Dari > Sampai | Ditolak | Lulus |
| E7 | Ekspor CSV | Tampilkan → Ekspor CSV | File `.csv` terbuka rapi di Excel | Lulus: file terbentuk 271 byte |
| E8 | Ekspor TXT | Tampilkan → Ekspor TXT | File `.txt` berkolom rata | Lulus: file terbentuk 922 byte |
| E9 | Ekspor tanpa data | Ekspor sebelum Tampilkan | Peringatan | Lulus |

## F. Lain-lain

| ID | Skenario | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|---|
| F1 | Database mati saat start | Hentikan service PostgreSQL → jalankan aplikasi | Dialog "Tidak bisa terhubung ke database" + petunjuk | Belum diuji: perlu `app.Main` |
| F2 | Log aktivitas | Login, tambah, ubah, hapus, pinjam, kembali → buka Log | Setiap aksi tercatat di halaman Log | Lulus |
| F3 | Pintasan | Tekan Ctrl+S / Ctrl+F | Ctrl+S menyimpan form, Ctrl+F fokus ke kolom cari | Belum diuji: perlu `MainFrame` |
| F4 | Klik kanan tabel | Klik kanan pada baris tabel | Muncul menu Ubah/Hapus | Belum diuji: perlu panel master |
| F5 | Klik ganda baris | Klik ganda satu baris | Data masuk ke form | Belum diuji: perlu panel master |
| F6 | Tutup jendela | Klik tombol X pada jendela | Muncul konfirmasi keluar | Belum diuji: perlu `MainFrame` |

## Uji otomatis

`test/IntegrationTest.java` menjalankan 76 skenario (semua aturan bisnis, pengembalian sebagian, rollback transaksi, ekspor, CHECK constraint). Hasil terakhir: **76 lulus, 0 gagal**.
