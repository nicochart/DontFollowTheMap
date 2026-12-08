package fr.factionbedrock.dontfollowthemap.mixin;

import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/** The passes of a post chain, which 1.20.1 keeps to itself: the old film's are given its strength and the time (GameRendererPostEffectMixin). */
@Mixin(PostChain.class)
public interface PostChainMixin
{
    @Accessor("passes")
    List<PostPass> dontfollowthemap$getPasses();
}
