package com.juaracoding;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class tugaspraktikmandiriM1 {

    public static void main(String[] args) {
        // Dataset uji mentah (raw banking transfer logs)
        String[] rawTransfers = {
                "TRX: FT20261008-882190 | Waktu: 2026-10-08 09:15:30 | Rek Asal: 5210984122 (Budi Santoso) | "
                        + "Rek Tujuan: BCA-8830192841 (Siti Rahma) | Nominal: Rp 2.500.000,00 | "
                        + "Tipe: BI-FAST | Status: SUCCESS",
                "TRX: FT20261008-882191 | Waktu: 2026-10-08 11:20:10 | Rek Asal: 5210984122 (Budi Santoso) | "
                        + "Rek Tujuan: MANDIRI-1200098124 (Toko Komputer) | Nominal: Rp 14.750.000,00 | "
                        + "Tipe: REALTIME_ONLINE | Status: SUCCESS",
                "TRX: FT20261008-882192 | Waktu: 2026-10-08 14:45:00 | Rek Asal: 5210984122 (Budi Santoso) | "
                        + "Rek Tujuan: BRI-0209182391 (Andi Wijaya) | Nominal: Rp 500.000,00 | "
                        + "Tipe: BI-FAST | Status: SUCCESS",
                "TRX: FT20261008-882193 | Waktu: 2026-10-08 20:10:45 | Rek Asal: 5210984122 (Budi Santoso) | "
                        + "Rek Tujuan: BNI-9910293841 (Rina Amelia) | Nominal: Rp 50.000.000,00 | "
                        + "Tipe: RTGS | Status: SUCCESS"
        };

        // 1. Pola regex dengan capturing group:
        // 1 = kode transaksi, 2 = timestamp, 3 = bank tujuan, 4 = no rekening tujuan,
        // 5 = nama penerima, 6 = nominal (teks), 7 = tipe transfer
        Pattern transferPattern = Pattern.compile(
                "TRX:\\s*(FT\\d{8}-\\d{6})\\s*\\|"
                        + "\\s*Waktu:\\s*(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2})\\s*\\|"
                        + ".*?Rek Tujuan:\\s*([A-Z]+)-(\\d+)\\s*\\(([^)]+)\\)\\s*\\|"
                        + "\\s*Nominal:\\s*(Rp\\s*[\\d.,]+)\\s*\\|"
                        + "\\s*Tipe:\\s*(BI-FAST|REALTIME_ONLINE|RTGS)");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalTime rtgsOpen = LocalTime.of(8, 0, 0);
        LocalTime rtgsClose = LocalTime.of(15, 0, 0);

        double totalTransfer = 0.0;
        double totalAdminFee = 0.0;
        double grandTotalDebit = 0.0;
        int processedCount = 0;

        // Hasil parsing disimpan agar bisa dicetak dalam dua tabel
        String[] codes = new String[rawTransfers.length];
        String[] times = new String[rawTransfers.length];
        String[] targets = new String[rawTransfers.length];
        String[] types = new String[rawTransfers.length];
        double[] amounts = new double[rawTransfers.length];
        double[] fees = new double[rawTransfers.length];
        double[] debits = new double[rawTransfers.length];
        String[] clearing = new String[rawTransfers.length];

        for (int i = 0; i < rawTransfers.length; i++) {
            Matcher matcher = transferPattern.matcher(rawTransfers[i]);

            // Baris yang formatnya tidak cocok dilewati dengan peringatan
            if (!matcher.find()) {
                System.out.println("Warning: Baris #" + (i + 1) + " gagal di-parse, dilewati.");
                continue;
            }

            codes[i] = matcher.group(1);
            LocalDateTime transferTime = LocalDateTime.parse(matcher.group(2), formatter);
            times[i] = transferTime.format(formatter);
            targets[i] = matcher.group(3) + " - " + matcher.group(5);
            types[i] = matcher.group(7);

            // 2. Sanitasi nominal: "Rp 2.500.000,00" -> 2500000.00
            String cleanNominal = matcher.group(6)
                    .replaceAll("[^0-9,]", "")
                    .replace(",", ".");
            amounts[i] = Double.parseDouble(cleanNominal);

            // Biaya admin berdasarkan tipe transfer
            fees[i] = switch (types[i]) {
                case "BI-FAST" -> 2_500.0;
                case "REALTIME_ONLINE" -> 6_500.0;
                case "RTGS" -> 30_000.0;
                default -> 0.0;
            };
            debits[i] = amounts[i] + fees[i];

            // 3. Validasi cut-off RTGS (08:00:00 s/d 15:00:00)
            if (types[i].equals("RTGS")) {
                LocalTime transferClock = transferTime.toLocalTime();
                boolean isWithinHours = !transferClock.isBefore(rtgsOpen) && !transferClock.isAfter(rtgsClose);
                clearing[i] = isWithinHours ? "[SAME_DAY_SETTLED]" : "[PENDING_NEXT_DAY_SETTLEMENT]";
            } else {
                clearing[i] = "-";
            }

            totalTransfer += amounts[i];
            totalAdminFee += fees[i];
            grandTotalDebit += debits[i];
            processedCount++;
        }

        // 4. Laporan
        String line = "=".repeat(91);
        String dash = "-".repeat(91);

        System.out.println(line);
        System.out.println("      BANK TRANSFER STATEMENT & FEE AUDIT VALIDATOR - JUARACODING SQA 2026");
        System.out.println(line);
        System.out.println("A. DATA MUTASI HASIL EKSTRAKSI REGEX");
        System.out.println(dash);
        System.out.printf("%-3s | %-17s | %-19s | %-26s | %-15s%n",
                "No", "Kode Transaksi", "Waktu", "Tujuan", "Tipe");
        System.out.println(dash);
        for (int i = 0; i < rawTransfers.length; i++) {
            if (codes[i] == null) {
                continue;
            }
            System.out.printf("%-3d | %-17s | %-19s | %-26s | %-15s%n",
                    (i + 1), codes[i], times[i], targets[i], types[i]);
        }

        System.out.println(line);
        System.out.println("B. KALKULASI BIAYA ADMIN & STATUS KLIRING");
        System.out.println(dash);
        System.out.printf("%-3s | %16s | %11s | %16s | %-30s%n",
                "No", "Nominal (Rp)", "Admin (Rp)", "Total Debit (Rp)", "Status Kliring");
        System.out.println(dash);
        for (int i = 0; i < rawTransfers.length; i++) {
            if (codes[i] == null) {
                continue;
            }
            System.out.printf("%-3d | %16s | %11s | %16s | %-30s%n",
                    (i + 1), rupiah(amounts[i]), rupiah(fees[i]), rupiah(debits[i]), clearing[i]);
        }

        System.out.println(line);
        System.out.println(
                "C. REKAPITULASI (" + processedCount + " dari " + rawTransfers.length + " transaksi diproses)");
        System.out.println(dash);
        System.out.println("Total Transfer Bersih                  : Rp " + rupiah(totalTransfer));
        System.out.println("Total Biaya Admin Perbankan            : Rp " + rupiah(totalAdminFee));
        System.out.println("Total Pengurangan Saldo (Grand Debit)  : Rp " + rupiah(grandTotalDebit));
        System.out.println(line);
    }

    // Helper format angka: 10,000,000.00
    private static String rupiah(double value) {
        return String.format(Locale.US, "%,.2f", value);
    }
}