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

    private static final float UV_SCALE = 1.0F / 256.0F;

    private BufferBuilder buffer;
    private ResourceLocation texture;

    private boolean enabled;

    public void begin(boolean enabled) {
        if (texture != null) {
            buffer.end().release();
            texture = null;
        }

        this.enabled = enabled;
    }

    public void blit(
            GuiGraphics graphics,
            ResourceLocation next,
            int x,
            int y,
            int u,
            int v,
            int width,
            int height
    ) {
        if (!enabled) {
            graphics.blit(
                    next,
                    x,
                    y,
                    u,
                    v,
                    width,
                    height
            );
            return;
        }

        if (texture != next) {
            flush();

            if (buffer == null) {
                buffer = new BufferBuilder(2048);
            }

            buffer.begin(
                    VertexFormat.Mode.QUADS,
                    DefaultVertexFormat.POSITION_TEX
            );

            texture = next;
        }

        Matrix4f pose = graphics.pose().last().pose();

        float u0 = u * UV_SCALE;
        float v0 = v * UV_SCALE;

        float u1 = (u + width) * UV_SCALE;
        float v1 = (v + height) * UV_SCALE;

        int right = x + width;
        int bottom = y + height;

        buffer.vertex(pose, x, y, 0)
                .uv(u0, v0)
                .endVertex();

        buffer.vertex(pose, x, bottom, 0)
                .uv(u0, v1)
                .endVertex();

        buffer.vertex(pose, right, bottom, 0)
                .uv(u1, v1)
                .endVertex();

        buffer.vertex(pose, right, y, 0)
                .uv(u1, v0)
                .endVertex();
    }

    public void end() {
        enabled = false;
        flush();
    }

    private void flush() {
        if (texture == null) {
            return;
        }

        RenderSystem.setShaderTexture(0, texture);

        RenderSystem.setShader(
                GameRenderer::getPositionTexShader
        );

        BufferBuilder.RenderedBuffer data = buffer.end();

        texture = null;

        BufferUploader.drawWithShader(data);
    }
}
