# CleanRide - Sistem Manajemen CarWash & MotorcycleWash

Aplikasi desktop berbasis **Java Swing** dan **Apache Maven** untuk memenuhi Ujian Akhir Praktikum (UAP) **Pemrograman Lanjut**. CleanRide membantu pengelola usaha cuci mobil (`CarWash`) dan cuci motor (`MotorcycleWash`) dalam mencatat transaksi, memantau status pengerjaan, mencari serta mengurutkan data, dan melihat ringkasan laporan pendapatan secara permanen menggunakan file CSV.

## Identitas Pengembang

- **Nama** : Rizki Adi Pranata
- **NIM** : 202410370110410
- **Program Studi** : Informatika
- **Universitas** : Universitas Muhammadiyah Malang (UMM)
- **Mata Kuliah** : Pemrograman Lanjut (UAP)

## Teknologi & Dependensi

- **Bahasa**: Java 17
- **Build Tool**: Apache Maven
- **Library Eksternal**: Tidak ada (100% Java Standard API: `javax.swing`, `java.awt`, `java.time`, `java.io`, `java.nio.file`, `java.util`, `java.text`)
- **Penyimpanan Data**: File CSV (`data_transaksi.csv`) menggunakan `BufferedReader` dan `BufferedWriter` (UTF-8)

## Fitur Utama

Aplikasi terdiri dari **4 halaman** dalam satu `JFrame` menggunakan `CardLayout`:

1. **Dashboard**
   - 4 kartu statistik real-time: Total Transaksi, jumlah CarWash, jumlah MotorcycleWash, dan Total Estimasi Pendapatan (format Rupiah).
   - 6 kartu katalog paket (3 paket mobil & 3 paket motor) dilengkapi tombol **Input Paket Ini** sebagai pintasan menuju form dengan jenis kendaraan, paket, dan harga otomatis terisi.
2. **List Data**
   - Menampilkan seluruh transaksi dalam custom `JTable` (tinggi baris 34px, header gelap, zebra striping, badge status berwarna, read-only).
   - Pencarian langsung (*live search*) menggunakan `DocumentListener`.
   - Pengurutan data (*sorting*) berbasis `Comparator`: Terbaru (Tanggal), ID A-Z, Nama A-Z, Harga Tertinggi, dan Harga Terendah.
   - Tombol **Reset**, **Tambah Baru**, **Edit Terpilih** (bisa juga double-click baris), dan **Hapus Terpilih** dengan dialog konfirmasi `JOptionPane`.
3. **Form Input / Edit**
   - ID transaksi otomatis (`WSH-001`, dst.) dan bersifat *read-only*.
   - Tanggal berformat `YYYY-MM-DD` (default `LocalDate.now()`).
   - Pilihan jenis kendaraan (`CarWash` / `MotorcycleWash`) yang menyesuaikan opsi paket cuci secara dinamis.
   - Harga otomatis terisi sesuai paket namun tetap bisa diedit manual.
   - Status pengerjaan: `Menunggu`, `Dicuci`, `Selesai`.
   - Validasi input kosong, format tanggal (`DateTimeParseException`), dan angka bulat positif (`NumberFormatException`) via `JOptionPane`.
4. **Laporan & Riwayat**
   - 3 kartu ringkasan: Jumlah Transaksi Selesai, Pendapatan Terealisasi, dan Pendapatan Dalam Proses.
   - Breakdown pendapatan `CarWash` vs `MotorcycleWash` lengkap dengan grafik batang proporsional.
   - Tabel khusus riwayat transaksi berstatus `Selesai`.

### Persistensi & Ketahanan Data

- Data disimpan di memori menggunakan `ArrayList<WashTransaction>` dan langsung disinkronkan ke `data_transaksi.csv` setiap kali terjadi penambahan, pembaruan, atau penghapusan.
- Jika `data_transaksi.csv` belum ada saat aplikasi pertama kali dijalankan, repository otomatis membuat file tersebut beserta **3 data awal (seed data)**.
- Karakter koma (`,`) dan baris baru pada input teks disanitasi agar tidak merusak struktur kolom CSV.
- Baris CSV yang rusak ditangani dengan `try-catch` (`IOException`, `NumberFormatException`, `DateTimeParseException`) sehingga aplikasi tetap berjalan tanpa crash.

## Struktur Folder

```text
uap-cleanride/
├── .gitignore
├── pom.xml
├── README.md
├── LAPORAN_TESTING_DAN_CODE_REVIEW.md
├── data_transaksi.csv                    # Dibuat otomatis saat aplikasi dijalankan
└── src/
    └── main/
        └── java/
            └── org/
                └── example/
                    ├── WashTransaction.java      # Model & serialisasi CSV
                    ├── TransactionRepository.java # Penyimpanan ArrayList, CRUD, Search/Sort, I/O CSV
                    └── WashManagementApp.java    # GUI Java Swing (4 halaman CardLayout)
```

## Cara Menjalankan Aplikasi

### 1. Melalui Terminal Maven

Pastikan **JDK 17+** dan **Apache Maven** sudah terpasang dan terdaftar di `PATH`.

```bash
# Masuk ke folder project
cd uap-cleanride

# Kompilasi project
mvn compile

# Jalankan aplikasi GUI CleanRide
mvn exec:java
```

Alternatif dengan membuat JAR dan menjalankannya langsung:

```bash
mvn package
java -jar target/uap-cleanride-1.0-SNAPSHOT.jar
```

### 2. Melalui IntelliJ IDEA

1. Buka IntelliJ IDEA → **File** → **Open** → pilih folder `uap-cleanride` (atau file `pom.xml`).
2. Pilih **Open as Project** dan tunggu proses sinkronisasi Maven selesai.
3. Pastikan Project SDK mengarah ke **Java 17**.
4. Buka file `src/main/java/org/example/WashManagementApp.java`.
5. Klik ikon **Run (▶)** di samping method `main(String[] args)`.

## Dokumentasi Pengujian

Rincian skenario pengujian manual dan hasil code review dapat dilihat pada file [LAPORAN_TESTING_DAN_CODE_REVIEW.md](LAPORAN_TESTING_DAN_CODE_REVIEW.md).
