package ascii_art;

import image_char_matching.SubImgCharMatcher;
import java.util.List;

/**
 * Handles the "add" shell command to add characters to the active matcher.
 *
 * @author Yahel, Noa
 */
public class AddCommand implements Command {
    private static final String ERROR_MSG = "Did not add due to incorrect format.";

    private final SubImgCharMatcher matcher;

    /**
     * Constructs an AddCommand bound to the given character matcher.
     *
     * @param matcher the active SubImgCharMatcher.
     */
    public AddCommand(SubImgCharMatcher matcher) {
        this.matcher = matcher;
    }

    @Override
    public void execute(String[] args) throws ShellCommandException {
        if (args.length < 2) {
            throw new ShellCommandException(ERROR_MSG);
        }

        try {
            List<Character> charsToAdd = CharRangeParser.parse(args[1]);
            for (char c : charsToAdd) {
                matcher.addChar(c);
            }
        } catch (IllegalArgumentException e) {
            throw new ShellCommandException(ERROR_MSG);
        }
    }
}