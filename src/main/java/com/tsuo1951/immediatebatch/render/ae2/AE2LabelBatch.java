package com.tsuo1951.immediatebatch.render.ae2;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.tsuo1951.immediatebatch.config.ImmediateBatchConfig;
import net.minecraft.client.renderer.MultiBufferSource;

import java.util.Map;

public final class AE2LabelBatch
        extends MultiBufferSource.BufferSource {

    private static final int BUFFER_SIZE = 16384;

    private static AE2LabelBatch instance;

    private static boolean active;

    private boolean pending;

    private AE2LabelBatch() {
        super(
                new BufferBuilder(BUFFER_SIZE),
                Map.of()
        );
    }

    public static void begin(Object screen) {
        if (active) {
            end();
        }

        if (!ImmediateBatchConfig.isAE2TextBatchingEnabled()) {
            return;
        }

        if (!isStorageScreen(screen)) {
            return;
        }

        active = true;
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

    public static boolean isActive() {
        return active;
    }

    public static MultiBufferSource.BufferSource acquire(
            BufferBuilder original
    ) {
        if (!active) {
            AE2ItemBatch.flush();

            return MultiBufferSource.immediate(original);
        }

        if (instance == null) {
            instance = new AE2LabelBatch();
        }

        instance.pending = true;

        return instance;
    }

    @Override
    public void endBatch() {
        if (!active) {
            super.endBatch();
            pending = false;
        }
    }

    public static void flush() {
        if (instance == null || !instance.pending) {
            return;
        }

        AE2ItemBatch.flush();

        instance.flushInternal();
    }

    private void flushInternal() {
        RenderSystem.disableBlend();

        try {
            super.endBatch();
        } finally {
            pending = false;
            RenderSystem.enableBlend();
        }
    }

    public static void end() {
        try {
            flush();
        } finally {
            active = false;
        }
    }
}
