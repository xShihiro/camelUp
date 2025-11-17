package cameldown.camelup.server.game.domain;

import java.util.Random;

/**
 * Generator for random hex colors
 */
public class ColorGenerator {
    private static final Random random = new Random();

    /**
     * Creates a random hex color
     *
     * @return hex color as string
     */
    public static String randomHexColor() {
        return String.format("#%06x", random.nextInt(0xffffff + 1));
    }
}
