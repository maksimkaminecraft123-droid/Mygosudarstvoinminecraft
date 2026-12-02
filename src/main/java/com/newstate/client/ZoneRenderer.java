package com.newstate.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newstate.item.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import org.joml.Matrix4f;

/** Рисует полупрозрачную ярко-зелёную границу территории 128x128, пока флаг в руке. */
public class ZoneRenderer {
    public static final int SIZE = 128;
    private static final int WALL_HEIGHT = 3;           // высота зелёных блоков над землёй
    private static final float R = 0.1f, G = 1.0f, B = 0.2f, A = 0.38f;

    private static int quads;

    public static void init() {
        WorldRenderEvents.LAST.register(ZoneRenderer::render);
    }

    private static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity player = mc.player;
        ClientWorld world = mc.world;
        if (player == null || world == null) return;
        if (!player.getMainHandStack().isOf(ModItems.STATE_FLAG)
                && !player.getOffHandStack().isOf(ModItems.STATE_FLAG)) return;

        // Территория центрируется на игроке (на шаге 2 фиксируем при основании)
        int minX = player.getBlockX() - SIZE / 2;
        int minZ = player.getBlockZ() - SIZE / 2;
        int maxX = minX + SIZE - 1;
        int maxZ = minZ + SIZE - 1;

        Vec3d cam = ctx.camera().getPos();
        MatrixStack ms = ctx.matrixStack();
        ms.push();
        ms.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = ms.peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        quads = 0;

        for (int x = minX; x <= maxX; x++) {
            column(world, buf, m, x, minZ);
            column(world, buf, m, x, maxZ);
        }
        for (int z = minZ + 1; z < maxZ; z++) {
            column(world, buf, m, minX, z);
            column(world, buf, m, maxX, z);
        }

        if (quads > 0) {
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        ms.pop();
    }

    private static void column(ClientWorld world, BufferBuilder b, Matrix4f m, int x, int z) {
        if (!world.isChunkLoaded(x >> 4, z >> 4)) return;
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        box(b, m, x, y, z, x + 1, y + WALL_HEIGHT, z + 1);
    }

    /** Куб без нижней грани. */
    private static void box(BufferBuilder b, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2) {
        quad(b, m, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2); // верх
        quad(b, m, x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1); // север
        quad(b, m, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2); // юг
        quad(b, m, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1); // запад
        quad(b, m, x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1); // восток
    }

    private static void quad(BufferBuilder b, Matrix4f m,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {
        b.vertex(m, ax, ay, az).color(R, G, B, A);
        b.vertex(m, bx, by, bz).color(R, G, B, A);
        b.vertex(m, cx, cy, cz).color(R, G, B, A);
        b.vertex(m, dx, dy, dz).color(R, G, B, A);
        quads++;
    }
}
