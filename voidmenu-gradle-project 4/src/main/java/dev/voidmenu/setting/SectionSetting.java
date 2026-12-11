package dev.voidmenu.setting;

import com.google.gson.JsonElement;

/** A heading in the settings list. Not saved. */
public class SectionSetting extends Setting {
    public SectionSetting(String name) {
        super("", name);
    }

    @Override
    public JsonElement save() {
        return null;
    }

    @Override
    public void load(JsonElement element) {}
}
