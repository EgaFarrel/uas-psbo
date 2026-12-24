package model;

public class Umum extends Penyewa {
    private String nik;
    private String pekerjaan;

    public Umum() {}

    public Umum(int id, String nama, String noHp, String nik, String pekerjaan) {
        super(id, nama, noHp);
        this.nik = nik;
        this.pekerjaan = pekerjaan;
    }

    @Override public int getBatasSewa() { return 4; }
    @Override public int getLamaSewa() { return 7; }
    @Override public int hitungTarif(int total) { return total; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }
    public String getPekerjaan() { return pekerjaan; }
    public void setPekerjaan(String pekerjaan) { this.pekerjaan = pekerjaan; }
}
