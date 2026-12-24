import java.time.LocalDate;
import java.util.List;
import model.*;

public class Main {
    public static void main(String[] args) {
        // upcasting: variabel bertipe superclass, objek bertipe subclass
        List<Penyewa> penyewa = List.of(
            new Mahasiswa(1, "Farrel", "081234567890", "202553107", "Sistem Informasi"),
            new Umum(2, "Budi", "081298765432", "3319010101900001", "Wiraswasta"));
        for (Penyewa p : penyewa)
            System.out.println(p.getNama() + " -> batas " + p.getBatasSewa() + " unit, " + p.getLamaSewa() + " hari, tarif 100000 jadi " + p.hitungTarif(100_000));

        Perlengkapan kamera = new Kamera("KM01", "Canon EOS 200D", 3, 150_000, "Canon");
        Perlengkapan lensa = new Aksesori("AK01", "Lensa 50mm", 5, 40_000, "Lensa");

        Penyewaan s = new Penyewaan("S001", LocalDate.of(2026, 12, 22), penyewa.get(0), new Petugas(1, "admin", "admin", "Admin"));
        s.tambahDetail(new DetailPenyewaan(kamera, 1));
        s.tambahDetail(new DetailPenyewaan(lensa, 1));
        System.out.println("Jatuh tempo " + s.getTglJatuhTempo() + ", total sewa Rp" + s.getTotalSewa());

        // loop atas daftar Perlengkapan tanpa instanceof / if jenis
        for (DetailPenyewaan d : s.getDetails())
            System.out.println(d.getPerlengkapan().getNama() + " telat 2 hari -> denda Rp" + d.hitungDenda(2));
        System.out.println("Total denda Rp" + s.getTotalDenda());

        try {
            s.tambahDetail(new DetailPenyewaan(lensa, 1));
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
        try {
            kamera.setStok(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
    }
}
