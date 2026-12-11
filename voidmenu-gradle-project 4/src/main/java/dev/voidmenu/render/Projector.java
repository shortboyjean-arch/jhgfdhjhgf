package dev.voidmenu.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Projects world positions onto the HUD using the first-person camera. */
public final class Projector {
    public static final double NEAR = 0.05;
    /** Set by GameRendererMixin each frame; -1 means "use the FOV option". */
    public static volatile float capturedFov = -1f;

    private double ex, ey, ez;
    private double fx, fy, fz;
    private double rx, ry, rz;
    private double ux, uy, uz;
    private double focal, cx, cy;
    public double width, height;

    public boolean setup(Minecraft mc, GuiGraphics g, float pt) {
        Entity cam = mc.getCameraEntity();
        if (cam == null || !mc.options.getCameraType().isFirstPerson()) return false;
        Vec3 eye = cam.getEyePosition(pt);
        ex = eye.x;
        ey = eye.y;
        ez = eye.z;
        double yaw = Math.toRadians(cam.getViewYRot(pt));
        double pitch = Math.toRadians(cam.getViewXRot(pt));
        fx = -Math.sin(yaw) * Math.cos(pitch);
        fy = -Math.sin(pitch);
        fz = Math.cos(yaw) * Math.cos(pitch);
        rx = -Math.cos(yaw);
        ry = 0;
        rz = -Math.sin(yaw);
        ux = ry * fz - rz * fy;
        uy = rz * fx - rx * fz;
        uz = rx * fy - ry * fx;
        float fov = capturedFov > 1f ? capturedFov : mc.options.fov().get();
        width = g.guiWidth();
        height = g.guiHeight();
        cx = width / 2.0;
        cy = height / 2.0;
        focal = cy / Math.tan(Math.toRadians(fov) / 2.0);
        return true;
    }

    /** World position to camera space: out = {right, up, forward}. */
    public void toCamera(double x, double y, double z, double[] out) {
        double dx = x - ex, dy = y - ey, dz = z - ez;
        out[0] = dx * rx + dy * ry + dz * rz;
        out[1] = dx * ux + dy * uy + dz * uz;
        out[2] = dx * fx + dy * fy + dz * fz;
    }

    /** Camera space to screen; returns false if behind the camera. */
    public boolean cameraToScreen(double x, double y, double z, double[] out) {
        if (z < NEAR) return false;
        out[0] = cx + x * focal / z;
        out[1] = cy - y * focal / z;
        return true;
    }

    public boolean project(double x, double y, double z, double[] out) {
        double[] c = new double[3];
        toCamera(x, y, z, c);
        return cameraToScreen(c[0], c[1], c[2], out);
    }

    public double eyeX() { return ex; }
    public double eyeY() { return ey; }
    public double eyeZ() { return ez; }
}
