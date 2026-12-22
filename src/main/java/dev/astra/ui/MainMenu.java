package dev.astra.ui;

import dev.astra.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public class MainMenu extends AstraScreen {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("astra", "textures/logo.png");

    public MainMenu() { super("ASTRA CLIENT"); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 6;
        btn("Играть", x, y, 200, () -> minecraft.setScreen(new SelectWorldScreen(this)));
        btn("Сетевая игра", x, y + 24, 200, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        btn("Модули ASTRA", x, y + 48, 200, () -> minecraft.setScreen(new ModuleScreen(this)));
        btn("Настройки", x, y + 72, 98, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        btn("Выход", x + 102, y + 72, 98, () -> minecraft.stop());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        int size = Math.max(32, Math.min(110, height / 2 - 44));
        int y = height / 2 - 26 - size - (int) ((1 - anim()) * 24);
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, width / 2 - size / 2, y, 0f, 0f, size, size, size, size);
        g.drawCenteredString(font, "ASTRA CLIENT", width / 2, height / 2 - 20, Config.accent());
        g.drawString(font, "ASTRA CLIENT 2.0 | Minecraft 1.21.11", 6, height - 14, 0xFF6F8BA0, false);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
