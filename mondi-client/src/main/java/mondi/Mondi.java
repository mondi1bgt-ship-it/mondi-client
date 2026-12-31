package mondi;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.*;
import net.minecraft.entity.*;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.*;
import org.joml.*;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class Mondi implements ClientModInitializer {
    public static Config cfg = Config.load();
    private final List<Tag> tags = new ArrayList<>();
    private record Tag(float x, float y, String name, float hp, float max, int dist) {}

    @Override public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("Mondi menu", GLFW.GLFW_KEY_RIGHT_SHIFT, "Mondi Client"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) mc.setScreen(new Menu());
        });
        WorldRenderEvents.AFTER_TRANSLUCENT.register(this::world);
        HudRenderCallback.EVENT.register((ctx, tick) -> hud(ctx));
    }

    private static int color(Entity e) {
        if (e instanceof PlayerEntity) return cfg.players ? 0xFF8B5CF6 : 0;
        if (e instanceof Monster) return cfg.mobs ? 0xFFFB7185 : 0;
        if (e instanceof PassiveEntity) return cfg.animals ? 0xFF34D399 : 0;
        return 0;
    }

    private void world(WorldRenderContext c) {
        tags.clear();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;
        float td = c.tickCounter().getTickDelta(false);
        Vec3d cam = c.camera().getPos();
        Matrix4f model = c.matrixStack().peek().getPositionMatrix();
        Matrix4f proj = new Matrix4f(c.projectionMatrix()).mul(RenderSystem.getModelViewMatrix()).mul(model);
        Vec3d start = Vec3d.fromPolar(c.camera().getPitch(), c.camera().getYaw());
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !(e instanceof LivingEntity l) || !l.isAlive()) continue;
            int col = color(e);
            if (col == 0) continue;
            Vec3d p = e.getLerpedPos(td).subtract(cam);
            if (cfg.tracers) line(buf, model, start, p.add(0, e.getHeight() / 2, 0), col);
            if (cfg.esp) box(buf, model, p, e.getWidth() / 2, e.getHeight(), col);
            if (cfg.nametags && e instanceof PlayerEntity) {
                Vector4f v = new Vector4f((float) p.x, (float) (p.y + e.getHeight() + 0.4), (float) p.z, 1).mul(proj);
                if (v.w <= 0) continue;
                float x = (v.x / v.w + 1) / 2 * mc.getWindow().getScaledWidth();
                float y = (1 - v.y / v.w) / 2 * mc.getWindow().getScaledHeight();
                tags.add(new Tag(x, y, e.getName().getString(), l.getHealth() + l.getAbsorptionAmount(),
                    l.getMaxHealth(), (int) mc.player.distanceTo(e)));
            }
        }
        BuiltBuffer built = buf.endNullable();
        if (built == null) return;
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.disableDepthTest();
        BufferRenderer.drawWithGlobalProgram(built);
        RenderSystem.enableDepthTest();
    }

    private static void line(BufferBuilder b, Matrix4f m, Vec3d a, Vec3d z, int col) {
        b.vertex(m, (float) a.x, (float) a.y, (float) a.z).color(col);
        b.vertex(m, (float) z.x, (float) z.y, (float) z.z).color(col);
    }

    private static void box(BufferBuilder b, Matrix4f m, Vec3d p, double r, double h, int col) {
        Vec3d[] v = new Vec3d[8];
        for (int i = 0; i < 8; i++)
            v[i] = p.add((i & 1) == 0 ? -r : r, (i & 2) == 0 ? 0 : h, (i & 4) == 0 ? -r : r);
        for (int i = 0; i < 8; i++)
            for (int bit = 1; bit < 8; bit <<= 1)
                if ((i & bit) == 0) line(b, m, v[i], v[i | bit], col);
    }

    private void hud(DrawContext g) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden) return;
        g.fill(6, 6, 96, 22, 0xCC0F0F17);
        g.fillGradient(6, 6, 8, 22, 0xFF8B5CF6, 0xFF22D3EE);
        g.drawTextWithShadow(mc.textRenderer, "MONDI CLIENT", 14, 10, 0xFFFFFFFF);
        if (!cfg.nametags) return;
        for (Tag t : tags) {
            String s = t.name + "  " + (int) java.lang.Math.ceil(t.hp) + " HP  " + t.dist + "m";
            int w = mc.textRenderer.getWidth(s) + 10, x = (int) t.x - w / 2, y = (int) t.y - 16;
            float f = java.lang.Math.min(1, t.hp / t.max);
            g.fill(x, y, x + w, y + 14, 0xC00F0F17);
            g.fill(x, y + 13, x + (int) (w * f), y + 15, f > 0.6f ? 0xFF34D399 : f > 0.3f ? 0xFFFBBF24 : 0xFFFB7185);
            g.drawTextWithShadow(mc.textRenderer, s, x + 5, y + 3, 0xFFFFFFFF);
        }
    }
}
