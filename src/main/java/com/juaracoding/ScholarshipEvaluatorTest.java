package com.juaracoding;

import java.util.Locale;
import java.util.Scanner;

public class ScholarshipEvaluatorTest {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Paksa format angka US agar input "80.5" selalu terbaca benar
        scanner.useLocale(Locale.US);

        System.out.println("=================================================");
        System.out.println("  JUARACODING - SCHOLARSHIP QUALIFICATION ENGINE ");
        System.out.println("          Bootcamp SQA Automation 2026           ");
        System.out.println("=================================================");

        // 1. Input data dari terminal
        // (nextLine dulu semua, baru angka/boolean, supaya tidak kena masalah sisa
        // Enter)
        System.out.print("1. Masukkan ID Pendaftar (misal: BEASISWA-2026-8801) : ");
        String applicantId = scanner.nextLine();

        System.out.print("2. Masukkan Nama Lengkap Pendaftar                   : ");
        String applicantName = scanner.nextLine();

        System.out.print("3. Masukkan Jenjang Pendidikan (SMK/D3/S1/S2)        : ");
        String educationInput = scanner.nextLine();

        System.out.print("4. Masukkan Skor Tes Logika (0-100)                  : ");
        double logicScore = scanner.nextDouble();

        System.out.print("5. Masukkan Skor Tes Coding (0-100)                  : ");
        double codingScore = scanner.nextDouble();

        System.out.print("6. Dokumen Lengkap? (true/false)                     : ");
        boolean hasCompletedDocuments = scanner.nextBoolean();

        System.out.print("7. Masukkan Pengalaman Kerja (tahun)                 : ");
        int yearsOfExperience = scanner.nextInt();

        // 2. Proses data
        // Jenjang pendidikan: switch tanpa peduli huruf besar/kecil
        String educationLevel = switch (educationInput.trim().toUpperCase()) {
            case "SMK" -> "SMK";
            case "D3" -> "D3";
            case "S1" -> "S1";
            case "S2" -> "S2";
            default -> "TIDAK DIKENAL (" + educationInput + ")";
        };

        // Skor rata-rata tertimbang
        double finalScore = (logicScore * 0.40) + (codingScore * 0.60);

        // Grade kelulusan
        String grade;
        if (finalScore >= 85.0) {
            grade = "A (EXCELLENT)";
        } else if (finalScore >= 75.0) {
            grade = "B (GOOD)";
        } else if (finalScore >= 65.0) {
            grade = "C (SATISFACTORY)";
        } else {
            grade = "D (UNQUALIFIED)";
        }

        // Kategori beasiswa (dokumen dicek paling dulu)
        String scholarshipStatus;
        boolean isQualified;
        if (!hasCompletedDocuments) {
            scholarshipStatus = "REJECTED (Dokumen Administrasi Tidak Lengkap)";
            isQualified = false;
        } else if (finalScore >= 85.0) {
            scholarshipStatus = "FULL_SCHOLARSHIP_100% (Beasiswa Penuh Bebas Biaya)";
            isQualified = true;
        } else if (finalScore >= 75.0) {
            if (yearsOfExperience >= 1) {
                scholarshipStatus = "PARTIAL_SCHOLARSHIP_75%";
            } else {
                scholarshipStatus = "PARTIAL_SCHOLARSHIP_50%";
            }
            isQualified = true;
        } else {
            scholarshipStatus = "REGULAR_ADMISSION (Tidak Mendapatkan Beasiswa)";
            isQualified = false;
        }

        String testStatus = isQualified ? "PASS [QUALIFIED]" : "FAIL [NOT QUALIFIED]";

        // 3. Tampilkan laporan
        System.out.println("\n=================================================");
        System.out.println("  JUARACODING - SCHOLARSHIP QUALIFICATION ENGINE ");
        System.out.println("          Bootcamp SQA Automation 2026           ");
        System.out.println("=================================================");
        System.out.println("ID Pendaftar       : " + applicantId);
        System.out.println("Nama Lengkap       : " + applicantName);
        System.out.println("Pendidikan Terakhir: " + educationLevel);
        System.out.println("Pengalaman Kerja   : " + yearsOfExperience + " Tahun");
        System.out.println(
                "Dokumen Lengkap    : " + (hasCompletedDocuments ? "Lengkap (TRUE)" : "Tidak Lengkap (FALSE)"));
        System.out.println("-------------------------------------------------");
        System.out.println("Skor Tes Logika    : " + String.format("%.2f", logicScore) + " (Bobot 40%)");
        System.out.println("Skor Tes Coding    : " + String.format("%.2f", codingScore) + " (Bobot 60%)");
        System.out.println("SKOR RATA-RATA     : " + String.format("%.2f", finalScore));
        System.out.println("GRADE PENCAPAIAN   : " + grade);
        System.out.println("-------------------------------------------------");
        System.out.println("HASIL KELAYAKAN    : " + scholarshipStatus);
        System.out.println("STATUS PENGUJIAN   : " + testStatus);
        System.out.println("=================================================");

        scanner.close();
    }
}