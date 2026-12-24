package dao;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import model.*;
import util.Koneksi;

// Transaksi master (penyewaan) dan detail (detail_penyewaan): semua tersimpan, atau tidak sama sekali.
public class PenyewaanDao {

    public String nomorBaru() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(no_sewa,2) AS UNSIGNED)),0)+1 FROM penyewaan";
        try (Connection c = Koneksi.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return String.format("S%03d", rs.getInt(1));
        }
    }

    public void simpan(Penyewaan s) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                jalankan(c, "INSERT INTO penyewaan (no_sewa, id_penyewa, id_petugas, tanggal, tgl_jatuh_tempo, status) VALUES (?,?,?,?,?,?)",
                    s.getNoSewa(), s.getPenyewa().getId(), s.getPetugas().getId(),
                    Date.valueOf(s.getTanggal()), Date.valueOf(s.getTglJatuhTempo()), s.getStatus());
                for (DetailPenyewaan d : s.getDetails()) {
                    String kode = d.getPerlengkapan().getKode();
                    // stok hanya berkurang bila masih cukup
                    if (jalankan(c, "UPDATE perlengkapan SET stok = stok - ? WHERE kode = ? AND stok >= ?",
                            d.getJumlah(), kode, d.getJumlah()) == 0)
                        throw new IllegalArgumentException("Stok " + d.getPerlengkapan().getNama() + " tidak cukup");
                    jalankan(c, "INSERT INTO detail_penyewaan (no_sewa, kode_perlengkapan, jumlah, tarif_per_hari) VALUES (?,?,?,?)",
                        s.getNoSewa(), kode, d.getJumlah(), d.getTarifPerHari());
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void kembalikan(Penyewaan s, LocalDate tglKembali) throws SQLException {
        int telat = (int) Math.max(0, ChronoUnit.DAYS.between(s.getTglJatuhTempo(), tglKembali));
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (jalankan(c, "UPDATE penyewaan SET status='KEMBALI' WHERE no_sewa=? AND status='DISEWA'", s.getNoSewa()) == 0)
                    throw new IllegalArgumentException("Transaksi sudah dikembalikan");
                for (DetailPenyewaan d : s.getDetails()) {
                    String kode = d.getPerlengkapan().getKode();
                    jalankan(c, "UPDATE detail_penyewaan SET tgl_kembali=?, denda=? WHERE no_sewa=? AND kode_perlengkapan=?",
                        Date.valueOf(tglKembali), d.hitungDenda(telat), s.getNoSewa(), kode);
                    jalankan(c, "UPDATE perlengkapan SET stok = stok + ? WHERE kode=?", d.getJumlah(), kode);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Penyewaan> cariAktif() throws SQLException {
        String sqlMaster = "SELECT p.*, s.no_sewa, s.tanggal, s.tgl_jatuh_tempo FROM penyewaan s "
            + "JOIN penyewa p ON p.id_penyewa = s.id_penyewa WHERE s.status='DISEWA' ORDER BY s.no_sewa";
        String sqlDetail = "SELECT l.*, d.jumlah, d.tarif_per_hari AS tarif_sewa FROM detail_penyewaan d "
            + "JOIN perlengkapan l ON l.kode = d.kode_perlengkapan WHERE d.no_sewa=?";
        List<Penyewaan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement master = c.prepareStatement(sqlMaster);
             PreparedStatement detail = c.prepareStatement(sqlDetail); ResultSet rs = master.executeQuery()) {
            while (rs.next()) {
                Penyewaan s = new Penyewaan();
                s.setNoSewa(rs.getString("no_sewa"));
                s.setTanggal(rs.getDate("tanggal").toLocalDate());
                s.setTglJatuhTempo(rs.getDate("tgl_jatuh_tempo").toLocalDate());
                s.setPenyewa(PenyewaDao.dariBaris(rs));
                detail.setString(1, s.getNoSewa());
                try (ResultSet rd = detail.executeQuery()) {
                    while (rd.next()) {
                        DetailPenyewaan d = new DetailPenyewaan(PerlengkapanDao.dariBaris(rd), rd.getInt("jumlah"));
                        d.setTarifPerHari(rd.getInt("tarif_sewa"));
                        s.getDetails().add(d);
                    }
                }
                hasil.add(s);
            }
        }
        return hasil;
    }

    private static int jalankan(Connection c, String sql, Object... nilai) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < nilai.length; i++) ps.setObject(i + 1, nilai[i]);
            return ps.executeUpdate();
        }
    }
}
