package model;

public class Aksesori extends Perlengkapan {
    private String kategori;

    public Aksesori() {}

    public Aksesori(String kode, String nama, int stok, int tarifPerHari, String kategori) {
        super(kode, nama, stok, tarifPerHari);
        this.kategori = kategori;
    }

    @Override public int hitungDenda(int hari, int jumlah) { return hari * jumlah * 10_000; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
}
