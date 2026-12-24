package dao;

import java.sql.*;
import java.time.LocalDate;
import model.*;
import util.Koneksi;

// Menyusun isi laporan L1 dan L2 sebagai teks siap cetak.
public class LaporanDao {

    // L1: bukti penyewaan satu transaksi
    public String bukti(String noSewa) throws SQLException {
        String sql = "SELECT s.no_sewa, s.tanggal, s.tgl_jatuh_tempo, s.status, p.nama AS penyewa, p.jenis, "
            + "t.nama AS petugas, l.nama AS alat, d.jumlah, d.tarif_per_hari, d.denda, "
            + "d.jumlah * d.tarif_per_hari * DATEDIFF(s.tgl_jatuh_tempo, s.tanggal) AS subtotal "
            + "FROM penyewaan s JOIN penyewa p ON p.id_penyewa = s.id_penyewa "
            + "JOIN petugas t ON t.id_petugas = s.id_petugas "
            + "JOIN detail_penyewaan d ON d.no_sewa = s.no_sewa "
            + "JOIN perlengkapan l ON l.kode = d.kode_perlengkapan WHERE s.no_sewa = ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, noSewa);
            try (ResultSet rs = ps.executeQuery()) {
                StringBuilder teks = new StringBuilder();
                int total = 0, denda = 0;
                Penyewa penyewa = null;
                while (rs.next()) {
                    if (penyewa == null) {
                        penyewa = rs.getString("jenis").equals("MAHASISWA") ? new Mahasiswa() : new Umum();
                        teks.append("BUKTI PENYEWAAN - RENTAL KAMERA\n\n")
                            .append("No. Sewa    : ").append(rs.getString("no_sewa")).append('\n')
                            .append("Penyewa     : ").append(rs.getString("penyewa")).append(" (").append(rs.getString("jenis")).append(")\n")
                            .append("Petugas     : ").append(rs.getString("petugas")).append('\n')
                            .append("Tanggal     : ").append(rs.getString("tanggal")).append('\n')
                            .append("Jatuh tempo : ").append(rs.getString("tgl_jatuh_tempo")).append('\n')
                            .append("Status      : ").append(rs.getString("status")).append("\n\n")
                            .append(String.format("%-22s %4s %10s %10s%n", "Alat", "Jml", "Tarif/hr", "Subtotal"));
                    }
                    teks.append(String.format("%-22.22s %4d %10d %10d%n", rs.getString("alat"), rs.getInt("jumlah"),
                        rs.getInt("tarif_per_hari"), rs.getInt("subtotal")));
                    total += rs.getInt("subtotal");
                    denda += rs.getInt("denda");
                }
                if (penyewa == null) throw new IllegalArgumentException("No. sewa " + noSewa + " tidak ditemukan");
                // diskon mengikuti jenis penyewa (polymorphism)
                teks.append("\nTotal sebelum diskon : Rp").append(total)
                    .append("\nTotal sewa           : Rp").append(penyewa.hitungTarif(total))
                    .append("\nDenda                : Rp").append(denda).append('\n');
                return teks.toString();
            }
        }
    }

    // L2: rekap per periode, JOIN 3 tabel + GROUP BY
    public String rekap(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT l.kode, l.nama, COUNT(DISTINCT s.no_sewa) AS transaksi, SUM(d.jumlah) AS unit, "
            + "SUM(d.jumlah * d.tarif_per_hari * DATEDIFF(s.tgl_jatuh_tempo, s.tanggal)) AS sewa, SUM(d.denda) AS denda "
            + "FROM detail_penyewaan d JOIN penyewaan s ON s.no_sewa = d.no_sewa "
            + "JOIN perlengkapan l ON l.kode = d.kode_perlengkapan "
            + "WHERE s.tanggal BETWEEN ? AND ? GROUP BY l.kode, l.nama ORDER BY l.kode";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                StringBuilder teks = new StringBuilder("REKAP PENYEWAAN - RENTAL KAMERA\nPeriode " + awal + " s.d. " + akhir + "\n\n");
                teks.append(String.format("%-5s %-20s %5s %5s %10s %9s%n", "Kode", "Nama", "Trx", "Unit", "Sewa", "Denda"));
                long sewa = 0, denda = 0;
                while (rs.next()) {
                    teks.append(String.format("%-5s %-20.20s %5d %5d %10d %9d%n", rs.getString("kode"), rs.getString("nama"),
                        rs.getInt("transaksi"), rs.getInt("unit"), rs.getLong("sewa"), rs.getLong("denda")));
                    sewa += rs.getLong("sewa");
                    denda += rs.getLong("denda");
                }
                teks.append("\nTotal sewa (sebelum diskon) : Rp").append(sewa)
                    .append("\nTotal denda                 : Rp").append(denda).append('\n');
                return teks.toString();
            }
        }
    }
}
