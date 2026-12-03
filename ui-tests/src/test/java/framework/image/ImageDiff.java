package framework.image;

import java.awt.image.BufferedImage;

public final class ImageDiff {

    private static final int CHANNEL_TOLERANCE = 24;

    private ImageDiff() {
    }

    public static int changedPixels(BufferedImage before, BufferedImage after) {
        return changedPixels(before, after, Area.FULL);
    }

    public static int changedPixels(BufferedImage before, BufferedImage after, Area area) {
        if (before.getWidth() != after.getWidth() || before.getHeight() != after.getHeight()) {
            throw new IllegalArgumentException("Images differ in size: " + before.getWidth() + "x" + before.getHeight()
                    + " vs " + after.getWidth() + "x" + after.getHeight());
        }
        int fromX = (int) (before.getWidth() * area.left());
        int toX = (int) (before.getWidth() * area.right());
        int fromY = (int) (before.getHeight() * area.top());
        int toY = (int) (before.getHeight() * area.bottom());
        int changed = 0;
        for (int x = fromX; x < toX; x++) {
            for (int y = fromY; y < toY; y++) {
                if (differs(before.getRGB(x, y), after.getRGB(x, y))) {
                    changed++;
                }
            }
        }
        return changed;
    }

    public static double changedRatio(BufferedImage before, BufferedImage after) {
        return changedRatio(before, after, Area.FULL);
    }

    public static double changedRatio(BufferedImage before, BufferedImage after, Area area) {
        double pixels = (before.getWidth() * area.width()) * (before.getHeight() * area.height());
        return changedPixels(before, after, area) / pixels;
    }

    private static boolean differs(int a, int b) {
        for (int shift : new int[]{16, 8, 0}) {
            if (Math.abs(((a >> shift) & 0xFF) - ((b >> shift) & 0xFF)) > CHANNEL_TOLERANCE) {
                return true;
            }
        }
        return false;
    }

    public record Area(double left, double top, double right, double bottom) {

        public static final Area FULL = new Area(0.0, 0.0, 1.0, 1.0);
        public static final Area ROOM = new Area(0.2, 0.2, 0.8, 0.8);

        public double width() {
            return right - left;
        }

        public double height() {
            return bottom - top;
        }
    }
}
