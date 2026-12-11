public class PasswordEvaluatorTest {
    private static int failures = 0;

    public static void main(String[] args) {
        check("", PasswordEvaluator.Strength.EMPTY, 0);
        check("abc", PasswordEvaluator.Strength.GONK, 0);
        // the rating is simply the number of ticked boxes, even for short passwords
        check("Ab1!", PasswordEvaluator.Strength.GOOD, 3);
        check("tmqzkpwh", PasswordEvaluator.Strength.GONK, 1);
        check("Tmqzkpwh", PasswordEvaluator.Strength.AVERAGE, 2);
        check("Tmqzkpw1", PasswordEvaluator.Strength.GOOD, 3);
        check("Tmqzkp1!", PasswordEvaluator.Strength.BETTER, 4);
        check("Tmqzkpwhrb1!", PasswordEvaluator.Strength.PREEM, 5);
        // one below each length limit: 7 misses the first box, 11 misses the second
        check("Tmqzk1!", PasswordEvaluator.Strength.GOOD, 3);
        check("Tmqzkpwhr1!", PasswordEvaluator.Strength.BETTER, 4);
        // a space is not a special character
        check("Tmqzkpw 1", PasswordEvaluator.Strength.GOOD, 3);

        // common passwords, also with symbols swapped in for letters
        flagged("Password123!");
        flagged("P@ssw0rd");
        flagged("Iloveyou1!");
        flagged("P4ssword!");
        flagged("P455w0rd!");
        flagged("India@123");
        flagged("1qaz2wsx");
        // repetition
        flagged("Aaaaaaaaaa1!");
        flagged("Ab1!Ab1!Ab1!");
        flagged("!!!!!!!!");
        // sequences and keyboard patterns, forwards and backwards
        flagged("Abcdef1!");
        flagged("Zx98765432!Q");
        flagged("Qwerty123!@#");
        flagged("Lkjhgf7!");

        // unpredictable passwords must not be flagged
        clean("Tmqzkp1!");
        clean("correct horse battery staple");
        // a common word or short run inside a long random password is fine
        clean("Xk29vLqAdmin#TzR7w");
        clean("Xk#9mQ!1234zRbT");

        // an emoji is one character, although Java stores it as two
        check("\uD83D\uDE00\uD83D\uDD25".repeat(3), PasswordEvaluator.Strength.GONK, 1);

        // generated passwords are always Preem, and never the same twice
        java.util.Set<String> generated = new java.util.HashSet<>();
        for (int i = 0; i < 500; i++) {
            String password = new String(PasswordGenerator.generate());
            check(password, PasswordEvaluator.Strength.PREEM, 5);
            generated.add(password);
        }
        if (generated.size() != 500) {
            fail("generator", "produced a duplicate");
        }

        crackTime("", "");
        crackTime("abc", "instantly");
        // common passwords are guessed first, however long they look
        crackTime("Password123!", "instantly");
        crackTime("tmqzkpwh", "about 10 seconds");
        crackTime("Tmqzkpwhrb1!", "about 856 thousand years");
        crackTime("Xk#9mQ!7zRbT".repeat(2) + "w", "over a billion years");

        if (failures > 0) {
            System.out.println(failures + " test(s) failed");
            System.exit(1);
        }
        System.out.println("All tests passed");
    }

    private static void check(String password, PasswordEvaluator.Strength expected, int score) {
        PasswordEvaluator.Result result = PasswordEvaluator.evaluate(password.toCharArray());
        if (result.strength() != expected || result.score() != score) {
            fail(password, "expected " + expected + "/" + score
                    + ", got " + result.strength() + "/" + result.score());
        }
    }

    /** A risky password is rated Gonk and comes with a reason. */
    private static void flagged(String password) {
        PasswordEvaluator.Result result = PasswordEvaluator.evaluate(password.toCharArray());
        if (result.warnings().isEmpty() || result.strength() != PasswordEvaluator.Strength.GONK) {
            fail(password, "should be flagged, got " + result.strength() + " " + result.warnings());
        }
    }

    private static void clean(String password) {
        PasswordEvaluator.Result result = PasswordEvaluator.evaluate(password.toCharArray());
        if (!result.warnings().isEmpty()) {
            fail(password, "should not be flagged, got " + result.warnings());
        }
    }

    private static void crackTime(String password, String expected) {
        String actual = CrackTime.estimate(password.toCharArray());
        if (!actual.equals(expected)) {
            fail(password, "crack time expected \"" + expected + "\", got \"" + actual + "\"");
        }
    }

    private static void fail(String password, String message) {
        failures++;
        System.out.println("FAIL \"" + password + "\": " + message);
    }
}
