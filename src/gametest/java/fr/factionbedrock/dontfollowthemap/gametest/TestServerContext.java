package fr.factionbedrock.dontfollowthemap.gametest;

import net.minecraft.server.MinecraftServer;

import java.util.function.Consumer;

/** The server of a client test's world, as Fabric's: what is run on it is waited for. */
public class TestServerContext
{
    private final MinecraftServer server;

    TestServerContext(MinecraftServer server) {this.server = server;}

    /** As the server: a command that fails doesn't stop the test. */
    public void runCommand(String command) {this.runOnServer(server -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command));}

    public void runOnServer(Consumer<MinecraftServer> action) {ClientGameTestContext.join(this.server.submit(() -> action.accept(this.server)));}
}
