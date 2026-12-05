package ascii_art;

/**
 * Checked exception thrown when a shell command fails due to invalid format,
 * boundary violations, or invalid execution state.
 *
 * @author Yahel, Noa
 */
public class ShellCommandException extends Exception {
    /**
     * Constructs a ShellCommandException with the specified error message.
     *
     * @param message the exact error message to display to the user.
     */
    public ShellCommandException(String message) {
        super(message);
    }
}