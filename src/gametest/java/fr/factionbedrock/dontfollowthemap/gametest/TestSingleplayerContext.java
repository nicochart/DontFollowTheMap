package fr.factionbedrock.dontfollowthemap.gametest;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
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

    public Connection getConnection() {return new Connection();}

    @Override public void close()
    {
        this.context.runOnClient(client ->
        {
            client.level.disconnect(Component.translatable("menu.savingLevel"));
            client.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")), false);
        });
        this.context.waitFor(client -> client.level == null && client.getSingleplayerServer() == null, SharedConstants.TICKS_PER_MINUTE);
        this.context.waitTicks(2);
        this.context.runOnClient(client -> client.gui.setScreen(new TitleScreen()));
    }

    public class Connection
    {
        /** Until the chunks within the render distance are loaded and drawn. */
        public void waitForChunksRender() {context.waitFor(client -> chunksLoaded(client) && client.levelRenderer.hasRenderedAllSections());}

        private static boolean chunksLoaded(Minecraft client)
        {
            int distance = client.options.getEffectiveRenderDistance();
            ChunkPos center = client.player.chunkPosition();
            for (int z = -distance; z <= distance; z++) {for (int x = -distance; x <= distance; x++) {if (!client.level.getChunkSource().hasChunk(center.x() + x, center.z() + z)) {return false;}}}
            return true;
        }
    }
}
