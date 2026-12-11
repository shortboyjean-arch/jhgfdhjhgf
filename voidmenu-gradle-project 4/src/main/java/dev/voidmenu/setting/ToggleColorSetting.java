package dev.voidmenu.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** A checkbox plus a color swatch, used for each ore. */
public class ToggleColorSetting extends Setting {
    public final int defaultRgb;
    public boolean enabled;
    public int rgb;

    public ToggleColorSetting(String id, String name, boolean enabled, int rgb) {
        super(id, name);
        this.enabled = enabled;
        this.rgb = rgb;
        this.defaultRgb = rgb;
    }

    public void cycle(int dir) {
        rgb = Palette.next(rgb, dir);
    }

    public void resetColor() {
        rgb = defaultRgb;
    }

    @Override
    public JsonElement save() {
        JsonObject o = new JsonObject();
        o.addProperty("on", enabled);
        o.addProperty("color", String.format("#%06X", rgb & 0xFFFFFF));
        return o;
    }

    @Override
    public void load(JsonElement element) {
        JsonObject o = element.getAsJsonObject();
        if (o.has("on")) enabled = o.get("on").getAsBoolean();
        if (o.has("color")) rgb = Integer.parseInt(o.get("color").getAsString().replace("#", ""), 16) & 0xFFFFFF;
    }
}
