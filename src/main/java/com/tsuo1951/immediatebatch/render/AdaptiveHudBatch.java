package com.tsuo1951.immediatebatch.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public final class AdaptiveHudBatch {

    private static final int MAX_QUADS = 256;
    private static final int BUFFER_SIZE = 32768;

    private static final BufferBuilder BUFFER =
            new BufferBuilder(BUFFER_SIZE);

    private static GuiGraphics activeGraphics;
    private static ResourceLocation currentTexture;

    private static boolean active;
    private static boolean building;

    private static int quadCount;

    private static long totalQuads;
    private static long totalDrawCalls;
    private static long totalTextureSwitches;

    private AdaptiveHudBatch() {
    }

    public static void begin(GuiGraphics graphics) {
        if (active) {
            end();
        }

        active = true;
        activeGraphics = graphics;
        currentTexture = null;
        quadCount = 0;
    }

    public static boolean isActive(GuiGraphics graphics) {
        return active && activeGraphics == graphics;
    }

    public static void draw(
            GuiGraphics graphics,
            ResourceLocation texture,
            int x1,
            int x2,
            int y1,
            int y2,
            int z,
            float u1,
            float u2,
            float v1,
            float v2
    ) {
        if (building && !texture.equals(currentTexture)) {
            flush();
            totalTextureSwitches++;
        }

        if (quadCount >= MAX_QUADS) {
            flush();
        }

        if (!building) {
            currentTexture = texture;

            BUFFER.begin(
                    VertexFormat.Mode.QUADS,
                    DefaultVertexFormat.POSITION_TEX
            );

            building = true;
        }

        Matrix4f matrix = graphics.pose().last().pose();

        BUFFER.vertex(matrix, x1, y1, z)
                .uv(u1, v1)
                .endVertex();

        BUFFER.vertex(matrix, x1, y2, z)
                .uv(u1, v2)
                .endVertex();

        BUFFER.vertex(matrix, x2, y2, z)
                .uv(u2, v2)
                .endVertex();

        BUFFER.vertex(matrix, x2, y1, z)
                .uv(u2, v1)
                .endVertex();

        quadCount++;
        totalQuads++;
    }

    public static void flush() {
        if (!building) {
            return;
        }

        RenderSystem.setShaderTexture(0, currentTexture);
        RenderSystem.setShader(
                GameRenderer::getPositionTexShader
        );

        BufferBuilder.RenderedBuffer renderedBuffer =
                BUFFER.end();

        building = false;
        quadCount = 0;
        currentTexture = null;

        BufferUploader.drawWithShader(renderedBuffer);

        totalDrawCalls++;
    }

    public static void end() {
        if (!active) {
            return;
        }

        try {
            flush();
        } finally {
            active = false;
            activeGraphics = null;
        }
    }

    public static long getTotalQuads() {
        return totalQuads;
    }

    public static long getTotalDrawCalls() {
        return totalDrawCalls;
    }

    public static long getTotalTextureSwitches() {
        return totalTextureSwitches;
    }

    public static long getSavedDrawCalls() {
        return Math.max(0L, totalQuads - totalDrawCalls);
    }

    public static void resetStatistics() {
        totalQuads = 0L;
        totalDrawCalls = 0L;
        totalTextureSwitches = 0L;
    }
}
