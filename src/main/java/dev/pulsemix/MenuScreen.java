package dev.pulsemix;

import dev.pulsemix.Config.Cat;
import dev.pulsemix.Config.Mod;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.pack.PackScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import java.util.Arrays;

public class MenuScreen extends Screen {
    private static Cat cat = Cat.HUD;
    private static final int W = 360, H = 250;

    public MenuScreen() { super(Text.literal("PulseMix")); }

    private int left() { return (width - W) / 2; }
    private int top() { return Math.max(2, (height - H) / 2); }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x80000000);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int x = left(), y = top();
        c.fill(x, y, x + W, y + H, 0xF0121220);
        c.fill(x, y, x + W, y + 2, Config.argb());
        text(c, "PulseMix Visuals", x + 10, y + 9, Config.argb());
        text(c, "ЛКМ: вкл/выкл", x + W - 90, y + 9, 0xFF8888A0);

        for (Cat k : Cat.values()) button(c, k.title, x + 6, y + 26 + k.ordinal() * 22, 90, k == cat, mx, my);
        button(c, "Цвет темы", x + 6, y + H - 70, 90, false, mx, my);
        button(c, "Ресурспаки", x + 6, y + H - 48, 90, false, mx, my);
        button(c, "Моя папка", x + 6, y + H - 26, 90, false, mx, my);

        int row = 0;
        for (Mod m : Arrays.stream(Mod.values()).filter(m -> m.cat == cat).toList()) {
            int ry = y + 26 + row++ * 24;
            boolean on = Config.on(m);
            c.fill(x + 102, ry, x + W - 6, ry + 22, over(mx, my, x + 102, ry, W - 108, 22) ? 0xFF2A2A40 : 0xFF1C1C2C);
            text(c, m.title, x + 108, ry + 3, 0xFFFFFFFF);
            text(c, m.desc, x + 108, ry + 13, 0xFF8888A0);
            c.fill(x + W - 34, ry + 6, x + W - 12, ry + 16, on ? Config.argb() : 0xFF44445A);
            int knob = on ? x + W - 21 : x + W - 33;
            c.fill(knob, ry + 7, knob + 8, ry + 15, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int x = left(), y = top();
        for (Cat k : Cat.values())
            if (over(mx, my, x + 6, y + 26 + k.ordinal() * 22, 90, 18)) { cat = k; return true; }
        if (over(mx, my, x + 6, y + H - 70, 90, 18)) { Config.nextColor(); return true; }
        if (over(mx, my, x + 6, y + H - 48, 90, 18)) {
            client.setScreen(new PackScreen(client.getResourcePackManager(), manager -> {
                client.options.refreshResourcePacks(manager);
                client.setScreen(this);
            }, client.getResourcePackDir(), Text.translatable("resourcePack.title")));
            return true;
        }
        if (over(mx, my, x + 6, y + H - 26, 90, 18)) { Util.getOperatingSystem().open(Config.DIR.toFile()); return true; }
        int row = 0;
        for (Mod m : Mod.values()) {
            if (m.cat != cat) continue;
            if (over(mx, my, x + 102, y + 26 + row++ * 24, W - 108, 22)) { Config.toggle(m); return true; }
        }
        return super.mouseClicked(click, doubled);
    }

    private void button(DrawContext c, String s, int x, int y, int w, boolean active, int mx, int my) {
        c.fill(x, y, x + w, y + 18, active ? Config.argb() : over(mx, my, x, y, w, 18) ? 0xFF2A2A40 : 0xFF1C1C2C);
        text(c, s, x + 6, y + 5, active && Config.rgb() == 0xFFFFFF ? 0xFF000000 : 0xFFFFFFFF);
    }
    private void text(DrawContext c, String s, int x, int y, int color) { c.drawTextWithShadow(textRenderer, s, x, y, color); }
    private static boolean over(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
    @Override
    public boolean shouldPause() { return false; }
}
