package service;

import dao.PerlengkapanDao;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import model.*;

// Aturan input dan terjemahan error database untuk Perlengkapan; form hanya memanggil class ini.
public class PerlengkapanService {
    private interface Aksi { void jalan() throws SQLException; }

    private final PerlengkapanDao dao = new PerlengkapanDao();

    public List<Perlengkapan> cari(String kata, String jenis) throws SQLException {
        return dao.cari(kata, jenis);
    }

    public void simpan(Perlengkapan p) throws SQLException { jalankan(() -> dao.simpan(p)); }
    public void ubah(Perlengkapan p) throws SQLException { jalankan(() -> dao.ubah(p)); }
    public void hapus(Perlengkapan p) throws SQLException { jalankan(() -> dao.hapus(p)); }

    // jenis: "Kamera" atau "Aksesori". Melempar IllegalArgumentException bila input tidak sah.
    public static Perlengkapan buat(String kode, String jenis, String nama, String stok, String tarif, String ket) {
        kode = kode.trim().toUpperCase();
        nama = nama.trim();
        ket = ket.trim();
        boolean kamera = jenis.equals("Kamera");
        if (!kode.matches("[A-Z0-9]{1,10}")) throw new IllegalArgumentException("Kode harus 1-10 huruf/angka");
        if (nama.length() > 100) throw new IllegalArgumentException("Nama maksimal 100 karakter");
        if (ket.isEmpty() || ket.length() > 50)
            throw new IllegalArgumentException((kamera ? "Merek" : "Kategori") + " wajib diisi, maksimal 50 karakter");
        int s = angka(stok, "Stok"), t = angka(tarif, "Tarif");
        return kamera ? new Kamera(kode, nama, s, t, ket) : new Aksesori(kode, nama, s, t, ket);
    }

    private static int angka(String teks, String label) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa angka bulat");
        }
    }

    private static void jalankan(Aksi a) throws SQLException {
        try {
            a.jalan();
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == 1062) throw new IllegalArgumentException("Kode sudah terdaftar");
            if (e.getErrorCode() == 1451)
                throw new IllegalArgumentException("Perlengkapan masih dipakai transaksi penyewaan, tidak bisa dihapus");
            throw e;
        }
    }
}
