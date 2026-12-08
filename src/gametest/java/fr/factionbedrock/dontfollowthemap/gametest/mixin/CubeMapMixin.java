package fr.factionbedrock.dontfollowthemap.gametest.mixin;

import net.minecraft.client.renderer.CubeMap;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The faces of a panorama, which 1.20.1's cube map keeps to itself: DFTMClientGameTest checks which ones the title screen loads. */
@Mixin(CubeMap.class)
public interface CubeMapMixin
{
    @Accessor("images") ResourceLocation[] dontfollowthemap$getImages();
}
