package dev.voidmenu.modules;

import dev.voidmenu.config.ConfigManager;
import dev.voidmenu.render.Projector;
import dev.voidmenu.setting.Setting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public abstract class Module {
    public final String id;
    public final String name;
    public final String description;
    /** ESP modules are blocked unless ServerGate allows them. */
    public final boolean esp;
    public final List<Setting> settings = new ArrayList<>();

    public boolean enabled;
    public int key = -1;

    protected Module(String id, String name, String description, boolean esp) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.esp = esp;
    }

    protected <T extends Setting> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    public void toggle() {
        enabled = !enabled;
        onToggle();
        ConfigManager.markDirty();
    }

    protected void onToggle() {}

    public void tick(Minecraft mc) {}

    public void render(GuiGraphics g, Projector p, float partialTick) {}
}
