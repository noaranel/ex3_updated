package ascii_art;

import image_char_matching.SubImgCharMatcher;
import java.util.List;

/**
 * Handles the "remove" shell command to remove characters from the active matcher.
 *
 * @author Yahel, Noa
 */
public class RemoveCommand implements Command {
    private static final String ERROR_MSG = "Did not remove due to incorrect format.";
    private static final int VALID_ARG_LENGTH = 2;
    private final SubImgCharMatcher matcher;

    /**
     * Constructs a RemoveCommand bound to the given character matcher.
     *
     * @param matcher the active SubImgCharMatcher.
     */
    public RemoveCommand(SubImgCharMatcher matcher) {
        this.matcher = matcher;
    }

    @Override
    public void execute(String[] args) throws ShellCommandException {
        if (args.length < VALID_ARG_LENGTH) {
            throw new ShellCommandException(ERROR_MSG);
        }

        try {
            List<Character> charsToRemove = CharRangeParser.parse(args[1]);
            for (char c : charsToRemove) {
                matcher.removeChar(c);
            }
        } catch (IllegalArgumentException e) {
            throw new ShellCommandException(ERROR_MSG);
        }
    }
}