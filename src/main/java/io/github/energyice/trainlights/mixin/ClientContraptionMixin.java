package io.github.energyice.trainlights.mixin;

import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.render.ClientContraption;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import io.github.energyice.trainlights.Carriages;
import io.github.energyice.trainlights.TrainWorld;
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
    private void trainlights$attach(Contraption contraption, CallbackInfo ci) {
        trainlights$light();
    }

    @Inject(method = "invalidateStructure", at = @At("HEAD"))
    private void trainlights$rebuild(CallbackInfo ci) {
        trainlights$light();
    }

    @Unique
    private void trainlights$light() {
        //invalidateStructure can run while the constructor is still filling the world
        if (renderLevel == null || !(contraption instanceof CarriageContraption)) return;
        VirtualRenderWorld world = renderLevel;
        Contraption carriage = contraption;
        ((TrainWorld) world).trainlights$light(() -> Carriages.lightMap(world, carriage.getBlocks().keySet()));
    }
}
