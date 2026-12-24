package view;

import dao.PetugasDao;
import java.awt.Color;
import java.sql.SQLException;
import javax.swing.*;
import model.Petugas;

public class LoginForm extends JFrame {
    private final JTextField tfUser = new JTextField();
    private final JPasswordField pfPass = new JPasswordField();
    private final JLabel lblPesan = new JLabel(" ");

    public LoginForm() {
        super("Login - Rental Kamera");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 250);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);

        JButton btnMasuk = new JButton("Masuk"), btnKeluar = new JButton("Keluar");
        lblPesan.setForeground(Color.RED);
        tambah(new JLabel("Username"), 30, 30, 90, 28);
        tambah(tfUser, 130, 30, 240, 28);
        tambah(new JLabel("Password"), 30, 70, 90, 28);
        tambah(pfPass, 130, 70, 240, 28);
        tambah(btnMasuk, 130, 115, 110, 32);
        tambah(btnKeluar, 260, 115, 110, 32);
        tambah(lblPesan, 30, 165, 350, 28);

        btnMasuk.addActionListener(e -> masuk());
        btnKeluar.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnMasuk);
    }

    private void tambah(JComponent c, int x, int y, int w, int h) {
        c.setBounds(x, y, w, h);
        add(c);
    }

    private void masuk() {
        String user = tfUser.getText().trim(), pass = new String(pfPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) { lblPesan.setText("Username dan password wajib diisi"); return; }
        try {
            Petugas p = new PetugasDao().login(user, pass);
            if (p == null) { lblPesan.setText("Username atau password salah"); return; }
            new MenuUtama(p).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            lblPesan.setText("<html>Tidak dapat terhubung ke MySQL. Periksa db.properties,<br>driver di folder lib, dan pastikan MySQL berjalan.</html>");
            lblPesan.setBounds(30, 165, 360, 45);
        }
    }
}
