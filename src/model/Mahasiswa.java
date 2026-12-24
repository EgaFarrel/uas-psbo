package model;

public class Mahasiswa extends Penyewa {
    private String nim;
    private String prodi;

    public Mahasiswa() {}

    public Mahasiswa(int id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp);
        this.nim = nim;
        this.prodi = prodi;
    }

    @Override public int getBatasSewa() { return 2; }
    @Override public int getLamaSewa() { return 3; }
    @Override public int hitungTarif(int total) { return total * 90 / 100; } // diskon 10%

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    public String getProdi() { return prodi; }
    public void setProdi(String prodi) { this.prodi = prodi; }
}
