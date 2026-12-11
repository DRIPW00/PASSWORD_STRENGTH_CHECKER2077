import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Backend logic: finds passwords that are easy to guess even if they pass the rules. */
final class PasswordPatterns {
    static final String COMMON = "This is a commonly used password";
    static final String REPETITIVE = "Too many repeated characters";
    static final String SEQUENCE = "Easy pattern like abcd, 1234 or qwerty";

    private static final List<String> COMMON_WORDS = List.of(
            "password", "qwerty", "123456", "111111", "123123", "abc123", "letmein",
            "welcome", "admin", "iloveyou", "monkey", "dragon", "football", "cricket",
            "sunshine", "princess", "superman", "trustno1", "india123", "master", "1qaz2wsx");
    private static final List<String> KEYBOARD_ROWS =
            List.of("1234567890", "qwertyuiop", "asdfghjkl", "zxcvbnm");
    private static final int RUN = 4;

    private PasswordPatterns() {
    }

    /** Returns the reasons a password is risky. An empty list means none were found. */
    static List<String> findProblems(char[] password) {
        String text = new String(password).toLowerCase(Locale.ROOT);
        List<String> problems = new ArrayList<>();
        if (isCommon(text)) {
            problems.add(COMMON);
        }
        if (isRepetitive(text)) {
            problems.add(REPETITIVE);
        }
        if (isMostlySequence(text)) {
            problems.add(SEQUENCE);
        }
        return List.copyOf(problems);
    }

    /** True when a common word makes up at least half of the password. */
    private static boolean isCommon(String text) {
        String plain = undoSymbolSwaps(text);
        // catches symbols slipped into the middle, such as india@123
        String bare = text.replaceAll("[^a-z0-9]", "");
        return COMMON_WORDS.stream().anyMatch(word -> word.length() * 2 >= text.length()
                && (text.contains(word) || plain.contains(word) || bare.contains(word)));
    }

    /** Turns tricks like p@ssw0rd back into password. */
    private static String undoSymbolSwaps(String text) {
        return text.replace('@', 'a').replace('4', 'a').replace('0', 'o').replace('$', 's')
                .replace('1', 'i').replace('!', 'i').replace('3', 'e').replace('5', 's');
    }

    /** Same character 4 times in a row, or the whole password is one chunk repeated. */
    private static boolean isRepetitive(String text) {
        int streak = 1;
        for (int i = 1; i < text.length(); i++) {
            streak = text.charAt(i) == text.charAt(i - 1) ? streak + 1 : 1;
            if (streak >= RUN) {
                return true;
            }
        }
        for (int size = 1; size <= text.length() / 2; size++) {
            // a string that equals itself shifted by "size" repeats every "size" characters
            if (text.length() >= RUN && text.length() % size == 0
                    && text.substring(size).equals(text.substring(0, text.length() - size))) {
                return true;
            }
        }
        return false;
    }

    /** True when at least half the characters belong to a sequence or keyboard run. */
    private static boolean isMostlySequence(String text) {
        boolean[] covered = new boolean[text.length()];
        for (int start = 0; start + RUN <= text.length(); start++) {
            String part = text.substring(start, start + RUN);
            if (isCounting(part) || isKeyboardRun(part)) {
                Arrays.fill(covered, start, start + RUN, true);
            }
        }
        int count = 0;
        for (boolean c : covered) {
            count += c ? 1 : 0;
        }
        return count > 0 && count * 2 >= text.length();
    }

    /** Letters or digits that go up or down one step at a time: abcd, 9876. */
    private static boolean isCounting(String part) {
        int step = part.charAt(1) - part.charAt(0);
        if (Math.abs(step) != 1) {
            return false;
        }
        for (int i = 0; i < part.length(); i++) {
            if (!Character.isLetterOrDigit(part.charAt(i))
                    || (i > 0 && part.charAt(i) - part.charAt(i - 1) != step)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isKeyboardRun(String part) {
        String reversed = new StringBuilder(part).reverse().toString();
        return KEYBOARD_ROWS.stream()
                .anyMatch(row -> row.contains(part) || row.contains(reversed));
    }
}
