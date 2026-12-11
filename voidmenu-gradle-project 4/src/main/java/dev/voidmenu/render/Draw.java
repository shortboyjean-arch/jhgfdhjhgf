package dev.voidmenu.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Line, box and label drawing on the HUD layer (so it shows through walls). */
public final class Draw {
    private static final double[][] CAM = new double[8][3];
    private static final double[] A = new double[2];
    private static final double[] B = new double[2];
    private static final double[] SEG = new double[4];

    private Draw() {}

    public static int argb(int rgb) {
        return 0xFF000000 | (rgb & 0xFFFFFF);
    }

    public static void line(GuiGraphics g, double x1, double y1, double x2, double y2,
                            float width, int color, double screenW, double screenH) {
        SEG[0] = x1; SEG[1] = y1; SEG[2] = x2; SEG[3] = y2;
        if (!clip(SEG, -20, -20, screenW + 20, screenH + 20)) return;
        double dx = SEG[2] - SEG[0], dy = SEG[3] - SEG[1];
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len < 0.05) return;
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate((float) SEG[0], (float) SEG[1]);
        pose.rotate((float) Math.atan2(dy, dx));
        pose.translate(0f, -width / 2f);
        pose.scale((float) len, width);
        g.fill(0, 0, 1, 1, color);
        pose.popMatrix();
    }

    /** Liang-Barsky clip of segment {x0,y0,x1,y1} to a rectangle. */
    private static boolean clip(double[] l, double xmin, double ymin, double xmax, double ymax) {
        double x0 = l[0], y0 = l[1], dx = l[2] - x0, dy = l[3] - y0;
        double t0 = 0, t1 = 1;
        double[] p = {-dx, dx, -dy, dy};
        double[] q = {x0 - xmin, xmax - x0, y0 - ymin, ymax - y0};
        for (int i = 0; i < 4; i++) {
            if (p[i] == 0) {
                if (q[i] < 0) return false;
            } else {
                double t = q[i] / p[i];
                if (p[i] < 0) {
                    if (t > t1) return false;
                    if (t > t0) t0 = t;
                } else {
                    if (t < t0) return false;
                    if (t < t1) t1 = t;
                }
            }
        }
        l[0] = x0 + t0 * dx; l[1] = y0 + t0 * dy;
        l[2] = x0 + t1 * dx; l[3] = y0 + t1 * dy;
        return true;
    }

    /** Wireframe box with all 12 edges, clipped at the camera's near plane. */
    public static void box3d(GuiGraphics g, Projector p, double minX, double minY, double minZ,
                             double maxX, double maxY, double maxZ, int color, float width) {
        for (int i = 0; i < 8; i++) {
            p.toCamera((i & 1) == 0 ? minX : maxX, (i & 2) == 0 ? minY : maxY,
                    (i & 4) == 0 ? minZ : maxZ, CAM[i]);
        }
        for (int i = 0; i < 8; i++) {
            for (int bit = 1; bit <= 4; bit <<= 1) {
                if ((i & bit) != 0) continue;
                edge(g, p, CAM[i], CAM[i | bit], color, width);
            }
        }
    }

    private static void edge(GuiGraphics g, Projector p, double[] a, double[] b, int color, float width) {
        double ax = a[0], ay = a[1], az = a[2];
        double bx = b[0], by = b[1], bz = b[2];
        double n = Projector.NEAR;
        if (az < n && bz < n) return;
        if (az < n) {
            double t = (n - az) / (bz - az);
            ax += (bx - ax) * t; ay += (by - ay) * t; az = n;
        } else if (bz < n) {
            double t = (n - bz) / (az - bz);
            bx += (ax - bx) * t; by += (ay - by) * t; bz = n;
        }
        if (!p.cameraToScreen(ax, ay, az, A) || !p.cameraToScreen(bx, by, bz, B)) return;
        line(g, A[0], A[1], B[0], B[1], width, color, p.width, p.height);
    }

    /** Flat rectangle around the box on screen. Returns false if part of it is behind you. */
    public static boolean box2d(GuiGraphics g, Projector p, double minX, double minY, double minZ,
                                double maxX, double maxY, double maxZ, int color, float width) {
        double sx1 = Double.MAX_VALUE, sy1 = Double.MAX_VALUE, sx2 = -Double.MAX_VALUE, sy2 = -Double.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            if (!p.project((i & 1) == 0 ? minX : maxX, (i & 2) == 0 ? minY : maxY,
                    (i & 4) == 0 ? minZ : maxZ, A)) return false;
            sx1 = Math.min(sx1, A[0]); sy1 = Math.min(sy1, A[1]);
            sx2 = Math.max(sx2, A[0]); sy2 = Math.max(sy2, A[1]);
        }
        line(g, sx1, sy1, sx2, sy1, width, color, p.width, p.height);
        line(g, sx1, sy2, sx2, sy2, width, color, p.width, p.height);
        line(g, sx1, sy1, sx1, sy2, width, color, p.width, p.height);
        line(g, sx2, sy1, sx2, sy2, width, color, p.width, p.height);
        return true;
    }

    public static void box(GuiGraphics g, Projector p, AABB b, int color, float width, boolean flat) {
        if (flat) {
            box2d(g, p, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, color, width);
        } else {
            box3d(g, p, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, color, width);
        }
    }

    public static void label(GuiGraphics g, String text, int centerX, int y, int color) {
        Font font = Minecraft.getInstance().font;
        int w = font.width(text);
        int x = centerX - w / 2;
        g.fill(x - 2, y - 1, x + w + 2, y + 9, 0x90000000);
        g.drawString(font, text, x, y, color, false);
    }

    public static void healthBar(GuiGraphics g, int centerX, int y, float health, float max) {
        float frac = max <= 0 ? 0 : Math.max(0f, Math.min(1f, health / max));
        int w = 32;
        int x = centerX - w / 2;
        int color = frac > 0.5f ? 0xFF4CE66B : frac > 0.25f ? 0xFFFFC23A : 0xFFFF4D4D;
        g.fill(x - 1, y - 1, x + w + 1, y + 3, 0xC0000000);
        g.fill(x, y, x + Math.round(w * frac), y + 2, color);
    }

    /** Box around an entity at its smoothed position, plus optional label and health bar. */
    public static void entity(GuiGraphics g, Projector p, Entity e, float pt, int color, boolean flat,
                              float width, String label, LivingEntity healthOf) {
        Vec3 pos = e.getPosition(pt);
        AABB bb = e.getBoundingBox().move(pos.x - e.getX(), pos.y - e.getY(), pos.z - e.getZ());
        box(g, p, bb, color, width, flat);
        if ((label == null || label.isEmpty()) && healthOf == null) return;
        double[] s = new double[2];
        if (!p.project((bb.minX + bb.maxX) / 2, bb.maxY + 0.25, (bb.minZ + bb.maxZ) / 2, s)) return;
        int sx = (int) Math.round(s[0]);
        int sy = (int) Math.round(s[1]);
        if (healthOf != null) {
            healthBar(g, sx, sy - 4, healthOf.getHealth(), healthOf.getMaxHealth());
            sy -= 6;
        }
        if (label != null && !label.isEmpty()) {
            label(g, label, sx, sy - 10, 0xFFFFFFFF);
        }
    }
}
