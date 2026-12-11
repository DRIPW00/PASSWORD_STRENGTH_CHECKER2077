import java.security.SecureRandom;

/** Backend logic: creates random passwords that rate Preem. */
final class PasswordGenerator {
    static final int LENGTH = 16;

    // look-alike characters (I, l, 1, O, 0) are left out so the password is easy to read
    private static final String CHARACTERS =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%^&*?-_+=";
    // SecureRandom, because java.util.Random is predictable
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordGenerator() {
    }

    static char[] generate() {
        char[] password = new char[LENGTH];
        do {
            for (int i = 0; i < LENGTH; i++) {
                password[i] = CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length()));
            }
            // retry until every rule is met and no easy pattern appeared by chance
        } while (PasswordEvaluator.evaluate(password).score() < PasswordEvaluator.MAX_SCORE);
        return password;
    }
}
