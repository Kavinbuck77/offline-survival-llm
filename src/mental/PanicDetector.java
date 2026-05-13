package mental;

public class PanicDetector {

    public enum PanicLevel {
        CALM,
        STRESSED,
        PANIC,
        EXTREME
    }

    public static PanicLevel detectLevel(String input) {

        if (input == null || input.isEmpty())
            return PanicLevel.CALM;

        String q = input.toLowerCase();

        int score = 0;

        // Strong panic phrases
        if (q.contains("help")) score += 2;
        if (q.contains("please help")) score += 3;
        if (q.contains("i am going to die")) score += 4;
        if (q.contains("i can't breathe")) score += 4;
        if (q.contains("what do i do")) score += 2;
        if (q.contains("i'm scared") || q.contains("im scared")) score += 2;
        if (q.contains("i'm lost") || q.contains("im lost")) score += 2;
        if (q.contains("i'm trapped") || q.contains("im trapped")) score += 3;

        // Repeated punctuation
        if (input.contains("!!!")) score += 2;

        // ALL CAPS detection
        if (input.equals(input.toUpperCase()) && input.length() > 8)
            score += 3;

        // Multi-line short burst
        if (input.split("\n").length > 2)
            score += 2;

        if (score >= 8)
            return PanicLevel.EXTREME;

        if (score >= 5)
            return PanicLevel.PANIC;

        if (score >= 2)
            return PanicLevel.STRESSED;

        return PanicLevel.CALM;
    }

    public static String buildResponse(PanicLevel level) {

        switch (level) {

            case STRESSED:
                return "🧠 STRESS DETECTED\n\n" +
                       "Slow down.\n" +
                       "Take one deep breath.\n" +
                       "Focus on one action at a time.";

            case PANIC:
                return "🧠 PANIC DETECTED\n\n" +
                       "STOP.\n" +
                       "Do not move.\n\n" +
                       "Breathe with me:\n" +
                       "Inhale 4 seconds\n" +
                       "Hold 4 seconds\n" +
                       "Exhale 6 seconds\n" +
                       "Repeat 3 times.\n\n" +
                       "You are still in control.";

            case EXTREME:
                return "🚨 EXTREME PANIC DETECTED\n\n" +
                       "FREEZE.\n" +
                       "Do not act yet.\n\n" +
                       "Breathing protocol:\n" +
                       "Inhale 4\n" +
                       "Hold 4\n" +
                       "Exhale 6\n" +
                       "Repeat 5 times.\n\n" +
                       "When stable, describe surroundings calmly.";

            default:
                return null;
        }
    }
}