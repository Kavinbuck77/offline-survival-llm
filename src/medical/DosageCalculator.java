package medical;

public class DosageCalculator {

    public static String calculateIbuprofen(double weightKg, int ageYears) {

        if (ageYears < 0 || weightKg <= 0) {
            return "Invalid input values.";
        }

        // Pediatric dosing: 10 mg/kg per dose
        double singleDose = weightKg * 10;

        // Maximum single dose cap (adult typical)
        if (singleDose > 400) {
            singleDose = 400;
        }

        // Max daily dose limits
        double maxDaily;

        if (ageYears < 12) {
            maxDaily = weightKg * 40; // 40 mg/kg/day pediatric limit
        } else {
            maxDaily = 1200; // OTC adult max
        }

        return "IBUPROFEN DOSAGE CALCULATION\n\n" +
                "Recommended single dose: " + Math.round(singleDose) + " mg\n" +
                "Maximum daily dose: " + Math.round(maxDaily) + " mg\n\n" +
                "⚠ Do NOT exceed maximum daily limit.\n" +
                "If severe pain or bleeding, seek medical help.";
    }
}