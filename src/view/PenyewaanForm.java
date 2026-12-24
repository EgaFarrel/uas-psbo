package view;

import java.awt.Color;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.*;

public class PenyewaanForm extends JFrame {
    private interface Aksi { void jalan() throws SQLException; }

    private final PenyewaanService service = new PenyewaanService();
    private final Petugas petugas;
    private final JComboBox<String> cbPenyewa = new JComboBox<>(), cbAlat = new JComboBox<>();
    private final JTextField tfJumlah = new JTextField("1"), tfTglKembali = new JTextField(LocalDate.now().toString());
    private final JLabel lblInfo = new JLabel(" "), lblPesanPinjam = new JLabel(" "), lblPesanKembali = new JLabel(" ");
    private final DefaultTableModel modelPinjam = model("Kode", "Nama", "Jumlah", "Tarif/hari");
    private final DefaultTableModel modelSewa = model("No. Sewa", "Penyewa", "Alat", "Tgl pinjam", "Jatuh tempo");
    private final JTable tabelSewa = new JTable(modelSewa);
    private List<Penyewa> daftarPenyewa = List.of();
    private List<Perlengkapan> daftarAlat = List.of();
    private List<Penyewaan> daftarSewa = List.of();
    private Penyewaan keranjang;

    public PenyewaanForm(Petugas petugas) {
        super("Penyewaan & Pengembalian");
        this.petugas = petugas;
        setSize(800, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel pinjam = new JPanel(null), kembali = new JPanel(null);
        JButton btnTambah = new JButton("Tambah alat"), btnKosong = new JButton("Kosongkan"),
                btnSimpan = new JButton("Simpan penyewaan"), btnKembali = new JButton("Kembalikan");

        taruh(pinjam, new JLabel("Penyewa"), 20, 20, 100, 28);   taruh(pinjam, cbPenyewa, 130, 20, 420, 28);
        taruh(pinjam, new JLabel("Alat"), 20, 60, 100, 28);      taruh(pinjam, cbAlat, 130, 60, 420, 28);
        taruh(pinjam, new JLabel("Jumlah"), 20, 100, 100, 28);   taruh(pinjam, tfJumlah, 130, 100, 80, 28);
        taruh(pinjam, btnTambah, 230, 98, 140, 32);              taruh(pinjam, btnKosong, 390, 98, 140, 32);
        taruh(pinjam, new JScrollPane(new JTable(modelPinjam)), 20, 145, 740, 220);
        taruh(pinjam, lblInfo, 20, 375, 740, 28);
        taruh(pinjam, lblPesanPinjam, 20, 410, 740, 28);
        taruh(pinjam, btnSimpan, 20, 445, 200, 36);

        taruh(kembali, new JScrollPane(tabelSewa), 20, 20, 740, 340);
        taruh(kembali, new JLabel("Tanggal kembali"), 20, 380, 130, 28);
        taruh(kembali, tfTglKembali, 160, 380, 150, 28);
        taruh(kembali, btnKembali, 330, 378, 150, 32);
        taruh(kembali, lblPesanKembali, 20, 425, 740, 28);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Pinjam", pinjam);
        tab.addTab("Kembali", kembali);
        add(tab);

        cbPenyewa.addActionListener(e -> kosongkan());
        btnKosong.addActionListener(e -> { kosongkan(); tampil(lblPesanPinjam, " ", false); });
        btnTambah.addActionListener(e -> jalankan(lblPesanPinjam, this::tambahAlat));
        btnSimpan.addActionListener(e -> jalankan(lblPesanPinjam, () -> {
            String no = service.simpan(keranjang);
            muat();
            tampil(lblPesanPinjam, "Penyewaan " + no + " disimpan", false);
        }));
        btnKembali.addActionListener(e -> jalankan(lblPesanKembali, () -> {
            int r = tabelSewa.getSelectedRow();
            if (r < 0) throw new IllegalArgumentException("Pilih transaksi di tabel dulu");
            Penyewaan s = daftarSewa.get(r);
            int denda = service.kembalikan(s, tfTglKembali.getText());
            muat();
            tampil(lblPesanKembali, s.getNoSewa() + " dikembalikan. Total denda: Rp" + denda, false);
        }));

        jalankan(lblPesanPinjam, this::muat);
    }

    private void muat() throws SQLException {
        daftarPenyewa = new PenyewaService().cari("", "");
        daftarAlat = new PerlengkapanService().cari("", "");
        daftarSewa = service.cariAktif();

        cbPenyewa.removeAllItems();
        for (Penyewa p : daftarPenyewa)
            cbPenyewa.addItem(p.getNama() + " (" + (p instanceof Mahasiswa ? "Mahasiswa" : "Umum")
                + ", maks " + p.getBatasSewa() + " unit, " + p.getLamaSewa() + " hari)");
        cbAlat.removeAllItems();
        for (Perlengkapan a : daftarAlat)
            cbAlat.addItem(a.getKode() + " - " + a.getNama() + " (stok " + a.getStok() + ")");

        modelSewa.setRowCount(0);
        for (Penyewaan s : daftarSewa) {
            StringBuilder alat = new StringBuilder();
            for (DetailPenyewaan d : s.getDetails())
                alat.append(alat.isEmpty() ? "" : ", ").append(d.getPerlengkapan().getNama()).append(" x").append(d.getJumlah());
            modelSewa.addRow(new Object[]{s.getNoSewa(), s.getPenyewa().getNama(), alat.toString(), s.getTanggal(), s.getTglJatuhTempo()});
        }
        kosongkan();
    }

    private void tambahAlat() {
        int p = cbPenyewa.getSelectedIndex(), a = cbAlat.getSelectedIndex();
        if (p < 0 || a < 0) throw new IllegalArgumentException("Data penyewa atau alat masih kosong");
        if (keranjang == null) keranjang = new Penyewaan("", LocalDate.now(), daftarPenyewa.get(p), petugas);
        service.tambahAlat(keranjang, daftarAlat.get(a), tfJumlah.getText());
        DetailPenyewaan d = keranjang.getDetails().get(keranjang.getDetails().size() - 1);
        modelPinjam.addRow(new Object[]{d.getPerlengkapan().getKode(), d.getPerlengkapan().getNama(), d.getJumlah(), d.getTarifPerHari()});
        lblInfo.setText("Jatuh tempo: " + keranjang.getTglJatuhTempo() + "    Total sewa: Rp" + keranjang.getTotalSewa());
        tampil(lblPesanPinjam, " ", false);
    }

    private void kosongkan() {
        keranjang = null;
        modelPinjam.setRowCount(0);
        lblInfo.setText(" ");
    }

    private void jalankan(JLabel label, Aksi aksi) {
        try {
            aksi.jalan();
        } catch (IllegalArgumentException e) {
            tampil(label, e.getMessage(), true);
        } catch (SQLException e) {
            tampil(label, "Kesalahan database: " + e.getMessage(), true);
        }
    }

    private static void tampil(JLabel label, String teks, boolean error) {
        label.setForeground(error ? Color.RED : new Color(0, 120, 0));
        label.setText(teks);
    }

    private static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private static void taruh(JPanel panel, JComponent c, int x, int y, int w, int h) {
        c.setBounds(x, y, w, h);
        panel.add(c);
    }
}
