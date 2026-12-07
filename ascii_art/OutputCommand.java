package ascii_art;

import ascii_output.ConsoleAsciiOutput;
import ascii_output.HtmlAsciiOutput;

/**
 * Handles the "output" shell command to switch between console and HTML output.
 *
 * @author Yahel, Noa
 */
public class OutputCommand implements Command {
    private static final String CONSOLE_ARG = "console";
    private static final String HTML_ARG = "html";
    private static final String HTML_FILENAME = "out.html";
    private static final String HTML_FONT = "Courier New";
    private static final String FORMAT_ERROR_MSG =
            "Did not change output method due to incorrect format.";
    private static final int VALID_ARG_LENGTH = 2;

    private final Shell shell;

    /**
     * Constructs an OutputCommand bound to the given shell.
     *
     * @param shell the shell managing the active output destination.
     */
    public OutputCommand(Shell shell) {
        this.shell = shell;
    }

    /**
     * Switches the shell's output destination to console or HTML.
     *
     * @param args the command tokens.
     * @throws ShellCommandException if the output format argument is missing or invalid.
     */
    @Override
    public void execute(String[] args) throws ShellCommandException {
        if (args.length < VALID_ARG_LENGTH) {
            throw new ShellCommandException(FORMAT_ERROR_MSG);
        }

        if (args[1].equals(CONSOLE_ARG)) {
            shell.setOutput(new ConsoleAsciiOutput());
        } else if (args[1].equals(HTML_ARG)) {
            shell.setOutput(new HtmlAsciiOutput(HTML_FILENAME, HTML_FONT));
        } else {
            throw new ShellCommandException(FORMAT_ERROR_MSG);
        }
    }
}