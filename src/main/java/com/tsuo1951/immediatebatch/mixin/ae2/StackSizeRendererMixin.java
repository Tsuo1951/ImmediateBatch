package com.tsuo1951.immediatebatch.mixin.ae2;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.tsuo1951.immediatebatch.render.ae2.AE2LabelBatch;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(
        targets = "appeng.client.gui.me.common.StackSizeRenderer",
        remap = false
)
public abstract class StackSizeRendererMixin {

    @Redirect(
            method = "renderSizeLabel(Lorg/joml/Matrix4f;Lnet/minecraft/client/gui/Font;FFLjava/lang/String;Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/MultiBufferSource;immediate(Lcom/mojang/blaze3d/vertex/BufferBuilder;)Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;",
                    remap = true
            ),
            require = 0
    )
    private static MultiBufferSource.BufferSource
    immediatebatch$reuseLabelBuffer(
            BufferBuilder original
    ) {
        return AE2LabelBatch.acquire(original);
    }
}
