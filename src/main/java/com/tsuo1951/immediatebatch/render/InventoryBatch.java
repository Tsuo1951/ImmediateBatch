package com.tsuo1951.immediatebatch.render;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tsuo1951.immediatebatch.config.ImmediateBatchConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.ItemDecoratorHandler;
import org.joml.Matrix4f;

public final class InventoryBatch implements Runnable {

    private static final int CAPACITY = 128;

    private static final Matrix4f FLIP_Y =
            new Matrix4f().scaling(1.0F, -1.0F, 1.0F);

    private final ItemStack[] stacks =
            new ItemStack[CAPACITY];

    private final BakedModel[] models =
            new BakedModel[CAPACITY];

    private final int[] positionsX =
            new int[CAPACITY];

    private final int[] positionsY =
            new int[CAPACITY];

    private final int[] seeds =
            new int[CAPACITY];

    private GuiGraphics graphics;
    private Minecraft minecraft;
    private ItemRenderer itemRenderer;
    private Font font;

    private boolean active;
    private boolean itemBatching;
    private boolean textBatching;

    private int size;

    public void begin(
            GuiGraphics graphics,
            boolean supported
    ) {
        clear();

        if (!supported) {
            return;
        }

        itemBatching =
                ImmediateBatchConfig.isItemBatchingEnabled();

        textBatching =
                ImmediateBatchConfig.isTextBatchingEnabled();

        if (!itemBatching && !textBatching) {
            return;
        }

        minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {
            return;
        }

        this.graphics = graphics;
        this.itemRenderer = minecraft.getItemRenderer();
        this.font = minecraft.font;

        active = true;
    }

    public boolean isActive() {
        return active;
    }

    public boolean collect(
            GuiGraphics graphics,
            Slot slot,
            int imageWidth
    ) {
        if (!active || this.graphics != graphics) {
            return false;
        }

        ItemStack stack = slot.getItem();

        if (stack.isEmpty()) {
            if (slot.getNoItemIcon() != null) {
                flush();
            }

            return false;
        }

        if (!isCompatible(stack)) {
            flush();
            return false;
        }

        int seed = slot.x + slot.y * imageWidth;

        BakedModel model = null;

        if (itemBatching) {
            model = itemRenderer.getModel(
                    stack,
                    minecraft.level,
                    minecraft.player,
                    seed
            );

            if (model.getClass() != SimpleBakedModel.class
                    || model.isCustomRenderer()) {
                flush();
                return false;
            }
        }

        if (size >= CAPACITY) {
            flush();
        }

        stacks[size] = stack;
        models[size] = model;

        positionsX[size] = slot.x;
        positionsY[size] = slot.y;

        seeds[size] = seed;

        size++;

        return true;
    }

    private boolean isCompatible(ItemStack stack) {
        if (stack.hasFoil()
                || stack.isBarVisible()
                || stack.hasTag()) {
            return false;
        }

        if (stack.is(Items.TRIDENT)
                || stack.is(Items.SPYGLASS)
                || stack.is(Items.CLOCK)
                || stack.is(Items.COMPASS)
                || stack.is(Items.RECOVERY_COMPASS)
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

    public void flush() {
        if (!active || size == 0) {
            return;
        }

        PoseStack pose = graphics.pose();

        pose.pushPose();

        try {
            pose.translate(0.0F, 0.0F, 100.0F);

            if (itemBatching) {
                renderBatchedItems(pose);
            } else {
                renderVanillaItems();
            }

            if (textBatching) {
                renderBatchedText();
            } else {
                renderVanillaText();
            }

        } finally {
            pose.popPose();
            releaseEntries();
        }
    }

    private void renderBatchedItems(PoseStack pose) {
        boolean flatLighting = false;

        graphics.flush();

        try {
            for (int i = 0; i < size; i++) {
                BakedModel model = models[i];

                boolean requiresFlatLighting =
                        !model.usesBlockLight();

                if (requiresFlatLighting != flatLighting) {
                    if (i != 0) {
                        graphics.flush();
                    }

                    if (requiresFlatLighting) {
                        Lighting.setupForFlatItems();
                    } else {
                        Lighting.setupFor3DItems();
                    }

                    flatLighting = requiresFlatLighting;
                }

                renderModel(
                        pose,
                        stacks[i],
                        model,
                        positionsX[i],
                        positionsY[i]
                );
            }

            graphics.flush();

        } finally {
            if (flatLighting) {
                Lighting.setupFor3DItems();
            }
        }
    }

    private void renderModel(
            PoseStack pose,
            ItemStack stack,
            BakedModel model,
            int x,
            int y
    ) {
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

            itemRenderer.render(
                    stack,
                    ItemDisplayContext.GUI,
                    false,
                    pose,
                    graphics.bufferSource(),
                    LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY,
                    model
            );

        } finally {
            pose.popPose();
        }
    }

    private void renderVanillaItems() {
        for (int i = 0; i < size; i++) {
            graphics.renderItem(
                    stacks[i],
                    positionsX[i],
                    positionsY[i],
                    seeds[i]
            );
        }
    }

    @SuppressWarnings("deprecation")
    private void renderBatchedText() {
        graphics.drawManaged(this);
    }

    @Override
    public void run() {
        renderVanillaText();
    }

    private void renderVanillaText() {
        for (int i = 0; i < size; i++) {
            ItemStack stack = stacks[i];

            if (stack.getCount() == 1) {
                continue;
            }

            graphics.renderItemDecorations(
                    font,
                    stack,
                    positionsX[i],
                    positionsY[i],
                    null
            );
        }
    }

    private void releaseEntries() {
        for (int i = 0; i < size; i++) {
            stacks[i] = null;
            models[i] = null;
        }

        size = 0;
    }

    public void end() {
        try {
            flush();
        } finally {
            clear();
        }
    }

    private void clear() {
        releaseEntries();

        active = false;

        itemBatching = false;
        textBatching = false;

        graphics = null;
        minecraft = null;
        itemRenderer = null;
        font = null;
    }
}
