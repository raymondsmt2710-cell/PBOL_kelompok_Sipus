-- =====================================================================
-- SIPUS - Data contoh (minimal 10 baris per tabel master)
-- Jalankan setelah schema.sql: psql -U postgres -d sipus -f database/seed.sql
--
-- Akun login:
--   Admin   : admin   / admin123   (juga: kepala / admin123)
--   Petugas : petugas / petugas123 (dan 7 akun petugas lain, password sama)
--
-- Tanggal transaksi dibuat relatif terhadap CURRENT_DATE agar data
-- "terlambat" dan "denda" selalu muncul kapan pun seed dijalankan.
-- =====================================================================

-- ---------------------------------------------------------------------
-- users (10)
-- ---------------------------------------------------------------------
INSERT INTO users (id, username, password_hash, nama, role) VALUES
(1,  'admin',   '65536:8i6JJfJps9ZpJA2lH755gg==:LAUfK0w+z52lNePZ2Ua0pK2UkHcBYoOZSg4A2h++4jc=',   'Administrator',        'ADMIN'),
(2,  'kepala',  '65536:8i6JJfJps9ZpJA2lH755gg==:LAUfK0w+z52lNePZ2Ua0pK2UkHcBYoOZSg4A2h++4jc=',   'Dra. Rahmawati Siregar','ADMIN'),
(3,  'petugas', '65536:q+ciJgyTVkqO/+8GpGbZkw==:TjQu4qtZgXRv5PrxmF6+ISa/RznD7RWlnHU0inxHjZA=', 'Budi Santoso',         'PETUGAS'),
(4,  'sari',    '65536:q+ciJgyTVkqO/+8GpGbZkw==:TjQu4qtZgXRv5PrxmF6+ISa/RznD7RWlnHU0inxHjZA=', 'Sari Ginting',         'PETUGAS'),
(5,  'andi',    '65536:q+ciJgyTVkqO/+8GpGbZkw==:TjQu4qtZgXRv5PrxmF6+ISa/RznD7RWlnHU0inxHjZA=', 'Andi Pratama',         'PETUGAS'),
(6,  'dewi',    '65536:q+ciJgyTVkqO/+8GpGbZkw==:TjQu4qtZgXRv5PrxmF6+ISa/RznD7RWlnHU0inxHjZA=', 'Dewi Lestari',         'PETUGAS'),
(7,  'joko',    '65536:q+ciJgyTVkqO/+8GpGbZkw==:TjQu4qtZgXRv5PrxmF6+ISa/RznD7RWlnHU0inxHjZA=', 'Joko Susilo',          'PETUGAS'),
(8,  'maria',   '65536:q+ciJgyTVkqO/+8GpGbZkw==:TjQu4qtZgXRv5PrxmF6+ISa/RznD7RWlnHU0inxHjZA=', 'Maria Tarigan',        'PETUGAS'),
(9,  'rudi',    '65536:q+ciJgyTVkqO/+8GpGbZkw==:TjQu4qtZgXRv5PrxmF6+ISa/RznD7RWlnHU0inxHjZA=', 'Rudi Hartono',         'PETUGAS'),
(10, 'lina',    '65536:q+ciJgyTVkqO/+8GpGbZkw==:TjQu4qtZgXRv5PrxmF6+ISa/RznD7RWlnHU0inxHjZA=', 'Lina Sembiring',       'PETUGAS');

-- ---------------------------------------------------------------------
-- kategori_buku (10)
-- ---------------------------------------------------------------------
INSERT INTO kategori_buku (id, nama_kategori) VALUES
(1,  'Fiksi'),
(2,  'Sains'),
(3,  'Matematika'),
(4,  'Sejarah'),
(5,  'Teknologi Informasi'),
(6,  'Bahasa'),
(7,  'Agama'),
(8,  'Biografi'),
(9,  'Referensi'),
(10, 'Seni & Budaya');

-- ---------------------------------------------------------------------
-- buku (15) - stok_tersedia dihitung ulang di bagian akhir file
-- ---------------------------------------------------------------------
INSERT INTO buku (id, kode_buku, judul, pengarang, penerbit, tahun_terbit, id_kategori, stok_total, stok_tersedia) VALUES
(1,  'BK-001', 'Laskar Pelangi',                       'Andrea Hirata',          'Bentang Pustaka',  2005, 1,  5, 5),
(2,  'BK-002', 'Bumi Manusia',                         'Pramoedya Ananta Toer',  'Lentera Dipantara',1980, 1,  3, 3),
(3,  'BK-003', 'Fisika Dasar Jilid 1',                 'Halliday & Resnick',     'Erlangga',         2010, 2,  4, 4),
(4,  'BK-004', 'Kimia untuk SMA Kelas X',              'Michael Purba',          'Erlangga',         2018, 2,  6, 6),
(5,  'BK-005', 'Matematika Diskrit',                   'Rinaldi Munir',          'Informatika',      2016, 3,  3, 3),
(6,  'BK-006', 'Kalkulus Edisi 9',                     'Purcell & Varberg',      'Erlangga',         2011, 3,  2, 2),
(7,  'BK-007', 'Sejarah Indonesia Modern',             'M.C. Ricklefs',          'Serambi',          2008, 4,  2, 2),
(8,  'BK-008', 'Pemrograman Java untuk Pemula',        'Abdul Kadir',            'Andi Offset',      2019, 5,  4, 4),
(9,  'BK-009', 'Basis Data',                           'Fathansyah',             'Informatika',      2015, 5,  3, 3),
(10, 'BK-010', 'Kamus Besar Bahasa Indonesia',         'Tim Badan Bahasa',       'Balai Pustaka',    2016, 9,  2, 2),
(11, 'BK-011', 'English Grammar in Use',               'Raymond Murphy',         'Cambridge',        2019, 6,  3, 3),
(12, 'BK-012', 'Habibie & Ainun',                      'B.J. Habibie',           'THC Mandiri',      2010, 8,  2, 2),
(13, 'BK-013', 'Sejarah Kebudayaan Islam',             'Tim Penulis',            'Kemenag RI',       2020, 7,  5, 5),
(14, 'BK-014', 'Seni Tari Nusantara',                  'Sri Rochana',            'Kanisius',         2014, 10, 1, 1),
(15, 'BK-015', 'Clean Code',                           'Robert C. Martin',       'Prentice Hall',    2008, 5,  2, 2);

-- ---------------------------------------------------------------------
-- anggota (12)
-- ---------------------------------------------------------------------
INSERT INTO anggota (id, no_induk, nama, jenis, kontak) VALUES
(1,  '2324001', 'Ahmad Fauzi',          'SISWA', '081234500001'),
(2,  '2324002', 'Bunga Citra',          'SISWA', '081234500002'),
(3,  '2324003', 'Cahya Nugraha',        'SISWA', '081234500003'),
(4,  '2324004', 'Dinda Permata',        'SISWA', '081234500004'),
(5,  '2324005', 'Eko Saputra',          'SISWA', '081234500005'),
(6,  '2324006', 'Fitri Handayani',      'SISWA', '081234500006'),
(7,  '2324007', 'Gilang Ramadhan',      'SISWA', '081234500007'),
(8,  '2324008', 'Hana Pertiwi',         'SISWA', '081234500008'),
(9,  '197801012005011001', 'Drs. Irwan Sitepu',  'GURU', '081234500009'),
(10, '198205152008012002', 'Juliana Br Karo, S.Pd', 'GURU', '081234500010'),
(11, '2324009', 'Kevin Sinaga',         'SISWA', '081234500011'),
(12, '2324010', 'Larasati Putri',       'SISWA', NULL);

-- ---------------------------------------------------------------------
-- peminjaman + detail_peminjaman + pengembalian
-- ---------------------------------------------------------------------
-- Selesai, tepat waktu
INSERT INTO peminjaman (id, kode_pinjam, id_anggota, id_user, tgl_pinjam, tgl_rencana_kembali, status) VALUES
(1,  'PJ-SEED-001', 1, 3, CURRENT_DATE - 30, CURRENT_DATE - 23, 'DIKEMBALIKAN'),
(2,  'PJ-SEED-002', 2, 3, CURRENT_DATE - 28, CURRENT_DATE - 21, 'DIKEMBALIKAN'),
(3,  'PJ-SEED-003', 3, 4, CURRENT_DATE - 25, CURRENT_DATE - 18, 'DIKEMBALIKAN'),
-- Selesai, terlambat - denda lunas
(4,  'PJ-SEED-004', 4, 4, CURRENT_DATE - 16, CURRENT_DATE - 9,  'DIKEMBALIKAN'),
-- Selesai, terlambat - denda BELUM lunas (anggota 5 & 6 diblokir meminjam)
(5,  'PJ-SEED-005', 5, 3, CURRENT_DATE - 16, CURRENT_DATE - 9,  'DIKEMBALIKAN'),
(6,  'PJ-SEED-006', 6, 5, CURRENT_DATE - 10, CURRENT_DATE - 3,  'DIKEMBALIKAN'),
-- Masih dipinjam, SUDAH terlambat
(7,  'PJ-SEED-007', 7, 3, CURRENT_DATE - 12, CURRENT_DATE - 5,  'DIPINJAM'),
(8,  'PJ-SEED-008', 8, 4, CURRENT_DATE - 10, CURRENT_DATE - 3,  'DIPINJAM'),
-- Masih dipinjam, belum jatuh tempo
(9,  'PJ-SEED-009', 9, 3, CURRENT_DATE - 3,  CURRENT_DATE + 4,  'DIPINJAM'),
(10, 'PJ-SEED-010', 1, 5, CURRENT_DATE - 2,  CURRENT_DATE + 5,  'DIPINJAM'),
(11, 'PJ-SEED-011', 10,4, CURRENT_DATE - 1,  CURRENT_DATE + 6,  'DIPINJAM'),
-- Anggota 11 sudah memakai kuota penuh (3 buku)
(12, 'PJ-SEED-012', 11,3, CURRENT_DATE,                   CURRENT_DATE + 7,  'DIPINJAM');

INSERT INTO detail_peminjaman (id_peminjaman, id_buku, kondisi_saat_pinjam) VALUES
(1, 1, 'Baik'), (1, 8, 'Baik'),
(2, 1, 'Baik'),
(3, 3, 'Baik'), (3, 5, 'Cukup'),
(4, 1, 'Baik'),
(5, 8, 'Baik'), (5, 9, 'Baik'),
(6, 2, 'Cukup'),
(7, 1, 'Baik'), (7, 4, 'Baik'),
(8, 8, 'Baik'),
(9, 7, 'Baik'),
(10, 15, 'Baik'),
(11, 3, 'Baik'), (11, 11, 'Baik'),
(12, 1, 'Baik'), (12, 8, 'Baik'), (12, 14, 'Baik');

INSERT INTO pengembalian (id, id_peminjaman, id_user, tgl_kembali, jumlah_buku, hari_terlambat, denda, status_denda, catatan_kondisi) VALUES
(1, 1, 3, CURRENT_DATE - 24, 2, 0, 0,     'TIDAK_ADA',   'Baik'),
(2, 2, 4, CURRENT_DATE - 21, 1, 0, 0,     'TIDAK_ADA',   'Baik'),
(3, 3, 4, CURRENT_DATE - 19, 2, 0, 0,     'TIDAK_ADA',   'Cukup - sampul sedikit lecek'),
(4, 4, 3, CURRENT_DATE - 6,  1, 3, 3000,  'LUNAS',       'Baik'),
(5, 5, 5, CURRENT_DATE - 4,  2, 5, 10000, 'BELUM_LUNAS', 'Baik'),
(6, 6, 3, CURRENT_DATE - 1,  1, 2, 2000,  'BELUM_LUNAS', 'Rusak Ringan - halaman 12 sobek'),
-- Pengembalian SEBAGIAN: PJ-SEED-011 meminjam 2 buku, baru 1 yang dikembalikan
(7, 11, 4, CURRENT_DATE,                  1, 0, 0,     'TIDAK_ADA',   'Baik');

-- Tandai buku pada peminjaman yang sudah selesai sebagai DIKEMBALIKAN
UPDATE detail_peminjaman d
SET status_item = 'DIKEMBALIKAN', tgl_kembali = pg.tgl_kembali, id_pengembalian = pg.id
FROM peminjaman p
JOIN pengembalian pg ON pg.id_peminjaman = p.id
WHERE p.id = d.id_peminjaman AND p.status = 'DIKEMBALIKAN';

-- PJ-SEED-011: hanya buku id 11 yang sudah kembali, buku id 3 masih dipinjam
UPDATE detail_peminjaman
SET status_item = 'DIKEMBALIKAN', tgl_kembali = CURRENT_DATE, id_pengembalian = 7
WHERE id_peminjaman = 11 AND id_buku = 11;

-- ---------------------------------------------------------------------
-- Sinkronkan stok_tersedia = stok_total - eksemplar yang sedang dipinjam
-- ---------------------------------------------------------------------
UPDATE buku b
SET stok_tersedia = b.stok_total - (
    SELECT COUNT(*) FROM detail_peminjaman d
    WHERE d.id_buku = b.id AND d.status_item = 'DIPINJAM');

-- ---------------------------------------------------------------------
-- log_aktivitas (contoh)
-- ---------------------------------------------------------------------
INSERT INTO log_aktivitas (id_user, aksi, keterangan, waktu) VALUES
(1, 'LOGIN',  'Login sebagai ADMIN',          NOW() - INTERVAL '2 days'),
(1, 'TAMBAH', 'Buku: BK-015 Clean Code',      NOW() - INTERVAL '2 days'),
(3, 'LOGIN',  'Login sebagai PETUGAS',        NOW() - INTERVAL '1 days'),
(3, 'PINJAM', 'PJ-SEED-009 oleh 197801012005011001 (1 buku)', NOW() - INTERVAL '1 days'),
(5, 'KEMBALI','PJ-SEED-005, 2 buku, terlambat 5 hari, denda Rp 10.000 (BELUM_LUNAS)', NOW() - INTERVAL '1 days');

-- ---------------------------------------------------------------------
-- Karena id di atas diisi manual, majukan sequence IDENTITY ke id terbesar
-- agar data baru dari aplikasi tidak bentrok (khusus PostgreSQL).
-- ---------------------------------------------------------------------
SELECT setval(pg_get_serial_sequence('users', 'id'),             (SELECT MAX(id) FROM users));
SELECT setval(pg_get_serial_sequence('kategori_buku', 'id'),     (SELECT MAX(id) FROM kategori_buku));
SELECT setval(pg_get_serial_sequence('buku', 'id'),              (SELECT MAX(id) FROM buku));
SELECT setval(pg_get_serial_sequence('anggota', 'id'),           (SELECT MAX(id) FROM anggota));
SELECT setval(pg_get_serial_sequence('peminjaman', 'id'),        (SELECT MAX(id) FROM peminjaman));
SELECT setval(pg_get_serial_sequence('detail_peminjaman', 'id'), (SELECT MAX(id) FROM detail_peminjaman));
SELECT setval(pg_get_serial_sequence('pengembalian', 'id'),      (SELECT MAX(id) FROM pengembalian));
SELECT setval(pg_get_serial_sequence('log_aktivitas', 'id'),     (SELECT MAX(id) FROM log_aktivitas));
