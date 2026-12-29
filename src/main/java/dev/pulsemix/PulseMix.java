package dev.pulsemix;

import dev.pulsemix.Config.Mod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;

public class PulseMix implements ClientModInitializer {
    private static final Identifier PICTURE = Identifier.of("pulsemix", "inventory");
    private boolean pictureLoaded, wasOnGround = true;
    private int age;
    private final Set<UUID> dead = new HashSet<>();

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pulsemix.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
        HudElementRegistry.addLast(Identifier.of("pulsemix", "hud"), (ctx, tick) -> Hud.render(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new MenuScreen());
            tick(mc);
        });
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (!(screen instanceof InventoryScreen)) return;
            loadPicture(mc);
            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                if (!Config.on(Mod.INV_PICTURE) || !pictureLoaded) return;
                int x = (w - 176) / 2 - 108, y = (h - 166) / 2;
                if (x < 0) return;
                ctx.fill(x - 2, y - 2, x + 102, y + 168, Config.argb());
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, PICTURE, x, y, 0f, 0f, 100, 166, 100, 166);
            });
        });
    }

    // Перечитывается при каждом открытии инвентаря, пока картинка не загружена
    private void loadPicture(MinecraftClient mc) {
        var file = Config.DIR.resolve("inventory.png");
        if (pictureLoaded || !Files.exists(file)) return;
        try (InputStream in = Files.newInputStream(file)) {
            NativeImage img = NativeImage.read(in);
            mc.getTextureManager().registerTexture(PICTURE, new NativeImageBackedTexture(() -> "pulsemix", img));
            pictureLoaded = true;
        } catch (Exception e) { System.err.println("[PulseMix] picture: " + e); }
    }

    private void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null || mc.isPaused()) return;
        age++;
        var p = mc.player;
        if (Config.on(Mod.SUNSET)) mc.world.setTime(mc.world.getTime(), 12800L, false);
        if (Config.on(Mod.NIGHT)) mc.world.setTime(mc.world.getTime(), 18000L, false);
        if (Config.on(Mod.NO_RAIN)) mc.world.setRainGradient(0f);

        var dust = new DustParticleEffect(Config.rgb(), 0.7f);
        double x = p.getX(), y = p.getY(), z = p.getZ();
        double moved = Math.hypot(x - p.lastX, z - p.lastZ);

        if (Config.on(Mod.TRAIL) && p.isOnGround() && moved > 0.05)
            for (int i = 0; i < 3; i++)
                spawn(mc, dust, x + (Math.random() - .5) * .6, y + .1, z + (Math.random() - .5) * .6);

        if (Config.on(Mod.JUMP) && wasOnGround && !p.isOnGround() && p.getVelocity().y > 0)
            ring(mc, dust, x, y + .05, z, 0.9, 32);
        wasOnGround = p.isOnGround();

        boolean third = !mc.options.getPerspective().isFirstPerson();
        if (age % 3 == 0) {
            if (Config.on(Mod.HALO)) ring(mc, dust, x, y + p.getHeight() + .35, z, .35, 14);
            if (Config.on(Mod.HAT) && third)
                for (int i = 0; i < 4; i++)
                    ring(mc, dust, x, y + p.getHeight() + .05 + i * .1, z, .55 - i * .15, 18 - i * 4);
            if (Config.on(Mod.WINGS) && third) wings(mc, dust, p);
        }

        if (Config.on(Mod.ORBIT))
            for (int i = 0; i < 3; i++) {
                double a = age * .15 + i * Math.PI * 2 / 3;
                spawn(mc, dust, x + Math.cos(a) * .8, y + 1 + Math.sin(a * 2) * .25, z + Math.sin(a) * .8);
            }
        if (age % 3 == 0 && third && Config.on(Mod.HORNS)) {
            double yaw = Math.toRadians(p.bodyYaw);
            for (int side = -1; side <= 1; side += 2)
                for (int i = 0; i < 5; i++) {
                    double out = side * (.2 + i * .04);
                    spawn(mc, dust, x + Math.cos(yaw) * out, y + p.getHeight() + i * .07, z + Math.sin(yaw) * out);
                }
        }

        if (age % 3 == 0) {
            double top = y + p.getHeight();
            if (Config.on(Mod.CROWN))
                for (int i = 0; i < 6; i++) {
                    double a = age * .03 + i * Math.PI / 3;
                    for (int k = 0; k < 3; k++)
                        spawn(mc, dust, x + Math.cos(a) * .4, top + .45 + k * .08, z + Math.sin(a) * .4);
                }
            if (Config.on(Mod.HELIX) && third)
                for (int i = 0; i < 12; i++) {
                    double a = age * .12 + i * .5;
                    for (int side = -1; side <= 1; side += 2)
                        spawn(mc, dust, x + Math.cos(a) * .6 * side, y + i * .16, z + Math.sin(a) * .6 * side);
                }
            if (Config.on(Mod.PETALS))
                for (int i = 0; i < 3; i++)
                    spawn(mc, dust, x + (Math.random() - .5) * 2.4, top + Math.random() * .8, z + (Math.random() - .5) * 2.4);
        }

        for (PlayerEntity pl : mc.world.getPlayers()) {
            if (pl.getHealth() > 0) { dead.remove(pl.getUuid()); continue; }
            if (!dead.add(pl.getUuid())) continue;
            var big = new DustParticleEffect(Config.rgb(), 1.6f);
            if (Config.on(Mod.DEATH_SPHERE))
                for (int i = 0; i < 160; i++) {
                    double h = 1 - 2 * (i + .5) / 160, r = Math.sqrt(1 - h * h), a = i * 2.39996;
                    spawn(mc, big, pl.getX() + Math.cos(a) * r * 1.5, pl.getY() + 1 + h * 1.5, pl.getZ() + Math.sin(a) * r * 1.5);
                }
            if (Config.on(Mod.DEATH_BEAM))
                for (int i = 0; i < 80; i++) spawn(mc, big, pl.getX(), pl.getY() + i * .15, pl.getZ());
            if (Config.on(Mod.DEATH)) {
                for (int i = 0; i < 120; i++) {
                    double a = i * .35, r = 1.2 - i * .008;
                    spawn(mc, new DustParticleEffect(Config.rgb(), 1.4f),
                            pl.getX() + Math.cos(a) * r, pl.getY() + i * .03, pl.getZ() + Math.sin(a) * r);
                }
            }
        }
    }

    private static void spawn(MinecraftClient mc, DustParticleEffect d, double x, double y, double z) {
        mc.particleManager.addParticle(d, x, y, z, 0, 0, 0);
    }
    private static void ring(MinecraftClient mc, DustParticleEffect d, double x, double y, double z, double r, int n) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            spawn(mc, d, x + Math.cos(a) * r, y, z + Math.sin(a) * r);
        }
    }
    private static void wings(MinecraftClient mc, DustParticleEffect d, PlayerEntity p) {
        double yaw = Math.toRadians(p.bodyYaw);
        double fx = -Math.sin(yaw), fz = Math.cos(yaw), sx = Math.cos(yaw), sz = Math.sin(yaw);
        for (int side = -1; side <= 1; side += 2)
            for (int i = 1; i <= 8; i++) {
                double out = side * i * .12, top = 1.3 + Math.sin(i * .4) * .45;
                for (double h = top; h > top - .6 + i * .04; h -= .15)
                    spawn(mc, d, p.getX() - fx * .3 + sx * out, p.getY() + h, p.getZ() - fz * .3 + sz * out);
            }
    }
}
