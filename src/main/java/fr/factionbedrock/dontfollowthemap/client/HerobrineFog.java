package fr.factionbedrock.dontfollowthemap.client;

import com.mojang.blaze3d.systems.RenderSystem;
import fr.factionbedrock.dontfollowthemap.entity.HerobrineApparitionEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/**
 * While Herobrine watches the player from afar (a sighting) or stalks them, their fog slowly thickens up to the boss fight one,
 * then lifts once he is gone. Applied on top of the overworld fog by FogRendererMixin.
 */
public class HerobrineFog
{
    private static final int THICKENING_TICKS = 20 * 20;
    private static final int LIFTING_TICKS = 20 * 4;
    //the fog of a boss bar that creates world fog, as during the fight
    private static final float FULL_FOG_START = 10.0F;
    private static final float FULL_FOG_END = 96.0F;

    private static float amount;
    private static float previousAmount;

    public static void tick(Minecraft minecraft)
    {
        if (minecraft.level == null || minecraft.player == null)
        {
            amount = previousAmount = 0.0F;
            return;
        }
        if (minecraft.isPaused()) {return;}
        previousAmount = amount;
        amount = isWatched(minecraft.player) ? Math.min(1.0F, amount + 1.0F / THICKENING_TICKS) : Math.max(0.0F, amount - 1.0F / LIFTING_TICKS);
    }

    /** How thick the fog is, from 0 (none of his) to 1 (the boss fight one). */
    public static float amount() {return amount;}

    private static boolean isWatched(LocalPlayer player)
    {
        for (HerobrineApparitionEntity apparition : HerobrineAround.apparitions()) {if (apparition.isFogging(player)) {return true;}}
        return false;
    }

    /** On top of the fog the game just set up, for the sky as for the terrain (and the clouds): 1.20.1 only keeps its start and end. */
    public static void apply(float partialTick)
    {
        float progress = Mth.lerp(partialTick, previousAmount, amount);
        if (progress <= 0.0F) {return;}
        //eased: hardly noticeable at first
        float thickness = progress * progress * (3.0F - 2.0F * progress);
        float start = RenderSystem.getShaderFogStart(), end = RenderSystem.getShaderFogEnd();
        RenderSystem.setShaderFogStart(Mth.lerp(thickness, start, Math.min(start, FULL_FOG_START)));
        RenderSystem.setShaderFogEnd(thicken(end, Math.min(end, FULL_FOG_END), thickness));
    }

    /** Brings a fog distance closer as a density (1 / distance), so that the fog thickens evenly instead of all at the end. */
    private static float thicken(float distance, float fullDistance, float thickness)
    {
        return 1.0F / Mth.lerp(thickness, 1.0F / Math.max(distance, 1.0F), 1.0F / Math.max(fullDistance, 1.0F));
    }
}
