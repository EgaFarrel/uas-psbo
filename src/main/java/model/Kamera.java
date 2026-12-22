package model;

public class Kamera extends Perlengkapan {
    private String merek;

    public Kamera() {}

    public Kamera(String kode, String nama, int stok, int tarifPerHari, String merek) {
        super(kode, nama, stok, tarifPerHari);
        this.merek = merek;
    }

    @Override public int hitungDenda(int hari, int jumlah) { return hari * jumlah * 50_000; }

    public String getMerek() { return merek; }
    public void setMerek(String merek) { this.merek = merek; }
}
