package service;

import dao.PenyewaanDao;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import model.*;

// Aturan transaksi; form hanya memanggil class ini.
public class PenyewaanService {
    private final PenyewaanDao dao = new PenyewaanDao();

    public List<Penyewaan> cariAktif() throws SQLException { return dao.cariAktif(); }

    public void tambahAlat(Penyewaan s, Perlengkapan alat, String jumlah) {
        int n;
        try {
            n = Integer.parseInt(jumlah.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Jumlah harus berupa angka bulat");
        }
        for (DetailPenyewaan d : s.getDetails())
            if (d.getPerlengkapan().getKode().equals(alat.getKode()))
                throw new IllegalArgumentException(alat.getNama() + " sudah ada di daftar");
        DetailPenyewaan d = new DetailPenyewaan(alat, n);
        if (n > alat.getStok()) throw new IllegalArgumentException("Stok " + alat.getNama() + " tinggal " + alat.getStok());
        s.tambahDetail(d); // batas unit sesuai jenis penyewa (polymorphism)
    }

    public String simpan(Penyewaan s) throws SQLException {
        if (s == null || s.getDetails().isEmpty()) throw new IllegalArgumentException("Tambahkan alat dulu");
        s.setNoSewa(dao.nomorBaru());
        dao.simpan(s);
        return s.getNoSewa();
    }

    public int kembalikan(Penyewaan s, String tanggal) throws SQLException {
        LocalDate tgl;
        try {
            tgl = LocalDate.parse(tanggal.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Tanggal harus berformat TAHUN-BULAN-HARI, contoh 2026-12-24");
        }
        if (tgl.isBefore(s.getTanggal())) throw new IllegalArgumentException("Tanggal kembali sebelum tanggal pinjam");
        dao.kembalikan(s, tgl);
        return s.getTotalDenda();
    }
}
