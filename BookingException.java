package railway;

/** Checked exception for any business-rule or database failure in booking/cancellation. */
public class BookingException extends Exception {
    public BookingException(String message) { super(message); }
    public BookingException(String message, Throwable cause) { super(message, cause); }
}
