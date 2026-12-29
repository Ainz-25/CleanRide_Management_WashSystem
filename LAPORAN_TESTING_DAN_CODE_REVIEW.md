# Laporan Testing dan Code Review

**Aplikasi**: CleanRide - Sistem Manajemen CarWash & MotorcycleWash  
**Nama**: Rizki Adi Pranata  
**NIM**: 202410370110410  
**Program Studi**: Informatika, Universitas Muhammadiyah Malang (UMM)  
**Mata Kuliah**: UAP Pemrograman Lanjut  

---

## Bagian A — Unit Testing Manual (Tanpa JUnit)

Pengujian dilakukan secara manual melalui antarmuka aplikasi Swing serta pemeriksaan langsung pada file `data_transaksi.csv`.

| No | Modul / Fitur | Skenario Uji | Input / Langkah Pengujian | Hasil yang Diharapkan | Status |
|---|---|---|---|---|---|
| 1 | Seed Data Awal | Menjalankan aplikasi saat `data_transaksi.csv` belum ada | Hapus `data_transaksi.csv` (jika ada), lalu jalankan `WashManagementApp`. | File `data_transaksi.csv` otomatis terbuat berisi header dan 3 data awal (`WSH-001` s.d. `WSH-003`). | Lulus |
| 2 | Create + Verifikasi CSV | Menambahkan transaksi baru dari Form atau shortcut Dashboard | Klik **Input Paket Ini** pada paket *Snow Wash + Vacuum*, isi Nama: `Dimas Arya`, Nopol: `N 2468 GH`, Status: `Menunggu`, klik **Simpan Transaksi**. | Muncul dialog sukses, ID otomatis `WSH-004`, data tampil di tabel **List Data**, dan baris baru `WSH-004,...` tertulis di `data_transaksi.csv`. | Lulus |
| 3 | Read + Live Search | Mencari transaksi secara real-time di List Data | Ketik `Dimas` atau `N 5678` atau `MotorcycleWash` pada kolom **Cari**. | Tabel langsung menyaring baris yang cocok tanpa menekan tombol Enter dan label jumlah menampilkan hasil filter. | Lulus |
| 4 | Read + Sorting | Mengurutkan data menggunakan `Comparator` | Ubah dropdown **Urutkan** ke `Terbaru (Tanggal)`, `ID A-Z`, `Nama A-Z`, `Harga Tertinggi`, lalu `Harga Terendah`. | Urutan baris pada `JTable` berubah akurat sesuai masing-masing mode pengurutan; klik **Reset** mengembalikan filter awal. | Lulus |
| 5 | Update | Memperbarui data & status transaksi | Pilih `WSH-004`, klik **Edit Terpilih**, ubah Status menjadi `Selesai` dan Harga menjadi `70000`, klik **Simpan Transaksi**. | Data `WSH-004` terbarui di `List Data` dengan harga kustom `Rp 70.000`, masuk ke tabel riwayat di halaman **Laporan & Riwayat**, dan berubah di `data_transaksi.csv`. | Lulus |
| 6 | Delete (Batal & Konfirmasi) | Menghapus transaksi dengan konfirmasi `JOptionPane` | Pilih `WSH-004`, klik **Hapus Terpilih**, uji tekan **No** terlebih dahulu, ulangi dan tekan **Yes**. | Saat **No**, data tetap ada. Saat **Yes**, data terhapus dari tabel, statistik Dashboard terbarui, dan baris hilang dari `data_transaksi.csv`. | Lulus |
| 7 | Validasi Input Kosong | Menyimpan form dengan field wajib kosong | Kosongkan `Nama Pelanggan` atau `Nomor Polisi`, lalu klik **Simpan Transaksi**. | Muncul `JOptionPane` peringatan validasi dan data tidak tersimpan ke memori maupun CSV. | Lulus |
| 8 | Validasi Tanggal Salah | Memasukkan format tanggal tidak valid | Isi field Tanggal dengan `29-12-2026` atau `2026/12/29`, lalu klik **Simpan Transaksi**. | `DateTimeParseException` tertangkap, muncul dialog **Format Tanggal Salah** (meminta `YYYY-MM-DD`), aplikasi tidak crash. | Lulus |
| 9 | Validasi Harga Bukan Angka / Negatif | Memasukkan huruf, desimal, `0`, atau angka negatif pada Harga | Uji input `lima puluh ribu`, `65.5`, `0`, dan `-10000`, lalu klik **Simpan Transaksi**. | `NumberFormatException` tertangkap, muncul dialog **Format Harga Salah** (meminta angka bulat positif). | Lulus |
| 10 | Sanitasi Koma pada CSV | Menambah pelanggan dengan karakter koma di nama | Isi Nama Pelanggan: `Rizki, S.Kom`, simpan lalu buka `data_transaksi.csv`. | Karakter `,` tersimpan sebagai `;` (`Rizki; S.Kom`) sehingga baris tetap memiliki tepat 8 kolom CSV. | Lulus |
| 11 | Uji Persistensi | Menutup lalu membuka ulang aplikasi | Tambahkan transaksi `WSH-005`, tutup jendela aplikasi, lalu jalankan ulang aplikasi. | Data `WSH-005` tetap muncul lengkap di **Dashboard**, **List Data**, dan **Laporan & Riwayat** (jika berstatus `Selesai`). | Lulus |
| 12 | Ketahanan Baris CSV Rusak | Membaca CSV yang memiliki baris corrupt | Tambahkan baris rusak seperti `WSH-999,bukan-tanggal,Test,N 1,CarWash,Express,abc,Selesai` ke `data_transaksi.csv`, lalu buka aplikasi. | Baris rusak dilewati dengan pesan log di `System.err`, sementara seluruh data valid lainnya tetap termuat normal. | Lulus |

> **Catatan Verifikasi**: Pengujian kompilasi dilakukan melalui perintah `mvn compile` pada lingkungan Maven/Java 17 untuk memastikan tidak ada kesalahan sintaks maupun dependensi. Skenario GUI di atas merupakan checklist uji manual yang dijalankan langsung saat demo aplikasi.

---

## Bagian B — Code Review

Berikut adalah temuan perbaikan nyata yang diterapkan selama proses pengembangan dan peninjauan kode CleanRide.

### Temuan 1: Pemisahan Arsitektur Model–Repository–UI

- **Lokasi**: Struktur package `org.example`
- **Masalah (Sebelum)**:  
  Seluruh logika data, parsing CSV, pencarian, pengurutan, dan komponen GUI awalnya berpotensi menumpuk di dalam satu class `JFrame`. Pendekatan ini membuat kode sulit dibaca, rawan bug saat mengubah tampilan, dan menyulitkan pengujian logika penyimpanan.
  ```java
  // Sebelum: logika file I/O dan model digabung langsung di event listener tombol Swing
  saveBtn.addActionListener(e -> {
      try (BufferedWriter bw = new BufferedWriter(new FileWriter("data_transaksi.csv", true))) {
          bw.write(idField.getText() + "," + namaField.getText() + "," + hargaField.getText());
          bw.newLine();
      } catch (IOException ex) {
          ex.printStackTrace();
      }
  });
  ```
- **Perbaikan (Sesudah)**:  
  Tanggung jawab dipisahkan menjadi 3 class dengan peran yang jelas:
  - `WashTransaction.java` — representasi entitas transaksi & konversi CSV.
  - `TransactionRepository.java` — manajemen `ArrayList<WashTransaction>`, CRUD, `generateNextId()`, `searchAndSort()`, serta baca/tulis CSV.
  - `WashManagementApp.java` — antarmuka pengguna Swing (4 halaman `CardLayout`) yang hanya memanggil method repository.
- **Dampak**: Kode lebih modular, mudah dirawat, dan perubahan pada format penyimpanan CSV tidak perlu menyentuh kode tampilan Swing.

### Temuan 2: Sanitasi Koma & Newline agar Tidak Merusak Struktur CSV

- **Lokasi**: `WashTransaction.java` (`sanitizeCsvField`, `toCsvRow`, `fromCsvRow`)
- **Masalah (Sebelum)**:  
  Penulisan string mentah dengan delimiter `,` membuat input yang mengandung koma (misalnya nama pelanggan `Budi, S.T.`) memecah satu kolom menjadi dua kolom tambahan saat dibaca kembali dengan `split(",")`, sehingga indeks kolom bergeser dan memicu gagal parsing.
  ```java
  // Sebelum: tanpa sanitasi dan tanpa pengecekan jumlah kolom
  public String toCsvRow() {
      return id + "," + tanggal + "," + namaPelanggan + "," + nomorPolisi
              + "," + jenisKendaraan + "," + paketCuci + "," + harga + "," + status;
  }

  public static WashTransaction fromCsvRow(String csvLine) {
      String[] parts = csvLine.split(",");
      return new WashTransaction(parts[0], LocalDate.parse(parts[1]), parts[2], ...);
  }
  ```
- **Perbaikan (Sesudah)**:  
  Seluruh field teks disanitasi dengan mengganti `,` menjadi `;` serta menghapus `\r`/`\n`, lalu `fromCsvRow` memakai `split(",", -1)` dan memvalidasi panjang array tepat 8 kolom serta harga positif.
  ```java
  // Sesudah: sanitasi koma/newline dan validasi tepat 8 kolom
  public static String sanitizeCsvField(String value) {
      if (value == null) {
          return "";
      }
      return value.replace(",", ";")
              .replace("\r", " ")
              .replace("\n", " ")
              .trim();
  }

  String[] parts = csvLine.split(",", -1);
  if (parts.length != 8) {
      throw new IllegalArgumentException("Jumlah kolom CSV tidak valid: " + parts.length);
  }
  ```
- **Dampak**: Struktur `data_transaksi.csv` selalu konsisten 8 kolom meski pengguna memasukkan tanda baca koma pada nama atau catatan paket.

### Temuan 3: Sorting Multi-Mode dengan `Comparator` & Penanganan Baris CSV Rusak

- **Lokasi**: `TransactionRepository.java` (`loadOrSeed`, `searchAndSort`, `resolveComparator`)
- **Masalah (Sebelum)**:  
  Tanpa `try-catch` per baris saat membaca CSV, satu baris corrupt (tanggal salah atau harga bukan angka) akan melempar exception yang menghentikan seluruh proses pembacaan file sehingga data valid lainnya ikut gagal dimuat. Selain itu, pengurutan manual dengan nested loop rentan salah dan sulit diperluas.
  ```java
  // Sebelum: satu baris rusak langsung menggagalkan seluruh proses load
  try (BufferedReader reader = Files.newBufferedReader(csvPath)) {
      String line;
      while ((line = reader.readLine()) != null) {
          transactions.add(WashTransaction.fromCsvRow(line));
      }
  }
  ```
- **Perbaikan (Sesudah)**:  
  Setiap baris dibungkus `try-catch` spesifik untuk `DateTimeParseException`, `NumberFormatException`, dan `IllegalArgumentException` (dengan `IOException` pada level pembacaan file). Pengurutan menggunakan `Comparator` terstruktur melalui `switch` expression sehingga mendukung 5 mode pengurutan dengan *tie-breaker* yang konsisten.
  ```java
  // Sesudah: exception ditangani per baris & Comparator dipakai untuk 5 mode sort
  try {
      WashTransaction tx = WashTransaction.fromCsvRow(line);
      transactions.add(tx);
  } catch (DateTimeParseException e) {
      lastSkippedRows++;
      System.err.println("Baris " + lineNumber + " dilewati (format tanggal salah): " + e.getMessage());
  } catch (NumberFormatException e) {
      lastSkippedRows++;
      System.err.println("Baris " + lineNumber + " dilewati (format angka salah): " + e.getMessage());
  } catch (IllegalArgumentException e) {
      lastSkippedRows++;
      System.err.println("Baris " + lineNumber + " dilewati (struktur CSV tidak valid): " + e.getMessage());
  }
  ```
- **Dampak**: Aplikasi tetap stabil ketika file CSV diedit manual secara keliru, dan fitur sorting lebih ringkas, aman, serta mudah dikembangkan.

### Temuan 4: Pencegahan Timpa Harga Kustom Saat Mode Edit & ID Berbasis Nilai Maksimum

- **Lokasi**: `WashManagementApp.java` (`prepareEditForm`) dan `TransactionRepository.java` (`generateNextId`)
- **Masalah (Sebelum)**:  
  1. Saat membuka mode Edit untuk transaksi berharga kustom, pemanggilan `jenisCombo.setSelectedItem(...)` dan `paketCombo.setSelectedItem(...)` memicu `ActionListener` yang otomatis menimpa `hargaField` dengan harga default katalog.
  2. Pembuatan ID berbasis `transactions.size() + 1` berpotensi menghasilkan ID duplikat apabila data di tengah pernah dihapus (misalnya ada `WSH-001` dan `WSH-003`, `size() + 1` akan menghasilkan `WSH-003` lagi).
- **Perbaikan (Sesudah)**:  
  1. Menambahkan flag `suppressAutoPrice` selama pengisian nilai programatik pada `prepareCreateForm` dan `prepareEditForm`.
  2. `generateNextId()` memindai seluruh ID `WSH-xxx` yang tersimpan dan mengambil angka maksimum lalu ditambah 1 (`maxNumber + 1`).
- **Dampak**: Harga kustom pengguna selalu terjaga ketika mengedit transaksi, dan ID transaksi baru dijamin tidak bentrok meskipun terjadi penghapusan data.
