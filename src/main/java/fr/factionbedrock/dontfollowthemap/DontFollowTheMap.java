package fr.factionbedrock.dontfollowthemap;

import fr.factionbedrock.dontfollowthemap.client.ClientHaunting;
import fr.factionbedrock.dontfollowthemap.client.DontFollowTheMapClient;
import fr.factionbedrock.dontfollowthemap.client.HauntedScreen;
import fr.factionbedrock.dontfollowthemap.client.HerobrineSounds;
import fr.factionbedrock.dontfollowthemap.command.DFTMCommand;
import fr.factionbedrock.dontfollowthemap.config.DFTMConfig;
import fr.factionbedrock.dontfollowthemap.entity.HerobrineApparitionEntity;
import fr.factionbedrock.dontfollowthemap.haunting.HauntingDirector;
import fr.factionbedrock.dontfollowthemap.network.FightStartingPayload;
import fr.factionbedrock.dontfollowthemap.network.HauntedPayload;
import fr.factionbedrock.dontfollowthemap.network.HerobrineAppearedPayload;
import fr.factionbedrock.dontfollowthemap.network.HerobrineSeenPayload;
import fr.factionbedrock.dontfollowthemap.registry.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(DontFollowTheMap.MODID)
public class DontFollowTheMap
{
    public static final String MODID = "dontfollowthemap";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(id("main"), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);

    public DontFollowTheMap()
    {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        DFTMConfig.load();
        DFTMSounds.SOUNDS.register(modBus);
        DFTMBlocks.BLOCKS.register(modBus);
        DFTMEntities.ENTITIES.register(modBus);
        DFTMItems.ITEMS.register(modBus);
        DFTMItems.TABS.register(modBus);
        DFTMStructures.STRUCTURE_PIECES.register(modBus);
        DFTMAttachments.register(modBus);
        modBus.addListener(DFTMEntities::registerAttributes);
        HauntingDirector.registerEvents();
        DFTMCommand.register();
        registerPayloads();
        if (FMLEnvironment.dist == Dist.CLIENT) {DontFollowTheMapClient.init(modBus);}
    }

    /** The client's handlers only ever run on clients. */
    private static void registerPayloads()
    {
        CHANNEL.messageBuilder(FightStartingPayload.class, 0, NetworkDirection.PLAY_TO_CLIENT).encoder(FightStartingPayload::write).decoder(FightStartingPayload::read)
                .consumerMainThread((payload, context) -> HerobrineSounds.onFightStarting(payload.seal())).add();
        CHANNEL.messageBuilder(HauntedPayload.class, 1, NetworkDirection.PLAY_TO_CLIENT).encoder(HauntedPayload::write).decoder(HauntedPayload::read)
                .consumerMainThread((payload, context) -> ClientHaunting.set(payload.haunted())).add();
        CHANNEL.messageBuilder(HerobrineAppearedPayload.class, 2, NetworkDirection.PLAY_TO_CLIENT).encoder(HerobrineAppearedPayload::write).decoder(HerobrineAppearedPayload::read)
                .consumerMainThread((payload, context) -> HauntedScreen.jolt()).add();
        CHANNEL.messageBuilder(HerobrineSeenPayload.class, 3, NetworkDirection.PLAY_TO_SERVER).encoder(HerobrineSeenPayload::write).decoder(HerobrineSeenPayload::read).consumerMainThread((payload, context) ->
        {
            ServerPlayer player = context.get().getSender();
            if (player.level().getEntity(payload.entityId()) instanceof HerobrineApparitionEntity apparition) {apparition.setSeenBy(player, payload.seen());}
        }).add();
    }

    /** Whether this player's client takes the mod's packets. */
    public static boolean canSend(ServerPlayer player) {return CHANNEL.isRemotePresent(player.connection.connection);}

    public static void send(ServerPlayer player, Object payload) {CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);}

    public static ResourceLocation id(String path) {return new ResourceLocation(MODID, path);}
}
