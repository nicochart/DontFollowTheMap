package fr.factionbedrock.dontfollowthemap.mixin;

import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.systems.RenderSystem;
import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import fr.factionbedrock.dontfollowthemap.client.HauntedScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;

/**
 * The old film over the level (client/HauntedScreen, post chain dontfollowthemap:shaders/post/haunted.json): 1.20.1 has no post effects of the player's own,
 * so it is drawn right after the level, before the effect of the entity a spectator looks through.
 * The game renderer keeps it as it keeps that one: made the first time it is drawn, sized with the window, dropped when the shaders are reloaded.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererPostEffectMixin
{
    @Shadow @Final Minecraft minecraft;
    @Unique @Nullable private PostChain dontfollowthemap$hauntedScreen;
    /** It couldn't be made (a broken resource pack): not tried again before the next reload. */
    @Unique private boolean dontfollowthemap$broken;

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V", shift = At.Shift.AFTER))
    private void dontfollowthemap$drawHauntedScreen(float partialTick, long nanoTime, boolean renderLevel, CallbackInfo ci)
    {
        if (!HauntedScreen.isDrawn()) {return;}
        PostChain effect = this.dontfollowthemap$hauntedScreen();
        if (effect == null) {return;}
        for (PostPass pass : ((PostChainMixin) effect).dontfollowthemap$getPasses())
        {
            pass.getEffect().safeGetUniform("Strength").set(HauntedScreen.shown());
            pass.getEffect().safeGetUniform("GameTime").set(RenderSystem.getShaderGameTime());
        }
        //as the game draws its own
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.resetTextureMatrix();
        effect.process(partialTick);
    }

    @Unique @Nullable private PostChain dontfollowthemap$hauntedScreen()
    {
        if (this.dontfollowthemap$hauntedScreen != null || this.dontfollowthemap$broken) {return this.dontfollowthemap$hauntedScreen;}
        try
        {
            this.dontfollowthemap$hauntedScreen = new PostChain(this.minecraft.getTextureManager(), this.minecraft.getResourceManager(), this.minecraft.getMainRenderTarget(), HauntedScreen.EFFECT);
            this.dontfollowthemap$hauntedScreen.resize(this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight());
        }
        catch (IOException | JsonSyntaxException e)
        {
            DontFollowTheMap.LOGGER.warn("Failed to load shader: {}", HauntedScreen.EFFECT, e);
            this.dontfollowthemap$broken = true;
        }
        return this.dontfollowthemap$hauntedScreen;
    }

    @Inject(method = "resize", at = @At("TAIL"))
    private void dontfollowthemap$resizeHauntedScreen(int width, int height, CallbackInfo ci)
    {
        if (this.dontfollowthemap$hauntedScreen != null) {this.dontfollowthemap$hauntedScreen.resize(width, height);}
    }

    @Inject(method = "reloadShaders", at = @At("TAIL"))
    private void dontfollowthemap$dropHauntedScreen(ResourceProvider resourceProvider, CallbackInfo ci)
    {
        if (this.dontfollowthemap$hauntedScreen != null) {this.dontfollowthemap$hauntedScreen.close();}
        this.dontfollowthemap$hauntedScreen = null;
        this.dontfollowthemap$broken = false;
    }
}
