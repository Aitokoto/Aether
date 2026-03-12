package net.aitokoto.aether.world.generator;

public final class AetherGeneratorUtil {

    private AetherGeneratorUtil() {}

    public static long parseSeed(String preset) {
        if (preset != null && !preset.isBlank()) {
            for (var entry : preset.split("[,;]")) {
                var parts = entry.split("=", 2);
                if (parts.length == 2 && parts[0].trim().equalsIgnoreCase("seed")) {
                    try {
                        return Long.parseLong(parts[1].trim());
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        return 0L;
    }

    public static long mix64(long value) {
        long z = value;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
