package fr.factionbedrock.dontfollowthemap.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Sent to the players around a seal as Herobrine's summoning starts (he appears a few seconds later):
 * their fight music starts right away, so that it has risen by the time he is there.
 */
public record FightStartingPayload(BlockPos seal)
{
    public static FightStartingPayload read(FriendlyByteBuf buf) {return new FightStartingPayload(buf.readBlockPos());}

    public void write(FriendlyByteBuf buf) {buf.writeBlockPos(this.seal);}
}
