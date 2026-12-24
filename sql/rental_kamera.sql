-- Rental Kamera: DDL 5 tabel + data contoh. Aman dijalankan ulang (memulihkan database dari awal).
CREATE DATABASE IF NOT EXISTS rental_kamera CHARACTER SET utf8mb4;
USE rental_kamera;

DROP TABLE IF EXISTS detail_penyewaan;
DROP TABLE IF EXISTS penyewaan;
DROP TABLE IF EXISTS perlengkapan;
DROP TABLE IF EXISTS penyewa;
DROP TABLE IF EXISTS petugas;

CREATE TABLE petugas (
  id_petugas INT AUTO_INCREMENT PRIMARY KEY,
  username   VARCHAR(30)  NOT NULL UNIQUE,
  password   VARCHAR(100) NOT NULL,            -- SHA2-256, bukan teks asli
  nama       VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE penyewa (
  id_penyewa   INT AUTO_INCREMENT PRIMARY KEY,
  jenis        ENUM('MAHASISWA','UMUM') NOT NULL,
  nama         VARCHAR(100) NOT NULL,
  no_hp        VARCHAR(15)  NOT NULL,
  no_identitas VARCHAR(20)  NOT NULL UNIQUE,   -- NIM / NIK
  keterangan   VARCHAR(50)  NOT NULL           -- prodi / pekerjaan
) ENGINE=InnoDB;

CREATE TABLE perlengkapan (
  kode           VARCHAR(10) PRIMARY KEY,
  jenis          ENUM('KAMERA','AKSESORI') NOT NULL,
  nama           VARCHAR(100) NOT NULL,
  stok           INT NOT NULL CHECK (stok >= 0),
  tarif_per_hari INT NOT NULL CHECK (tarif_per_hari > 0),
  keterangan     VARCHAR(50)                   -- merek / kategori
) ENGINE=InnoDB;

CREATE TABLE penyewaan (
  no_sewa         VARCHAR(20) PRIMARY KEY,
  id_penyewa      INT NOT NULL,
  id_petugas      INT NOT NULL,
  tanggal         DATE NOT NULL,
  tgl_jatuh_tempo DATE NOT NULL,
  status          ENUM('DISEWA','KEMBALI') NOT NULL DEFAULT 'DISEWA',
  FOREIGN KEY (id_penyewa) REFERENCES penyewa(id_penyewa),
  FOREIGN KEY (id_petugas) REFERENCES petugas(id_petugas)
) ENGINE=InnoDB;

CREATE TABLE detail_penyewaan (
  id_detail          INT AUTO_INCREMENT PRIMARY KEY,
  no_sewa            VARCHAR(20) NOT NULL,
  kode_perlengkapan  VARCHAR(10) NOT NULL,
  jumlah             INT NOT NULL CHECK (jumlah > 0),
  tarif_per_hari     INT NOT NULL,
  tgl_kembali        DATE NULL,
  denda              INT NOT NULL DEFAULT 0,
  FOREIGN KEY (no_sewa) REFERENCES penyewaan(no_sewa) ON DELETE CASCADE,
  FOREIGN KEY (kode_perlengkapan) REFERENCES perlengkapan(kode)
) ENGINE=InnoDB;

-- Login: admin / admin123 dan kasir1 / kasir123
INSERT INTO petugas (username, password, nama) VALUES
 ('admin', SHA2('admin123',256), 'Administrator'),
 ('kasir1', SHA2('kasir123',256), 'Kasir Satu');

INSERT INTO penyewa (jenis, nama, no_hp, no_identitas, keterangan) VALUES
 ('MAHASISWA','Farrel Ega Laksana','081234567890','202553107','Sistem Informasi'),
 ('MAHASISWA','Siti Rahma','081311112222','202553021','Sistem Informasi'),
 ('MAHASISWA','Andi Pratama','081322223333','202553045','Teknik Informatika'),
 ('UMUM','Budi Santoso','081298765432','3319010101900001','Wiraswasta'),
 ('UMUM','Rina Wulandari','081355556666','3319024505950002','Fotografer'),
 ('UMUM','Dedi Kurniawan','081377778888','3319031203880003','Karyawan');

-- stok = stok saat ini (sudah dikurangi unit yang sedang disewa)
INSERT INTO perlengkapan (kode, jenis, nama, stok, tarif_per_hari, keterangan) VALUES
 ('KM01','KAMERA','Canon EOS 200D',3,150000,'Canon'),
 ('KM02','KAMERA','Sony A6000',1,175000,'Sony'),
 ('KM03','KAMERA','Nikon D3500',1,140000,'Nikon'),
 ('AK01','AKSESORI','Lensa 50mm',5,40000,'Lensa'),
 ('AK02','AKSESORI','Tripod',2,25000,'Penyangga'),
 ('AK03','AKSESORI','Memory Card 64GB',9,15000,'Penyimpanan');

INSERT INTO penyewaan (no_sewa, id_penyewa, id_petugas, tanggal, tgl_jatuh_tempo, status) VALUES
 ('S001',1,1,'2026-12-10','2026-12-13','KEMBALI'),
 ('S002',4,1,'2026-12-18','2026-12-25','DISEWA'),
 ('S003',2,2,'2026-12-20','2026-12-23','DISEWA');

-- S001 kembali telat 2 hari: Kamera 2x1x50000 = 100000, Aksesori 2x1x10000 = 20000
INSERT INTO detail_penyewaan (no_sewa, kode_perlengkapan, jumlah, tarif_per_hari, tgl_kembali, denda) VALUES
 ('S001','KM01',1,150000,'2026-12-15',100000),
 ('S001','AK01',1,40000,'2026-12-15',20000),
 ('S002','KM02',1,175000,NULL,0),
 ('S002','AK02',2,25000,NULL,0),
 ('S003','KM03',1,140000,NULL,0),
 ('S003','AK03',1,15000,NULL,0);
