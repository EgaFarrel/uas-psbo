# Rental Kamera (UAS PBO)

Menjalankan (JDK 17+), dari folder ini:

    javac -d out $(find src -name '*.java')
    java -cp out Main

Di VS Code: buka folder, lalu Run pada `Main.java`.

Konfigurasi MySQL (mulai Hari 2): isi `db.properties` (url, user, password) dan taruh `mysql-connector-j` di classpath.
