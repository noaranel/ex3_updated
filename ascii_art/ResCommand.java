package ascii_art;

import image.Image;

/**
 * Handles the "res" shell command for querying or updating the ASCII art resolution.
 *
 * @author Yahel, Noa
 */
public class ResCommand implements Command {
    private static final String UP_ARG = "up";
    private static final String DOWN_ARG = "down";
    private static final int SCALE_FACTOR = 2;
    private static final int MIN_ALLOWED_RES = 1;
    private static final String SET_MSG_PREFIX = "Resolution set to ";
    private static final String SET_MSG_SUFFIX = ".";
    private static final String BOUNDARY_ERROR_MSG =
            "Did not change resolution due to exceeding boundaries.";
    private static final String FORMAT_ERROR_MSG =
            "Did not change resolution due to incorrect format.";

    private final Shell shell;

    /**
     * Constructs a ResCommand bound to the given shell.
     *
     * @param shell the shell managing the current resolution and image processor.
     */
    public ResCommand(Shell shell) {
        this.shell = shell;
    }

    /**
     * Prints the current resolution if called with no arguments, or scales it
     * up/down by a factor of 2 within the padded image boundaries.
     *
     * @param args the command tokens.
     * @throws ShellCommandException if the format is invalid or boundaries are exceeded.
     */
    @Override
    public void execute(String[] args) throws ShellCommandException {
        if (args.length == 1) {
            System.out.println(SET_MSG_PREFIX + shell.getResolution() + SET_MSG_SUFFIX);
            return;
        }

        int currentRes = shell.getResolution();
        int newRes;

        if (args[1].equals(UP_ARG)) {
            newRes = currentRes * SCALE_FACTOR;
        } else if (args[1].equals(DOWN_ARG)) {
            newRes = currentRes / SCALE_FACTOR;
        } else {
            throw new ShellCommandException(FORMAT_ERROR_MSG);
        }

        Image padded = shell.getImageProcessor().getPaddedImage();
        int minRes = Math.max(MIN_ALLOWED_RES, padded.getWidth() / padded.getHeight());
        int maxRes = padded.getWidth();

        if (newRes < minRes || newRes > maxRes) {
            throw new ShellCommandException(BOUNDARY_ERROR_MSG);
        }

        shell.setResolution(newRes);
        System.out.println(SET_MSG_PREFIX + newRes + SET_MSG_SUFFIX);
    }
}