package view;

import java.awt.Color;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.PerlengkapanService;

public class PerlengkapanForm extends JFrame {
    private interface Aksi { void jalan() throws SQLException; }

    private final PerlengkapanService service = new PerlengkapanService();
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"Kamera", "Aksesori"});
    private final JComboBox<String> cbFilter = new JComboBox<>(new String[]{"Semua jenis", "Kamera", "Aksesori"});
    private final JTextField tfKode = new JTextField(), tfNama = new JTextField(), tfStok = new JTextField(),
        tfTarif = new JTextField(), tfKet = new JTextField(), tfCari = new JTextField();
    private final JLabel lblKet = new JLabel("Merek"), lblPesan = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Kode", "Jenis", "Nama", "Stok", "Tarif/hari", "Merek/Kategori"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);
    private List<Perlengkapan> data = List.of();
    private Perlengkapan terpilih;

    public PerlengkapanForm() {
        super("Data Perlengkapan");
        setSize(780, 540);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);

        tambah(new JLabel("Jenis"), 20, 20, 120, 28);          tambah(cbJenis, 150, 20, 220, 28);
        tambah(new JLabel("Kode"), 20, 60, 120, 28);           tambah(tfKode, 150, 60, 220, 28);
        tambah(new JLabel("Nama"), 20, 100, 120, 28);          tambah(tfNama, 150, 100, 220, 28);
        tambah(new JLabel("Stok"), 390, 20, 120, 28);          tambah(tfStok, 520, 20, 230, 28);
        tambah(new JLabel("Tarif per hari"), 390, 60, 120, 28); tambah(tfTarif, 520, 60, 230, 28);
        tambah(lblKet, 390, 100, 120, 28);                     tambah(tfKet, 520, 100, 230, 28);

        JButton btnSimpan = tombol("Simpan", 150), btnUbah = tombol("Ubah", 270),
                btnHapus = tombol("Hapus", 390), btnBersih = tombol("Bersihkan", 510);
        lblPesan.setForeground(Color.RED);
        tambah(lblPesan, 20, 190, 730, 28);

        tambah(new JLabel("Nama / Kode"), 20, 225, 130, 28);
        tambah(tfCari, 150, 225, 220, 28);
        tambah(cbFilter, 385, 225, 160, 28);
        JButton btnCari = new JButton("Cari");
        tambah(btnCari, 560, 223, 110, 32);
        JScrollPane sp = new JScrollPane(tabel);
        tambah(sp, 20, 270, 730, 220);

        cbJenis.addActionListener(e ->
            lblKet.setText(cbJenis.getSelectedItem().equals("Kamera") ? "Merek" : "Kategori"));
        btnSimpan.addActionListener(e -> jalankan("Data disimpan", () -> service.simpan(baca())));
        btnUbah.addActionListener(e -> {
            if (terpilih == null) { tampil("Pilih data di tabel dulu", true); return; }
            jalankan("Data diubah", () -> service.ubah(baca()));
        });
        btnHapus.addActionListener(e -> {
            if (terpilih == null) { tampil("Pilih data di tabel dulu", true); return; }
            if (JOptionPane.showConfirmDialog(this, "Hapus " + terpilih.getNama() + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                jalankan("Data dihapus", () -> service.hapus(terpilih));
        });
        btnBersih.addActionListener(e -> { bersihkan(); tampil(" ", false); });
        btnCari.addActionListener(e -> jalankan(" ", () -> {}));
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int r = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) isiForm(data.get(r));
        });

        jalankan(" ", () -> {});
    }

    private void tambah(JComponent c, int x, int y, int w, int h) {
        c.setBounds(x, y, w, h);
        add(c);
    }

    private JButton tombol(String teks, int x) {
        JButton b = new JButton(teks);
        tambah(b, x, 145, 110, 32);
        return b;
    }

    // Menjalankan aksi, menampilkan pesan, lalu memuat ulang tabel sesuai pencarian.
    private void jalankan(String sukses, Aksi aksi) {
        try {
            aksi.jalan();
            if (!sukses.isBlank()) { bersihkan(); }
            String filter = cbFilter.getSelectedIndex() == 0 ? "" : cbFilter.getSelectedItem().toString().toUpperCase();
            data = service.cari(tfCari.getText().trim(), filter);
            model.setRowCount(0);
            terpilih = null; // baris hilang dari pilihan setelah tabel dimuat ulang
            tfKode.setEditable(true);
            for (Perlengkapan p : data) model.addRow(baris(p));
            tampil(sukses, false);
        } catch (IllegalArgumentException e) {
            tampil(e.getMessage(), true);
        } catch (SQLException e) {
            tampil("Kesalahan database: " + e.getMessage(), true);
        }
    }

    private Perlengkapan baca() {
        return PerlengkapanService.buat(tfKode.getText(), cbJenis.getSelectedItem().toString(), tfNama.getText(),
            tfStok.getText(), tfTarif.getText(), tfKet.getText());
    }

    private static Object[] baris(Perlengkapan p) {
        boolean kamera = p instanceof Kamera;
        return new Object[]{p.getKode(), kamera ? "Kamera" : "Aksesori", p.getNama(), p.getStok(),
            p.getTarifPerHari(), kamera ? ((Kamera) p).getMerek() : ((Aksesori) p).getKategori()};
    }

    private void isiForm(Perlengkapan p) {
        terpilih = p;
        Object[] b = baris(p);
        cbJenis.setSelectedItem(b[1]);
        tfKode.setText(p.getKode());
        tfKode.setEditable(false); // kode adalah primary key, tidak boleh diubah
        tfNama.setText(p.getNama());
        tfStok.setText(String.valueOf(p.getStok()));
        tfTarif.setText(String.valueOf(p.getTarifPerHari()));
        tfKet.setText(String.valueOf(b[5]));
    }

    private void bersihkan() {
        terpilih = null;
        tabel.clearSelection();
        tfKode.setEditable(true);
        tfKode.setText(""); tfNama.setText(""); tfStok.setText(""); tfTarif.setText(""); tfKet.setText("");
    }

    private void tampil(String teks, boolean error) {
        lblPesan.setForeground(error ? Color.RED : new Color(0, 120, 0));
        lblPesan.setText(teks);
    }
}
