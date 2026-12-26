package io.github.energyice.trainlightingfix;

import net.createmod.catnip.config.ConfigBase;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

//trainlightingfix-client.toml in Create's style (Catnip, bundled with Create), edited on Create's config screen behind
// the Config button in the mod list
public final class Config extends ConfigBase {
    private static Config instance;

    public final ConfigBool enabled = b(true, "enabled",
            "Lamps light a train's inside and windows only. Off: trains are lit as without this mod.");

    @Override
    public String getName() {
        return "client";
    }

    public static Config get() {
        return instance;
    }

    static void register(ModLoadingContext context) {
        Config config = new Config();
        config.specification = new ForgeConfigSpec.Builder().configure(builder -> {
            config.registerAll(builder);
            return config;
        }).getRight();
        context.registerConfig(ModConfig.Type.CLIENT, config.specification);
        instance = config;
    }
}
