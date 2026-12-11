package dev.voidmenu.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class IntSetting extends Setting {
    public final int min;
    public final int max;
    public final String suffix;
    public int value;

    public IntSetting(String id, String name, int min, int max, int value, String suffix) {
        super(id, name);
        this.min = min;
        this.max = max;
        this.value = value;
        this.suffix = suffix;
    }

    public void set(int v) {
        value = Math.max(min, Math.min(max, v));
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive(value);
    }

    @Override
    public void load(JsonElement element) {
        set(element.getAsInt());
    }
}
