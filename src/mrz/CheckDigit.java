package mrz;

/** Calculates the check digits printed in a machine-readable zone (MRZ). */
public final class CheckDigit {

    private static final int[] WEIGHTS = {7, 3, 1};

    private CheckDigit() {
    }

    /** Multiply each character by 7, 3, 1 (repeating), add them up, then take the remainder by 10. */
    public static int calculate(String text) {
        int sum = 0;
        for (int i = 0; i < text.length(); i++) {
            sum += valueOf(text.charAt(i)) * WEIGHTS[i % WEIGHTS.length];
        }
        return sum % 10;
    }

    public static boolean matches(String text, char expected) {
        // An empty optional field may use the filler '<' instead of 0.
        int digit = expected == '<' ? 0 : expected - '0';
        return digit == calculate(text);
    }

    /** 0-9 keep their value, A-Z become 10-35, and the filler '<' is 0. */
    private static int valueOf(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'A' && c <= 'Z') {
            return c - 'A' + 10;
        }
        if (c == '<') {
            return 0;
        }
        throw new IllegalArgumentException("Invalid MRZ character: " + c);
    }
}
