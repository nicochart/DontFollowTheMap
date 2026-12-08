package fr.factionbedrock.dontfollowthemap.mixin;

import fr.factionbedrock.dontfollowthemap.client.HerobrineFog;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The overworld fog, once vanilla is done with it (weather, boss bars): Herobrine watching or stalking the player makes it thicker.
 * 1.20.1 sets up every fog here: those of water, lava, powder snow, blindness and darkness stay as they are.
 */
@Mixin(FogRenderer.class)
public class FogRendererMixin
{
    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void dontfollowthemap$thickenWhileWatched(Camera camera, FogRenderer.FogMode mode, float renderDistance, boolean thickFog, float partialTick, CallbackInfo ci)
    {
        boolean blinded = camera.getEntity() instanceof LivingEntity living && (living.hasEffect(MobEffects.BLINDNESS) || living.hasEffect(MobEffects.DARKNESS));
        if (camera.getFluidInCamera() == FogType.NONE && !blinded) {HerobrineFog.apply(partialTick);}
    }
}
