package fr.factionbedrock.dontfollowthemap.network;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Sent by a client when its player starts or stops seeing, on their screen, an apparition that is after them (client/HerobrineSight):
 * the server can't tell by itself, it doesn't know their field of view. The stalker runs at them once seen.
 */
public record HerobrineSeenPayload(int entityId, boolean seen) implements FabricPacket
{
    public static final PacketType<HerobrineSeenPayload> TYPE = PacketType.create(DontFollowTheMap.id("herobrine_seen"), buf -> new HerobrineSeenPayload(buf.readVarInt(), buf.readBoolean()));

    @Override public void write(FriendlyByteBuf buf)
    {
        buf.writeVarInt(this.entityId);
        buf.writeBoolean(this.seen);
    }

    @Override public PacketType<HerobrineSeenPayload> getType() {return TYPE;}
}
