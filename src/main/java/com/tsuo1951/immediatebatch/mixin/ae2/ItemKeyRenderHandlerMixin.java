package com.tsuo1951.immediatebatch.mixin.ae2;

import com.tsuo1951.immediatebatch.render.ae2.AE2ItemBatch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(
        targets = "appeng.init.client.InitStackRenderHandlers$ItemKeyRenderHandler",
        remap = false
)
public abstract class ItemKeyRenderHandlerMixin {

    @Redirect(
            method = "drawInGui(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/GuiGraphics;IILappeng/api/stacks/AEItemKey;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;II)V",
                    remap = true
            ),
            require = 0
    )
    private void immediatebatch$renderAE2Item(
            GuiGraphics graphics,
            ItemStack stack,
            int x,
            int y
    ) {
        AE2ItemBatch.render(
                graphics,
                stack,
                x,
                y
        );
    }
}
