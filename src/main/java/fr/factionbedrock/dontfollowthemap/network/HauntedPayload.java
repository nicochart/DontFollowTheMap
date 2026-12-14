package fr.factionbedrock.dontfollowthemap.network;

import net.minecraft.network.FriendlyByteBuf;

/** Tells a player's client whether they are haunted (past the quiet stage, and not out of reach like a creative player): it plays tricks on them then. */
public record HauntedPayload(boolean haunted)
{
    public static HauntedPayload read(FriendlyByteBuf buf) {return new HauntedPayload(buf.readBoolean());}

    public void write(FriendlyByteBuf buf) {buf.writeBoolean(this.haunted);}
}
