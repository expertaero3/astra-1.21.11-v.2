package dev.astra.ui;

import dev.astra.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public class ModuleScreen extends AstraScreen {
    private static final String[] TABS = {"HUD", "Визуал", "Утилиты", "Настройки"};
    private static final String[][] MODS = {
            {"0", "watermark", "Водяной знак"}, {"0", "fps", "FPS"}, {"0", "coords", "Координаты"}, {"0", "direction", "Направление"},
            {"0", "cps", "CPS"}, {"0", "ping", "Пинг"}, {"0", "speed", "Скорость"}, {"0", "clock", "Часы"},
            {"0", "keys", "Клавиши"}, {"0", "armor", "Броня"},
            {"1", "crosshair", "Свой прицел"}, {"1", "fullbright", "Fullbright"}, {"1", "zoom", "Zoom (C)"}, {"1", "hitfx", "Эффект удара"},
            {"1", "trail", "След"}, {"1", "jump", "Круг прыжка"}, {"1", "halo", "Нимб"},
            {"2", "sprint", "Авто-спринт"}, {"2", "autoclick", "Авто-кликер"}, {"2", "autocmd", "Авто-команда"},
            {"2", "antiafk", "Анти-AFK"}, {"2", "discord", "Статус Discord"}};
    private static int tab;
    private final Screen parent;

    public ModuleScreen(Screen parent) {
        super("Модули");
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = width / 2 - 158;
        for (int i = 0; i < TABS.length; i++) {
            int n = i;
            btn((i == tab ? "§b▶ " : "§7") + TABS[i], left + i * 80, 26, 77, () -> { tab = n; rebuildWidgets(); });
        }
        if (tab < 3) {
            List<String[]> list = new ArrayList<>();
            for (String[] m : MODS) if (m[0].equals(String.valueOf(tab))) list.add(m);
            for (int i = 0; i < list.size(); i++) {
                String id = list.get(i)[1];
                btn((Config.on(id) ? "§a● §f" : "§8○ §7") + list.get(i)[2], left + (i % 3) * 106, 58 + (i / 3) * 24, 104, () -> {
                    if (!Config.get.enabled.remove(id)) Config.get.enabled.add(id);
                    Config.save();
                    rebuildWidgets();
                });
            }
            int y = 58 + ((list.size() + 2) / 3) * 24 + 6;
            if (tab == 0) btn("Редактор HUD (сетка)", left, y, 316, () -> minecraft.setScreen(new HudEditor(this)));
            if (tab == 2) {
                btn("Кликов в секунду: " + Config.get.cps, left, y, 156, () -> { Config.get.cps = Config.get.cps >= 15 ? 1 : Config.get.cps + 1; rebuildWidgets(); });
                btn("Команда раз в " + Config.get.cmdSeconds + " с", left + 160, y, 156, () -> { Config.get.cmdSeconds = Config.get.cmdSeconds >= 300 ? 10 : Config.get.cmdSeconds + 10; rebuildWidgets(); });
                EditBox cmd = new EditBox(font, left, y + 26, 316, 20, Component.literal("Команда"));
                cmd.setMaxLength(100);
                cmd.setValue(Config.get.autoCmd);
                cmd.setHint(Component.literal("Команда, например /home"));
                cmd.setResponder(s -> Config.get.autoCmd = s);
                addRenderableWidget(cmd);
            }
        } else {
            EditBox nick = new EditBox(font, left, 58, 316, 20, Component.literal("Ник"));
            nick.setMaxLength(16);
            nick.setValue(Config.get.nick);
            nick.setHint(Component.literal("Ник для HUD и Discord"));
            nick.setResponder(s -> Config.get.nick = s);
            addRenderableWidget(nick);
            btn("Тема: " + Config.THEME_NAMES[Config.get.theme % Config.THEME_NAMES.length], left, 86, 104, () -> { Config.get.theme = (Config.get.theme + 1) % Config.THEME_NAMES.length; rebuildWidgets(); });
            btn("Сетка: " + Config.get.grid + " px", left + 106, 86, 104, () -> { Config.get.grid = Config.get.grid >= 16 ? 4 : Config.get.grid * 2; rebuildWidgets(); });
            btn("Прицел: стиль " + (Config.get.crosshair % 3 + 1), left + 212, 86, 104, () -> { Config.get.crosshair = (Config.get.crosshair + 1) % 3; rebuildWidgets(); });
            btn("Редактор HUD", left, 110, 104, () -> minecraft.setScreen(new HudEditor(this)));
            btn("Буст FPS", left + 106, 110, 104, this::boost);
            btn("Графика и скин", left + 212, 110, 104, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        }
        btn("Готово", left, 196, 316, this::onClose);
    }

    private void boost() {
        minecraft.options.entityShadows().set(false);
        minecraft.options.renderDistance().set(8);
        minecraft.options.enableVsync().set(false);
        minecraft.options.save();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawCenteredString(font, "ASTRA CLIENT 2.0", width / 2, 10, Config.accent());
        if (tab == 2) g.drawCenteredString(font, "Авто-кликер работает, пока зажата ЛКМ. На многих серверах он запрещён.", width / 2, 182, 0xFF8FB8D6);
        if (tab == 3) g.drawCenteredString(font, "Буст FPS: тени off, дальность 8, VSync off", width / 2, 182, 0xFF8FB8D6);
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }
}
