package com.juaracoding;

import java.util.Locale;

public class cartmatrixvalidator {

    public static void main(String[] args) {
        // 1. Dataset keranjang belanja (array paralel: indeks yang sama = barang yang
        // sama)
        String[] itemNames = { "Laptop Asus SDET", "Mechanical Keyboard", "Mouse Wireless", "USB-C Hub",
                "Monitor 24 Inch" };
        double[] unitPrices = { 14_500_000, 850_000, 250_000, 350_000, 2_100_000 };
        int[] quantities = { 1, 2, 2, 1, 3 };
        boolean[] inStock = { true, true, false, true, true };

        double totalBelanja = 0.0;
        int purchasedKinds = 0; // jumlah jenis barang yang berhasil dibeli
        int purchasedQuantity = 0; // jumlah total unit barang

        // Barang paling mahal (berdasarkan harga satuan) di antara yang berhasil dibeli
        String mostExpensiveName = "-";
        double mostExpensivePrice = 0.0;

        System.out.println("===============================================================");
        System.out.println("        TOKOMURAH E-COMMERCE - CART MATRIX VALIDATOR           ");
        System.out.println("               JuaraCoding Bootcamp SQA 2026                   ");
        System.out.println("===============================================================");
        System.out.printf("%-4s%-22s%16s%5s%16s%n", "No", "Nama Barang", "Harga", "Qty", "Subtotal");
        System.out.println("---------------------------------------------------------------");

        // 2. Loop semua barang
        for (int i = 0; i < itemNames.length; i++) {
            // Stok habis: tampilkan warning, lewati perhitungan
            if (!inStock[i]) {
                System.out.println("Warning: [" + itemNames[i] + "] Stok Kosong!");
                continue;
            }

            double subtotal = unitPrices[i] * quantities[i];
            totalBelanja += subtotal;
            purchasedKinds++;
            purchasedQuantity += quantities[i];

            if (unitPrices[i] > mostExpensivePrice) {
                mostExpensivePrice = unitPrices[i];
                mostExpensiveName = itemNames[i];
            }

            System.out.printf("%-4d%-22s%16s%5d%16s%n",
                    (i + 1), itemNames[i], rupiah(unitPrices[i]), quantities[i], rupiah(subtotal));
        }

        // 3. Diskon voucher (cek syarat terbesar lebih dulu)
        double discountAmount;
        String discountLabel;
        if (totalBelanja >= 10_000_000) {
            discountAmount = Math.min(totalBelanja * 0.10, 1_500_000);
            discountLabel = "Diskon Voucher 10% (maks. Rp 1,500,000)";
        } else if (totalBelanja >= 5_000_000) {
            discountAmount = totalBelanja * 0.05;
            discountLabel = "Diskon Voucher 5%";
        } else {
            discountAmount = 0.0;
            discountLabel = "Tidak ada diskon voucher";
        }
        double finalTotal = totalBelanja - discountAmount;

        // 4. Struk
        System.out.println("---------------------------------------------------------------");
        System.out.println("Jenis Barang Dibeli : " + purchasedKinds + " jenis (" + purchasedQuantity + " unit)");
        System.out.println("Barang Termahal     : " + mostExpensiveName + " (Rp " + rupiah(mostExpensivePrice) + ")");
        System.out.println("---------------------------------------------------------------");
        System.out.println("Total Belanja Bersih: Rp " + rupiah(totalBelanja));
        System.out.println(discountLabel + ": -Rp " + rupiah(discountAmount));
        System.out.println("TOTAL BAYAR         : Rp " + rupiah(finalTotal));
        System.out.println("===============================================================");
    }

    // Helper format angka: 10,000,000.00
    private static String rupiah(double value) {
        return String.format(Locale.US, "%,.2f", value);
    }
}