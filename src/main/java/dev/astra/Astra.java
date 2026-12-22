package dev.astra;

import com.mojang.blaze3d.platform.InputConstants;
import dev.astra.ui.Hud;
import dev.astra.ui.MainMenu;
import dev.astra.ui.ModuleScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public class Astra implements ClientModInitializer {
    public static KeyMapping menu, zoom;
    private int tick, clickCd, cmdTicks, afkTicks, savedFov;
    private boolean gaveVision, zooming, wasJumping;
    private double lastX, lastY, lastZ;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("astra", "main"));
        menu = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.astra.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoom = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.astra.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("astra", "hud"), (ctx, tracker) -> Hud.render(ctx, false));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (ctx, tracker) -> {
            if (Config.on("crosshair")) Hud.crosshair(ctx);
            else original.render(ctx, tracker);
        });

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            Minecraft mc = Minecraft.getInstance();
            if (Config.on("hitfx") && mc.level != null && level == mc.level) {
                for (int i = 0; i < 20; i++) {
                    mc.level.addParticle(ParticleTypes.END_ROD, entity.getX(), entity.getY() + entity.getBbHeight() * 0.6, entity.getZ(),
                            (Math.random() - 0.5) * 0.3, (Math.random() - 0.5) * 0.3, (Math.random() - 0.5) * 0.3);
                }
            }
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        DiscordRpc.start();
    }

    private void tick(Minecraft mc) {
        tick++;
        if (mc.screen instanceof TitleScreen) mc.setScreen(new MainMenu());
        while (menu.consumeClick()) mc.setScreen(new ModuleScreen(null));
        DiscordRpc.where = mc.level == null ? "В главном меню" : mc.getSingleplayerServer() != null ? "Одиночная игра" : "На сервере";

        var p = mc.player;
        if (p == null || mc.level == null) { zooming = false; gaveVision = false; return; }
        String name = p.getName().getString();
        if (!name.equals(Config.get.lastName)) { Config.get.lastName = name; Config.save(); }

        // Приближение (меняет только угол обзора)
        boolean wantZoom = Config.on("zoom") && zoom.isDown() && mc.screen == null;
        if (wantZoom && !zooming) { savedFov = mc.options.fov().get(); zooming = true; }
        if (wantZoom) mc.options.fov().set(30);
        else if (zooming) { mc.options.fov().set(savedFov); zooming = false; }

        // Fullbright
        if (Config.on("fullbright")) {
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
            gaveVision = true;
        } else if (gaveVision) {
            p.removeEffect(MobEffects.NIGHT_VISION);
            gaveVision = false;
        }

        // Утилиты
        if (Config.on("sprint") && mc.screen == null && mc.options.keyUp.isDown()) mc.options.keySprint.setDown(true);
        if (clickCd > 0) clickCd--;
        if (Config.on("autoclick") && mc.screen == null && mc.options.keyAttack.isDown() && clickCd == 0) {
            KeyMapping.click(KeyBindingHelper.getBoundKeyOf(mc.options.keyAttack));
            clickCd = Math.max(1, 20 / Config.get.cps);
        }
        if (Config.on("autocmd") && !Config.get.autoCmd.isBlank() && ++cmdTicks >= Config.get.cmdSeconds * 20) {
            cmdTicks = 0;
            String cmd = Config.get.autoCmd.trim();
            if (cmd.startsWith("/")) cmd = cmd.substring(1);
            p.connection.sendCommand(cmd);
        }
        if (Config.on("antiafk") && ++afkTicks >= 600) {
            afkTicks = 0;
            p.setYRot(p.getYRot() + (tick % 2 == 0 ? 2f : -2f));
        }

        // Визуальные эффекты
        double x = p.getX(), y = p.getY(), z = p.getZ();
        double dx = x - lastX, dy = y - lastY, dz = z - lastZ;
        lastX = x; lastY = y; lastZ = z;
        if (Config.on("trail") && dx * dx + dz * dz > 0.003) {
            mc.level.addParticle(ParticleTypes.END_ROD, x, y + 0.15, z, 0, 0, 0);
        }
        if (Config.on("halo")) {
            double a = p.tickCount * 0.25;
            for (int i = 0; i < 3; i++) {
                double t = a + i * 2.094;
                mc.level.addParticle(ParticleTypes.END_ROD, x + Math.cos(t) * 0.45, y + p.getBbHeight() + 0.25, z + Math.sin(t) * 0.45, 0, 0, 0);
            }
        }
        boolean jumping = dy > 0.3;
        if (Config.on("jump") && jumping && !wasJumping) {
            for (int i = 0; i < 32; i++) {
                double t = Math.PI * 2 * i / 32;
                mc.level.addParticle(ParticleTypes.END_ROD, x, y + 0.05, z, Math.cos(t) * 0.12, 0, Math.sin(t) * 0.12);
            }
        }
        wasJumping = jumping;
    }
}
