import model.*;
import service.PenyewaService;

// Jalankan dengan: java -ea -cp out PenyewaServiceTest  (tanpa database)
public class PenyewaServiceTest {
    public static void main(String[] args) {
        Penyewa p = PenyewaService.buat(1, "Mahasiswa", " Farrel ", "081234567890", "202553107", "SI");
        assert p instanceof Mahasiswa && p.getNama().equals("Farrel") && p.getBatasSewa() == 2;
        assert PenyewaService.buat(2, "Umum", "Budi", "081298765432", "3319010101900001", "Wiraswasta").getBatasSewa() == 4;

        tolak("", "081234567890", "202553107", "SI", "Nama tidak boleh kosong");
        tolak("Farrel", "08ab", "202553107", "SI", "No. HP harus 8-15 digit angka");
        tolak("Farrel", "081234567890", "12ab", "SI", "NIM harus berupa angka (5-20 digit)");
        tolak("Farrel", "081234567890", "202553107", " ", "Prodi tidak boleh kosong");
        System.out.println("PenyewaServiceTest lulus");
    }

    private static void tolak(String nama, String hp, String ident, String ket, String pesan) {
        try {
            PenyewaService.buat(0, "Mahasiswa", nama, hp, ident, ket);
            throw new AssertionError("seharusnya ditolak: " + pesan);
        } catch (IllegalArgumentException e) {
            assert e.getMessage().equals(pesan) : e.getMessage();
        }
    }
}
