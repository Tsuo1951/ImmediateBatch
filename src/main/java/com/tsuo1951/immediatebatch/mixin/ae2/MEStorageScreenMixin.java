package com.tsuo1951.immediatebatch.mixin.ae2;

import com.tsuo1951.immediatebatch.render.ae2.AE2ItemBatch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
        targets = "appeng.client.gui.me.common.MEStorageScreen",
        remap = false
)
public abstract class MEStorageScreenMixin {

    @Inject(
            method = {
                    "renderSlot(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;)V",
                    "m_280092_(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;)V"
            },
            at = @At("HEAD"),
            require = 0
    )
    private void immediatebatch$beginRepoSlot(
            GuiGraphics graphics,
            Slot slot,
            CallbackInfo ci
    ) {
        if (!AE2ItemBatch.isActive()) {
            return;
        }

        boolean repoSlot = slot.getClass()
                .getName()
                .equals("appeng.client.gui.me.common.RepoSlot");

        AE2ItemBatch.beginSlot(repoSlot);
    }

    @Inject(
            method = {
                    "renderSlot(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;)V",
                    "m_280092_(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;)V"
            },
            at = @At("RETURN"),
            require = 0
    )
    private void immediatebatch$endRepoSlot(
            GuiGraphics graphics,
            Slot slot,
            CallbackInfo ci
    ) {
        AE2ItemBatch.endSlot();
    }
}
