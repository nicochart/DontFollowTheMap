package fr.factionbedrock.dontfollowthemap.network;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;

/** Tells a player's client whether they are haunted (past the quiet stage, and not out of reach like a creative player): it plays tricks on them then. */
public record HauntedPayload(boolean haunted) implements FabricPacket
{
    public static final PacketType<HauntedPayload> TYPE = PacketType.create(DontFollowTheMap.id("haunted"), buf -> new HauntedPayload(buf.readBoolean()));

    @Override public void write(FriendlyByteBuf buf) {buf.writeBoolean(this.haunted);}

    @Override public PacketType<HauntedPayload> getType() {return TYPE;}
}
