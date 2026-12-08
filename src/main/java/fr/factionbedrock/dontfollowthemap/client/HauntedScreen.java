package fr.factionbedrock.dontfollowthemap.client;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import fr.factionbedrock.dontfollowthemap.entity.HerobrineApparitionEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.HashSet;
import java.util.Set;

/**
 * Once the player has seen a Herobrine who watches (a sighting, a stalk...: see HerobrineSight), the screen turns into an old, worn film
 * that glitches now and then (post chain dontfollowthemap:shaders/post/haunted.json): it comes in and fades out over a few seconds, fainter from afar.
 * A sudden apparition jolts it all at once.
 * Being close isn't enough to see him, but once he is seen it keeps him felt: the effect only goes once he is far and the player looks away.
 * The distortion effects setting scales it (none at 0).
 */
public class HauntedScreen
{
    public static final ResourceLocation EFFECT = DontFollowTheMap.id("shaders/post/haunted.json");
    /** Full in 2.5 seconds, gone in 3. */
    private static final float FADE_IN_PER_TICK = 1.0F / 50.0F, FADE_OUT_PER_TICK = 1.0F / 60.0F;
    /** Once seen, he is felt while he is this close, seen or not; further, while the player keeps looking at him (within twice the angle he can be seen in). */
    private static final double FELT_RANGE = 16.0D;
    private static final double STILL_LOOKING_FACTOR = 2.0D;
    /** Felt fully up to this distance, half as much at the edge of sight. */
    private static final double FULL_STRENGTH_RANGE = 20.0D;

    private static float strength;
    /** How strongly the post effect is drawn over the level (GameRendererPostEffectMixin): the strength, scaled by the distortion effects setting. */
    private static float shown;
    /** The watching apparitions the player saw and still feels (network ids). */
    private static Set<Integer> felt = new HashSet<>();

    public static float strength() {return strength;}

    public static float shown() {return shown;}

    public static boolean isDrawn() {return shown > 0.0F;}

    /** Herobrine appears all of a sudden (HerobrineAppearedPayload): the effect is there at once, then fades out. */
    public static void jolt() {strength = 1.0F;}

    public static void tick(Minecraft minecraft)
    {
        LocalPlayer player = minecraft.player;
        if (minecraft.level == null || player == null)
        {
            strength = 0.0F;
            shown = 0.0F;
            felt.clear();
            return;
        }
        if (minecraft.isPaused()) {return;}
        float presence = feel(minecraft, player);
        //nothing on top of the fight
        float target = HerobrineSounds.isFightMusicOn() ? 0.0F : presence;
        strength = target > strength ? Math.min(target, strength + FADE_IN_PER_TICK) : Math.max(target, strength - FADE_OUT_PER_TICK);
        shown = strength * minecraft.options.screenEffectScale().get().floatValue();
    }

    /** How strongly the player feels the watching apparitions they saw (0 if none), fainter from afar; keeps track of those they still feel. */
    private static float feel(Minecraft minecraft, LocalPlayer player)
    {
        Set<Integer> stillFelt = new HashSet<>();
        float strongest = 0.0F;
        for (HerobrineApparitionEntity apparition : HerobrineAround.apparitions())
        {
            if (!apparition.isWatching()) {continue;}
            double distance = Math.sqrt(apparition.distanceToSqr(player));
            boolean feels = felt.contains(apparition.getId())
                    ? distance < FELT_RANGE || HerobrineSight.isInSight(minecraft, player, apparition, distance, STILL_LOOKING_FACTOR)
                    : HerobrineSight.isInSight(minecraft, player, apparition, distance, 1.0D);
            if (!feels) {continue;}
            stillFelt.add(apparition.getId());
            strongest = Math.max(strongest, (float) Mth.clampedMap(distance, FULL_STRENGTH_RANGE, HerobrineSight.SIGHT_RANGE, 1.0D, 0.5D));
        }
        felt = stillFelt;
        return strongest;
    }
}
