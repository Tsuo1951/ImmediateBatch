package com.tsuo1951.immediatebatch.mixin.forge;

import com.tsuo1951.immediatebatch.config.ImmediateBatchConfig;
import com.tsuo1951.immediatebatch.render.AdaptiveHudBatch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ForgeGui.class, remap = false)
public abstract class ForgeGuiMixin {

    @Inject(
            method = "renderFood",
            at = @At("HEAD")
    )
    private void immediatebatch$beginFood(
            int width,
            int height,
            GuiGraphics graphics,
            CallbackInfo ci
    ) {
        if (ImmediateBatchConfig.isFoodBatchingEnabled()) {
            AdaptiveHudBatch.begin(graphics);
        }
    }

    @Inject(
            method = "renderArmor",
            at = @At("HEAD")
    )
    private void immediatebatch$beginArmor(
            GuiGraphics graphics,
            int width,
            int height,
            CallbackInfo ci
    ) {
        if (ImmediateBatchConfig.isArmorBatchingEnabled()) {
            AdaptiveHudBatch.begin(graphics);
        }
    }

    @Inject(
            method = {"renderFood", "renderArmor"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;disableBlend()V",
                    shift = At.Shift.BEFORE,
                    remap = false
            ),
            require = 2
    )
    private void immediatebatch$finishBatch(
            CallbackInfo ci
    ) {
        AdaptiveHudBatch.end();
    }

    @Inject(
            method = {"renderFood", "renderArmor"},
            at = @At("RETURN")
    )
    private void immediatebatch$ensureBatchClosed(
            CallbackInfo ci
    ) {
        AdaptiveHudBatch.end();
    }
}
