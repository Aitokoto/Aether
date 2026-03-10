package net.aitokoto.aether.world.noise;

/**
 * Minecraft's ImprovedNoise (Improved Perlin Noise).
 * Matches the implementation used by legacy BlendedNoise.
 */
public final class ImprovedNoise {

    private static final int[][] GRADIENT = {
            {1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0},
            {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1},
            {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1},
            {1, 1, 0}, {0, -1, 1}, {-1, 1, 0}, {0, -1, -1}
    };

    private final byte[] p = new byte[256];
    public final double xo;
    public final double yo;
    public final double zo;

    public ImprovedNoise(LegacyRandom random) {
        this.xo = random.nextDouble() * 256.0;
        this.yo = random.nextDouble() * 256.0;
        this.zo = random.nextDouble() * 256.0;

        for (int i = 0; i < 256; i++) {
            p[i] = (byte) i;
        }
        for (int i = 0; i < 256; i++) {
            int randomInt = random.nextInt(256 - i);
            byte value = p[i];
            p[i] = p[i + randomInt];
            p[i + randomInt] = value;
        }
    }

    private int p(int idx) {
        return p[idx & 255] & 255;
    }

    private static double gradDot(int hash, double x, double y, double z) {
        int[] g = GRADIENT[hash & 15];
        return g[0] * x + g[1] * y + g[2] * z;
    }

    private static double smoothStep(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    private static double lerp(double delta, double a, double b) {
        return a + delta * (b - a);
    }

    private static double lerp2(double deltaY, double deltaZ, double x0y0, double x1y0, double x0y1, double x1y1) {
        return lerp(deltaZ, lerp(deltaY, x0y0, x1y0), lerp(deltaY, x0y1, x1y1));
    }

    private static double lerp3(
            double deltaX, double deltaY, double deltaZ,
            double x0y0z0, double x1y0z0, double x0y1z0, double x1y1z0,
            double x0y0z1, double x1y0z1, double x0y1z1, double x1y1z1
    ) {
        return lerp(deltaZ,
                lerp2(deltaX, deltaY, x0y0z0, x1y0z0, x0y1z0, x1y1z0),
                lerp2(deltaX, deltaY, x0y0z1, x1y0z1, x0y1z1, x1y1z1));
    }

    public double noise(double x, double y, double z) {
        return this.noise(x, y, z, 0.0, 0.0);
    }

    public double noise(double x, double y, double z, double yScale, double yMax) {
        double shiftedX = x + this.xo;
        double shiftedY = y + this.yo;
        double shiftedZ = z + this.zo;

        int floorX = floorInt(shiftedX);
        int floorY = floorInt(shiftedY);
        int floorZ = floorInt(shiftedZ);

        double deltaX = shiftedX - floorX;
        double deltaY = shiftedY - floorY;
        double deltaZ = shiftedZ - floorZ;

        double snappedY;
        if (yScale != 0.0) {
            double offsetY = (yMax >= 0.0 && yMax < deltaY) ? yMax : deltaY;
            snappedY = floorInt(offsetY / yScale + 1.0E-7F) * yScale;
        } else {
            snappedY = 0.0;
        }

        return this.sampleAndLerp(floorX, floorY, floorZ, deltaX, deltaY - snappedY, deltaZ, deltaY);
    }

    private double sampleAndLerp(
            int gridX, int gridY, int gridZ,
            double deltaX, double weirdDeltaY, double deltaZ, double deltaY
    ) {
        int x0 = this.p(gridX);
        int x1 = this.p(gridX + 1);
        int x0y0 = this.p(x0 + gridY);
        int x0y1 = this.p(x0 + gridY + 1);
        int x1y0 = this.p(x1 + gridY);
        int x1y1 = this.p(x1 + gridY + 1);

        double n000 = gradDot(this.p(x0y0 + gridZ), deltaX, weirdDeltaY, deltaZ);
        double n100 = gradDot(this.p(x1y0 + gridZ), deltaX - 1.0, weirdDeltaY, deltaZ);
        double n010 = gradDot(this.p(x0y1 + gridZ), deltaX, weirdDeltaY - 1.0, deltaZ);
        double n110 = gradDot(this.p(x1y1 + gridZ), deltaX - 1.0, weirdDeltaY - 1.0, deltaZ);
        double n001 = gradDot(this.p(x0y0 + gridZ + 1), deltaX, weirdDeltaY, deltaZ - 1.0);
        double n101 = gradDot(this.p(x1y0 + gridZ + 1), deltaX - 1.0, weirdDeltaY, deltaZ - 1.0);
        double n011 = gradDot(this.p(x0y1 + gridZ + 1), deltaX, weirdDeltaY - 1.0, deltaZ - 1.0);
        double n111 = gradDot(this.p(x1y1 + gridZ + 1), deltaX - 1.0, weirdDeltaY - 1.0, deltaZ - 1.0);

        double smoothX = smoothStep(deltaX);
        double smoothY = smoothStep(deltaY);
        double smoothZ = smoothStep(deltaZ);
        return lerp3(smoothX, smoothY, smoothZ, n000, n100, n010, n110, n001, n101, n011, n111);
    }

    private static int floorInt(double v) {
        int i = (int) v;
        return v < i ? i - 1 : i;
    }
}
