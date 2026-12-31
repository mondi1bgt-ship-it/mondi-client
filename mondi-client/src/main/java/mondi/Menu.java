package mondi;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class Menu extends Screen {
    private static final String[] NAMES = {"Tracers", "Nametags", "ESP Box", "Gracze", "Moby", "Zwierzęta"};
    private final float[] anim = new float[6];
    Menu() {
        super(Text.literal("Mondi"));
        for (int i = 0; i < 6; i++) anim[i] = get(i) ? 1 : 0;
    }
    private boolean get(int i) {
        Config c = Mondi.cfg;
        return switch (i) { case 0 -> c.tracers; case 1 -> c.nametags; case 2 -> c.esp;
            case 3 -> c.players; case 4 -> c.mobs; default -> c.animals; };
    }
    private void flip(int i) {
        Config c = Mondi.cfg;
        switch (i) { case 0 -> c.tracers ^= true; case 1 -> c.nametags ^= true; case 2 -> c.esp ^= true;
            case 3 -> c.players ^= true; case 4 -> c.mobs ^= true; default -> c.animals ^= true; }
    }
    private static void round(DrawContext g, int x, int y, int w, int h, int col) {
        g.fill(x + 2, y, x + w - 2, y + h, col);
        g.fill(x, y + 2, x + 2, y + h - 2, col);
        g.fill(x + w - 2, y + 2, x + w, y + h - 2, col);
    }
    @Override public void renderBackground(DrawContext g, int mx, int my, float d) {
        g.fill(0, 0, width, height, 0x90050509);
    }
    @Override public void render(DrawContext g, int mx, int my, float d) {
        super.render(g, mx, my, d);
        int x = width / 2 - 100, y = height / 2 - 95;
        round(g, x, y, 200, 190, 0xF2101019);
        g.fillGradient(x + 2, y, x + 198, y + 2, 0xFF8B5CF6, 0xFF22D3EE);
        g.drawCenteredTextWithShadow(textRenderer, "M O N D I", width / 2, y + 12, 0xFFC4B5FD);
        for (int i = 0; i < 6; i++) {
            int ry = y + 30 + i * 26;
            boolean hover = mx >= x + 8 && mx < x + 192 && my >= ry && my < ry + 22;
            round(g, x + 8, ry, 184, 22, hover ? 0xFF25253A : 0xFF191926);
            g.drawTextWithShadow(textRenderer, NAMES[i], x + 18, ry + 7, get(i) ? 0xFFFFFFFF : 0xFF8B8BA7);
            anim[i] += ((get(i) ? 1 : 0) - anim[i]) * Math.min(1, d * 0.5f);
            round(g, x + 158, ry + 5, 26, 12, get(i) ? 0xFF8B5CF6 : 0xFF3A3A50);
            round(g, x + 160 + (int) (anim[i] * 14), ry + 7, 8, 8, 0xFFFFFFFF);
        }
    }
    @Override public boolean mouseClicked(double mx, double my, int button) {
        int x = width / 2 - 100, y = height / 2 - 95;
        for (int i = 0; i < 6; i++) {
            int ry = y + 30 + i * 26;
            if (mx >= x + 8 && mx < x + 192 && my >= ry && my < ry + 22) { flip(i); return true; }
        }
        return super.mouseClicked(mx, my, button);
    }
    @Override public void close() { Mondi.cfg.save(); super.close(); }
    @Override public boolean shouldPause() { return false; }
}
