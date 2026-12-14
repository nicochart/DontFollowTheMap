package fr.factionbedrock.dontfollowthemap.client;

import fr.factionbedrock.dontfollowthemap.registry.DFTMEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public class DontFollowTheMapClient
{
    public static void init(IEventBus modBus)
    {
        modBus.addListener(DontFollowTheMapClient::registerRenderers);
        MinecraftForge.EVENT_BUS.addListener(DontFollowTheMapClient::tick);
        //drawn along with the real hitboxes (1.20.1 draws them with the entities)
        MinecraftForge.EVENT_BUS.addListener(FakeHitboxes::render);
        //a new server will tell
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ClientHaunting.set(false));
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerEntityRenderer(DFTMEntities.APPARITION.get(), HerobrineRenderer::new);
        event.registerEntityRenderer(DFTMEntities.HEROBRINE.get(), HerobrineRenderer::new);
        event.registerEntityRenderer(DFTMEntities.DISGUISED_ENDERMAN.get(), EndermanRenderer::new);
        //exactly the vanilla animals: same models, same textures, same wool colors and saddles
        event.registerEntityRenderer(DFTMEntities.POSSESSED_SHEEP.get(), SheepRenderer::new);
        event.registerEntityRenderer(DFTMEntities.POSSESSED_COW.get(), CowRenderer::new);
        event.registerEntityRenderer(DFTMEntities.POSSESSED_PIG.get(), PigRenderer::new);
        event.registerEntityRenderer(DFTMEntities.POSSESSED_CHICKEN.get(), ChickenRenderer::new);
        event.registerEntityRenderer(DFTMEntities.UNSEEN.get(), NoopRenderer::new);
        event.registerEntityRenderer(DFTMEntities.IMITATOR.get(), ImitatorRenderer::new);
    }

    private static void tick(TickEvent.ClientTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END) {return;}
        Minecraft minecraft = Minecraft.getInstance();
        //first: what the others look at
        HerobrineAround.tick(minecraft);
        HerobrineFog.tick(minecraft);
        HerobrineSounds.tick(minecraft);
        HerobrineSight.tick(minecraft);
        HauntedScreen.tick(minecraft);
        FakeHitboxes.tick(minecraft);
        ScrambledCoordinates.tick(minecraft);
    }
}
