package ua.oop.knight.exception;

public class KnightException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public KnightException(String message) {
        super(message);
    }

    public KnightException(String message, Throwable cause) {
        super(message, cause);
    }
}
