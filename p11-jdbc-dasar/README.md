# Praktikum PBO 2 -- Pertemuan 11

## Akses Database dengan JDBC

**Mata Kuliah:** Pemrograman Berbasis Objek 2 (TIF1508)\
**Materi:** Akses Database dengan JDBC\
**Program Studi:** Teknik Informatika\
**Universitas:** Universitas Islam Kalimantan Muhammad Arsyad Al-Banjari

------------------------------------------------------------------------

## 1. Deskripsi Praktikum

Praktikum ini membahas integrasi aplikasi Java dengan database MySQL
menggunakan JDBC (*Java Database Connectivity*). Implementasi dilakukan
dengan memisahkan konfigurasi koneksi, menggunakan `PreparedStatement`
untuk menjalankan perintah SQL, serta menerapkan `try-with-resources`
agar resource database ditutup secara otomatis.

Tujuan praktikum:

-   Menyiapkan database MySQL.
-   Menambahkan MySQL Connector/J pada proyek Maven.
-   Membuka koneksi JDBC menggunakan konfigurasi terpusat.
-   Melakukan operasi CRUD menggunakan `PreparedStatement`.
-   Memahami bahaya SQL Injection.
-   Menyimpan kredensial database di luar kode program.

## 2. Teknologi dan Perangkat

-   Java JDK 21 atau lebih baru.
-   Apache NetBeans.
-   Laragon dengan MySQL.
-   HeidiSQL.
-   Maven.
-   MySQL Connector/J versi 8.4.0.

## 3. Struktur Proyek

``` text
p11-jdbc-dasar/
├── src/
│   └── main/
│       └── java/
│           └── id/
│               └── ac/
│                   └── uniska/
│                       └── pbo2/
│                           └── p11/
│                               ├── KoneksiDatabase.java
│                               ├── UjiKoneksi.java
│                               ├── CrudBukuKonsol.java
│                               └── DemoSqlInjection.java
├── config.example.properties
├── config.properties
├── .gitignore
└── pom.xml
```

> `config.properties` hanya digunakan secara lokal dan tidak boleh
> diunggah ke repository karena dapat berisi kredensial database.

## 4. Konfigurasi Proyek

### 4.1 Dependency MySQL Connector/J

Tambahkan dependency berikut ke dalam bagian `<dependencies>` pada
`pom.xml`:

``` xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.4.0</version>
</dependency>
```

### 4.2 File config.example.properties

``` properties
db.url=jdbc:mysql://localhost:3306/pbo2_perpustakaan
db.user=root
db.password=
```

### 4.3 File config.properties

Salin `config.example.properties` menjadi `config.properties`, kemudian
sesuaikan dengan konfigurasi MySQL lokal.

Contoh konfigurasi Laragon dengan user `root` tanpa password:

``` properties
db.url=jdbc:mysql://localhost:3306/pbo2_perpustakaan
db.user=root
db.password=
```

### 4.4 File .gitignore

``` gitignore
# Hasil build Maven
target/

# Berisi kata sandi database, jangan diunggah
config.properties

# Pengaturan pribadi NetBeans
nbproject/private/
nbactions.xml
```

## 5. Persiapan Database

Database yang digunakan adalah `pbo2_perpustakaan`. Jalankan skrip SQL
dari modul melalui HeidiSQL setelah MySQL aktif di Laragon.

Database memiliki empat tabel:

-   `buku`
-   `anggota`
-   `peminjaman`
-   `pengguna`

Tabel `buku` menggunakan `kode` dengan constraint `UNIQUE` dan `stok`
dengan constraint `CHECK`. Tabel `peminjaman` memiliki foreign key yang
mengacu pada tabel `anggota` dan `buku`.

Akun contoh pada tabel `pengguna`:

  Username   Password contoh
  ---------- -----------------
  admin      admin123
  petugas    petugas123

Password disimpan sebagai hash SHA-256 pada database.

**Perhatian:** Skrip SQL modul menggunakan `DROP DATABASE IF EXISTS`,
sehingga menjalankannya kembali akan menghapus dan membuat ulang
database beserta data di dalamnya. Pastikan tidak ada data penting
sebelum menjalankan skrip.

## 6. Implementasi Program

### 6.1 KoneksiDatabase.java

Class ini membaca konfigurasi dari `config.properties` dan menyediakan
method `buka()` untuk membuat koneksi JDBC.

``` java
package id.ac.uniska.pbo2.p11;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class KoneksiDatabase {

    private static final Path FILE_KONFIGURASI =
            Path.of("config.properties");

    private KoneksiDatabase() {
        // Kelas utilitas.
    }

    public static Connection buka() throws SQLException {
        Properties konfigurasi = bacaKonfigurasi();

        return DriverManager.getConnection(
                konfigurasi.getProperty("db.url"),
                konfigurasi.getProperty("db.user"),
                konfigurasi.getProperty("db.password", "")
        );
    }

    private static Properties bacaKonfigurasi() {
        if (!Files.exists(FILE_KONFIGURASI)) {
            throw new IllegalStateException(
                "File config.properties tidak ditemukan. "
                + "Salin config.example.properties menjadi config.properties."
            );
        }

        Properties konfigurasi = new Properties();

        try (Reader reader =
                Files.newBufferedReader(FILE_KONFIGURASI)) {
            konfigurasi.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException(
                "Gagal membaca config.properties", e
            );
        }

        return konfigurasi;
    }
}
```

### 6.2 UjiKoneksi.java

Class ini digunakan untuk memastikan aplikasi Java dapat terhubung ke
MySQL.

``` java
package id.ac.uniska.pbo2.p11;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class UjiKoneksi {

    public static void main(String[] args) {
        try (Connection conn = KoneksiDatabase.buka()) {
            DatabaseMetaData info = conn.getMetaData();

            System.out.println(
                "Terhubung ke " + info.getDatabaseProductName()
                + " " + info.getDatabaseProductVersion()
            );

            System.out.println(
                "Database aktif: " + conn.getCatalog()
            );

        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        }
    }
}
```

Contoh keluaran ketika koneksi berhasil:

``` text
Terhubung ke MySQL 8.0.xx
Database aktif: pbo2_perpustakaan
```

Versi MySQL dapat berbeda sesuai instalasi.

### 6.3 CrudBukuKonsol.java

Class ini menerapkan operasi CRUD pada tabel `buku`. Semua operasi
menggunakan `PreparedStatement` dan `try-with-resources`.

``` java
package id.ac.uniska.pbo2.p11;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CrudBukuKonsol {

    public static void main(String[] args) throws SQLException {
        tampilkanSemua();

        int id = tambah(
            "PBO-101", "Pemrograman Java Dasar",
            "Rina Wati", 2024, 3
        );

        System.out.println("Buku baru disimpan dengan id " + id);

        ubahStok(id, 5);
        cariJudul("java");
        hapus(id);
        tampilkanSemua();
    }

    static int tambah(
            String kode, String judul, String penulis,
            int tahun, int stok) throws SQLException {

        String sql = "INSERT INTO buku (kode, judul, penulis, tahun, stok) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, kode);
            ps.setString(2, judul);
            ps.setString(3, penulis);
            ps.setInt(4, tahun);
            ps.setInt(5, stok);
            ps.executeUpdate();

            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                return kunci.getInt(1);
            }
        }
    }

    static void tampilkanSemua() throws SQLException {
        String sql = "SELECT id, kode, judul, stok FROM buku ORDER BY kode";

        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\nDaftar buku:");

            while (rs.next()) {
                System.out.printf(
                    "%3d %-8s %-28s stok %d%n",
                    rs.getInt("id"),
                    rs.getString("kode"),
                    rs.getString("judul"),
                    rs.getInt("stok")
                );
            }
        }
    }

    static void cariJudul(String kata) throws SQLException {
        String sql = "SELECT kode, judul FROM buku "
                   + "WHERE judul LIKE ? ORDER BY judul";

        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + kata + "%");

            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\nHasil pencarian \"" + kata + "\":");

                while (rs.next()) {
                    System.out.println(
                        " " + rs.getString("kode")
                        + " " + rs.getString("judul")
                    );
                }
            }
        }
    }

    static void ubahStok(int id, int stok) throws SQLException {
        String sql = "UPDATE buku SET stok = ? WHERE id = ?";

        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, stok);
            ps.setInt(2, id);

            int baris = ps.executeUpdate();
            System.out.println(
                "Stok diubah, baris terpengaruh: " + baris
            );
        }
    }

    static void hapus(int id) throws SQLException {
        String sql = "DELETE FROM buku WHERE id = ?";

        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            int baris = ps.executeUpdate();
            System.out.println(
                "\nBuku dihapus, baris terpengaruh: " + baris
            );
        }
    }
}
```

Program menambahkan buku uji `PBO-101`, mengubah stoknya, mencari judul
yang mengandung kata `java`, kemudian menghapus buku uji tersebut.

### 6.4 DemoSqlInjection.java

Class ini membandingkan query yang dibuat dengan penggabungan String dan
query menggunakan `PreparedStatement`.

``` java
package id.ac.uniska.pbo2.p11;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DemoSqlInjection {

    public static void main(String[] args) throws SQLException {
        String username = "admin' -- ";
        String password = "tebakan";

        System.out.println("Username yang diketik: " + username);

        System.out.println(
            "Login dengan penggabungan String: "
            + (loginTidakAman(username, password)
                ? "BERHASIL" : "ditolak")
        );

        System.out.println(
            "Login dengan PreparedStatement : "
            + (loginAman(username, password)
                ? "BERHASIL" : "ditolak")
        );
    }

    static boolean loginTidakAman(
            String username, String password) throws SQLException {

        String sql = "SELECT COUNT(*) FROM pengguna WHERE username = '"
                + username + "' AND password_hash = SHA2('"
                + password + "', 256)";

        System.out.println("SQL yang dikirim: " + sql);

        try (Connection conn = KoneksiDatabase.buka();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    static boolean loginAman(
            String username, String password) throws SQLException {

        String sql = "SELECT COUNT(*) FROM pengguna WHERE username = ? "
                   + "AND password_hash = SHA2(?, 256)";

        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}
```

Pada demonstrasi ini, input `admin' --` membuat bagian pemeriksaan
password pada query yang tidak aman menjadi komentar SQL MySQL. Dengan
demikian, query tidak lagi memeriksa password. Pada versi
`PreparedStatement`, input diperlakukan sebagai nilai parameter dan
tidak mengubah struktur query.

## 7. Jawaban Eksperimen Praktikum 6

### 7.1 Eksperimen 1 -- Menghentikan Laragon

**Pertanyaan:** Klik Stop di Laragon, lalu jalankan `UjiKoneksi`. Pesan
apa yang muncul?

**Jawaban:**

Ketika Laragon dihentikan, layanan MySQL ikut berhenti sehingga aplikasi
Java tidak dapat terhubung ke database. Program menampilkan pesan
kesalahan koneksi, misalnya:

``` text
Koneksi gagal: Communications link failure
```

Pesan aktual dapat berbeda bergantung pada versi MySQL Connector/J dan
kondisi server. Hal ini terjadi karena server MySQL tidak aktif sehingga
koneksi JDBC tidak dapat dibangun.

### 7.2 Eksperimen 2 -- Mengubah Nama File Konfigurasi

**Pertanyaan:** Ganti nama `config.properties` menjadi `config.txt`,
lalu jalankan `UjiKoneksi`. Exception apa yang terjadi dan dari method
mana?

**Jawaban:**

Program menghasilkan `IllegalStateException` dengan pesan:

``` text
File config.properties tidak ditemukan.
Salin config.example.properties menjadi config.properties.
```

Exception tersebut berasal dari method `bacaKonfigurasi()` pada class
`KoneksiDatabase`, karena program tidak menemukan file konfigurasi
dengan nama `config.properties`.

### 7.3 Eksperimen 3 -- Menggunakan Kode Buku Duplikat

**Pertanyaan:** Di `CrudBukuKonsol`, ubah kode `PBO-101` menjadi
`PBO-001`. Mengapa INSERT ditolak? Constraint apa yang bekerja?

**Jawaban:**

INSERT ditolak karena kode buku `PBO-001` sudah digunakan oleh data buku
lain. Pada tabel `buku`, kolom `kode` memiliki constraint `UNIQUE`,
sehingga setiap kode buku harus berbeda dan tidak boleh duplikat.

### 7.4 Eksperimen 4 -- Menghapus Parameter PreparedStatement

**Pertanyaan:** Di method `cariJudul`, apa yang terjadi jika baris
`ps.setString(1, "%" + kata + "%")` dihapus?

**Jawaban:**

Jika baris tersebut dihapus, parameter untuk tanda tanya (`?`) pada
query SQL tidak diberikan nilai. Akibatnya, ketika `executeQuery()`
dijalankan, program menghasilkan `SQLException` karena parameter belum
diatur.

### 7.5 Kesimpulan Eksperimen

Berdasarkan eksperimen yang dilakukan, dapat disimpulkan bahwa koneksi
JDBC membutuhkan layanan MySQL yang aktif dan file konfigurasi yang
benar. Constraint `UNIQUE` berfungsi mencegah data duplikat, sedangkan
parameter pada `PreparedStatement` harus diisi sebelum query dijalankan.
Penggunaan `PreparedStatement` dan konfigurasi terpusat membantu
meningkatkan keamanan serta keandalan aplikasi.

## 8. Deklarasi Penggunaan Artificial Intelligence (AI)

Dalam pengerjaan Praktikum Pemrograman Berbasis Objek 2 Pertemuan 11
dengan materi **Akses Database menggunakan JDBC**, saya menggunakan
bantuan Artificial Intelligence (AI) sebagai alat pendukung pembelajaran
dan pengerjaan praktikum.

**Alat AI yang digunakan:** - ChatGPT (OpenAI).

**Tujuan penggunaan AI:**

1.  Membantu memahami konsep koneksi database menggunakan JDBC.
2.  Memberikan panduan dalam pembuatan konfigurasi database menggunakan
    file `config.properties`.
3.  Membantu memahami implementasi operasi CRUD menggunakan
    `PreparedStatement`.
4.  Membantu menjelaskan konsep SQL Injection dan perbedaannya dengan
    penggunaan `PreparedStatement`.
5.  Membantu menganalisis pesan error dan memahami fungsi setiap bagian
    kode program.

Seluruh proses pengerjaan, pengujian program, dan verifikasi hasil
praktikum dilakukan dengan mengikuti instruksi pada modul praktikum.

AI digunakan sebagai alat bantu pembelajaran, bukan sebagai pengganti
pemahaman dan tanggung jawab mahasiswa terhadap hasil pekerjaan.

Demikian deklarasi penggunaan AI ini dibuat dengan sebenar-benarnya.

## 9. Cara Menjalankan Program

1.  Pastikan Laragon dan MySQL sudah aktif.
2.  Pastikan database `pbo2_perpustakaan` sudah dibuat.
3.  Pastikan file `config.properties` tersedia di folder utama proyek
    dan nilainya sesuai dengan konfigurasi MySQL lokal.
4.  Buka proyek Maven `p11-jdbc-dasar` di NetBeans.
5.  Pastikan dependency MySQL Connector/J sudah berhasil diunduh.
6.  Jalankan class `UjiKoneksi.java` untuk menguji koneksi.
7.  Jalankan `CrudBukuKonsol.java` untuk menguji operasi CRUD buku.
8.  Jalankan `DemoSqlInjection.java` untuk melihat demonstrasi SQL
    Injection.

## 10. Keamanan dan Catatan

-   Jangan mengunggah `config.properties` ke GitHub.
-   Unggah `config.example.properties` sebagai contoh konfigurasi tanpa
    kredensial pribadi.
-   Gunakan `PreparedStatement` untuk query yang melibatkan input
    pengguna.
-   Gunakan `try-with-resources` agar koneksi dan resource JDBC ditutup
    otomatis.
-   Jangan menjalankan skrip SQL yang menghapus database jika masih
    terdapat data penting.

------------------------------------------------------------------------

**Dokumentasi Praktikum PBO 2 -- Pertemuan 11**\
**Materi: Akses Database dengan JDBC**
