package view;

import java.awt.Color;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.PenyewaService;

public class PenyewaForm extends JFrame {
    private interface Aksi { void jalan() throws SQLException; }

    private final PenyewaService service = new PenyewaService();
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"Mahasiswa", "Umum"});
    private final JComboBox<String> cbFilter = new JComboBox<>(new String[]{"Semua jenis", "Mahasiswa", "Umum"});
    private final JTextField tfNama = new JTextField(), tfHp = new JTextField(),
        tfIdentitas = new JTextField(), tfKet = new JTextField(), tfCari = new JTextField();
    private final JLabel lblIdentitas = new JLabel("NIM"), lblKet = new JLabel("Prodi"), lblPesan = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Jenis", "Nama", "No. HP", "NIM/NIK", "Keterangan"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);
    private List<Penyewa> data = List.of();
    private Penyewa terpilih;

    public PenyewaForm() {
        super("Data Penyewa");
        setSize(780, 540);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);

        tambah(new JLabel("Jenis"), 20, 20, 120, 28);          tambah(cbJenis, 150, 20, 220, 28);
        tambah(new JLabel("Nama"), 20, 60, 120, 28);           tambah(tfNama, 150, 60, 220, 28);
        tambah(new JLabel("No. HP"), 20, 100, 120, 28);        tambah(tfHp, 150, 100, 220, 28);
        tambah(lblIdentitas, 390, 20, 120, 28);                tambah(tfIdentitas, 520, 20, 230, 28);
        tambah(lblKet, 390, 60, 120, 28);                      tambah(tfKet, 520, 60, 230, 28);

        JButton btnSimpan = tombol("Simpan", 150), btnUbah = tombol("Ubah", 270),
                btnHapus = tombol("Hapus", 390), btnBersih = tombol("Bersihkan", 510);
        lblPesan.setForeground(Color.RED);
        tambah(lblPesan, 20, 190, 730, 28);

        tambah(new JLabel("Nama / NIM / NIK"), 20, 225, 130, 28);
        tambah(tfCari, 150, 225, 220, 28);
        tambah(cbFilter, 385, 225, 160, 28);
        JButton btnCari = new JButton("Cari");
        tambah(btnCari, 560, 223, 110, 32);
        JScrollPane sp = new JScrollPane(tabel);
        tambah(sp, 20, 270, 730, 220);

        cbJenis.addActionListener(e -> {
            boolean mhs = cbJenis.getSelectedItem().equals("Mahasiswa");
            lblIdentitas.setText(mhs ? "NIM" : "NIK");
            lblKet.setText(mhs ? "Prodi" : "Pekerjaan");
        });
        btnSimpan.addActionListener(e -> jalankan("Data disimpan", () -> service.simpan(baca(0))));
        btnUbah.addActionListener(e -> {
            if (terpilih == null) { tampil("Pilih data di tabel dulu", true); return; }
            jalankan("Data diubah", () -> service.ubah(baca(terpilih.getId())));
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
            for (Penyewa p : data) model.addRow(baris(p));
            tampil(sukses, false);
        } catch (IllegalArgumentException e) {
            tampil(e.getMessage(), true);
        } catch (SQLException e) {
            tampil("Kesalahan database: " + e.getMessage(), true);
        }
    }

    private Penyewa baca(int id) {
        return PenyewaService.buat(id, cbJenis.getSelectedItem().toString(), tfNama.getText(),
            tfHp.getText(), tfIdentitas.getText(), tfKet.getText());
    }

    private static Object[] baris(Penyewa p) {
        boolean mhs = p instanceof Mahasiswa;
        return new Object[]{p.getId(), mhs ? "Mahasiswa" : "Umum", p.getNama(), p.getNoHp(),
            mhs ? ((Mahasiswa) p).getNim() : ((Umum) p).getNik(),
            mhs ? ((Mahasiswa) p).getProdi() : ((Umum) p).getPekerjaan()};
    }

    private void isiForm(Penyewa p) {
        terpilih = p;
        Object[] b = baris(p);
        cbJenis.setSelectedItem(b[1]);
        tfNama.setText(p.getNama());
        tfHp.setText(p.getNoHp());
        tfIdentitas.setText(b[4].toString());
        tfKet.setText(b[5].toString());
    }

    private void bersihkan() {
        terpilih = null;
        tabel.clearSelection();
        tfNama.setText(""); tfHp.setText(""); tfIdentitas.setText(""); tfKet.setText("");
    }

    private void tampil(String teks, boolean error) {
        lblPesan.setForeground(error ? Color.RED : new Color(0, 120, 0));
        lblPesan.setText(teks);
    }
}
