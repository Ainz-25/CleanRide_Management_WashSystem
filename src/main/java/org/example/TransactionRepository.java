package org.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class TransactionRepository {
    public static final String DEFAULT_CSV_FILE = "data_transaksi.csv";
    private static final String CSV_HEADER = "id,tanggal,namaPelanggan,nomorPolisi,jenisKendaraan,paketCuci,harga,status";

    public static final String SORT_TERBARU = "Terbaru (Tanggal)";
    public static final String SORT_ID_ASC = "ID A-Z";
    public static final String SORT_NAMA_ASC = "Nama A-Z";
    public static final String SORT_HARGA_DESC = "Harga Tertinggi";
    public static final String SORT_HARGA_ASC = "Harga Terendah";

    private final ArrayList<WashTransaction> transactions = new ArrayList<>();
    private final Path csvPath;
    private int lastSkippedRows = 0;

    public TransactionRepository() {
        this(Paths.get(DEFAULT_CSV_FILE));
    }

    public TransactionRepository(Path csvPath) {
        this.csvPath = csvPath;
        loadOrSeed();
    }

    public Path getCsvPath() {
        return csvPath;
    }

    public int getLastSkippedRows() {
        return lastSkippedRows;
    }

    private void loadOrSeed() {
        transactions.clear();
        lastSkippedRows = 0;

        if (!Files.exists(csvPath)) {
            seedInitialData();
            saveToCsv();
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                if (lineNumber == 1 && line.trim().toLowerCase(Locale.ROOT).startsWith("id,")) {
                    continue;
                }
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
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca file CSV " + csvPath + ": " + e.getMessage());
        }
    }

    private void seedInitialData() {
        LocalDate today = LocalDate.now();
        transactions.add(new WashTransaction(
                "WSH-001",
                today.minusDays(2),
                "Budi Santoso",
                "N 1234 AB",
                "CarWash",
                "Full Detailing",
                150000,
                "Selesai"
        ));
        transactions.add(new WashTransaction(
                "WSH-002",
                today.minusDays(1),
                "Siti Rahmawati",
                "N 5678 CD",
                "MotorcycleWash",
                "Cuci Steam & Wax",
                35000,
                "Selesai"
        ));
        transactions.add(new WashTransaction(
                "WSH-003",
                today,
                "Andi Pratama",
                "N 9012 EF",
                "CarWash",
                "Snow Wash + Vacuum",
                65000,
                "Dicuci"
        ));
    }

    public void saveToCsv() {
        try {
            Path parent = csvPath.toAbsolutePath().getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(csvPath, StandardCharsets.UTF_8)) {
                writer.write(CSV_HEADER);
                writer.newLine();
                for (WashTransaction tx : transactions) {
                    writer.write(tx.toCsvRow());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan file CSV " + csvPath + ": " + e.getMessage());
        }
    }

    public List<WashTransaction> getAll() {
        return new ArrayList<>(transactions);
    }

    public boolean add(WashTransaction tx) {
        if (tx == null || findById(tx.getId()) != null) {
            return false;
        }
        transactions.add(tx);
        saveToCsv();
        return true;
    }

    public boolean update(WashTransaction updated) {
        if (updated == null) {
            return false;
        }
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId().equalsIgnoreCase(updated.getId())) {
                transactions.set(i, updated);
                saveToCsv();
                return true;
            }
        }
        return false;
    }

    public boolean deleteById(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        boolean removed = transactions.removeIf(tx -> tx.getId().equalsIgnoreCase(id.trim()));
        if (removed) {
            saveToCsv();
        }
        return removed;
    }

    public WashTransaction findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        String target = id.trim();
        for (WashTransaction tx : transactions) {
            if (tx.getId().equalsIgnoreCase(target)) {
                return tx;
            }
        }
        return null;
    }

    // Menggunakan angka maksimum dari ID yang ada agar tidak bentrok setelah penghapusan data di tengah.
    public String generateNextId() {
        int maxNumber = 0;
        for (WashTransaction tx : transactions) {
            String id = tx.getId();
            if (id != null && id.toUpperCase(Locale.ROOT).startsWith("WSH-")) {
                String suffix = id.substring(4).trim();
                try {
                    int number = Integer.parseInt(suffix);
                    if (number > maxNumber) {
                        maxNumber = number;
                    }
                } catch (NumberFormatException ignored) {
                    // Abaikan ID dengan format non-standar
                }
            }
        }
        return String.format("WSH-%03d", maxNumber + 1);
    }

    public List<WashTransaction> searchAndSort(String keyword, String sortMode) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        List<WashTransaction> result = new ArrayList<>();

        for (WashTransaction tx : transactions) {
            if (query.isEmpty() || matchesKeyword(tx, query)) {
                result.add(tx);
            }
        }

        result.sort(resolveComparator(sortMode));
        return result;
    }

    private boolean matchesKeyword(WashTransaction tx, String query) {
        return tx.getId().toLowerCase(Locale.ROOT).contains(query)
                || tx.getTanggal().format(WashTransaction.DATE_FORMATTER).contains(query)
                || tx.getNamaPelanggan().toLowerCase(Locale.ROOT).contains(query)
                || tx.getNomorPolisi().toLowerCase(Locale.ROOT).contains(query)
                || tx.getJenisKendaraan().toLowerCase(Locale.ROOT).contains(query)
                || tx.getPaketCuci().toLowerCase(Locale.ROOT).contains(query)
                || tx.getStatus().toLowerCase(Locale.ROOT).contains(query)
                || String.valueOf(tx.getHarga()).contains(query);
    }

    private Comparator<WashTransaction> resolveComparator(String sortMode) {
        String mode = sortMode == null ? SORT_TERBARU : sortMode;
        return switch (mode) {
            case SORT_ID_ASC -> Comparator.comparing(WashTransaction::getId, String.CASE_INSENSITIVE_ORDER);
            case SORT_NAMA_ASC -> Comparator.comparing(WashTransaction::getNamaPelanggan, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(WashTransaction::getId, String.CASE_INSENSITIVE_ORDER);
            case SORT_HARGA_DESC -> Comparator.comparingInt(WashTransaction::getHarga).reversed()
                    .thenComparing(WashTransaction::getTanggal, Comparator.reverseOrder());
            case SORT_HARGA_ASC -> Comparator.comparingInt(WashTransaction::getHarga)
                    .thenComparing(WashTransaction::getTanggal, Comparator.reverseOrder());
            default -> Comparator.comparing(WashTransaction::getTanggal, Comparator.reverseOrder())
                    .thenComparing(WashTransaction::getId, Comparator.reverseOrder());
        };
    }
}
