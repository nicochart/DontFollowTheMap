package fr.factionbedrock.dontfollowthemap.mixin;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import fr.factionbedrock.dontfollowthemap.config.DFTMConfig;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * The title screen's panorama: the mod's own (assets/dontfollowthemap/textures/gui/title/background), unless turned off in the config
 * (DFTMConfig.customTitleScreenPanorama, read when the textures are loaded: a resource reload or a restart applies a change).
 * 1.20.1's panorama is six textures, preloaded with the others on each reload: its faces are taken from one namespace or the other then.
 */
@Mixin(CubeMap.class)
public class CubeMapMixin
{
    private static final String PANORAMA = "textures/gui/title/background/panorama";

    @Shadow @Final private ResourceLocation[] images;

    @Inject(method = "preload", at = @At("HEAD"))
    private void dontfollowthemap$hauntedPanorama(TextureManager textureManager, Executor executor, CallbackInfoReturnable<CompletableFuture<Void>> cir)
    {
        boolean haunted = DFTMConfig.get().customTitleScreenPanorama;
        for (int i = 0; i < this.images.length; i++)
        {
            String path = this.images[i].getPath();
            if (path.startsWith(PANORAMA)) {this.images[i] = haunted ? DontFollowTheMap.id(path) : new ResourceLocation(path);}
        }
    }
}
