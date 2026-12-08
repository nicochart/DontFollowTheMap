package fr.factionbedrock.dontfollowthemap;

import fr.factionbedrock.dontfollowthemap.command.DFTMCommand;
import fr.factionbedrock.dontfollowthemap.config.DFTMConfig;
import fr.factionbedrock.dontfollowthemap.entity.HerobrineApparitionEntity;
import fr.factionbedrock.dontfollowthemap.haunting.HauntingDirector;
import fr.factionbedrock.dontfollowthemap.network.HerobrineSeenPayload;
import fr.factionbedrock.dontfollowthemap.registry.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DontFollowTheMap implements ModInitializer
{
    public static final String MODID = "dontfollowthemap";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    @Override public void onInitialize()
    {
        DFTMConfig.load();
        DFTMSounds.load();
        DFTMBlocks.load();
        DFTMEntities.load();
        DFTMItems.load();
        DFTMStructures.load();
        DFTMAttachments.load();
        DFTMEntities.registerAttributes();
        HauntingDirector.registerEvents();
        DFTMCommand.register();
        //1.20.1's packets need no registering: their type reads them (see network)
        ServerPlayNetworking.registerGlobalReceiver(HerobrineSeenPayload.TYPE, (payload, player, responseSender) ->
        {
            if (player.level().getEntity(payload.entityId()) instanceof HerobrineApparitionEntity apparition) {apparition.setSeenBy(player, payload.seen());}
        });
    }

    public static ResourceLocation id(String path) {return new ResourceLocation(MODID, path);}
}
