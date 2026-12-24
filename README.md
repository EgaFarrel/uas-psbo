# Rental Kamera (UAS PBO)

## Persiapan sekali (Hari 2)
1. Jalankan MySQL 8, lalu impor script: `mysql -u root -p < sql/rental_kamera.sql` (atau buka di MySQL Workbench dan Run).
2. Unduh `mysql-connector-j-x.y.z.jar` dari https://dev.mysql.com/downloads/connector/j/ (pilih Platform Independent), taruh di folder `lib/`.
3. Isi `db.properties` (url, user, password MySQL).

## Menjalankan
- VS Code: buka folder ini, Run pada `src/App.java` (aplikasi GUI) atau `src/Main.java` (demo konsol Hari 1).
- Terminal (JDK 17+), dari folder ini:

      javac -cp "lib/*" -d out $(find src -name '*.java')
      java -cp "out:lib/*" App

  (di Windows ganti `:` dengan `;`)

Login awal: `admin` / `admin123`.

## Tes tanpa database

    javac -d out $(find src -name '*.java') && java -ea -cp out PenyewaServiceTest
