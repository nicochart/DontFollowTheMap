package fr.factionbedrock.dontfollowthemap.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The camera's field of view as the game draws it (client/HerobrineSight): the 1.20.1 camera doesn't keep it, the renderer works it out every frame. */
@Mixin(GameRenderer.class)
public interface GameRendererFovMixin
{
    @Invoker("getFov")
    double dontfollowthemap$getFov(Camera camera, float partialTick, boolean useFovSetting);
}
