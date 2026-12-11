package dev.voidmenu.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ColorSetting extends Setting {
    public final int defaultRgb;
    public int rgb;

    public ColorSetting(String id, String name, int rgb) {
        super(id, name);
        this.rgb = rgb;
        this.defaultRgb = rgb;
    }

    public void cycle(int dir) {
        rgb = Palette.next(rgb, dir);
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive(String.format("#%06X", rgb & 0xFFFFFF));
    }

    @Override
    public void load(JsonElement element) {
        String s = element.getAsString().replace("#", "");
        rgb = Integer.parseInt(s, 16) & 0xFFFFFF;
    }
}
