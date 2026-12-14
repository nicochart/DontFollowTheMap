package fr.factionbedrock.dontfollowthemap.network;

import net.minecraft.network.FriendlyByteBuf;

/**
 * Sent by a client when its player starts or stops seeing, on their screen, an apparition that is after them (client/HerobrineSight):
 * the server can't tell by itself, it doesn't know their field of view. The stalker runs at them once seen.
 */
public record HerobrineSeenPayload(int entityId, boolean seen)
{
    public static HerobrineSeenPayload read(FriendlyByteBuf buf) {return new HerobrineSeenPayload(buf.readVarInt(), buf.readBoolean());}

    public void write(FriendlyByteBuf buf)
    {
        buf.writeVarInt(this.entityId);
        buf.writeBoolean(this.seen);
    }
}
