import java.util.List;

/** Backend logic: scores a password. Has no UI code. */
public final class PasswordEvaluator {
    public static final int MIN_LENGTH = 8;
    public static final int LONG_LENGTH = 12;
    public static final int MAX_SCORE = 5;

    public enum Strength {
        EMPTY("Enter a password"),
        GONK("Gonk"),
        AVERAGE("Avg"),
        GOOD("Good"),
        BETTER("Better"),
        PREEM("Preem");

        private final String label;

        Strength(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public record Result(boolean hasMinLength, boolean hasLongLength, boolean hasUppercase,
                         boolean hasNumber, boolean hasSpecial, int score, Strength strength,
                         List<String> warnings) {
    }

    private PasswordEvaluator() {
    }

    /**
     * One point for each of the five checkboxes on screen.
     * A password that is easy to guess can score no more than 1.
     */
    public static Result evaluate(char[] password) {
        boolean uppercase = false;
        boolean number = false;
        boolean special = false;
        for (char c : password) {
            if (Character.isUpperCase(c)) {
                uppercase = true;
            } else if (Character.isDigit(c)) {
                number = true;
            } else if (!Character.isLetterOrDigit(c) && !Character.isWhitespace(c)) {
                special = true;
            }
        }
        int length = length(password);
        boolean minLength = length >= MIN_LENGTH;
        boolean longLength = length >= LONG_LENGTH;
        int score = point(minLength) + point(longLength) + point(uppercase) + point(number)
                + point(special);
        List<String> warnings = PasswordPatterns.findProblems(password);
        if (!warnings.isEmpty()) {
            score = Math.min(score, 1);
        }
        return new Result(minLength, longLength, uppercase, number, special, score,
                rate(length, score), warnings);
    }

    /** Characters as a person counts them: an emoji is one, not two. */
    static int length(char[] password) {
        return Character.codePointCount(password, 0, password.length);
    }

    private static int point(boolean met) {
        return met ? 1 : 0;
    }

    /** Each point moves the rating up one step. */
    private static Strength rate(int length, int score) {
        if (length == 0) {
            return Strength.EMPTY;
        }
        return switch (score) {
            case 0, 1 -> Strength.GONK;
            case 2 -> Strength.AVERAGE;
            case 3 -> Strength.GOOD;
            case 4 -> Strength.BETTER;
            default -> Strength.PREEM;
        };
    }
}
