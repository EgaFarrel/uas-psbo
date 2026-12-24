package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Penyewaan {
    private String noSewa;
    private LocalDate tanggal;
    private LocalDate tglJatuhTempo;
    private Penyewa penyewa;     // aggregation: penyewa ada di luar transaksi
    private Petugas petugas;
    private String status = "DISEWA";
    private final List<DetailPenyewaan> details = new ArrayList<>(); // composition

    public Penyewaan() {}

    public Penyewaan(String noSewa, LocalDate tanggal, Penyewa penyewa, Petugas petugas) {
        this.noSewa = noSewa;
        this.tanggal = tanggal;
        this.penyewa = penyewa;
        this.petugas = petugas;
        this.tglJatuhTempo = tanggal.plusDays(penyewa.getLamaSewa());
    }

    public void tambahDetail(DetailPenyewaan d) {
        int unit = d.getJumlah();
        for (DetailPenyewaan x : details) unit += x.getJumlah();
        if (unit > penyewa.getBatasSewa())
            throw new IllegalArgumentException("Melebihi batas sewa " + penyewa.getBatasSewa() + " unit");
        details.add(d);
    }

    public int getTotalSewa() {
        int lama = (int) ChronoUnit.DAYS.between(tanggal, tglJatuhTempo);
        int total = 0;
        for (DetailPenyewaan d : details) total += d.getSubtotal(lama);
        return penyewa.hitungTarif(total);
    }

    public int getTotalDenda() {
        int total = 0;
        for (DetailPenyewaan d : details) total += d.getDenda();
        return total;
    }

    public String getNoSewa() { return noSewa; }
    public void setNoSewa(String noSewa) { this.noSewa = noSewa; }
    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }
    public LocalDate getTglJatuhTempo() { return tglJatuhTempo; }
    public void setTglJatuhTempo(LocalDate tglJatuhTempo) { this.tglJatuhTempo = tglJatuhTempo; }
    public Penyewa getPenyewa() { return penyewa; }
    public void setPenyewa(Penyewa penyewa) { this.penyewa = penyewa; }
    public Petugas getPetugas() { return petugas; }
    public void setPetugas(Petugas petugas) { this.petugas = petugas; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<DetailPenyewaan> getDetails() { return details; }
}
