package fr.factionbedrock.dontfollowthemap.network;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;

/** Sent to the players around when Herobrine appears all of a sudden (on what they killed, by their bed, unmasked...): their screen jolts. */
public record HerobrineAppearedPayload() implements FabricPacket
{
    public static final PacketType<HerobrineAppearedPayload> TYPE = PacketType.create(DontFollowTheMap.id("herobrine_appeared"), buf -> new HerobrineAppearedPayload());

    @Override public void write(FriendlyByteBuf buf) {}

    @Override public PacketType<HerobrineAppearedPayload> getType() {return TYPE;}
}
