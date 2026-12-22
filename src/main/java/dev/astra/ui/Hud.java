package dev.astra.ui;

import dev.astra.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class Hud {
    public static final Map<String, int[]> bounds = new LinkedHashMap<>();
    private static final String[] DIRS = {"Юг", "Юго-запад", "Запад", "Северо-запад", "Север", "Северо-восток", "Восток", "Юго-восток"};
    private static final long[] clicks = new long[64];
    private static int clickIdx, frames, fps;
    private static boolean wasAttack;
    private static long fpsTime = System.nanoTime(), speedTime;
    private static double lastX, lastZ, speed;

    private static int[] box(GuiGraphics g, String id, int dx, int dy, int w, int h) {
        int[] p = Config.get.pos.getOrDefault(id, new int[]{dx, dy});
        int x = Math.max(0, Math.min(p[0], g.guiWidth() - w)), y = Math.max(0, Math.min(p[1], g.guiHeight() - h));
        bounds.put(id, new int[]{x, y, w, h});
        int panel = 0xB0101820;
        g.fill(x + 1, y, x + w - 1, y + h, panel);
        g.fill(x, y + 1, x + w, y + h - 1, panel);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h, Config.accent());
        return new int[]{x, y};
    }

    private static void line(GuiGraphics g, String id, int dx, int dy, String label, String value) {
        Font f = Minecraft.getInstance().font;
        int w = f.width(label) + f.width(value) + 18;
        int[] p = box(g, id, dx, dy, w, 18);
        g.drawString(f, label, p[0] + 6, p[1] + 5, 0xFF8FB8D6, false);
        g.drawString(f, value, p[0] + 12 + f.width(label), p[1] + 5, 0xFFFFFFFF, false);
    }

    private static void key(GuiGraphics g, String s, int x, int y, int w, int h, boolean down) {
        g.fill(x, y, x + w, y + h, down ? Config.accent() : 0xB0101820);
        Font f = Minecraft.getInstance().font;
        g.drawString(f, s, x + (w - f.width(s)) / 2, y + (h - 8) / 2, down ? 0xFF000000 : 0xFFFFFFFF, false);
    }

    public static void render(GuiGraphics g, boolean editing) {
        Minecraft mc = Minecraft.getInstance();
        if (!editing && mc.screen instanceof HudEditor) return;
        bounds.clear();
        frames++;
        long now = System.nanoTime();
        if (now - fpsTime >= 1_000_000_000L) { fps = frames; frames = 0; fpsTime = now; }
        var p = mc.player;
        if (p == null) return;

        long ms = System.currentTimeMillis();
        boolean attack = mc.options.keyAttack.isDown();
        if (attack && !wasAttack) clicks[clickIdx++ & 63] = ms;
        wasAttack = attack;
        if (ms - speedTime >= 250) {
            double dx = p.getX() - lastX, dz = p.getZ() - lastZ;
            speed = Math.sqrt(dx * dx + dz * dz) / ((ms - speedTime) / 1000.0);
            lastX = p.getX(); lastZ = p.getZ(); speedTime = ms;
        }

        String nick = Config.get.nick.isBlank() ? p.getName().getString() : Config.get.nick;
        if (Config.on("watermark")) line(g, "watermark", 8, 8, "ASTRA 2.0", nick);
        if (Config.on("fps")) line(g, "fps", 8, 32, "FPS", String.valueOf(fps));
        if (Config.on("coords")) line(g, "coords", 8, 56, "XYZ", p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ());
        if (Config.on("direction")) {
            float yaw = ((p.getYRot() % 360f) + 360f) % 360f;
            line(g, "direction", 8, 80, "Взгляд", DIRS[Math.round(yaw / 45f) % 8]);
        }
        if (Config.on("cps")) {
            int n = 0;
            for (long c : clicks) if (ms - c < 1000) n++;
            line(g, "cps", 8, 104, "CPS", String.valueOf(n));
        }
        if (Config.on("ping")) {
            String ping = "-";
            var conn = mc.getConnection();
            if (conn != null) {
                var info = conn.getPlayerInfo(p.getUUID());
                if (info != null) ping = info.getLatency() + " мс";
            }
            line(g, "ping", 8, 128, "Пинг", ping);
        }
        if (Config.on("speed")) line(g, "speed", 8, 152, "Скорость", String.format(Locale.ROOT, "%.1f б/с", speed));
        if (Config.on("clock")) line(g, "clock", 8, 176, "Время", LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        if (Config.on("keys")) {
            int[] b = box(g, "keys", 8, 200, 62, 52);
            var o = mc.options;
            key(g, "W", b[0] + 22, b[1] + 2, 18, 18, o.keyUp.isDown());
            key(g, "A", b[0] + 2, b[1] + 22, 18, 18, o.keyLeft.isDown());
            key(g, "S", b[0] + 22, b[1] + 22, 18, 18, o.keyDown.isDown());
            key(g, "D", b[0] + 42, b[1] + 22, 18, 18, o.keyRight.isDown());
            key(g, "ПРОБЕЛ", b[0] + 2, b[1] + 42, 58, 8, o.keyJump.isDown());
        }
        if (Config.on("armor")) {
            int[] b = box(g, "armor", 8, 264, 82, 22);
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < 4; i++) {
                ItemStack s = p.getItemBySlot(slots[i]);
                g.renderItem(s, b[0] + 3 + i * 20, b[1] + 2);
                g.renderItemDecorations(mc.font, s, b[0] + 3 + i * 20, b[1] + 2);
            }
        }
    }

    public static void crosshair(GuiGraphics g) {
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2, a = Config.accent();
        switch (Config.get.crosshair % 3) {
            case 0 -> {
                g.fill(cx - 6, cy, cx - 2, cy + 1, a); g.fill(cx + 3, cy, cx + 7, cy + 1, a);
                g.fill(cx, cy - 6, cx + 1, cy - 2, a); g.fill(cx, cy + 3, cx + 1, cy + 7, a);
            }
            case 1 -> g.fill(cx - 1, cy - 1, cx + 2, cy + 2, a);
            default -> {
                g.fill(cx - 4, cy - 4, cx + 5, cy - 3, a); g.fill(cx - 4, cy + 4, cx + 5, cy + 5, a);
                g.fill(cx - 4, cy - 3, cx - 3, cy + 4, a); g.fill(cx + 4, cy - 3, cx + 5, cy + 4, a);
            }
        }
    }
}
