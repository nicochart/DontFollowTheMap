package fr.factionbedrock.dontfollowthemap.network;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Sent to the players around a seal as Herobrine's summoning starts (he appears a few seconds later):
 * their fight music starts right away, so that it has risen by the time he is there.
 */
public record FightStartingPayload(BlockPos seal) implements FabricPacket
{
    public static final PacketType<FightStartingPayload> TYPE = PacketType.create(DontFollowTheMap.id("fight_starting"), buf -> new FightStartingPayload(buf.readBlockPos()));

    @Override public void write(FriendlyByteBuf buf) {buf.writeBlockPos(this.seal);}

    @Override public PacketType<FightStartingPayload> getType() {return TYPE;}
}
