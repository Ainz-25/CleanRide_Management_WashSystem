package org.example;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class WashTransaction {
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private String id;
    private LocalDate tanggal;
    private String namaPelanggan;
    private String nomorPolisi;
    private String jenisKendaraan;
    private String paketCuci;
    private int harga;
    private String status;

    public WashTransaction(
            String id,
            LocalDate tanggal,
            String namaPelanggan,
            String nomorPolisi,
            String jenisKendaraan,
            String paketCuci,
            int harga,
            String status
    ) {
        this.id = Objects.requireNonNull(id, "ID tidak boleh null").trim();
        this.tanggal = Objects.requireNonNull(tanggal, "Tanggal tidak boleh null");
        this.namaPelanggan = sanitizeCsvField(namaPelanggan);
        this.nomorPolisi = sanitizeCsvField(nomorPolisi);
        this.jenisKendaraan = sanitizeCsvField(jenisKendaraan);
        this.paketCuci = sanitizeCsvField(paketCuci);
        this.harga = harga;
        this.status = sanitizeCsvField(status);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id == null ? "" : sanitizeCsvField(id);
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = sanitizeCsvField(namaPelanggan);
    }

    public String getNomorPolisi() {
        return nomorPolisi;
    }

    public void setNomorPolisi(String nomorPolisi) {
        this.nomorPolisi = sanitizeCsvField(nomorPolisi);
    }

    public String getJenisKendaraan() {
        return jenisKendaraan;
    }

    public void setJenisKendaraan(String jenisKendaraan) {
        this.jenisKendaraan = sanitizeCsvField(jenisKendaraan);
    }

    public String getPaketCuci() {
        return paketCuci;
    }

    public void setPaketCuci(String paketCuci) {
        this.paketCuci = sanitizeCsvField(paketCuci);
    }

    public int getHarga() {
        return harga;
    }

    public void setHarga(int harga) {
        this.harga = harga;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = sanitizeCsvField(status);
    }

    public String toCsvRow() {
        return String.join(",",
                sanitizeCsvField(id),
                tanggal.format(DATE_FORMATTER),
                sanitizeCsvField(namaPelanggan),
                sanitizeCsvField(nomorPolisi),
                sanitizeCsvField(jenisKendaraan),
                sanitizeCsvField(paketCuci),
                String.valueOf(harga),
                sanitizeCsvField(status)
        );
    }

    // Menggunakan split(",", -1) dan validasi tepat 8 kolom agar baris rusak langsung terdeteksi.
    public static WashTransaction fromCsvRow(String csvLine) {
        if (csvLine == null || csvLine.isBlank()) {
            throw new IllegalArgumentException("Baris CSV kosong.");
        }
        String[] parts = csvLine.split(",", -1);
        if (parts.length != 8) {
            throw new IllegalArgumentException("Jumlah kolom CSV tidak valid: " + parts.length);
        }

        String id = parts[0].trim();
        LocalDate tanggal = LocalDate.parse(parts[1].trim(), DATE_FORMATTER);
        String nama = parts[2].trim();
        String nopol = parts[3].trim();
        String jenis = parts[4].trim();
        String paket = parts[5].trim();
        int harga = Integer.parseInt(parts[6].trim());
        String status = parts[7].trim();

        if (id.isEmpty() || nama.isEmpty() || nopol.isEmpty()) {
            throw new IllegalArgumentException("Field wajib pada baris CSV tidak boleh kosong.");
        }
        if (harga <= 0) {
            throw new NumberFormatException("Harga harus bernilai positif: " + harga);
        }

        return new WashTransaction(id, tanggal, nama, nopol, jenis, paket, harga, status);
    }

    // Koma diganti titik koma dan karakter baris baru dihapus agar struktur 8 kolom CSV tetap utuh.
    public static String sanitizeCsvField(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(",", ";")
                .replace("\r", " ")
                .replace("\n", " ")
                .trim();
    }
}
