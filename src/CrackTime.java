/** Backend logic: rough estimate of how long guessing a password would take. */
final class CrackTime {
    // assumes a fast attacker trying 10 billion passwords every second
    private static final double GUESSES_PER_SECOND = 1e10;
    private static final double MINUTE = 60;
    private static final double HOUR = 60 * MINUTE;
    private static final double DAY = 24 * HOUR;
    private static final double YEAR = 365 * DAY;

    private CrackTime() {
    }

    /** Returns text such as "about 3 days", or an empty string for no password. */
    static String estimate(char[] password) {
        if (password.length == 0) {
            return "";
        }
        // common and patterned passwords are tried first, so length does not help
        if (!PasswordPatterns.findProblems(password).isEmpty()) {
            return "instantly";
        }
        // on average the attacker finds it halfway through all combinations
        double seconds = Math.pow(poolSize(password), PasswordEvaluator.length(password)) / 2 / GUESSES_PER_SECOND;
        return describe(seconds);
    }

    /** How many different characters an attacker has to try at each position. */
    private static int poolSize(char[] password) {
        boolean lower = false;
        boolean upper = false;
        boolean digit = false;
        boolean other = false;
        for (char c : password) {
            if (Character.isLowerCase(c)) {
                lower = true;
            } else if (Character.isUpperCase(c)) {
                upper = true;
            } else if (Character.isDigit(c)) {
                digit = true;
            } else {
                other = true;
            }
        }
        return (lower ? 26 : 0) + (upper ? 26 : 0) + (digit ? 10 : 0) + (other ? 33 : 0);
    }

    private static String describe(double seconds) {
        if (seconds < 1) {
            return "instantly";
        }
        if (seconds < MINUTE) {
            return about(seconds, "second");
        }
        if (seconds < HOUR) {
            return about(seconds / MINUTE, "minute");
        }
        if (seconds < DAY) {
            return about(seconds / HOUR, "hour");
        }
        if (seconds < YEAR) {
            return about(seconds / DAY, "day");
        }
        double years = seconds / YEAR;
        if (years < 1e3) {
            return about(years, "year");
        }
        if (years < 1e6) {
            return "about " + (long) (years / 1e3) + " thousand years";
        }
        if (years < 1e9) {
            return "about " + (long) (years / 1e6) + " million years";
        }
        return "over a billion years";
    }

    private static String about(double amount, String unit) {
        long whole = (long) amount;
        return "about " + whole + " " + unit + (whole == 1 ? "" : "s");
    }
}
