package com.antirai.xealix.module.visual;

import com.antirai.xealix.module.Module;
import com.antirai.xealix.render.MonochromeTheme;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Matrix4f;

public class StorageEspModule extends Module {

    private static final int CHUNK_RADIUS = 4;

    public StorageEspModule() {
        super("StorageESP", "Подсветка сундуков, шалкеров и эндер-сундуков белым контуром", true);
    }

    @Override
    public void onWorldRender(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) {
            return;
        }

        Vec3d camPos = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();
        matrices.push();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        ChunkPos playerChunk = client.player.getChunkPos();
        for (int cx = playerChunk.x - CHUNK_RADIUS; cx <= playerChunk.x + CHUNK_RADIUS; cx++) {
            for (int cz = playerChunk.z - CHUNK_RADIUS; cz <= playerChunk.z + CHUNK_RADIUS; cz++) {
                WorldChunk chunk = client.world.getChunk(cx, cz);
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (isStorage(blockEntity)) {
                        drawBoxOutline(matrices.peek().getPositionMatrix(), buffer, blockEntity.getPos(), MonochromeTheme.ESP_BOX_WHITE);
                    }
                }
            }
        }

        tessellator.draw();

        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        matrices.pop();
    }

    private boolean isStorage(BlockEntity entity) {
        return entity instanceof ChestBlockEntity
                || entity instanceof ShulkerBoxBlockEntity
                || entity instanceof EnderChestBlockEntity;
    }

    private void drawBoxOutline(Matrix4f matrix, BufferBuilder buffer, BlockPos pos, int argb) {
        Box box = new Box(pos);
        float a = ((argb >> 24) & 0xFF) / 255f;
        float r = ((argb >> 16) & 0xFF) / 255f;
        float g = ((argb >> 8) & 0xFF) / 255f;
        float b = (argb & 0xFF) / 255f;

        float x1 = (float) box.minX, y1 = (float) box.minY, z1 = (float) box.minZ;
        float x2 = (float) box.maxX, y2 = (float) box.maxY, z2 = (float) box.maxZ;

        line(matrix, buffer, x1, y1, z1, x2, y1, z1, r, g, b, a);
        line(matrix, buffer, x2, y1, z1, x2, y1, z2, r, g, b, a);
        line(matrix, buffer, x2, y1, z2, x1, y1, z2, r, g, b, a);
        line(matrix, buffer, x1, y1, z2, x1, y1, z1, r, g, b, a);

        line(matrix, buffer, x1, y2, z1, x2, y2, z1, r, g, b, a);
        line(matrix, buffer, x2, y2, z1, x2, y2, z2, r, g, b, a);
        line(matrix, buffer, x2, y2, z2, x1, y2, z2, r, g, b, a);
        line(matrix, buffer, x1, y2, z2, x1, y2, z1, r, g, b, a);

        line(matrix, buffer, x1, y1, z1, x1, y2, z1, r, g, b, a);
        line(matrix, buffer, x2, y1, z1, x2, y2, z1, r, g, b, a);
        line(matrix, buffer, x2, y1, z2, x2, y2, z2, r, g, b, a);
        line(matrix, buffer, x1, y1, z2, x1, y2, z2, r, g, b, a);
    }

    private void line(Matrix4f m, BufferBuilder b, float x1, float y1, float z1, float x2, float y2, float z2,
                      float r, float g, float bCol, float a) {
        b.vertex(m, x1, y1, z1).color(r, g, bCol, a).next();
        b.vertex(m, x2, y2, z2).color(r, g, bCol, a).next();
    }
}
