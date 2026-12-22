package com.tsuo1951.immediatebatch.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ImmediateBatchConfig {

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLED;

    public static final ForgeConfigSpec.BooleanValue ADAPTIVE_HUD_BATCHING;
    public static final ForgeConfigSpec.BooleanValue FOOD_BATCHING;
    public static final ForgeConfigSpec.BooleanValue ARMOR_BATCHING;

    public static final ForgeConfigSpec.BooleanValue ITEM_BATCHING;
    public static final ForgeConfigSpec.BooleanValue TEXT_BATCHING;

    static {
        ForgeConfigSpec.Builder builder =
                new ForgeConfigSpec.Builder();

        builder.push("general");

        ENABLED = builder
                .comment("Enable all ImmediateBatch optimizations.")
                .define("enabled", true);

        builder.pop();

        builder.push("hud");

        ADAPTIVE_HUD_BATCHING = builder
                .comment("Enable Adaptive HUD Batching.")
                .define("adaptive_hud_batching", true);

        FOOD_BATCHING = builder
                .comment("Enable food bar batching.")
                .define("food_batching", true);

        ARMOR_BATCHING = builder
                .comment("Enable armor bar batching.")
                .define("armor_batching", true);

        builder.pop();

        builder.push("inventory");

        ITEM_BATCHING = builder
                .comment(
                        "Enable inventory item batching.",
                        "Groups compatible item models.",
                        "Experimental optimization."
                )
                .define("item_batching", true);

        TEXT_BATCHING = builder
                .comment(
                        "Enable inventory text batching.",
                        "Groups compatible item stack counts.",
                        "Experimental optimization."
                )
                .define("text_batching", true);

        builder.pop();

        SPEC = builder.build();
    }

    public static boolean isHudBatchingEnabled() {
        return ENABLED.get()
                && ADAPTIVE_HUD_BATCHING.get();
    }

    public static boolean isFoodBatchingEnabled() {
        return isHudBatchingEnabled()
                && FOOD_BATCHING.get();
    }

    public static boolean isArmorBatchingEnabled() {
        return isHudBatchingEnabled()
                && ARMOR_BATCHING.get();
    }

    public static boolean isItemBatchingEnabled() {
        return ENABLED.get()
                && ITEM_BATCHING.get();
    }

    public static boolean isTextBatchingEnabled() {
        return ENABLED.get()
                && TEXT_BATCHING.get();
    }

    private ImmediateBatchConfig() {
    }
}
