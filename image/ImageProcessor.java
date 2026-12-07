package image;

import java.awt.Color;

/**
 * Handles image preprocessing (power-of-two padding, sub-image splitting,
 * and brightness calculation) and caches sub-image brightnesses for the
 * most recently requested resolution.
 *
 * @author Yahel, Noa
 */
public class ImageProcessor {
    private static final double RED_WEIGHT = 0.2126;
    private static final double GREEN_WEIGHT = 0.7152;
    private static final double BLUE_WEIGHT = 0.0722;
    private static final double MAX_RGB = 255.0;
    private static final int UNINITIALIZED_RESOLUTION = -1;
    private static final int POWER_OF_TWO_BASE = 2;

    private final Image paddedImage;
    private int lastResolution;
    private double[][] cachedBrightnesses;

    /**
     * Constructs an ImageProcessor for the given image and pads it to
     * power-of-two dimensions.
     *
     * @param image the original image to process.
     */
    public ImageProcessor(Image image) {
        this.paddedImage = padImage(image);
        this.lastResolution = UNINITIALIZED_RESOLUTION;
        this.cachedBrightnesses = null;
    }

    /**
     * Returns a 2D array of sub-image brightness values for the given resolution.
     * Reuses the cached result if the resolution matches the previous call.
     *
     * @param resolution the number of sub-images per row.
     * @return a 2D array of normalized brightness values in [0, 1].
     */
    public double[][] getSubImageBrightnesses(int resolution) {
        if (resolution == lastResolution && cachedBrightnesses != null) {
            return cachedBrightnesses;
        }

        int subImageSize = paddedImage.getWidth() / resolution;
        int rows = paddedImage.getHeight() / subImageSize;
        int cols = resolution;

        Image[][] subImages = splitImage(paddedImage, subImageSize, rows, cols);
        double[][] brightnesses = new double[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                brightnesses[r][c] = calculateBrightness(subImages[r][c]);
            }
        }

        this.lastResolution = resolution;
        this.cachedBrightnesses = brightnesses;
        return brightnesses;
    }

    /**
     * Returns the padded version of the image.
     *
     * @return the padded Image.
     */
    public Image getPaddedImage() {
        return paddedImage;
    }

    /**
     * Pads the given image with white pixels so its dimensions are powers of two.
     *
     * @param image the original image.
     * @return a new padded Image, or the original if already a power of two.
     */
    private static Image padImage(Image image) {
        int origWidth = image.getWidth();
        int origHeight = image.getHeight();
        int newWidth = nextPowerOfTwo(origWidth);
        int newHeight = nextPowerOfTwo(origHeight);

        if (origWidth == newWidth && origHeight == newHeight) {
            return image;
        }

        Color[][] paddedPixels = new Color[newHeight][newWidth];
        int padTop = (newHeight - origHeight) / POWER_OF_TWO_BASE;
        int padLeft = (newWidth - origWidth) / POWER_OF_TWO_BASE;

        for (int y = 0; y < newHeight; y++) {
            for (int x = 0; x < newWidth; x++) {
                boolean insideOriginal =
                        y >= padTop && y < padTop + origHeight &&
                                x >= padLeft && x < padLeft + origWidth;

                if (insideOriginal) {
                    paddedPixels[y][x] = image.getPixel(y - padTop, x - padLeft);
                } else {
                    paddedPixels[y][x] = Color.WHITE;
                }
            }
        }

        return new Image(paddedPixels, newWidth, newHeight);
    }

    /**
     * Splits a padded image into a grid of square sub-images.
     *
     * @param paddedImage  the power-of-two padded image.
     * @param subImageSize the width and height of each sub-image in pixels.
     * @param rows         the number of sub-image rows.
     * @param cols         the number of sub-image columns.
     * @return a 2D array of sub-images.
     */
    private static Image[][] splitImage(Image paddedImage, int subImageSize, int rows, int cols) {
        Image[][] subImages = new Image[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Color[][] subPixels = new Color[subImageSize][subImageSize];
                int startY = r * subImageSize;
                int startX = c * subImageSize;

                for (int y = 0; y < subImageSize; y++) {
                    for (int x = 0; x < subImageSize; x++) {
                        subPixels[y][x] = paddedImage.getPixel(startY + y, startX + x);
                    }
                }
                subImages[r][c] = new Image(subPixels, subImageSize, subImageSize);
            }
        }

        return subImages;
    }

    /**
     * Calculates the normalized average grayscale brightness of a sub-image.
     *
     * @param subImage the sub-image to evaluate.
     * @return the normalized brightness value in [0, 1].
     */
    private static double calculateBrightness(Image subImage) {
        int width = subImage.getWidth();
        int height = subImage.getHeight();
        double totalGrey = 0.0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color pixel = subImage.getPixel(y, x);
                totalGrey += pixel.getRed() * RED_WEIGHT
                        + pixel.getGreen() * GREEN_WEIGHT
                        + pixel.getBlue() * BLUE_WEIGHT;
            }
        }

        return totalGrey / (width * height * MAX_RGB);
    }

    /**
     * Finds the smallest power of two greater than or equal to n.
     *
     * @param n a positive integer.
     * @return the smallest power of two >= n.
     */
    private static int nextPowerOfTwo(int n) {
        int power = 1;
        while (power < n) {
            power *= POWER_OF_TWO_BASE;
        }
        return power;
    }
}