package fr.factionbedrock.dontfollowthemap;

import fr.factionbedrock.dontfollowthemap.client.DontFollowTheMapClient;
import fr.factionbedrock.dontfollowthemap.command.DFTMCommand;
import fr.factionbedrock.dontfollowthemap.config.DFTMConfig;
import fr.factionbedrock.dontfollowthemap.entity.HerobrineApparitionEntity;
import fr.factionbedrock.dontfollowthemap.haunting.HauntingDirector;
import fr.factionbedrock.dontfollowthemap.network.FightStartingPayload;
import fr.factionbedrock.dontfollowthemap.network.HauntedPayload;
import fr.factionbedrock.dontfollowthemap.network.HerobrineAppearedPayload;
import fr.factionbedrock.dontfollowthemap.network.HerobrineSeenPayload;
import fr.factionbedrock.dontfollowthemap.registry.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(DontFollowTheMap.MODID)
public class DontFollowTheMap
{
    public static final String MODID = "dontfollowthemap";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public DontFollowTheMap(IEventBus modBus, Dist dist)
    {
        DFTMConfig.load();
        DFTMSounds.SOUNDS.register(modBus);
        DFTMBlocks.BLOCKS.register(modBus);
        DFTMEntities.ENTITIES.register(modBus);
        DFTMItems.ITEMS.register(modBus);
        DFTMItems.TABS.register(modBus);
        DFTMStructures.STRUCTURE_PIECES.register(modBus);
        DFTMAttachments.ATTACHMENTS.register(modBus);
        modBus.addListener(DFTMEntities::registerAttributes);
        modBus.addListener(DontFollowTheMap::registerPayloads);
        HauntingDirector.registerEvents();
        DFTMCommand.register();
        if (dist == Dist.CLIENT) {DontFollowTheMapClient.init(modBus);}
    }

    /** The client side handlers are registered by DontFollowTheMapClient. */
    private static void registerPayloads(RegisterPayloadHandlersEvent event)
    {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(FightStartingPayload.TYPE, FightStartingPayload.CODEC);
        registrar.playToClient(HauntedPayload.TYPE, HauntedPayload.CODEC);
        registrar.playToClient(HerobrineAppearedPayload.TYPE, HerobrineAppearedPayload.CODEC);
        registrar.playToServer(HerobrineSeenPayload.TYPE, HerobrineSeenPayload.CODEC, (payload, context) ->
        {
            if (context.player().level().getEntity(payload.entityId()) instanceof HerobrineApparitionEntity apparition) {apparition.setSeenBy((ServerPlayer) context.player(), payload.seen());}
        });
    }

    public static Identifier id(String path) {return Identifier.fromNamespaceAndPath(MODID, path);}
}
