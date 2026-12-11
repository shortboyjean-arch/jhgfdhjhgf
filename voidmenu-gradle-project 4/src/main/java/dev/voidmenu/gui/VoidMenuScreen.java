package dev.voidmenu.gui;

import dev.voidmenu.config.ConfigManager;
import dev.voidmenu.input.KeyInput;
import dev.voidmenu.input.KeyNames;
import dev.voidmenu.modules.Module;
import dev.voidmenu.modules.Modules;
import dev.voidmenu.modules.CustomModuleRegistry;
import dev.voidmenu.net.ServerGate;
import dev.voidmenu.render.Draw;
import dev.voidmenu.setting.BoolSetting;
import dev.voidmenu.setting.ChoiceSetting;
import dev.voidmenu.setting.ColorSetting;
import dev.voidmenu.setting.IntSetting;
import dev.voidmenu.setting.SectionSetting;
import dev.voidmenu.setting.Setting;
import dev.voidmenu.setting.ToggleColorSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

public class VoidMenuScreen extends Screen {
    private static final String RULE_TEXT =
            "Fair play: ESP and X-ray only work in single-player and LAN worlds you host. "
            + "On any other server they stay off unless that server opts in.";

    private static int selected = 0;
    private static double scroll = 0;

    @FunctionalInterface
    private interface ClickAction {
        void click(int button, double mouseX, double mouseY);
    }

    private record Region(int x, int y, int w, int h, boolean inList, ClickAction action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final List<Region> regions = new ArrayList<>();
    private Module bindingModule;
    private boolean bindingMenu;
    private IntSetting dragging;
    private int dragX, dragW;
    private int listTop, listBottom;
    private int maxScroll;

    public VoidMenuScreen() {
        super(Component.literal("VOID Menu"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, this.width, this.height, 0xA0000000);
    }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        regions.clear();
        int pw = Math.min(500, this.width - 16);
        int ph = Math.min(340, this.height - 16);
        int px = (this.width - pw) / 2;
        int py = (this.height - ph) / 2;
        boolean allowed = ServerGate.espAllowed();

        g.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, Theme.BORDER);
        g.fill(px, py, px + pw, py + ph, Theme.BG);

        // Header
        g.fill(px, py, px + pw, py + 20, Theme.HEADER);
        g.fill(px, py + 20, px + pw, py + 21, Theme.ACCENT);
        g.drawString(this.font, "VOID", px + 8, py + 6, Theme.ACCENT, false);
        g.drawString(this.font, "Menu", px + 8 + this.font.width("VOID "), py + 6, Theme.TEXT, false);
        String hint = KeyNames.name(ConfigManager.menuKey) + " or Esc to close";
        g.drawString(this.font, hint, px + pw - 8 - this.font.width(hint), py + 6, Theme.MUTED, false);

        // Fair-play notice (always visible)
        int ny = py + 21;
        List<FormattedCharSequence> rule = this.font.split(Component.literal(RULE_TEXT), pw - 16);
        int nh = 6 + rule.size() * 10 + 10;
        g.fill(px, ny, px + pw, ny + nh, Theme.NOTICE_BG);
        g.fill(px, ny, px + 2, ny + nh, Theme.ACCENT);
        int ly = ny + 4;
        for (FormattedCharSequence line : rule) {
            g.drawString(this.font, line, px + 8, ly, Theme.TEXT, false);
            ly += 10;
        }
        int statusColor = allowed ? Theme.GOOD : (ServerGate.inWorld() ? Theme.BAD : Theme.MUTED);
        g.drawString(this.font, "Status: " + ServerGate.status(), px + 8, ly, statusColor, false);
        int bodyTop = ny + nh;
        g.fill(px, bodyTop, px + pw, bodyTop + 1, Theme.BORDER_DIM);

        // Sidebar
        int sideW = 120;
        g.fill(px, bodyTop + 1, px + sideW, py + ph, Theme.SIDEBAR);
        List<Module> mods = Modules.ALL;
        int iy = bodyTop + 6;
        for (int i = 0; i <= mods.size(); i++) {
            boolean general = i == mods.size();
            if (general) {
                g.fill(px + 8, iy + 1, px + sideW - 8, iy + 2, Theme.BORDER_DIM);
                iy += 6;
            }
            String label = general ? "General" : mods.get(i).name;
            int ix = px + 4, iw = sideW - 8, ih = 18;
            boolean hover = in(mouseX, mouseY, ix, iy, iw, ih);
            if (i == selected) {
                g.fill(ix, iy, ix + iw, iy + ih, Theme.SELECTED);
                g.fill(ix, iy, ix + 2, iy + ih, Theme.ACCENT);
            } else if (hover) {
                g.fill(ix, iy, ix + iw, iy + ih, Theme.HOVER);
            }
            g.drawString(this.font, label, ix + 8, iy + 5, i == selected ? Theme.TEXT : Theme.TEXT_DIM, false);
            if (!general) {
                Module m = mods.get(i);
                int dot = !m.enabled ? Theme.SWITCH_OFF : (m.esp && !allowed ? Theme.WARN : Theme.ACCENT);
                g.fill(ix + iw - 10, iy + 7, ix + iw - 5, iy + 12, dot);
            }
            final int idx = i;
            regions.add(new Region(ix, iy, iw, ih, false, (b, mx, my) -> {
                if (b == 1 && idx < mods.size()) {
                    mods.get(idx).toggle();
                } else if (selected != idx) {
                    selected = idx;
                    scroll = 0;
                }
            }));
            iy += ih + 2;
        }

        // Content
        int cx = px + sideW + 10;
        int cw = pw - sideW - 20;
        int cy = bodyTop + 8;
        if (selected > mods.size()) selected = 0;
        List<Setting> settings;
        if (selected < mods.size()) {
            Module m = mods.get(selected);
            cy = drawModuleHeader(g, m, cx, cy, cw, mouseX, mouseY, allowed);
            settings = m.settings;
        } else {
            cy = drawGeneral(g, cx, cy, cw, mouseX, mouseY);
            settings = List.of();
        }

        listTop = cy + 2;
        listBottom = py + ph - 6;
        int total = 0;
        for (Setting s : settings) total += rowHeight(s);
        maxScroll = Math.max(0, total - (listBottom - listTop));
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        int rowW = cw - (maxScroll > 0 ? 6 : 0);

        if (listBottom > listTop) {
            g.enableScissor(cx - 2, listTop, cx + cw + 2, listBottom);
            int y = listTop - (int) scroll;
            for (Setting s : settings) {
                int h = rowHeight(s);
                if (y + h > listTop && y < listBottom) drawRow(g, s, cx, y, rowW, h, mouseX, mouseY);
                y += h;
            }
            g.disableScissor();
            if (maxScroll > 0) {
                int trackH = listBottom - listTop;
                int thumbH = Math.max(16, trackH * trackH / (trackH + maxScroll));
                int thumbY = listTop + (int) ((trackH - thumbH) * (scroll / maxScroll));
                g.fill(cx + cw - 3, listTop, cx + cw, listBottom, Theme.BORDER_DIM);
                g.fill(cx + cw - 3, thumbY, cx + cw, thumbY + thumbH, Theme.ACCENT_DIM);
            }
        }
    }

    private int drawModuleHeader(GuiGraphics g, Module m, int x, int y, int w, int mx, int my, boolean allowed) {
        g.drawString(this.font, m.name, x, y, Theme.ACCENT, false);
        y += 12;
        for (FormattedCharSequence line : this.font.split(Component.literal(m.description), w)) {
            g.drawString(this.font, line, x, y, Theme.MUTED, false);
            y += 10;
        }
        y += 4;
        drawSwitch(g, x, y, m.enabled);
        g.drawString(this.font, "Enabled", x + 32, y + 2, Theme.TEXT, false);
        regions.add(new Region(x, y, 32 + this.font.width("Enabled"), 12, false, (b, a, c) -> m.toggle()));

        boolean binding = bindingModule == m;
        String keyText = binding ? "Press a key..." : "Key: " + KeyNames.name(m.key);
        int bw = this.font.width(keyText) + 14;
        int bx = x + w - bw;
        drawButton(g, bx, y - 1, bw, 14, keyText, in(mx, my, bx, y - 1, bw, 14), binding);
        regions.add(new Region(bx, y - 1, bw, 14, false, (b, a, c) -> {
            if (b == 1) {
                m.key = -1;
                ConfigManager.markDirty();
            } else {
                bindingModule = m;
                bindingMenu = false;
            }
        }));
        y += 18;
        if (m.esp && !allowed && ServerGate.inWorld()) {
            g.drawString(this.font, "Blocked here: this server has not opted in.", x, y, Theme.BAD, false);
            y += 12;
        }
        if (m == Modules.AUTO_TOTEM) {
            boolean soloOk = ServerGate.soloOnly();
            g.drawString(this.font, ServerGate.soloStatus(), x, y, soloOk ? Theme.GOOD : Theme.BAD, false);
            y += 12;
        }
        g.fill(x, y, x + w, y + 1, Theme.BORDER_DIM);
        return y + 3;
    }

    private int drawGeneral(GuiGraphics g, int x, int y, int w, int mx, int my) {
        g.drawString(this.font, "General", x, y, Theme.ACCENT, false);
        y += 14;
        g.drawString(this.font, "Menu key", x, y + 2, Theme.TEXT, false);
        String keyText = bindingMenu ? "Press a key..." : KeyNames.name(ConfigManager.menuKey);
        int bw = this.font.width(keyText) + 14;
        int bx = x + w - bw;
        drawButton(g, bx, y - 1, bw, 14, keyText, in(mx, my, bx, y - 1, bw, 14), bindingMenu);
        regions.add(new Region(bx, y - 1, bw, 14, false, (b, a, c) -> {
            bindingMenu = true;
            bindingModule = null;
        }));
        y += 20;
        String reloadText = "Reload custom modules";
        int reloadW = Math.min(w, this.font.width(reloadText) + 18);
        drawButton(g, x, y, reloadW, 16, reloadText, in(mx, my, x, y, reloadW, 16), false);
        regions.add(new Region(x, y, reloadW, 16, false, (b, a, c) -> {
            int count = CustomModuleRegistry.reload();
            selected = Math.max(0, Math.min(selected, Modules.ALL.size()));
            scroll = 0;
            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.gui.setOverlayMessage(Component.literal("VOID Menu: loaded " + count + " custom shortcut(s)."), false);
            }
        }));
        y += 22;
        String folder = "Folder: config/voidmenu/modules/";
        for (FormattedCharSequence line : this.font.split(Component.literal(folder), w)) {
            g.drawString(this.font, line, x, y, Theme.MUTED, false);
            y += 10;
        }
        String[] tips = {
            "Add a .json shortcut file to the folder, then click Reload custom modules.",
            "Shortcuts can only toggle an existing built-in VOID Menu module; they cannot run uploaded code.",
            "Settings save automatically to config/voidmenu.json.",
            "Right-click a module in the list to switch it on or off.",
            "Click a Key button, then press a key. Backspace or right-click clears it. Esc cancels.",
            "ESP and X-ray remain subject to the server opt-in rule."
        };
        for (String tip : tips) {
            for (FormattedCharSequence line : this.font.split(Component.literal(tip), w)) {
                g.drawString(this.font, line, x, y, Theme.MUTED, false);
                y += 10;
            }
            y += 4;
        }
        return y;
    }

    private static int rowHeight(Setting s) {
        if (s instanceof IntSetting) return 26;
        if (s instanceof SectionSetting) return 18;
        return 18;
    }

    private void addRow(int x, int y, int w, int h, ClickAction action) {
        regions.add(new Region(x, y, w, h, true, action));
    }

    private void drawRow(GuiGraphics g, Setting s, int x, int y, int w, int h, int mx, int my) {
        boolean hover = my >= Math.max(y, listTop) && my < Math.min(y + h, listBottom) && mx >= x && mx < x + w;
        if (s instanceof SectionSetting) {
            String t = s.name.toUpperCase(Locale.ROOT);
            g.drawString(this.font, t, x + 2, y + 7, Theme.ACCENT, false);
            g.fill(x + this.font.width(t) + 8, y + 11, x + w, y + 12, Theme.BORDER_DIM);
            return;
        }
        if (hover) g.fill(x, y, x + w, y + h, Theme.HOVER);

        if (s instanceof BoolSetting b) {
            g.drawString(this.font, s.name, x + 4, y + 5, Theme.TEXT, false);
            drawSwitch(g, x + w - 30, y + 3, b.value);
            addRow(x, y, w, h, (btn, a, c) -> {
                b.value = !b.value;
                ConfigManager.markDirty();
            });
        } else if (s instanceof IntSetting is) {
            g.drawString(this.font, s.name, x + 4, y + 3, Theme.TEXT, false);
            String v = is.value + is.suffix;
            g.drawString(this.font, v, x + w - 4 - this.font.width(v), y + 3, Theme.ACCENT, false);
            int bx = x + 4, bw = w - 8, by = y + 16;
            double frac = (is.value - is.min) / (double) (is.max - is.min);
            int fx = bx + (int) Math.round(bw * frac);
            g.fill(bx, by, bx + bw, by + 3, Theme.SWITCH_OFF);
            g.fill(bx, by, fx, by + 3, Theme.ACCENT);
            g.fill(fx - 2, by - 2, fx + 2, by + 5, Theme.TEXT);
            addRow(x, y + 11, w, 15, (btn, a, c) -> {
                dragging = is;
                dragX = bx;
                dragW = bw;
                updateSlider(a);
            });
        } else if (s instanceof ColorSetting cs) {
            g.drawString(this.font, s.name, x + 4, y + 5, Theme.TEXT, false);
            drawSwatch(g, x + w - 30, y + 3, cs.rgb, hover);
            addRow(x, y, w, h, (btn, a, c) -> {
                cs.cycle(btn == 1 ? -1 : 1);
                ConfigManager.markDirty();
            });
        } else if (s instanceof ChoiceSetting ch) {
            g.drawString(this.font, s.name, x + 4, y + 5, Theme.TEXT, false);
            String v = "< " + ch.get() + " >";
            int bw = this.font.width(v) + 12;
            drawButton(g, x + w - bw - 2, y + 2, bw, 14, v, hover, false);
            addRow(x, y, w, h, (btn, a, c) -> {
                ch.cycle(btn == 1 ? -1 : 1);
                ConfigManager.markDirty();
            });
        } else if (s instanceof ToggleColorSetting tc) {
            g.fill(x + 4, y + 4, x + 14, y + 14, Theme.MUTED);
            g.fill(x + 5, y + 5, x + 13, y + 13, tc.enabled ? Theme.ACCENT : Theme.SWITCH_OFF);
            g.drawString(this.font, s.name, x + 20, y + 5, tc.enabled ? Theme.TEXT : Theme.MUTED, false);
            drawSwatch(g, x + w - 30, y + 3, tc.rgb, false);
            addRow(x + w - 34, y, 34, h, (btn, a, c) -> {
                if (btn == 1) tc.resetColor();
                else tc.cycle(1);
                ConfigManager.markDirty();
            });
            addRow(x, y, w - 34, h, (btn, a, c) -> {
                tc.enabled = !tc.enabled;
                ConfigManager.markDirty();
            });
        }
    }

    private void drawSwitch(GuiGraphics g, int x, int y, boolean on) {
        g.fill(x, y, x + 26, y + 12, on ? Theme.ACCENT_DIM : Theme.SWITCH_OFF);
        if (on) g.fill(x + 15, y + 1, x + 25, y + 11, Theme.TEXT);
        else g.fill(x + 1, y + 1, x + 11, y + 11, Theme.MUTED);
    }

    private void drawSwatch(GuiGraphics g, int x, int y, int rgb, boolean hover) {
        g.fill(x - 1, y - 1, x + 27, y + 13, hover ? Theme.TEXT : Theme.BORDER_DIM);
        g.fill(x, y, x + 26, y + 12, Draw.argb(rgb));
    }

    private void drawButton(GuiGraphics g, int x, int y, int w, int h, String text, boolean hover, boolean active) {
        g.fill(x, y, x + w, y + h, active ? Theme.ACCENT_DIM : hover ? Theme.BUTTON_HOVER : Theme.BUTTON);
        g.fill(x, y + h - 1, x + w, y + h, Theme.ACCENT_DIM);
        g.drawString(this.font, text, x + (w - this.font.width(text)) / 2, y + (h - 8) / 2, Theme.TEXT, false);
    }

    private void updateSlider(double mouseX) {
        if (dragging == null || dragW <= 0) return;
        double frac = Math.max(0, Math.min(1, (mouseX - dragX) / dragW));
        dragging.set(dragging.min + (int) Math.round(frac * (dragging.max - dragging.min)));
        ConfigManager.markDirty();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();
        if (bindingModule != null || bindingMenu) {
            if (button == 1 && bindingModule != null) {
                bindingModule.key = -1;
                ConfigManager.markDirty();
            }
            bindingModule = null;
            bindingMenu = false;
            return true;
        }
        for (Region r : new ArrayList<>(regions)) {
            if (r.inList() && (my < listTop || my >= listBottom)) continue;
            if (r.contains(mx, my)) {
                r.action().click(button, mx, my);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging != null) {
            updateSlider(event.x());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null) {
            dragging = null;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll -= scrollY * 18;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (bindingModule != null || bindingMenu) {
            if (key != GLFW.GLFW_KEY_ESCAPE) {
                boolean clear = key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE;
                if (bindingMenu) {
                    if (!clear) ConfigManager.menuKey = key;
                } else {
                    bindingModule.key = clear ? -1 : key;
                }
                KeyInput.markHeld(key);
                ConfigManager.markDirty();
            }
            bindingModule = null;
            bindingMenu = false;
            return true;
        }
        if (key == ConfigManager.menuKey) {
            KeyInput.markHeld(key);
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        ConfigManager.saveNow();
        super.onClose();
    }
}
