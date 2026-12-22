package com.tsuo1951.immediatebatch.render.ae2;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tsuo1951.immediatebatch.config.ImmediateBatchConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.ItemDecoratorHandler;
import org.joml.Matrix4f;

import java.util.Map;

public final class AE2ItemBatch {

    private static final int BUFFER_SIZE = 65536;
    private static final int MAX_ITEMS = 128;

    private static final Matrix4f FLIP_Y =
            new Matrix4f().scaling(1.0F, -1.0F, 1.0F);

    private static ItemBuffers buffers;

    private static Minecraft minecraft;
    private static ItemRenderer renderer;
    private static GuiGraphics graphics;

    private static boolean active;
    private static boolean renderingSlot;
    private static boolean flatLighting;

    private static int itemCount;

    private AE2ItemBatch() {
    }

    public static void begin(
            Object screen,
            GuiGraphics guiGraphics
    ) {
        if (active) {
            end();
        }

        if (!ImmediateBatchConfig.isAE2ItemBatchingEnabled()) {
            return;
        }

        if (!isStorageScreen(screen)) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null) {
            return;
        }

        minecraft = mc;
        renderer = mc.getItemRenderer();
        graphics = guiGraphics;

        active = true;
        renderingSlot = false;
        itemCount = 0;
    }

    private static boolean isStorageScreen(Object screen) {
        Class<?> type = screen.getClass();

        while (type != null) {
            if (type.getName().equals(
                    "appeng.client.gui.me.common.MEStorageScreen"
            )) {
                return true;
            }

            type = type.getSuperclass();
        }

        return false;
    }

    public static void beginSlot(boolean repoSlot) {
        if (!active) {
            return;
        }

        if (!repoSlot) {
            flushAll();
        }

        renderingSlot = repoSlot;
    }

    public static void endSlot() {
        renderingSlot = false;
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean hasPendingItems() {
        return itemCount > 0;
    }

    public static void render(
            GuiGraphics guiGraphics,
            ItemStack stack,
            int x,
            int y
    ) {
        if (!active
                || !renderingSlot
                || graphics != guiGraphics) {
            guiGraphics.renderItem(stack, x, y);
            return;
        }

        if (stack.isEmpty()) {
            return;
        }

        if (!isCompatible(stack)) {
            flushAll();
            guiGraphics.renderItem(stack, x, y);
            return;
        }

        BakedModel model = renderer.getModel(
                stack,
                minecraft.level,
                minecraft.player,
                0
        );

        if (model.getClass() != SimpleBakedModel.class
                || model.isCustomRenderer()) {
            flushAll();
            guiGraphics.renderItem(stack, x, y);
            return;
        }

        boolean flat = !model.usesBlockLight();

        if (itemCount > 0 && flatLighting != flat) {
            flushAll();
        }

        if (itemCount >= MAX_ITEMS) {
            flushAll();
        }

        if (buffers == null) {
            buffers = new ItemBuffers();
        }

        flatLighting = flat;

        PoseStack pose = guiGraphics.pose();

        pose.pushPose();

        try {
            pose.translate(
                    x + 8.0F,
                    y + 8.0F,
                    150.0F
            );

            pose.mulPoseMatrix(FLIP_Y);

            pose.scale(
                    16.0F,
                    16.0F,
                    16.0F
            );

            renderer.render(
                    stack,
                    ItemDisplayContext.GUI,
                    false,
                    pose,
                    buffers,
                    LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY,
                    model
            );

            itemCount++;

        } catch (RuntimeException exception) {
            buffers = null;
            itemCount = 0;
            active = false;
            throw exception;
        } finally {
            pose.popPose();
        }
    }

    private static boolean isCompatible(ItemStack stack) {
        if (stack.hasFoil()
                || stack.isBarVisible()
                || stack.hasTag()) {
            return false;
        }

        if (stack.is(Items.CLOCK)
                || stack.is(Items.COMPASS)
                || stack.is(Items.RECOVERY_COMPASS)
                || stack.is(Items.TRIDENT)
                || stack.is(Items.SPYGLASS)
                || stack.is(Items.FILLED_MAP)) {
            return false;
        }

        if (minecraft.player.getCooldowns()
                .isOnCooldown(stack.getItem())) {
            return false;
        }

        return ItemDecoratorHandler.of(stack)
                == ItemDecoratorHandler.of(ItemStack.EMPTY);
    }

    public static void flush() {
        if (itemCount == 0 || buffers == null) {
            return;
        }

        try {
            buffers.endBatch();
        } finally {
            itemCount = 0;
        }
    }

    public static void flushAll() {
        flush();
        AE2LabelBatch.flush();
    }

    public static void end() {
        try {
            flush();
        } finally {
            active = false;
            renderingSlot = false;
            itemCount = 0;

            minecraft = null;
            renderer = null;
            graphics = null;
        }
    }

    private static final class ItemBuffers
            extends MultiBufferSource.BufferSource {

        private ItemBuffers() {
            super(
                    new BufferBuilder(BUFFER_SIZE),
                    Map.of()
            );
        }

        @Override
        public void endBatch(RenderType type) {
            if (flatLighting) {
                Lighting.setupForFlatItems();
            } else {
                Lighting.setupFor3DItems();
            }

            RenderSystem.disableDepthTest();

            try {
                super.endBatch(type);
            } finally {
                RenderSystem.enableDepthTest();

                if (flatLighting) {
                    Lighting.setupFor3DItems();
                }
            }
        }
    }
}
