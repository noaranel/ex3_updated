package ascii_art;

import image.ImageProcessor;
import image_char_matching.SubImgCharMatcher;

/**
 * Runs the ASCII art conversion algorithm for a given image processor,
 * character matcher, and resolution.
 *
 * @author Yahel, Noa
 */
public class AsciiArtAlgorithm {
    private final ImageProcessor imageProcessor;
    private final SubImgCharMatcher charMatcher;
    private final int resolution;

    /**
     * Constructs an AsciiArtAlgorithm instance for a single run.
     *
     * @param imageProcessor the processor holding the padded image and brightness cache.
     * @param charMatcher     the character matcher to use for matching.
     * @param resolution     the number of characters per row.
     */
    public AsciiArtAlgorithm(ImageProcessor imageProcessor, SubImgCharMatcher charMatcher, int resolution) {
        this.imageProcessor = imageProcessor;
        this.charMatcher = charMatcher;
        this.resolution = resolution;
    }

    /**
     * Executes the algorithm and returns the resulting 2D ASCII art array.
     *
     * @return a 2D char array representing the ASCII art.
     */
    public char[][] run() {
        double[][] brightnesses = imageProcessor.getSubImageBrightnesses(resolution);
        int rows = brightnesses.length;
        int cols = brightnesses[0].length;
        char[][] asciiArt = new char[rows][cols];

        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                asciiArt[y][x] = charMatcher.getCharByImageBrightness(brightnesses[y][x]);
            }
        }
        return asciiArt;
    }
}