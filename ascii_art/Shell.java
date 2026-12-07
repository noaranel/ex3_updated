package ascii_art;

import ascii_output.AsciiOutput;
import ascii_output.ConsoleAsciiOutput;
import image.Image;
import image.ImageProcessor;
import image_char_matching.SubImgCharMatcher;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Interactive command-line shell for configuring and running the ASCII art algorithm.
 * Manages shared session state and dispatches user commands via a command map
 * to adhere to the Open-Closed Principle.
 *
 * @author Yahel, Noa
 */
public class Shell {
    private static final char[] DEFAULT_CHARSET = {
            '0', '1', '2', '3', '4', '5', '6', '7', '8', '9'
    };
    private static final int DEFAULT_RESOLUTION = 2;
    private static final String PROMPT = ">>> ";
    private static final String INVALID_COMMAND_MSG = "Did not execute due to incorrect command.";
    private static final String TOKEN_DELIMITER = "\\s+";

    private static final String CMD_ADD = "add";
    private static final String CMD_REMOVE = "remove";
    private static final String CMD_CHARS = "chars";
    private static final String CMD_RES = "res";
    private static final String CMD_OUTPUT = "output";
    private static final String CMD_ASCII_ART = "asciiArt";
    private static final String CMD_EXIT = "exit";

    private ImageProcessor imageProcessor;
    private final SubImgCharMatcher charMatcher;
    private int resolution;
    private AsciiOutput output;
    private boolean isRunning;
    private final Map<String,Command> commands;

    /**
     * Constructs a new Shell with default settings (digits 0-9, resolution 2,
     * console output) and registers all supported commands.
     */
    public Shell() {
        this.charMatcher = new SubImgCharMatcher(DEFAULT_CHARSET);
        this.resolution = DEFAULT_RESOLUTION;
        this.output = new ConsoleAsciiOutput();
        this.isRunning = true;
        this.commands = new HashMap<>();
        registerCommands();
    }

    /**
     * Loads the given image and starts the interactive command loop.
     * Exits immediately if the image cannot be loaded.
     *
     * @param imageName the path to the image file.
     */
    public void run(String imageName) {
        try {
            Image image = new Image(imageName);
            this.imageProcessor = new ImageProcessor(image);
        } catch (IOException e) {
            return;
        }

        while (isRunning) {
            System.out.print(PROMPT);
            String input = KeyboardInput.readLine();
            String[] tokens = input.trim().split(TOKEN_DELIMITER);
            try {
                Command command = commands.get(tokens[0]);
                if (command == null) {
                    throw new ShellCommandException(INVALID_COMMAND_MSG);
                }
                command.execute(tokens);
            } catch (ShellCommandException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Registers all shell commands in the command map.
     */
    private void registerCommands() {
        commands.put(CMD_ADD, new AddCommand(charMatcher));
        commands.put(CMD_REMOVE, new RemoveCommand(charMatcher));
        commands.put(CMD_CHARS, new CharsCommand(charMatcher));
        commands.put(CMD_RES, new ResCommand(this));
        commands.put(CMD_OUTPUT, new OutputCommand(this));
        commands.put(CMD_ASCII_ART, new AsciiArtCommand(this));
        commands.put(CMD_EXIT, new ExitCommand(this));
    }

    // --- Package-private accessors for Command implementations ---

    ImageProcessor getImageProcessor() {
        return imageProcessor;
    }

    SubImgCharMatcher getCharMatcher() {
        return charMatcher;
    }

    int getResolution() {
        return resolution;
    }

    void setResolution(int resolution) {
        this.resolution = resolution;
    }

    AsciiOutput getOutput() {
        return output;
    }

    void setOutput(AsciiOutput output) {
        this.output = output;
    }

    void stopRunning() {
        this.isRunning = false;
    }

    /**
     * Entry point for the ASCII art shell application.
     *
     * @param args command-line arguments where args[0] is the image file path.
     */
    public static void main(String[] args) {
        if (args.length < 1) {
            return;
        }
        Shell shell = new Shell();
        shell.run(args[0]);
    }
}