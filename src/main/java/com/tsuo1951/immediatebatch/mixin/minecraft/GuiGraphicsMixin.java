package com.tsuo1951.immediatebatch.mixin.minecraft;

import com.tsuo1951.immediatebatch.render.AdaptiveHudBatch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {

    @Inject(
            method = "innerBlit(Lnet/minecraft/resources/ResourceLocation;IIIIIFFFF)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void immediatebatch$batchBlit(
            ResourceLocation texture,
            int x1,
            int x2,
            int y1,
            int y2,
            int z,
            float u1,
            float u2,
            float v1,
            float v2,
            CallbackInfo ci
    ) {
        GuiGraphics graphics = (GuiGraphics) (Object) this;

        if (!AdaptiveHudBatch.isActive(graphics)) {
            return;
        }

        AdaptiveHudBatch.draw(
                graphics,
                texture,
                x1,
                x2,
                y1,
                y2,
                z,
                u1,
                u2,
                v1,
                v2
        );

        ci.cancel();
    }
}
