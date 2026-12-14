package fr.factionbedrock.dontfollowthemap.gametest;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import net.minecraft.CrashReport;
import net.minecraft.SharedConstants;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;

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
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {if (event.phase == TickEvent.Phase.END) {ticked(false);}});
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, TickEvent.ClientTickEvent.class, event ->
        {
            if (event.phase != TickEvent.Phase.END) {return;}
            ticked(true);
            if (started || Minecraft.getInstance().getOverlay() != null) {return;}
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
            //what the dev client shows once loaded, unnumbered (Fabric's takes none)
            context.waitTicks(40);
            context.grab("title_screen.png");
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
            options.onboardAccessibility = false;
            options.renderDistance().set(5);
            options.getSoundSourceOptionInstance(SoundSource.MUSIC).set(0.0D);
            options.pauseOnLostFocus = false;
            options.save();
            if (!(client.screen instanceof TitleScreen)) {client.setScreen(new TitleScreen());}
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
    public void takeScreenshot(String name) {this.grab(String.format(Locale.ROOT, "%04d_%s.png", screenshots++, name));}

    private void grab(String file) {this.runOnClient(client -> Screenshot.grab(client.gameDirectory, file, client.getMainRenderTarget(), message -> {}));}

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
            for (GuiEventListener child : client.screen.children())
            {
                if (child instanceof Button button && button.getMessage().getString().equals(text)) {button.onPress(); return;}
            }
            throw new AssertionError("Could not find button '" + translationKey + "' in " + client.screen);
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
                CreateWorldScreen.openFresh(client, client.screen);
                WorldCreationUiState settings = ((CreateWorldScreen) client.screen).getUiState();
                settings.setWorldType(new WorldCreationUiState.WorldTypeEntry(settings.getSettings().worldgenLoadContext().registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)));
                settings.setSeed("1");
                settings.setGenerateStructures(false);
                settings.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, null);
                settings.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
                settings.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
            });
            clickScreenButton("selectWorld.create");
            //as Fabric does, past the warning about experimental settings; 1.20.1 closes its last loading screen once the player's chunk is drawn
            for (int tick = 0; !computeOnClient(client -> client.level != null && client.screen == null); tick++)
            {
                if (tick > SharedConstants.TICKS_PER_MINUTE) {throw new AssertionError("Timeout loading world");}
                if (computeOnClient(client -> client.screen instanceof ConfirmScreen warning && warning.getTitle().getContents() instanceof TranslatableContents title
                        && title.getKey().equals("selectWorld.warning.experimental.title"))) {clickScreenButton("gui.yes");}
                waitTick();
            }
            return new TestSingleplayerContext(ClientGameTestContext.this, computeOnClient(Minecraft::getSingleplayerServer));
        }
    }
}
