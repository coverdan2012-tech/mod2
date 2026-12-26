package dev.squaremenu;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public class ClickGuiScreen extends Screen {
    private static final int W = 100, HEADER = 18, ROW = 16, SWATCH = 18, GAP = 6;
    private static final int TEXT = 0xFFEDEDED, MUTED = 0xFF8A8A92;

    // static, чтобы позиции панелей сохранялись до выхода из игры
    private static final int[][] POS = {{12, 20}, {118, 20}, {224, 20}, {330, 20}};
    private static final boolean[] COLLAPSED = new boolean[4];

    private int dragging = -1;
    private int dragX, dragY;

    public ClickGuiScreen() {
        super(Text.literal("Square Menu"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xA0000000); // затемнение без размытия
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Theme t = SquareMenuClient.theme;
        for (Module.Category cat : Module.Category.values()) {
            int i = cat.ordinal(), x = POS[i][0], y = POS[i][1];

            ctx.fill(x, y, x + W, y + HEADER, t.header);
            ctx.fill(x, y, x + W, y + 2, t.accent);
            ctx.drawTextWithShadow(textRenderer, cat.name(), x + 6, y + 6, TEXT);
            ctx.drawTextWithShadow(textRenderer, COLLAPSED[i] ? "+" : "-", x + W - 11, y + 6, t.accent);
            if (COLLAPSED[i]) continue;

            int rowY = y + HEADER;
            for (Module m : SquareMenuClient.MODULES) {
                if (m.category != cat) continue;
                boolean hover = inside(mouseX, mouseY, x, rowY, W, ROW);
                ctx.fill(x, rowY, x + W, rowY + ROW, hover ? t.hover : t.body);
                if (m.enabled) ctx.fill(x, rowY, x + 2, rowY + ROW, t.accent);
                ctx.drawTextWithShadow(textRenderer, m.name, x + 7, rowY + 4, m.enabled ? t.accent : MUTED);
                rowY += ROW;
            }
            ctx.fill(x, rowY, x + W, rowY + 1, t.accent);
        }
        renderThemeBar(ctx, mouseX, mouseY);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private int barWidth() {
        return Theme.values().length * (SWATCH + GAP) + GAP;
    }

    private void renderThemeBar(DrawContext ctx, int mouseX, int mouseY) {
        Theme current = SquareMenuClient.theme;
        int x = (width - barWidth()) / 2, y = height - SWATCH - GAP * 2 - 4;
        ctx.fill(x, y, x + barWidth(), y + SWATCH + GAP * 2, current.header);
        String label = "Theme: " + current.title;

        int sx = x + GAP, sy = y + GAP;
        for (Theme t : Theme.values()) {
            if (t == current) ctx.fill(sx - 2, sy - 2, sx + SWATCH + 2, sy + SWATCH + 2, TEXT);
            ctx.fill(sx, sy, sx + SWATCH, sy + SWATCH, t.body);
            ctx.fill(sx + 4, sy + 4, sx + SWATCH - 4, sy + SWATCH - 4, t.accent);
            if (inside(mouseX, mouseY, sx, sy, SWATCH, SWATCH)) label = "Theme: " + t.title;
            sx += SWATCH + GAP;
        }
        ctx.drawCenteredTextWithShadow(textRenderer, label, width / 2, y - 12, TEXT);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();

        // панель тем нарисована поверх, поэтому проверяется первой
        int sx = (width - barWidth()) / 2 + GAP, sy = height - SWATCH - GAP - 4;
        for (Theme t : Theme.values()) {
            if (click.button() == 0 && inside(mx, my, sx, sy, SWATCH, SWATCH)) {
                SquareMenuClient.setTheme(t);
                return true;
            }
            sx += SWATCH + GAP;
        }

        // с конца: верхняя панель получает клик первой
        for (int i = POS.length - 1; i >= 0; i--) {
            int x = POS[i][0], y = POS[i][1];
            if (inside(mx, my, x, y, W, HEADER)) {
                if (click.button() == 1) {
                    COLLAPSED[i] = !COLLAPSED[i];
                } else {
                    dragging = i;
                    dragX = (int) mx - x;
                    dragY = (int) my - y;
                }
                return true;
            }
            if (COLLAPSED[i]) continue;
            int rowY = y + HEADER;
            for (Module m : SquareMenuClient.MODULES) {
                if (m.category.ordinal() != i) continue;
                if (inside(mx, my, x, rowY, W, ROW)) {
                    if (click.button() == 0) m.toggle(client);
                    return true;
                }
                rowY += ROW;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging >= 0) {
            POS[dragging][0] = Math.max(0, Math.min((int) click.x() - dragX, width - W));
            POS[dragging][1] = Math.max(0, Math.min((int) click.y() - dragY, height - HEADER));
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = -1;
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (SquareMenuClient.openKey.matchesKey(input)) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
