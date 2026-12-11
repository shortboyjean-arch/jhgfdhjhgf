package dev.voidmenu.setting;

import com.google.gson.JsonElement;

/** Base class for one adjustable value shown in the menu. */
public abstract class Setting {
    public final String id;
    public final String name;

    protected Setting(String id, String name) {
        this.id = id;
        this.name = name;
    }

    /** Returns the JSON to save, or null if this setting is not saved. */
    public abstract JsonElement save();

    public abstract void load(JsonElement element);
}
