package io.github.energyice.trainlightingfix.mixin;

import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.render.ClientContraption;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import io.github.energyice.trainlightingfix.Carriages;
import io.github.energyice.trainlightingfix.Config;
import io.github.energyice.trainlightingfix.TrainWorld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//Gives a train carriage's virtual world its light, again whenever its blocks change
@Mixin(value = ClientContraption.class, remap = false)
public abstract class ClientContraptionMixin {
    @Shadow
    @Final
    private Contraption contraption;
    @Shadow
    @Final
    private VirtualRenderWorld renderLevel;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void trainlightingfix$attach(Contraption contraption, CallbackInfo ci) {
        trainlightingfix$light();
    }

    @Inject(method = "invalidateStructure", at = @At("HEAD"))
    private void trainlightingfix$rebuild(CallbackInfo ci) {
        trainlightingfix$light();
    }

    @Unique
    private void trainlightingfix$light() {
        //invalidateStructure can run while the constructor is still filling the world
        if (renderLevel == null || !(contraption instanceof CarriageContraption)) return;
        VirtualRenderWorld world = renderLevel;
        Contraption carriage = contraption;
        if (!Config.get().enabled.get()) {
            ((TrainWorld) world).trainlightingfix$light(null);
            return;
        }
        ((TrainWorld) world).trainlightingfix$light(() -> Carriages.lightMap(world, carriage.getBlocks().keySet()));
    }
}
