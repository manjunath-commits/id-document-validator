package mrz;

/** Thrown when the text is not in a format that can be read at all. */
public class MrzException extends RuntimeException {

    public MrzException(String message) {
        super(message);
    }
}
