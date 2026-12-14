package fr.factionbedrock.dontfollowthemap.network;

import net.minecraft.network.FriendlyByteBuf;

/** Sent to the players around when Herobrine appears all of a sudden (on what they killed, by their bed, unmasked...): their screen jolts. */
public record HerobrineAppearedPayload()
{
    public static HerobrineAppearedPayload read(FriendlyByteBuf buf) {return new HerobrineAppearedPayload();}

    public void write(FriendlyByteBuf buf) {}
}
