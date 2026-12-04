package com.juaracoding;

public class DataDrivenLoginEngine {

    public static void main(String[] args) {
        // Dataset uji: {Username, Password, ExpectedStatusCode, ExpectedMessage}
        String[][] loginMatrix = {
                { "sdet.lead@bank.com", "Secret@2026", "200", "LOGIN_SUCCESS" },
                { "sdet.lead@bank.com", "WrongPassword", "401", "INVALID_CREDENTIALS" },
                { "", "Secret@2026", "400", "USERNAME_REQUIRED" },
                { "sdet.lead@bank.com", "", "400", "PASSWORD_REQUIRED" },
                { "blocked.user@bank.com", "Secret@2026", "403", "ACCOUNT_LOCKED" },
                { "sdet.lead@bank.con", "Secret@2026", "200", "LOGIN_SUCCESS" },
                { "sdet.lead@bank.com", "secret@2026", "200", "LOGIN_SUCCESS" },
                { "sdet.lead@bank.com", " Secret@2026 ", "401", "INVALID_CREDENTIALS" }
        };

        int totalCases = loginMatrix.length;
        int passCount = 0;
        int failCount = 0;

        System.out.println("=============================================================================");
        System.out.println("        JUARACODING DATA-DRIVEN AUTHENTICATION TEST ENGINE                   ");
        System.out.println("=============================================================================");
        System.out.printf("%-6s | %-22s | %-12s | %-6s | %-6s | %-6s%n",
                "No", "Username", "Password", "Exp", "Act", "Status");
        System.out.println("-----------------------------------------------------------------------------");

        for (int i = 0; i < loginMatrix.length; i++) {
            String username = loginMatrix[i][0];
            String password = loginMatrix[i][1];
            String expectedStatus = loginMatrix[i][2];

            // Simulasi logika backend (mocking)
            String actualStatus;
            if (username.isEmpty()) {
                actualStatus = "400";
            } else if (password.isEmpty()) {
                actualStatus = "400";
            } else if (username.equals("blocked.user@bank.com")) {
                actualStatus = "403";
            } else if (username.equals("sdet.lead@bank.com") && password.equals("Secret@2026")) {
                actualStatus = "200";
            } else {
                actualStatus = "401";
            }

            // Validasi assertion: aktual vs ekspektasi
            boolean isPass = actualStatus.equals(expectedStatus);
            String testResult = isPass ? "PASS" : "FAIL";

            if (isPass) {
                passCount++;
            } else {
                failCount++;
            }

            // Password tidak ditampilkan di laporan
            String maskedPass = password.isEmpty() ? "<EMPTY>" : "********";
            String displayUser = username.isEmpty() ? "<EMPTY>" : username;

            System.out.printf("%-6s | %-22s | %-12s | %-6s | %-6s | %-6s%n",
                    String.format("TC-%02d", i + 1), displayUser, maskedPass, expectedStatus, actualStatus, testResult);
        }

        System.out.println("=============================================================================");
        System.out.println("RINGKASAN EKSEKUSI PENGUJIAN:");
        System.out.println("Total Test Executed : " + totalCases);
        System.out.println("Passed Cases        : " + passCount + " (" + ((passCount * 100) / totalCases) + "%)");
        System.out.println("Failed Cases        : " + failCount);
        System.out.println(
                "Final Suite Status  : " + (failCount == 0 ? "PASSED (READY TO RELEASE)" : "FAILED (BLOCKED)"));
        System.out.println("=============================================================================");
    }
}