package tbricks.escrow.exceptions;

public class MissingAuthHeadersException extends RuntimeException {
    public MissingAuthHeadersException(String message) {
        super(message);
    }
}
