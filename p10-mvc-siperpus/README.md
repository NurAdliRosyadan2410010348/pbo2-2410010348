# MODUL PRAKTIKUM PBO 2
## Pertemuan 10 – Class Diagram dan Struktur Proyek MVC

### Identitas Mahasiswa

- **Nama:** Nur Adli Rosyadan
- **NPM:** 2410010348
- **Mata Kuliah:** Pemrograman Berbasis Objek 2
- **Program Studi:** Teknik Informatika
- **Universitas:** Universitas Islam Kalimantan Muhammad Arsyad Al-Banjari

---

## 1. Deskripsi Proyek

**Nama Proyek:** p10-mvc-siperpus

Proyek ini merupakan implementasi praktikum Pemrograman Berbasis Objek 2 Pertemuan 10 dengan menerapkan konsep Class Diagram, DAO (Data Access Object), dan pola arsitektur MVC (Model-View-Controller).

Aplikasi SiPerpus merupakan aplikasi sederhana untuk mengelola data buku perpustakaan, meliputi penambahan, pencarian, perubahan, dan penghapusan data buku.

## 2. Teknologi yang Digunakan

- Java (JDK 25)
- Apache NetBeans
- Maven
- Java Swing
- FlatLaf 3.5.4
- Git dan GitHub

## 3. Struktur Proyek

```text
p10-mvc-siperpus/
├── src/
│   └── main/
│       └── java/
│           └── id/ac/uniska/pbo2/siperpus/
│               ├── model/
│               │   └── Buku.java
│               ├── dao/
│               │   ├── BukuDao.java
│               │   └── memori/
│               │       └── BukuDaoMemori.java
│               ├── view/
│               │   ├── BukuTableModel.java
│               │   ├── PanelBuku.java
│               │   ├── PanelBuku.form
│               │   ├── DialogBuku.java
│               │   ├── DialogBuku.form
│               │   ├── JendelaBuku.java
│               │   └── JendelaBuku.form
│               ├── controller/
│               │   └── BukuController.java
│               └── AplikasiBuku.java
├── pom.xml
└── README.md
```

## 4. Fitur Aplikasi

1. Menampilkan seluruh data buku.
2. Menambahkan data buku.
3. Mengubah data buku.
4. Menghapus data buku.
5. Mencari buku berdasarkan kode, judul, atau penulis.
6. Validasi format kode buku.
7. Validasi kode buku duplikat.
8. Validasi data input.

## 5. Jawaban Eksperimen Praktikum

### Eksperimen 1

**Pertanyaan:** Di AplikasiBuku, ganti BukuDaoMemori.denganContoh() menjadi new BukuDaoMemori(). Apa yang tampil saat aplikasi dibuka, dan kelas mana saja yang perlu diubah?

**Jawaban:**

Aplikasi akan menampilkan tabel buku dalam keadaan kosong karena objek DAO dibuat tanpa memasukkan data contoh.

Kelas yang perlu diubah adalah `AplikasiBuku.java`, karena kelas tersebut bertanggung jawab membuat dan merakit objek DAO, View, dan Controller.

### Eksperimen 2

**Pertanyaan:** Tambahkan buku berkode PBO-001. Perhatikan isi dialog yang muncul kembali setelah pesan kesalahan.

**Jawaban:**

Ketika pengguna menambahkan buku dengan kode PBO-001 yang sudah digunakan, Controller akan melakukan pemeriksaan melalui method `cariKode()`.

Jika kode sudah digunakan, aplikasi menampilkan pesan kesalahan bahwa kode buku tersebut telah dipakai.

Dialog kemudian dibuka kembali dengan isian sebelumnya sehingga pengguna tidak perlu mengetik ulang seluruh data buku.

### Eksperimen 3

**Pertanyaan:** Coba pindahkan pemanggilan dao.hapus ke dalam PanelBuku. Kelas apa yang sekarang harus diimpor oleh PanelBuku, dan mengapa hal ini melanggar pola MVC?

**Jawaban:**

PanelBuku harus mengimpor dan mengenal interface `BukuDao` agar dapat melakukan operasi penghapusan data secara langsung.

Hal tersebut melanggar prinsip pemisahan tanggung jawab pada pola MVC karena View seharusnya hanya bertugas menyusun komponen dan menampilkan data kepada pengguna.

Operasi pengelolaan data seharusnya dilakukan oleh Controller melalui DAO, bukan langsung oleh View.

### Eksperimen 4

**Pertanyaan:** Tambahkan method `List<Buku> stokHabis();` pada interface BukuDao. Kelas mana yang langsung gagal dikompilasi, dan mengapa?

**Jawaban:**

Kelas `BukuDaoMemori` akan gagal dikompilasi karena kelas tersebut mengimplementasikan interface `BukuDao`.

Ketika method baru ditambahkan ke interface, setiap kelas yang mengimplementasikannya wajib menyediakan implementasi method tersebut.

Karena `BukuDaoMemori` belum memiliki implementasi `stokHabis()`, maka terjadi kesalahan kompilasi.

### Eksperimen 5

**Pertanyaan:** Di tab Design PanelBuku, tambahkan tombol Cetak ke tombolPanel tanpa membuat event. Kelas mana yang perlu diubah agar tombol itu melakukan sesuatu, dan mengapa bukan PanelBuku?

**Jawaban:**

Kelas yang perlu diubah adalah `BukuController`.

Controller bertanggung jawab mendaftarkan event listener dan menentukan tindakan yang dilakukan ketika tombol ditekan.

PanelBuku tidak perlu menangani proses tersebut karena tanggung jawabnya hanya menyediakan komponen antarmuka dan menampilkan informasi kepada pengguna.

---

## 6. Deklarasi Penggunaan AI

Dalam pengerjaan