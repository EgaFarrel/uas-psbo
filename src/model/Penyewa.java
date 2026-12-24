package model;

public abstract class Penyewa {
    private int id;
    private String nama;
    private String noHp;

    public Penyewa() {}

    public Penyewa(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    public abstract int getBatasSewa();
    public abstract int getLamaSewa();
    public abstract int hitungTarif(int total);

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama tidak boleh kosong");
        this.nama = nama;
    }
    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.matches("\\d{8,15}")) throw new IllegalArgumentException("No. HP harus 8-15 digit angka");
        this.noHp = noHp;
    }
}
