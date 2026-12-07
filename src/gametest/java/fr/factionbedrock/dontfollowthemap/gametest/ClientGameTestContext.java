package fr.factionbedrock.dontfollowthemap.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import net.minecraft.CrashReport;
import net.minecraft.SharedConstants;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Runs a client test with what DFTMClientGameTest uses of Fabric's client game test API: on its own thread once the game is loaded, the game closing once it passed
 * (crashing, with what failed, otherwise). Unlike Fabric's, the game is not stopped between ticks: waiting n ticks waits for the client and the server to both tick n times.
 */
public class ClientGameTestContext
{
    /** Fabric's: 10 seconds. */
    private static final int DEFAULT_TIMEOUT = 10 * SharedConstants.TICKS_PER_SECOND;
    private static final Object TICKED = new Object();
    private static int clientTicks, serverTicks;
    private static boolean started;
    private static int screenshots;
    private final Minecraft minecraft = Minecraft.getInstance();

    public static void start(Consumer<ClientGameTestContext> test)
    {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> ticked(false));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event ->
        {
            ticked(true);
            if (started || Minecraft.getInstance().gui.overlay() != null) {return;}
            started = true;
            Thread thread = new Thread(() -> run(test), "Client game test");
            thread.setDaemon(true);
            thread.start();
        });
    }

    private static void ticked(boolean client)
    {
        synchronized (TICKED)
        {
            if (client) {clientTicks++;} else {serverTicks++;}
            TICKED.notifyAll();
        }
    }

    private static void run(Consumer<ClientGameTestContext> test)
    {
        ClientGameTestContext context = new ClientGameTestContext();
        try
        {
            context.setUp();
            //what the dev client shows once loaded
            context.waitTicks(40);
            context.takeScreenshot("title_screen");
            test.accept(context);
            DontFollowTheMap.LOGGER.info("Client game test passed");
            context.runOnClient(Minecraft::stop);
        }
        catch (Throwable e)
        {
            DontFollowTheMap.LOGGER.error("Client game test failed", e);
            context.minecraft.execute(() -> context.minecraft.delayCrash(CrashReport.forThrowable(e, "Client game test")));
        }
    }

    /** Fabric's settings for consistent tests, a window that doesn't have to be focused (Fabric makes the game think it is), and the title screen (past the first launch's accessibility one). */
    private void setUp()
    {
        this.runOnClient(client ->
        {
            Options options = client.options;
            options.tutorialStep = TutorialSteps.NONE;
            options.cloudStatus().set(CloudStatus.OFF);
            options.chunkSectionFadeInTime().set(0.0D);
            options.onboardAccessibility = false;
            options.renderDistance().set(5);
            options.getSoundSourceOptionInstance(SoundSource.MUSIC).set(0.0D);
            options.pauseOnLostFocus = false;
            options.save();
            if (!(client.gui.screen() instanceof TitleScreen)) {client.gui.setScreen(new TitleScreen());}
        });
    }

    public void runOnClient(Consumer<Minecraft> action) {this.computeOnClient(client -> {action.accept(client); return null;});}

    public <T> T computeOnClient(Function<Minecraft, T> function) {return join(this.minecraft.submit(() -> function.apply(this.minecraft)));}

    public void waitTick() {this.waitTicks(1);}

    public void waitTicks(int ticks)
    {
        synchronized (TICKED)
        {
            int client = clientTicks + ticks, server = serverTicks + ticks;
            long deadline = System.currentTimeMillis() + 60_000L + ticks * 1_000L;
            while (clientTicks < client || (serverTicks < server && this.serverRunning()))
            {
                if (System.currentTimeMillis() > deadline) {throw new AssertionError("The game stopped ticking");}
                try {TICKED.wait(50L);}
                catch (InterruptedException e) {throw new IllegalStateException(e);}
            }
        }
    }

    public int waitFor(Predicate<Minecraft> predicate, int timeout)
    {
        for (int tick = 0; tick < timeout; tick++)
        {
            if (this.computeOnClient(predicate::test)) {return tick;}
            this.waitTick();
        }
        if (!this.computeOnClient(predicate::test)) {throw new AssertionError("Timed out waiting for predicate");}
        return timeout;
    }

    public int waitFor(Predicate<Minecraft> predicate) {return this.waitFor(predicate, DEFAULT_TIMEOUT);}

    /** What the game shows, numbered as Fabric's (which draws it apart instead), into screenshots in the game directory. */
    public void takeScreenshot(String name)
    {
        String file = String.format(Locale.ROOT, "%04d_%s.png", screenshots++, name);
        this.runOnClient(client -> Screenshot.grab(client.gameDirectory, file, client.gameRenderer.mainRenderTarget(), 1, message -> {}));
    }

    public WorldBuilder worldBuilder() {return new WorldBuilder();}

    private boolean serverRunning()
    {
        MinecraftServer server = this.minecraft.getSingleplayerServer();
        return server != null && server.isRunning();
    }

    /** Presses the screen's button with that text. */
    private void clickScreenButton(String translationKey)
    {
        this.runOnClient(client ->
        {
            String text = Component.translatable(translationKey).getString();
            for (GuiEventListener child : client.gui.screen().children())
            {
                if (child instanceof Button button && button.getMessage().getString().equals(text)) {button.onPress(new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)); return;}
            }
            throw new AssertionError("Could not find button '" + translationKey + "' in " + client.gui.screen());
        });
    }

    /** What the task threw, as it is. */
    static <T> T join(CompletableFuture<T> future)
    {
        try {return future.join();}
        catch (CompletionException e)
        {
            if (e.getCause() instanceof RuntimeException exception) {throw exception;}
            if (e.getCause() instanceof Error error) {throw error;}
            throw e;
        }
    }

    public class WorldBuilder
    {
        /** Created from the title screen as a player would, with Fabric's consistent settings: flat, seed 1, no structures, no time, weather or mobs. */
        public TestSingleplayerContext create()
        {
            runOnClient(client ->
            {
                CreateWorldScreen.openFresh(client, () -> client.gui.setScreen(new TitleScreen()));
                WorldCreationUiState settings = ((CreateWorldScreen) client.gui.screen()).getUiState();
                settings.setWorldType(new WorldCreationUiState.WorldTypeEntry(settings.getSettings().worldgenLoadContext().lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)));
                settings.setSeed("1");
                settings.setGenerateStructures(false);
                settings.getGameRules().set(GameRules.ADVANCE_TIME, false, null);
                settings.getGameRules().set(GameRules.ADVANCE_WEATHER, false, null);
                settings.getGameRules().set(GameRules.SPAWN_MOBS, false, null);
                settings.getGameRules().set(GameRules.RESPAWN_RADIUS, 0, null);
            });
            clickScreenButton("selectWorld.create");
            waitFor(client -> client.level != null && !(client.gui.screen() instanceof LevelLoadingScreen), SharedConstants.TICKS_PER_MINUTE);
            return new TestSingleplayerContext(ClientGameTestContext.this, computeOnClient(Minecraft::getSingleplayerServer));
        }
    }
}
