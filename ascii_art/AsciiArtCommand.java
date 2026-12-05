package ascii_art;

/**
 * Handles the "asciiArt" shell command to generate and output the ASCII art.
 *
 * @author Yahel, Noa
 */
public class AsciiArtCommand implements Command {
    private static final int MIN_CHARSET_SIZE = 2;
    private static final String CHARSET_TOO_SMALL_MSG =
            "Did not execute. Charset is too small.";

    private final Shell shell;

    /**
     * Constructs an AsciiArtCommand bound to the given shell.
     *
     * @param shell the shell holding the image processor, matcher, resolution, and output.
     */
    public AsciiArtCommand(Shell shell) {
        this.shell = shell;
    }

    /**
     * Validates the charset size, runs the ASCII art algorithm, and sends the result
     * to the active output destination.
     *
     * @param args the command tokens.
     * @throws ShellCommandException if fewer than 2 characters are in the active charset.
     */
    @Override
    public void execute(String[] args) throws ShellCommandException {
        if (shell.getCharMatcher().getSortedChars().size() < MIN_CHARSET_SIZE) {
            throw new ShellCommandException(CHARSET_TOO_SMALL_MSG);
        }

        AsciiArtAlgorithm algorithm = new AsciiArtAlgorithm(
                shell.getImageProcessor(),
                shell.getCharMatcher(),
                shell.getResolution()
        );
        char[][] result = algorithm.run();
        shell.getOutput().out(result);
    }
}