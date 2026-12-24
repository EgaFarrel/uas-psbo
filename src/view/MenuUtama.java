package view;

import java.sql.SQLException;
import javax.swing.*;
import model.Petugas;
import util.Koneksi;

public class MenuUtama extends JFrame {

    public MenuUtama(Petugas petugas) {
        super("Menu Utama - Rental Kamera");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(780, 340);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);

        tambah(new JLabel("Selamat datang, " + petugas.getNama()), 20, 15, 500, 28);
        JButton btnPenyewa = tombol("Data Penyewa", 30, 60);
        JButton btnAlat = tombol("Data Perlengkapan", 270, 60);
        JButton btnSewa = tombol("Penyewaan & Pengembalian", 510, 60);
        JButton btnBukti = tombol("Bukti Penyewaan", 30, 150);
        JButton btnRekap = tombol("Rekap Periode", 270, 150);
        JButton btnLogout = tombol("Logout", 510, 150);
        tambah(new JLabel(statusDatabase()), 20, 250, 700, 28);

        btnPenyewa.addActionListener(e -> new PenyewaForm().setVisible(true));
        btnAlat.addActionListener(e -> new PerlengkapanForm().setVisible(true));
        btnSewa.addActionListener(e -> new PenyewaanForm(petugas).setVisible(true));
        btnBukti.addActionListener(e -> new LaporanForm(false).setVisible(true));
        btnRekap.addActionListener(e -> new LaporanForm(true).setVisible(true));
        btnLogout.addActionListener(e -> {
            for (var w : java.awt.Window.getWindows()) w.dispose(); // tutup juga form data yang masih terbuka
            new LoginForm().setVisible(true);
        });
    }

    private JButton tombol(String teks, int x, int y) {
        JButton b = new JButton(teks);
        tambah(b, x, y, 220, 70);
        return b;
    }

    private void tambah(JComponent c, int x, int y, int w, int h) {
        c.setBounds(x, y, w, h);
        add(c);
    }

    private static String statusDatabase() {
        try (var c = Koneksi.getConnection()) {
            return "Status database: terhubung";
        } catch (SQLException e) {
            return "Status database: TIDAK terhubung (" + e.getMessage() + ")";
        }
    }
}
