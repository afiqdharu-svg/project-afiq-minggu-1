package com.juaracoding;

import java.util.Locale;
import java.util.Scanner;

public class ExpeditionShippingTest {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Paksa format angka US agar input "3.2" selalu terbaca benar
        scanner.useLocale(Locale.US);

        System.out.println("=================================================");
        System.out.println("   JUARA EXPRESS - SHIPPING COST CALCULATOR      ");
        System.out.println("        JuaraCoding Bootcamp SQA 2026            ");
        System.out.println("=================================================");

        // 1. Input (semua nextLine dulu, baru angka/boolean)
        System.out.print("1. Masukkan No. Resi (misal: RESI-2026-0001)  : ");
        String trackingId = scanner.nextLine();

        System.out.print("2. Masukkan Nama Pengirim                     : ");
        String senderName = scanner.nextLine();

        System.out.print("3. Masukkan Nama Penerima                     : ");
        String receiverName = scanner.nextLine();

        System.out.print("4. Layanan (REGULAR/EXPRESS/SAMEDAY)          : ");
        String serviceType = scanner.nextLine().trim().toUpperCase();

        System.out.print("5. Zona Tujuan (1=Dalam Kota, 2=Antar Kota,\n");
        System.out.print("                3=Antar Pulau)                : ");
        int zone = scanner.nextInt();

        System.out.print("6. Berat Paket (kg)                           : ");
        double weightKg = scanner.nextDouble();

        System.out.print("7. Pakai Asuransi? (true/false)               : ");
        boolean isInsured = scanner.nextBoolean();

        double itemValue = 0.0;
        if (isInsured) {
            System.out.print("8. Nilai Barang (IDR)                         : ");
            itemValue = scanner.nextDouble();
        }

        // 2. Tentukan tarif lewat modern switch
        double ratePerKg = switch (serviceType) {
            case "REGULAR" -> 5_000.0;
            case "EXPRESS" -> 9_000.0;
            case "SAMEDAY" -> 15_000.0;
            default -> 0.0; // layanan tidak dikenal
        };

        String estimation = switch (serviceType) {
            case "REGULAR" -> "3 - 5 Hari";
            case "EXPRESS" -> "1 - 2 Hari";
            case "SAMEDAY" -> "Hari Ini (maks. 20 kg)";
            default -> "-";
        };

        double zoneBaseFee = switch (zone) {
            case 1 -> 8_000.0;
            case 2 -> 15_000.0;
            case 3 -> 30_000.0;
            default -> 0.0; // zona tidak valid
        };

        String zoneName = switch (zone) {
            case 1 -> "Dalam Kota";
            case 2 -> "Antar Kota";
            case 3 -> "Antar Pulau";
            default -> "TIDAK VALID";
        };

        // 3. Validasi berlapis (pre-condition checking)
        boolean isValid = false;
        String rejectReason = "";

        if (ratePerKg == 0.0) {
            rejectReason = "Layanan '" + serviceType + "' tidak dikenal.";
        } else if (zoneBaseFee == 0.0) {
            rejectReason = "Zona tujuan '" + zone + "' tidak valid (pilih 1, 2, atau 3).";
        } else if (weightKg <= 0) {
            rejectReason = "Berat paket harus lebih dari 0 kg.";
        } else if (serviceType.equals("SAMEDAY") && weightKg > 20) {
            rejectReason = "Layanan SAMEDAY maksimal 20 kg per paket.";
        } else if (weightKg > 50) {
            rejectReason = "Berat paket melebihi batas maksimal 50 kg.";
        } else if (isInsured && itemValue <= 0) {
            rejectReason = "Nilai barang untuk asuransi harus lebih dari 0.";
        } else {
            isValid = true;
        }

        // 4. Laporan
        System.out.println("\n=================================================");
        System.out.println("   JUARA EXPRESS - SHIPPING COST CALCULATOR      ");
        System.out.println("        JuaraCoding Bootcamp SQA 2026            ");
        System.out.println("=================================================");
        System.out.println("No. Resi           : " + trackingId);
        System.out.println("Pengirim           : " + senderName);
        System.out.println("Penerima           : " + receiverName);

        if (isValid) {
            // Berat dihitung per kg, dibulatkan ke atas, minimal 1 kg
            double chargeableWeight = Math.max(1.0, Math.ceil(weightKg));
            double shippingCost = zoneBaseFee + (ratePerKg * chargeableWeight);

            // Diskon 10% untuk paket besar (>= 10 kg)
            double discountAmount = (weightKg >= 10) ? shippingCost * 0.10 : 0.0;
            double shippingAfterDiscount = shippingCost - discountAmount;

            double insuranceFee = isInsured ? itemValue * 0.005 : 0.0; // 0.5% nilai barang
            double adminFee = 2_000.0;
            double vatAmount = shippingAfterDiscount * 0.11; // PPN 11% dari ongkir setelah diskon
            double grandTotal = shippingAfterDiscount + insuranceFee + adminFee + vatAmount;

            System.out.println("Layanan            : " + serviceType + " (Estimasi " + estimation + ")");
            System.out.println("Zona Tujuan        : " + zone + " - " + zoneName);
            System.out.println("Berat Aktual       : " + String.format(Locale.US, "%.2f", weightKg) + " kg");
            System.out.println("Berat Ditagih      : " + String.format(Locale.US, "%.0f", chargeableWeight) + " kg");
            System.out.println("-------------------------------------------------");
            System.out.println("Biaya Zona         : Rp " + rupiah(zoneBaseFee));
            System.out.println("Biaya per kg       : Rp " + rupiah(ratePerKg) + " x "
                    + String.format(Locale.US, "%.0f", chargeableWeight) + " kg");
            System.out.println("Ongkos Kirim       : Rp " + rupiah(shippingCost));
            System.out.println("Diskon Paket Besar : -Rp " + rupiah(discountAmount));
            System.out.println("Asuransi (0.5%)    : Rp " + rupiah(insuranceFee));
            System.out.println("Biaya Admin        : Rp " + rupiah(adminFee));
            System.out.println("PPN 11%            : Rp " + rupiah(vatAmount));
            System.out.println("-------------------------------------------------");
            System.out.println("TOTAL BAYAR        : Rp " + rupiah(grandTotal));
            System.out.println("STATUS PENGIRIMAN  : VALID [READY TO SHIP]");
        } else {
            System.out.println("-------------------------------------------------");
            System.out.println("STATUS PENGIRIMAN  : INVALID [REJECTED]");
            System.out.println("Alasan             : " + rejectReason);
        }
        System.out.println("=================================================");

        scanner.close();
    }

    // Helper format angka: 10,000,000.00
    private static String rupiah(double value) {
        return String.format(Locale.US, "%,.2f", value);
    }
}