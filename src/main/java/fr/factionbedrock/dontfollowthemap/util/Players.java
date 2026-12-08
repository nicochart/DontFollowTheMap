package fr.factionbedrock.dontfollowthemap.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Finding the players Herobrine's creatures remember, telling which ones they deal with, and whether a shield stands in their way. */
public class Players
{
    /** The player with this UUID while they are in this level (null once they logged out or went to another dimension). */
    @Nullable public static ServerPlayer inLevel(ServerLevel level, @Nullable UUID uuid)
    {
        ServerPlayer player = uuid == null ? null : level.getServer().getPlayerList().getPlayer(uuid);
        return player != null && player.level() == level ? player : null;
    }

    /** Alive and not a spectator: someone his creatures stay for. */
    public static boolean isInTheGame(Player player) {return player.isAlive() && !player.isSpectator();}

    /** In the game and not in creative: someone they attack. */
    public static boolean isHuntable(Player player) {return isInTheGame(player) && !player.isCreative();}

    /** Whether the target holds up a shield that would stop a blow of this attacker, from the side it stands on (as the game reckons it, once the shield is up). */
    public static boolean isShieldedFrom(LivingEntity target, LivingEntity attacker) {return target.isDamageSourceBlocked(attacker.damageSources().mobAttack(attacker));}
}
