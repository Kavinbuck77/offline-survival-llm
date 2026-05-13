public class EmergencyDetector {

    public static boolean isEmergency(String input) {

        input = input.toLowerCase();

        return input.contains("burn") ||
               input.contains("snake") ||
               input.contains("bite") ||
               input.contains("bleeding") ||
               input.contains("injury");
    }
}
