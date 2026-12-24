package view;

import dao.LaporanDao;
import java.awt.Font;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class LaporanForm extends JFrame {
    private final JTextField tf1 = new JTextField(), tf2 = new JTextField();
    private final JTextArea area = new JTextArea();

    // rekap=false: L1 bukti penyewaan; rekap=true: L2 rekap periode
    public LaporanForm(boolean rekap) {
        super(rekap ? "Rekap Periode" : "Bukti Penyewaan");
        setSize(640, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);

        tambah(new JLabel(rekap ? "Tanggal awal" : "No. Sewa"), 20, 20, 110, 28);
        tambah(tf1, 130, 20, 130, 28);
        if (rekap) {
            tambah(new JLabel("Tanggal akhir"), 270, 20, 100, 28);
            tambah(tf2, 370, 20, 130, 28);
            tf1.setText(LocalDate.now().withDayOfMonth(1).toString());
            tf2.setText(LocalDate.now().toString());
        } else {
            tf1.setText("S001");
        }
        JButton btnTampil = new JButton("Tampilkan"), btnCetak = new JButton("Simpan PDF");
        tambah(btnTampil, 130, 60, 130, 32);
        tambah(btnCetak, 270, 60, 130, 32);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        tambah(new JScrollPane(area), 20, 105, 595, 360);

        btnTampil.addActionListener(e -> {
            try {
                LaporanDao dao = new LaporanDao();
                if (!rekap) {
                    area.setText(dao.bukti(tf1.getText().trim()));
                } else {
                    LocalDate awal = LocalDate.parse(tf1.getText().trim()), akhir = LocalDate.parse(tf2.getText().trim());
                    if (akhir.isBefore(awal)) throw new IllegalArgumentException("Tanggal akhir sebelum tanggal awal");
                    area.setText(dao.rekap(awal, akhir));
                }
            } catch (DateTimeParseException ex) {
                pesan("Tanggal harus berformat TAHUN-BULAN-HARI, contoh 2026-12-24");
            } catch (IllegalArgumentException ex) {
                pesan(ex.getMessage());
            } catch (SQLException ex) {
                pesan("Kesalahan database: " + ex.getMessage());
            }
        });
        btnCetak.addActionListener(e -> {
            if (area.getText().isEmpty()) { pesan("Tampilkan laporan dulu"); return; }
            Path file = Path.of(rekap ? "L2_rekap.pdf" : "L1_bukti.pdf").toAbsolutePath();
            try {
                simpanPdf(area.getText(), file);
                JOptionPane.showMessageDialog(this, "PDF disimpan:\n" + file);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan PDF: " + ex.getMessage());
            }
        });
    }

    // PDF teks sederhana (A4, Courier) tanpa printer dan tanpa library tambahan.
    private static void simpanPdf(String teks, Path file) throws IOException {
        List<String> baris = teks.lines().toList();
        int perHalaman = 55, halaman = Math.max(1, (baris.size() + perHalaman - 1) / perHalaman);
        List<String> objek = new ArrayList<>();
        StringBuilder kids = new StringBuilder();
        for (int h = 0; h < halaman; h++) kids.append(4 + 2 * h).append(" 0 R ");
        objek.add("<< /Type /Catalog /Pages 2 0 R >>");
        objek.add("<< /Type /Pages /Kids [" + kids + "] /Count " + halaman + " >>");
        objek.add("<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>");
        for (int h = 0; h < halaman; h++) {
            StringBuilder isi = new StringBuilder("BT /F1 10 Tf 14 TL 50 800 Td\n");
            for (String b : baris.subList(h * perHalaman, Math.min(baris.size(), (h + 1) * perHalaman)))
                isi.append('(').append(b.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")).append(") Tj T*\n");
            isi.append("ET");
            objek.add("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R >> >> /Contents "
                + (5 + 2 * h) + " 0 R >>");
            objek.add("<< /Length " + isi.length() + " >>\nstream\n" + isi + "\nendstream");
        }
        StringBuilder pdf = new StringBuilder("%PDF-1.4\n");
        StringBuilder xref = new StringBuilder("0000000000 65535 f \n");
        for (int i = 0; i < objek.size(); i++) {
            xref.append(String.format("%010d 00000 n \n", pdf.length()));
            pdf.append(i + 1).append(" 0 obj\n").append(objek.get(i)).append("\nendobj\n");
        }
        int awalXref = pdf.length();
        pdf.append("xref\n0 ").append(objek.size() + 1).append('\n').append(xref)
           .append("trailer\n<< /Size ").append(objek.size() + 1).append(" /Root 1 0 R >>\nstartxref\n")
           .append(awalXref).append("\n%%EOF\n");
        Files.write(file, pdf.toString().getBytes(StandardCharsets.ISO_8859_1));
    }

    private void pesan(String teks) {
        area.setText("");
        JOptionPane.showMessageDialog(this, teks);
    }

    private void tambah(JComponent c, int x, int y, int w, int h) {
        c.setBounds(x, y, w, h);
        add(c);
    }
}
