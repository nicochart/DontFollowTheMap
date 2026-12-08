package fr.factionbedrock.dontfollowthemap.client;

import fr.factionbedrock.dontfollowthemap.network.FightStartingPayload;
import fr.factionbedrock.dontfollowthemap.network.HauntedPayload;
import fr.factionbedrock.dontfollowthemap.network.HerobrineAppearedPayload;
import fr.factionbedrock.dontfollowthemap.registry.DFTMEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.SheepRenderer;

public class DontFollowTheMapClient implements ClientModInitializer
{
    @Override public void onInitializeClient()
    {
        EntityRendererRegistry.register(DFTMEntities.APPARITION, HerobrineRenderer::new);
        EntityRendererRegistry.register(DFTMEntities.HEROBRINE, HerobrineRenderer::new);
        EntityRendererRegistry.register(DFTMEntities.DISGUISED_ENDERMAN, EndermanRenderer::new);
        //exactly the vanilla animals: same models, same textures, same wool colors and saddles
        EntityRendererRegistry.register(DFTMEntities.POSSESSED_SHEEP, SheepRenderer::new);
        EntityRendererRegistry.register(DFTMEntities.POSSESSED_COW, CowRenderer::new);
        EntityRendererRegistry.register(DFTMEntities.POSSESSED_PIG, PigRenderer::new);
        EntityRendererRegistry.register(DFTMEntities.POSSESSED_CHICKEN, ChickenRenderer::new);
        EntityRendererRegistry.register(DFTMEntities.UNSEEN, NoopRenderer::new);
        EntityRendererRegistry.register(DFTMEntities.IMITATOR, ImitatorRenderer::new);
        //first: what the others look at
        ClientTickEvents.END_CLIENT_TICK.register(HerobrineAround::tick);
        ClientTickEvents.END_CLIENT_TICK.register(HerobrineFog::tick);
        ClientTickEvents.END_CLIENT_TICK.register(HerobrineSounds::tick);
        ClientTickEvents.END_CLIENT_TICK.register(HerobrineSight::tick);
        ClientTickEvents.END_CLIENT_TICK.register(HauntedScreen::tick);
        ClientTickEvents.END_CLIENT_TICK.register(FakeHitboxes::tick);
        ClientTickEvents.END_CLIENT_TICK.register(ScrambledCoordinates::tick);
        //drawn along with the real hitboxes (1.20.1 draws them with the entities)
        WorldRenderEvents.AFTER_ENTITIES.register(FakeHitboxes::render);
        ClientPlayNetworking.registerGlobalReceiver(FightStartingPayload.TYPE, (payload, player, responseSender) -> HerobrineSounds.onFightStarting(payload.seal()));
        ClientPlayNetworking.registerGlobalReceiver(HauntedPayload.TYPE, (payload, player, responseSender) -> ClientHaunting.set(payload.haunted()));
        ClientPlayNetworking.registerGlobalReceiver(HerobrineAppearedPayload.TYPE, (payload, player, responseSender) -> HauntedScreen.jolt());
        //a new server will tell
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientHaunting.set(false));
    }
}
