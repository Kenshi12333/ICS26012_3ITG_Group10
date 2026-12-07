package ics26012.group10.input;

/**
 * Thrown when the user typed something invalid. The message is shown to the
 * user exactly as written, so it must say what is wrong and how to fix it.
 *
 * Owner: Faith (Testing Lead)
 */
public class ValidationException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
