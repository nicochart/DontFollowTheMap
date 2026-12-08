package fr.factionbedrock.dontfollowthemap.gametest.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** How long a player who just joined can't be hurt: 1.20.1 keeps it to itself (DFTMGameTests.survivalPlayer). */
@Mixin(ServerPlayer.class)
public interface ServerPlayerMixin
{
    @Accessor("spawnInvulnerableTime")
    void dontfollowthemap$setSpawnInvulnerableTime(int ticks);
}
