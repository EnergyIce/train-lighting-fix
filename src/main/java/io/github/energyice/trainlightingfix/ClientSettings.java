package io.github.energyice.trainlightingfix;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import net.createmod.catnip.config.ui.BaseConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;

//The config screen, and applying changes to the trains already there. Client only.
final class ClientSettings {
    private static String applied;

    private ClientSettings() {}

    static void register(ModLoadingContext context) {
        Config.register(context);
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new BaseConfigScreen(parent, "trainlightingfix")));
        MinecraftForge.EVENT_BUS.addListener(ClientSettings::tick);
    }

    //Compared each tick: saving on the config screen fires no event
    private static void tick(TickEvent.ClientTickEvent event) {
        var level = Minecraft.getInstance().level;
        if (event.phase != TickEvent.Phase.END || level == null) return;
        String now = Config.get().enabled.get() + " " + Config.windows();
        if (now.equals(applied)) return;
        applied = now;
        for (var entity : level.entitiesForRendering()) {
            if (entity instanceof AbstractContraptionEntity contraption && contraption.getContraption() instanceof CarriageContraption carriage) {
                var client = carriage.getOrCreateClientContraptionLazy();
                client.invalidateStructure();
                client.invalidateChildren();
            }
        }
        if (!ModList.get().isLoaded("distanttrains")) return;
        try {
            Class.forName("io.github.energyice.distanttrains.CarriageLighting").getField("changed").setBoolean(null, true);
        } catch (ReflectiveOperationException ignored) {
            //A version without the hook, already warned about
        }
    }
}
