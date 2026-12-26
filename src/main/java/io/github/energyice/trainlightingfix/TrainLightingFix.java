package io.github.energyice.trainlightingfix;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

import java.util.Set;
import java.util.function.BiFunction;

//Loaded trains are handled by the mixins. Distant Trains, if installed, is told how to light its carriages, by
// reflection: neither mod needs the other.
@Mod("trainlightingfix")
public class TrainLightingFix {
    private static final Logger LOGGER = LogUtils.getLogger();

    public TrainLightingFix() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(TrainLightingFix::lightDistantTrains));
        bus.addListener((TextureStitchEvent.Post event) -> Carriages.clearTextures());
        if (FMLEnvironment.dist.isClient()) ClientSettings.register(ModLoadingContext.get());
    }

    private static void lightDistantTrains() {
        if (!ModList.get().isLoaded("distanttrains")) return;
        BiFunction<BlockAndTintGetter, Set<BlockPos>, BlockAndTintGetter> provider =
                (level, positions) -> Config.get().enabled.get()
                        ? new LitLevel(level, Carriages.lightMap(level, positions)) : level;
        try {
            Class.forName("io.github.energyice.distanttrains.CarriageLighting").getField("provider").set(null, provider);
        } catch (ReflectiveOperationException e) {
            LOGGER.warn("This Create: Distant Trains version can't be lit, only loaded trains are");
        }
    }
}
