package model;

import java.time.LocalDate;

public class DetailPenyewaan {
    private Perlengkapan perlengkapan;
    private int jumlah;
    private int tarifPerHari;
    private LocalDate tglKembali;
    private int denda;

    public DetailPenyewaan() {}

    public DetailPenyewaan(Perlengkapan perlengkapan, int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        this.perlengkapan = perlengkapan;
        this.jumlah = jumlah;
        this.tarifPerHari = perlengkapan.getTarifPerHari(); // tarif dibekukan saat transaksi
    }

    public int getSubtotal(int lamaHari) { return tarifPerHari * jumlah * lamaHari; }

    // upcasting: perlengkapan bertipe Perlengkapan, aturan denda ditentukan subclass-nya
    public int hitungDenda(int hariTelat) {
        denda = hariTelat > 0 ? perlengkapan.hitungDenda(hariTelat, jumlah) : 0;
        return denda;
    }

    public Perlengkapan getPerlengkapan() { return perlengkapan; }
    public void setPerlengkapan(Perlengkapan perlengkapan) { this.perlengkapan = perlengkapan; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        this.jumlah = jumlah;
    }
    public int getTarifPerHari() { return tarifPerHari; }
    public void setTarifPerHari(int tarifPerHari) { this.tarifPerHari = tarifPerHari; }
    public LocalDate getTglKembali() { return tglKembali; }
    public void setTglKembali(LocalDate tglKembali) { this.tglKembali = tglKembali; }
    public int getDenda() { return denda; }
    public void setDenda(int denda) { this.denda = denda; }
}
