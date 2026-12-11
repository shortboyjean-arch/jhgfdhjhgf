package dev.voidmenu.modules;

/** A safe menu shortcut that can only control an existing VOID Menu module. */
public final class CustomModule extends Module {
    private final Module target;

    public CustomModule(String id, String name, String description, Module target) {
        super(id, name, description, false);
        this.target = target;
        this.enabled = target.enabled;
    }

    @Override
    public void toggle() {
        target.toggle();
        enabled = target.enabled;
    }

    @Override
    public void tick(net.minecraft.client.Minecraft mc) {
        enabled = target.enabled;
    }

    public String targetName() {
        return target.name;
    }
}
