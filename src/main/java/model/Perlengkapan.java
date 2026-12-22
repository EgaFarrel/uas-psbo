package model;

public abstract class Perlengkapan {
    private String kode;
    private String nama;
    private int stok;
    private int tarifPerHari;

    public Perlengkapan() {}

    public Perlengkapan(String kode, String nama, int stok, int tarifPerHari) {
        setKode(kode);
        setNama(nama);
        setStok(stok);
        setTarifPerHari(tarifPerHari);
    }

    public abstract int hitungDenda(int hari, int jumlah);

    public String getKode() { return kode; }
    public void setKode(String kode) {
        if (kode == null || kode.isBlank()) throw new IllegalArgumentException("Kode tidak boleh kosong");
        this.kode = kode;
    }
    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama tidak boleh kosong");
        this.nama = nama;
    }
    public int getStok() { return stok; }
    public void setStok(int stok) {
        if (stok < 0) throw new IllegalArgumentException("Stok tidak boleh negatif");
        this.stok = stok;
    }
    public int getTarifPerHari() { return tarifPerHari; }
    public void setTarifPerHari(int tarifPerHari) {
        if (tarifPerHari <= 0) throw new IllegalArgumentException("Tarif harus lebih dari 0");
        this.tarifPerHari = tarifPerHari;
    }
}
