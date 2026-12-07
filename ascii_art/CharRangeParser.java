package ascii_art;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for parsing character-set arguments for add and remove commands.
 * Supports single characters, "all", "space", and character ranges (including reversed).
 *
 * @author Yahel, Noa
 */
public class CharRangeParser {
    private static final int MIN_ASCII = 32;
    private static final int MAX_ASCII = 126;
    private static final String ALL_KEYWORD = "all";
    private static final String SPACE_KEYWORD = "space";
    private static final char SPACE_CHAR = ' ';
    private static final char RANGE_SEPARATOR = '-';
    private static final int SINGLE_CHAR_LENGTH = 1;
    private static final int RANGE_LENGTH = 3;
    private static final int END_OF_RANGE = 2;

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private CharRangeParser() {
        // Private constructor to prevent instantiation
    }
    /**
     * Parses the argument token into a list of valid ASCII characters (32..126).
     *
     * @param arg the first argument token after the command name.
     * @return a list of characters represented by the argument.
     * @throws IllegalArgumentException if the argument format or character range is invalid.
     */
    public static List<Character> parse(String arg) throws IllegalArgumentException {
        if (arg == null || arg.isEmpty()) {
            throw new IllegalArgumentException();
        }

        List<Character> chars = new ArrayList<>();

        if (arg.equals(ALL_KEYWORD)) {
            for (int c = MIN_ASCII; c <= MAX_ASCII; c++) {
                chars.add((char) c);
            }
            return chars;
        }

        if (arg.equals(SPACE_KEYWORD)) {
            chars.add(SPACE_CHAR);
            return chars;
        }

        if (arg.length() == SINGLE_CHAR_LENGTH) {
            char c = arg.charAt(0);
            validateAscii(c);
            chars.add(c);
            return chars;
        }

        if (arg.length() == RANGE_LENGTH && arg.charAt(1) == RANGE_SEPARATOR) {
            char start = arg.charAt(0);
            char end = arg.charAt(END_OF_RANGE);
            validateAscii(start);
            validateAscii(end);

            char low = (char) Math.min(start, end);
            char high = (char) Math.max(start, end);
            for (char c = low; c <= high; c++) {
                chars.add(c);
            }
            return chars;
        }

        throw new IllegalArgumentException();
    }

    private static void validateAscii(char c) {
        if (c < MIN_ASCII || c > MAX_ASCII) {
            throw new IllegalArgumentException();
        }
    }
}