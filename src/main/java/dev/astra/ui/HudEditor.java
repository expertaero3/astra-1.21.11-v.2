package dev.astra.ui;

import dev.astra.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;
import java.util.Map;

/** Редактор HUD: элементы перетаскиваются мышью и прилипают к сетке. */
public class HudEditor extends AstraScreen {
    private final Screen parent;
    private String drag;
    private int offX, offY;
    private boolean wasDown;

    public HudEditor(Screen parent) {
        super("Редактор HUD");
        this.parent = parent;
    }

    @Override
    protected void init() {
        int y = height - 28;
        btn("Сетка: " + (Config.get.snap ? "вкл" : "выкл"), width / 2 - 155, y, 100, () -> { Config.get.snap = !Config.get.snap; rebuildWidgets(); });
        btn("Сбросить позиции", width / 2 - 50, y, 100, () -> Config.get.pos.clear());
        btn("Готово", width / 2 + 55, y, 100, this::onClose);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x90000000);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int s = Math.max(2, Config.get.grid);
        if (Config.get.snap) {
            for (int x = 0; x < width; x += s) g.fill(x, 0, x + 1, height, (x / s) % 4 == 0 ? 0x30FFFFFF : 0x12FFFFFF);
            for (int y = 0; y < height; y += s) g.fill(0, y, width, y + 1, (y / s) % 4 == 0 ? 0x30FFFFFF : 0x12FFFFFF);
        }
        boolean down = GLFW.glfwGetMouseButton(minecraft.getWindow().handle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (down && !wasDown && my < height - 32) {
            for (Map.Entry<String, int[]> e : Hud.bounds.entrySet()) {
                int[] b = e.getValue();
                if (mx >= b[0] && mx <= b[0] + b[2] && my >= b[1] && my <= b[1] + b[3]) { drag = e.getKey(); offX = mx - b[0]; offY = my - b[1]; }
            }
        }
        if (!down && drag != null) { Config.save(); drag = null; }
        if (drag != null) {
            int nx = mx - offX, ny = my - offY;
            if (Config.get.snap) { nx = Math.round(nx / (float) s) * s; ny = Math.round(ny / (float) s) * s; }
            Config.get.pos.put(drag, new int[]{Math.max(0, nx), Math.max(0, ny)});
        }
        wasDown = down;

        Hud.render(g, true);
        for (int[] b : Hud.bounds.values()) {
            int a = Config.accent();
            g.fill(b[0] - 1, b[1] - 1, b[0] + b[2] + 1, b[1], a); g.fill(b[0] - 1, b[1] + b[3], b[0] + b[2] + 1, b[1] + b[3] + 1, a);
            g.fill(b[0] - 1, b[1], b[0], b[1] + b[3], a); g.fill(b[0] + b[2], b[1], b[0] + b[2] + 1, b[1] + b[3], a);
        }
        String hint = minecraft.player == null ? "Зайдите в мир, чтобы двигать элементы HUD" : "Перетащите элементы мышью. Esc: сохранить и выйти";
        g.drawCenteredString(font, hint, width / 2, height - 44, 0xFFFFFFFF);
        super.render(g, mx, my, delta);
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }
}
