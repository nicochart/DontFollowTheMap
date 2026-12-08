package fr.factionbedrock.dontfollowthemap.mixin;

import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import fr.factionbedrock.dontfollowthemap.client.HauntedScreen;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The old film over the level (client/HauntedScreen, post effect dontfollowthemap:haunted): 1.21.11 has no post effects of the player's own,
 * so it is drawn right after the level, before the effect of the entity a spectator looks through.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererPostEffectMixin
{
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private CrossFrameResourcePool resourcePool;

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V", shift = At.Shift.AFTER))
    private void dontfollowthemap$drawHauntedScreen(DeltaTracker deltaTracker, boolean advanceGameTime, CallbackInfo ci)
    {
        if (!HauntedScreen.isDrawn()) {return;}
        PostChain effect = this.minecraft.getShaderManager().getPostChain(HauntedScreen.EFFECT, LevelTargetBundle.MAIN_TARGETS);
        if (effect != null) {effect.process(this.minecraft.getMainRenderTarget(), this.resourcePool);}
    }
}
