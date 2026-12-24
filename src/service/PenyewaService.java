package service;

import dao.PenyewaDao;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import model.*;

// Aturan input dan terjemahan error database untuk Penyewa; form hanya memanggil class ini.
public class PenyewaService {
    private interface Aksi { void jalan() throws SQLException; }

    private final PenyewaDao dao = new PenyewaDao();

    public List<Penyewa> cari(String kata, String jenis) throws SQLException {
        return dao.cari(kata, jenis);
    }

    public void simpan(Penyewa p) throws SQLException { jalankan(() -> dao.simpan(p)); }
    public void ubah(Penyewa p) throws SQLException { jalankan(() -> dao.ubah(p)); }
    public void hapus(Penyewa p) throws SQLException { jalankan(() -> dao.hapus(p)); }

    // jenis: "Mahasiswa" atau "Umum". Melempar IllegalArgumentException bila input tidak sah.
    public static Penyewa buat(int id, String jenis, String nama, String noHp, String identitas, String ket) {
        identitas = identitas.trim();
        ket = ket.trim();
        boolean mhs = jenis.equals("Mahasiswa");
        String labelId = mhs ? "NIM" : "NIK", labelKet = mhs ? "Prodi" : "Pekerjaan";
        Penyewa p = mhs ? new Mahasiswa() : new Umum();
        p.setId(id);
        p.setNama(nama.trim());
        p.setNoHp(noHp.trim());
        if (!identitas.matches("\\d{5,20}")) throw new IllegalArgumentException(labelId + " harus berupa angka (5-20 digit)");
        if (ket.isEmpty()) throw new IllegalArgumentException(labelKet + " tidak boleh kosong");
        if (mhs) { ((Mahasiswa) p).setNim(identitas); ((Mahasiswa) p).setProdi(ket); }
        else { ((Umum) p).setNik(identitas); ((Umum) p).setPekerjaan(ket); }
        return p;
    }

    private static void jalankan(Aksi a) throws SQLException {
        try {
            a.jalan();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException(e.getErrorCode() == 1062
                ? "NIM/NIK sudah terdaftar"
                : "Penyewa masih dipakai transaksi penyewaan, tidak bisa dihapus");
        }
    }
}
