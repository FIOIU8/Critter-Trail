package io.github.crittertrail;

/** Rules shared by the server and the read-only presentation of bond progress. */
public final class Bond {
    private static final int[] THRESHOLDS = {0, 15, 40, 75, 120};
    public static final int MAX_XP = THRESHOLDS[THRESHOLDS.length - 1];
    public static final int MAX_LEVEL = THRESHOLDS.length;
    public static final int TRUST_REQUIRED = 3;
    public static final int TREAT_INTERVAL = 20 * 45;
    public static final int PLAY_INTERVAL = 20 * 60;

    private Bond() {}

    public static int level(int xp) {
        int index = 0;
        while (index + 1 < THRESHOLDS.length && xp >= THRESHOLDS[index + 1]) index++;
        return index + 1;
    }

    public static int nextThreshold(int xp) {
        return THRESHOLDS[Math.min(level(xp), THRESHOLDS.length - 1)];
    }
}
