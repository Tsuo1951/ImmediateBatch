package com.tsuo1951.immediatebatch.mixin.forge;

import com.tsuo1951.immediatebatch.config.ImmediateBatchConfig;
import com.tsuo1951.immediatebatch.render.AdaptiveHudBatch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ForgeGui.class, remap = false)
public abstract class ForgeGuiMixin {

    @Unique
    private final AdaptiveHudBatch immediatebatch$hud =
            new AdaptiveHudBatch();

    @Inject(
            method = "renderFood",
            at = @At("HEAD")
    )
    private void immediatebatch$beginFood(
            CallbackInfo ci
    ) {
        immediatebatch$hud.begin(
                ImmediateBatchConfig.isFoodBatchingEnabled()
        );
    }

    @Inject(
            method = "renderArmor",
            at = @At("HEAD")
    )
    private void immediatebatch$beginArmor(
            CallbackInfo ci
    ) {
        immediatebatch$hud.begin(
                ImmediateBatchConfig.isArmorBatchingEnabled()
        );
    }

    @Redirect(
            method = {
                    "renderFood",
                    "renderArmor"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V",
                    remap = true
            ),
            require = 6
    )
    private void immediatebatch$blit(
            GuiGraphics graphics,
            ResourceLocation texture,
            int x,
            int y,
            int u,
            int v,
            int width,
            int height
    ) {
        immediatebatch$hud.blit(
                graphics,
                texture,
                x,
                y,
                u,
                v,
                width,
                height
        );
    }

    @Inject(
            method = {
                    "renderFood",
                    "renderArmor"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;disableBlend()V",
                    shift = At.Shift.BEFORE,
                    remap = false
            ),
            require = 2
    )
    private void immediatebatch$finish(
            CallbackInfo ci
    ) {
        immediatebatch$hud.end();
    }
}
