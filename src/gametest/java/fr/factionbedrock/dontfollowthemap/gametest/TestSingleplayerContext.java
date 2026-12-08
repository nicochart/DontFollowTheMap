package fr.factionbedrock.dontfollowthemap.gametest;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;

/** The world a client test plays in (ClientGameTestContext.worldBuilder), as Fabric's: closing it saves and leaves it, back to the title screen. */
public class TestSingleplayerContext implements AutoCloseable
{
    private final ClientGameTestContext context;
    private final TestServerContext server;

    TestSingleplayerContext(ClientGameTestContext context, MinecraftServer server)
    {
        this.context = context;
        this.server = new TestServerContext(server);
    }

    public TestServerContext getServer() {return this.server;}

    public ClientWorld getClientWorld() {return new ClientWorld();}

    //as the pause menu leaves a world: 1.20.1 waits there for its server to stop
    @Override public void close()
    {
        this.context.runOnClient(client ->
        {
            client.level.disconnect();
            client.clearLevel(new GenericDirtMessageScreen(Component.translatable("menu.savingLevel")));
        });
        this.context.waitFor(client -> client.level == null && client.getSingleplayerServer() == null, SharedConstants.TICKS_PER_MINUTE);
        this.context.waitTicks(2);
        this.context.runOnClient(client -> client.setScreen(new TitleScreen()));
    }

    /** The world as the client has it. */
    public class ClientWorld
    {
        /** Until the chunks within the render distance are loaded, lit and drawn, as Fabric's. */
        public void waitForChunksRender() {context.waitFor(client -> chunksLoaded(client) && client.level.isLightUpdateQueueEmpty() && client.levelRenderer.hasRenderedAllChunks());}

        //those the server sends: 1.20.1's leaves out the corners of the square
        private static boolean chunksLoaded(Minecraft client)
        {
            int distance = client.options.getEffectiveRenderDistance();
            ChunkPos center = client.player.chunkPosition();
            for (int z = center.z - distance; z <= center.z + distance; z++)
            {
                for (int x = center.x - distance; x <= center.x + distance; x++) {if (ChunkMap.isChunkInRange(x, z, center.x, center.z, distance) && !client.level.getChunkSource().hasChunk(x, z)) {return false;}}
            }
            return true;
        }
    }
}
