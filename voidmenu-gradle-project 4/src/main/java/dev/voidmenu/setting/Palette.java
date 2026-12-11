package dev.voidmenu.setting;

/** Colors a swatch cycles through when clicked. */
public final class Palette {
    public static final int[] COLORS = {
        0xA66CFF, 0xD06BFF, 0xFF5FD2, 0xFF4F4F, 0xFF8C3A, 0xFFB300,
        0xFFE135, 0xB6FF3A, 0x2BFF6A, 0x2EF2C8, 0x4DF5FF, 0x3FA2FF,
        0x3F6BFF, 0xFFFFFF, 0xB0B0B0, 0x6E6E6E
    };

    private Palette() {}

    public static int next(int current, int dir) {
        int idx = -1;
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i] == current) { idx = i; break; }
        }
        if (idx < 0) return COLORS[0];
        return COLORS[Math.floorMod(idx + dir, COLORS.length)];
    }
}
