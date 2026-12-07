package fr.factionbedrock.dontfollowthemap.client;

import fr.factionbedrock.dontfollowthemap.network.FightStartingPayload;
import fr.factionbedrock.dontfollowthemap.network.HauntedPayload;
import fr.factionbedrock.dontfollowthemap.network.HerobrineAppearedPayload;
import fr.factionbedrock.dontfollowthemap.registry.DFTMEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;

public class DontFollowTheMapClient
{
    public static void init(IEventBus modBus)
    {
        modBus.addListener(DontFollowTheMapClient::registerRenderers);
        modBus.addListener(DontFollowTheMapClient::registerPayloadHandlers);
        //first: what the others look at
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> HerobrineAround.tick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> HerobrineFog.tick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> HerobrineSounds.tick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> HerobrineSight.tick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> HauntedScreen.tick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> FakeHitboxes.tick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> ScrambledCoordinates.tick(Minecraft.getInstance()));
        //a new server will tell
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> ClientHaunting.set(false));
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerEntityRenderer(DFTMEntities.APPARITION.get(), HerobrineRenderer::new);
        event.registerEntityRenderer(DFTMEntities.HEROBRINE.get(), HerobrineRenderer::new);
        event.registerEntityRenderer(DFTMEntities.DISGUISED_ENDERMAN.get(), EndermanRenderer::new);
        //exactly the vanilla animals: same models, same textures, same wool colors, variants and saddles
        event.registerEntityRenderer(DFTMEntities.POSSESSED_SHEEP.get(), SheepRenderer::new);
        event.registerEntityRenderer(DFTMEntities.POSSESSED_COW.get(), CowRenderer::new);
        event.registerEntityRenderer(DFTMEntities.POSSESSED_PIG.get(), PigRenderer::new);
        event.registerEntityRenderer(DFTMEntities.POSSESSED_CHICKEN.get(), ChickenRenderer::new);
        event.registerEntityRenderer(DFTMEntities.UNSEEN.get(), NoopRenderer::new);
        event.registerEntityRenderer(DFTMEntities.IMITATOR.get(), ImitatorRenderer::new);
    }

    private static void registerPayloadHandlers(RegisterClientPayloadHandlersEvent event)
    {
        event.register(FightStartingPayload.TYPE, (payload, context) -> HerobrineSounds.onFightStarting(payload.seal()));
        event.register(HauntedPayload.TYPE, (payload, context) -> ClientHaunting.set(payload.haunted()));
        event.register(HerobrineAppearedPayload.TYPE, (payload, context) -> HauntedScreen.jolt());
    }
}
