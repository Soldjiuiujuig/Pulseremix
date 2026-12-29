package dev.pulsemix;

import dev.pulsemix.Config.Mod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import java.util.*;

public class Hud {
    static void panel(DrawContext c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, 0xA0101018);
        c.fill(x, y, x + 2, y + h, Config.argb());
    }
    private static void line(DrawContext c, String s, int x, int y) {
        var tr = MinecraftClient.getInstance().textRenderer;
        panel(c, x, y, tr.getWidth(s) + 12, 13);
        c.drawTextWithShadow(tr, s, x + 7, y + 3, 0xFFFFFFFF);
    }

    static void render(DrawContext c) {
        var mc = MinecraftClient.getInstance();
        var p = mc.player;
        if (p == null || mc.options.hudHidden) return;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();

        if (Config.on(Mod.WATERMARK)) {
            var entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            line(c, "PulseMix | " + mc.getCurrentFps() + " FPS | " + (entry == null ? 0 : entry.getLatency()) + " ms", 4, 4);
        }
        if (Config.on(Mod.COORDS))
            line(c, String.format("XYZ %d %d %d", p.getBlockX(), p.getBlockY(), p.getBlockZ()), 4, h - 17);

        int y = 22;
        if (Config.on(Mod.POTIONS))
            for (StatusEffectInstance e : p.getStatusEffects()) {
                String time = e.isInfinite() ? "∞" : String.format("%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
                line(c, e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time, 4, y);
                y += 15;
            }

        if (Config.on(Mod.KEYS)) {
            var o = mc.options;
            int kx = 4, ky = h - 82;
            key(c, "W", kx + 21, ky, 19, o.forwardKey.isPressed());
            key(c, "A", kx, ky + 21, 19, o.leftKey.isPressed());
            key(c, "S", kx + 21, ky + 21, 19, o.backKey.isPressed());
            key(c, "D", kx + 42, ky + 21, 19, o.rightKey.isPressed());
            key(c, "—", kx, ky + 42, 61, o.jumpKey.isPressed());
        }
        if (Config.on(Mod.ARMOR)) {
            int ay = h - 80;
            for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack s = p.getEquippedStack(slot);
                if (s.isEmpty()) continue;
                c.drawItem(s, w - 50, ay);
                if (s.isDamageable())
                    c.drawTextWithShadow(mc.textRenderer, String.valueOf(s.getMaxDamage() - s.getDamage()), w - 30, ay + 4, 0xFFFFFFFF);
                ay += 18;
            }
        }
        if (Config.on(Mod.COOLDOWNS)) {
            var seen = new HashSet<>();
            int cy = h / 2;
            for (int i = 0; i < p.getInventory().size(); i++) {
                ItemStack s = p.getInventory().getStack(i);
                if (s.isEmpty() || !seen.add(s.getItem())) continue;
                float left = p.getItemCooldownManager().getCooldownProgress(s, 0f);
                if (left <= 0) continue;
                panel(c, 4, cy, 80, 20);
                c.drawItem(s, 8, cy + 2);
                c.fill(28, cy + 8, 28 + (int) (50 * left), cy + 12, Config.argb());
                cy += 22;
            }
        }
        if (Config.on(Mod.TARGET) && mc.targetedEntity instanceof LivingEntity t) {
            int tx = w / 2 + 14, ty = h / 2 + 12;
            panel(c, tx, ty, 110, 28);
            c.drawTextWithShadow(mc.textRenderer, t.getName().getString(), tx + 7, ty + 4, 0xFFFFFFFF);
            c.fill(tx + 7, ty + 18, tx + 103, ty + 22, 0xFF333344);
            float hp = Math.min(1f, t.getHealth() / t.getMaxHealth());
            c.fill(tx + 7, ty + 18, tx + 7 + (int) (96 * hp), ty + 22, Config.argb());
        }
        if (Config.on(Mod.CROSSHAIR)) c.fill(w / 2 - 1, h / 2 - 1, w / 2 + 1, h / 2 + 1, Config.argb());
    }

    private static void key(DrawContext c, String s, int x, int y, int w, boolean down) {
        var tr = MinecraftClient.getInstance().textRenderer;
        c.fill(x, y, x + w, y + 19, down ? Config.argb() : 0xA0101018);
        c.drawTextWithShadow(tr, s, x + (w - tr.getWidth(s)) / 2, y + 6, 0xFFFFFFFF);
    }
}
