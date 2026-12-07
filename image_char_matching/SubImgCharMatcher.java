package image_char_matching;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Matches sub-image brightness values to characters from an active character set.
 * Caches raw character brightnesses and lazily re-normalizes only when the
 * minimum or maximum raw brightness of the active set changes.
 *
 * @author Yahel, Noa
 */
public class SubImgCharMatcher {
    private static final double TOTAL_CHAR_PIXELS = 256.0;
    private static final double DEFAULT_NORMALIZED_BRIGHTNESS = 0.0;

    private final Map<Character, Double> rawBrightnessCache;
    private final TreeMap<Double, TreeSet<Character>> rawBrightnessMap;
    private final TreeMap<Double, TreeSet<Character>> normalizedBrightnessMap;
    private final TreeSet<Character> activeChars;

    private double minBrightness;
    private double maxBrightness;
    private boolean isNormalizedDirty;

    /**
     * Constructs a SubImgCharMatcher initialized with the given character set.
     *
     * @param charset the initial array of characters.
     */
    public SubImgCharMatcher(char[] charset) {
        this.rawBrightnessCache = new HashMap<>();
        this.rawBrightnessMap = new TreeMap<>();
        this.normalizedBrightnessMap = new TreeMap<>();
        this.activeChars = new TreeSet<>();
        this.isNormalizedDirty = true;

        for (char c : charset) {
            addChar(c);
        }
    }

    /**
     * Returns the character in the active set whose normalized brightness is
     * closest to the given brightness. Ties are broken by the lowest ASCII value.
     *
     * @param brightness the target sub-image brightness in [0, 1].
     * @return the best-matching character.
     */
    public char getCharByImageBrightness(double brightness) {
        if (activeChars.isEmpty()) {
            throw new IllegalStateException("Character set is empty.");
        }
        if (isNormalizedDirty) {
            rebuildNormalizedMap();
        }

        Double floorKey = normalizedBrightnessMap.floorKey(brightness);
        Double ceilKey = normalizedBrightnessMap.ceilingKey(brightness);

        if (floorKey == null) {
            return normalizedBrightnessMap.get(ceilKey).first();
        }
        if (ceilKey == null) {
            return normalizedBrightnessMap.get(floorKey).first();
        }

        double floorDiff = Math.abs(brightness - floorKey);
        double ceilDiff = Math.abs(ceilKey - brightness);

        if (floorDiff < ceilDiff) {
            return normalizedBrightnessMap.get(floorKey).first();
        }
        if (ceilDiff < floorDiff) {
            return normalizedBrightnessMap.get(ceilKey).first();
        }

        char floorChar = normalizedBrightnessMap.get(floorKey).first();
        char ceilChar = normalizedBrightnessMap.get(ceilKey).first();
        return (char) Math.min(floorChar, ceilChar);
    }

    /**
     * Adds a character to the active set. Does nothing if the character is already present.
     *
     * @param c the character to add.
     */
    public void addChar(char c) {
        if (!activeChars.add(c)) {
            return;
        }

        double rawBrightness = getOrComputeRawBrightness(c);
        boolean wasEmpty = rawBrightnessMap.isEmpty();

        rawBrightnessMap.computeIfAbsent(rawBrightness, k -> new TreeSet<>()).add(c);

        if (wasEmpty || rawBrightness < minBrightness || rawBrightness > maxBrightness) {
            minBrightness = rawBrightnessMap.firstKey();
            maxBrightness = rawBrightnessMap.lastKey();
            isNormalizedDirty = true;
        } else if (!isNormalizedDirty) {
            double normalized = normalize(rawBrightness);
            normalizedBrightnessMap.computeIfAbsent(normalized, k -> new TreeSet<>()).add(c);
        }
    }

    /**
     * Removes a character from the active set. Does nothing if the character is not present.
     * The character's raw brightness remains cached for future re-addition.
     *
     * @param c the character to remove.
     */
    public void removeChar(char c) {
        if (!activeChars.remove(c)) {
            return;
        }

        double rawBrightness = rawBrightnessCache.get(c);
        TreeSet<Character> rawBucket = rawBrightnessMap.get(rawBrightness);
        rawBucket.remove(c);
        if (rawBucket.isEmpty()) {
            rawBrightnessMap.remove(rawBrightness);
        }

        if (rawBrightnessMap.isEmpty()) {
            normalizedBrightnessMap.clear();
            isNormalizedDirty = true;
            return;
        }

        double newMin = rawBrightnessMap.firstKey();
        double newMax = rawBrightnessMap.lastKey();
        if (newMin != minBrightness || newMax != maxBrightness) {
            minBrightness = newMin;
            maxBrightness = newMax;
            isNormalizedDirty = true;
        } else if (!isNormalizedDirty) {
            double normalized = normalize(rawBrightness);
            TreeSet<Character> normBucket = normalizedBrightnessMap.get(normalized);
            if (normBucket != null) {
                normBucket.remove(c);
                if (normBucket.isEmpty()) {
                    normalizedBrightnessMap.remove(normalized);
                }
            }
        }
    }

    /**
     * Returns an unmodifiable view of the active characters sorted in ascending ASCII order.
     *
     * @return a sorted set of active characters.
     */
    public Set<Character> getSortedChars() {
        return Collections.unmodifiableSet(activeChars);
    }

    private double getOrComputeRawBrightness(char c) {
        Double cached = rawBrightnessCache.get(c);
        if (cached != null) {
            return cached;
        }

        boolean[][] matrix = CharConverter.convertToBoolArray(c);
        int trueCount = 0;
        for (boolean[] row : matrix) {
            for (boolean cell : row) {
                if (cell) {
                    trueCount++;
                }
            }
        }

        double raw = trueCount / TOTAL_CHAR_PIXELS;
        rawBrightnessCache.put(c, raw);
        return raw;
    }

    private void rebuildNormalizedMap() {
        normalizedBrightnessMap.clear();
        for (Map.Entry<Double, TreeSet<Character>> entry : rawBrightnessMap.entrySet()) {
            double normalized = normalize(entry.getKey());
            normalizedBrightnessMap
                    .computeIfAbsent(normalized, k -> new TreeSet<>())
                    .addAll(entry.getValue());
        }
        isNormalizedDirty = false;
    }

    private double normalize(double rawBrightness) {
        if (maxBrightness == minBrightness) {
            return DEFAULT_NORMALIZED_BRIGHTNESS;
        }
        return (rawBrightness - minBrightness) / (maxBrightness - minBrightness);
    }
}