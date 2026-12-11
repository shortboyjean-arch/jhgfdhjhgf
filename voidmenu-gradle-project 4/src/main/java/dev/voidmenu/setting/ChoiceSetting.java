package dev.voidmenu.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ChoiceSetting extends Setting {
    public final String[] options;
    public int index;

    public ChoiceSetting(String id, String name, String[] options, int index) {
        super(id, name);
        this.options = options;
        this.index = index;
    }

    public String get() {
        return options[index];
    }

    public void cycle(int dir) {
        index = Math.floorMod(index + dir, options.length);
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive(get());
    }

    @Override
    public void load(JsonElement element) {
        String v = element.getAsString();
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(v)) { index = i; return; }
        }
    }
}
