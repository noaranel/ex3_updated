package ascii_art;

/**
 * Represents an executable command in the ASCII art shell.
 *
 * @author Yahel, Noa
 */
public interface Command {
    /**
     * Executes the command with the given tokenized user input.
     *
     * @param args the command tokens, where args[0] is the command name.
     * @throws ShellCommandException if the command fails due to invalid format or state.
     */
    void execute(String[] args) throws ShellCommandException;
}