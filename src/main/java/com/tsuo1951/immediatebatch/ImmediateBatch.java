package com.tsuo1951.immediatebatch;

import com.tsuo1951.immediatebatch.config.ImmediateBatchConfig;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(ImmediateBatch.MOD_ID)
public final class ImmediateBatch {

    public static final String MOD_ID = "immediatebatch";

    public ImmediateBatch() {
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.CLIENT,
                ImmediateBatchConfig.SPEC,
                MOD_ID + "-client.toml"
        );
    }
}
