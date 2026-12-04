package com.juaracoding;

import java.util.Locale;
import java.util.Scanner;

public class loansimulatortest {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Paksa format angka US agar input "12.0" selalu terbaca benar
        scanner.useLocale(Locale.US);

        System.out.println("=================================================");
        System.out.println("   FAST_DANA DIGITAL - QA LOAN DATA SIMULATOR    ");
        System.out.println("        JuaraCoding Bootcamp SQA 2026            ");
        System.out.println("=================================================");

        // 1. Input data dari terminal
        System.out.print("1. Masukkan ID Pengajuan (misal: LOAN-2026-001) : ");
        String loanApplicationId = scanner.nextLine();

        System.out.print("2. Masukkan Nama Lengkap Nasabah                : ");
        String borrowerName = scanner.nextLine();

        System.out.print("3. Masukkan Pokok Pinjaman (IDR)                : ");
        double principalAmount = scanner.nextDouble();

        System.out.print("4. Masukkan Tenor (bulan)                       : ");
        int tenorMonths = scanner.nextInt();

        System.out.print("5. Masukkan Bunga Tahunan (%)                   : ");
        double annualInterestRate = scanner.nextDouble();

        System.out.print("6. Masukkan Biaya Provisi (%)                   : ");
        double provisionFeePercent = scanner.nextDouble();

        // 2. Kalkulasi
        double provisionFeeAmount = principalAmount * (provisionFeePercent / 100.0);
        double netDisbursedAmount = principalAmount - provisionFeeAmount;
        double monthlyInterestRate = annualInterestRate / 12.0;
        double totalInterestAmount = principalAmount * (annualInterestRate / 100.0) * (tenorMonths / 12.0);
        double totalRepaymentAmount = principalAmount + totalInterestAmount;
        double monthlyInstallment = totalRepaymentAmount / tenorMonths;
        boolean isEligible = principalAmount >= 1_000_000 && principalAmount <= 50_000_000;

        // 3. Output
        System.out.println("\n=================================================");
        System.out.println("   FAST_DANA DIGITAL - QA LOAN DATA SIMULATOR    ");
        System.out.println("        JuaraCoding Bootcamp SQA 2026            ");
        System.out.println("=================================================");
        System.out.println("ID Pengajuan       : " + loanApplicationId);
        System.out.println("Nama Nasabah       : " + borrowerName);
        System.out.println("Pokok Pinjaman     : Rp " + rupiah(principalAmount));
        System.out.println("Tenor              : " + tenorMonths + " Bulan");
        System.out.println("Biaya Provisi (" + provisionFeePercent + "%): Rp " + rupiah(provisionFeeAmount));
        System.out.println("Dana Diterima Cair : Rp " + rupiah(netDisbursedAmount));
        System.out.println("-------------------------------------------------");
        System.out.println("Bunga Bulanan      : " + String.format(Locale.US, "%.2f", monthlyInterestRate) + "%");
        System.out.println("Total Bunga (" + annualInterestRate + "%): Rp " + rupiah(totalInterestAmount));
        System.out.println("Total Pengembalian : Rp " + rupiah(totalRepaymentAmount));
        System.out.println("Cicilan per Bulan  : Rp " + rupiah(monthlyInstallment) + " / bulan");
        System.out.println("-------------------------------------------------");
        System.out.println("Status Approval    : " + (isEligible ? "ELIGIBLE [PASS]" : "NOT ELIGIBLE [REJECTED]"));
        System.out.println("=================================================");

        scanner.close();
    }

    // Helper format angka: 10,000,000.00
    private static String rupiah(double value) {
        return String.format(Locale.US, "%,.2f", value);
    }
}