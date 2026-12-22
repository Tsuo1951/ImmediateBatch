package com.tsuo1951.immediatebatch.mixin.minecraft;

import com.tsuo1951.immediatebatch.render.InventoryBatch;
import com.tsuo1951.immediatebatch.render.ae2.AE2ItemBatch;
import com.tsuo1951.immediatebatch.render.ae2.AE2LabelBatch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Shadow
    protected int imageWidth;

    @Shadow
    protected boolean isQuickCrafting;

    @Shadow
    private ItemStack draggingItem;

    @Unique
    private final InventoryBatch immediatebatch$inventory =
            new InventoryBatch();

    @Unique
    private boolean immediatebatch$isSupportedScreen() {
        Class<?> screen = this.getClass();

        return screen == InventoryScreen.class
                || screen == ContainerScreen.class
                || screen == ShulkerBoxScreen.class;
    }

    @Inject(
            method = "render",
            at = @At("HEAD")
    )
    private void immediatebatch$beginInventory(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick,
            CallbackInfo ci
    ) {
        AbstractContainerScreen<?> screen =
                (AbstractContainerScreen<?>) (Object) this;

        boolean supported =
                immediatebatch$isSupportedScreen()
                && !isQuickCrafting
                && draggingItem.isEmpty()
                && screen.getMenu().getCarried().isEmpty();

        immediatebatch$inventory.begin(
                graphics,
                supported
        );

        AE2ItemBatch.begin(screen, graphics);
        AE2LabelBatch.begin(screen);
    }

    @Inject(
            method = "renderSlot",
            at = @At("HEAD"),
            cancellable = true
    )
    private void immediatebatch$collectSlot(
            GuiGraphics graphics,
            Slot slot,
            CallbackInfo ci
    ) {
        if (!immediatebatch$inventory.isActive()) {
            return;
        }

        if (slot.getClass() != Slot.class) {
            immediatebatch$inventory.flush();
            return;
        }

        if (immediatebatch$inventory.collect(
                graphics,
                slot,
                imageWidth
        )) {
            ci.cancel();
        }
    }

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/Slot;isHighlightable()Z",
                    shift = At.Shift.BEFORE
            )
    )
    private void immediatebatch$beforeHighlight(
            CallbackInfo ci
    ) {
        immediatebatch$inventory.flush();
        AE2ItemBatch.flushAll();
    }

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V",
                    shift = At.Shift.BEFORE
            )
    )
    private void immediatebatch$finishInventory(
            CallbackInfo ci
    ) {
        immediatebatch$inventory.end();

        AE2ItemBatch.end();
        AE2LabelBatch.end();
    }
}
