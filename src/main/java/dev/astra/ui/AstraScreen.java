package dev.astra.ui;

import dev.astra.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Общий тёмный фон и кнопки. */
public abstract class AstraScreen extends Screen {
    protected final long opened = System.currentTimeMillis();

    protected AstraScreen(String title) { super(Component.literal(title)); }

    protected Button btn(String label, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).pos(x, y).size(w, 20).build());
    }

    /** 0..1 с плавным торможением. */
    protected float anim() {
        float t = Math.min(1f, (System.currentTimeMillis() - opened) / 350f);
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xF0061018, 0xF0000000);
        g.fill(0, height - 2, (int) (width * anim()), height, Config.accent());
    }
}
