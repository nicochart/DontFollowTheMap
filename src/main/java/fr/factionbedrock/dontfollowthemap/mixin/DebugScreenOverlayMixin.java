package fr.factionbedrock.dontfollowthemap.mixin;

import fr.factionbedrock.dontfollowthemap.client.ScrambledCoordinates;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** The debug screen's coordinates lie while something of Herobrine's is around (client/ScrambledCoordinates). */
@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenOverlayMixin
{
    @Inject(method = "getGameInformation", at = @At("RETURN"), cancellable = true)
    private void dontfollowthemap$scramble(CallbackInfoReturnable<List<String>> cir)
    {
        if (ScrambledCoordinates.isActive()) {cir.setReturnValue(ScrambledCoordinates.scramble(cir.getReturnValue()));}
    }
}
