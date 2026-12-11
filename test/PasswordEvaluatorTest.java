public class PasswordEvaluatorTest {
    private static int failures = 0;

    public static void main(String[] args) {
        check("", PasswordEvaluator.Strength.EMPTY, 0);
        check("abc", PasswordEvaluator.Strength.WEAK, 0);
        // short passwords stay weak even with every character type
        check("Ab1!", PasswordEvaluator.Strength.WEAK, 3);
        check("abcdefgh", PasswordEvaluator.Strength.WEAK, 1);
        check("Abcdefgh", PasswordEvaluator.Strength.WEAK, 2);
        check("Abcdefg1", PasswordEvaluator.Strength.MEDIUM, 3);
        check("Abcdef1!", PasswordEvaluator.Strength.STRONG, 4);
        check("Abcdefghij1!", PasswordEvaluator.Strength.VERY_STRONG, 5);
        // one below each length limit: 7 is too short, 11 gets no bonus
        check("Abcde1!", PasswordEvaluator.Strength.WEAK, 3);
        check("Abcdefghi1!", PasswordEvaluator.Strength.STRONG, 4);
        // a space is not a special character
        check("Abcdefg 1", PasswordEvaluator.Strength.MEDIUM, 3);

        if (failures > 0) {
            System.out.println(failures + " test(s) failed");
            System.exit(1);
        }
        System.out.println("All tests passed");
    }

    private static void check(String password, PasswordEvaluator.Strength expected, int score) {
        PasswordEvaluator.Result result = PasswordEvaluator.evaluate(password.toCharArray());
        if (result.strength() != expected || result.score() != score) {
            failures++;
            System.out.println("FAIL \"" + password + "\": expected " + expected + "/" + score
                    + ", got " + result.strength() + "/" + result.score());
        }
    }
}
