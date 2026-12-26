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
    public final ConfigBool litWindows = b(true, "litWindows",
            "Windows of a lit carriage glow when seen from outside.");
    public final ConfigInt windowBrightness = i(100, 10, 100, "windowBrightness",
            "How bright those windows are, in percent of the light inside.");

    @Override
    public String getName() {
        return "client";
    }

    public static Config get() {
        return instance;
    }

    //How bright windows are, 0 when they don't glow
    static float windows() {
        return instance.litWindows.get() ? instance.windowBrightness.get() / 100f : 0;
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
