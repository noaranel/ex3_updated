package ascii_art;

import image_char_matching.SubImgCharMatcher;
import java.util.Set;

/**
 * Handles the "chars" shell command to print all active characters in ascending ASCII order.
 *
 * @author Yahel, Noa
 */
public class CharsCommand implements Command {
    private final SubImgCharMatcher matcher;

    /**
     * Constructs a CharsCommand bound to the given character matcher.
     *
     * @param matcher the active SubImgCharMatcher.
     */
    public CharsCommand(SubImgCharMatcher matcher) {
        this.matcher = matcher;
    }

    @Override
    public void execute(String[] args) {
        Set<Character> chars = matcher.getSortedChars();
        if (chars.isEmpty()) {
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (char c : chars) {
            sb.append(c).append(' ');
        }
        System.out.println(sb);
    }
}