/** Backend logic: scores a password. Has no UI code. */
public final class PasswordEvaluator {
    public static final int MIN_LENGTH = 8;
    public static final int LONG_LENGTH = 12;
    public static final int MAX_SCORE = 5;

    public enum Strength {
        EMPTY("Enter a password"),
        WEAK("Weak"),
        MEDIUM("Medium"),
        STRONG("Strong"),
        VERY_STRONG("Very Strong");

        private final String label;

        Strength(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public record Result(boolean hasMinLength, boolean hasUppercase, boolean hasNumber,
                         boolean hasSpecial, int score, Strength strength) {
    }

    private PasswordEvaluator() {
    }

    /** One point each for the four rules, plus one for 12 or more characters. */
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
        boolean minLength = password.length >= MIN_LENGTH;
        int score = point(minLength) + point(uppercase) + point(number) + point(special)
                + point(password.length >= LONG_LENGTH);
        return new Result(minLength, uppercase, number, special, score,
                rate(password.length, score));
    }

    private static int point(boolean met) {
        return met ? 1 : 0;
    }

    private static Strength rate(int length, int score) {
        if (length == 0) {
            return Strength.EMPTY;
        }
        if (length < MIN_LENGTH || score <= 2) {
            return Strength.WEAK;
        }
        if (score == 3) {
            return Strength.MEDIUM;
        }
        return score == 4 ? Strength.STRONG : Strength.VERY_STRONG;
    }
}
