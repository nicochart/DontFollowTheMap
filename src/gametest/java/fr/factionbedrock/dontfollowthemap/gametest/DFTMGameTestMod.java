package fr.factionbedrock.dontfollowthemap.gametest;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.gamerules.GameRuleMap;
import net.minecraft.world.level.gamerules.GameRules;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** The game tests: the server ones (DFTMGameTests, one test per @GameTest method, named as Fabric names them), and the client one when asked for (-Ddontfollowthemap.clientGameTest=true). */
@Mod(DFTMGameTestMod.MODID)
public class DFTMGameTestMod
{
    public static final String MODID = "dontfollowthemap_gametest";
    public static final String DEFAULT_ENVIRONMENT = "dontfollowthemap:default";
    private static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, MODID);
    private static final List<Method> TESTS = Arrays.stream(DFTMGameTests.class.getDeclaredMethods()).filter(method -> method.isAnnotationPresent(GameTest.class)).toList();
    /** The padding of each test, which 1.21.11 leaves out of the test data (gametest/mixin applies it). */
    private static final Map<Identifier, Integer> PADDINGS = TESTS.stream().collect(Collectors.toMap(DFTMGameTestMod::id, method -> method.getAnnotation(GameTest.class).padding()));

    public DFTMGameTestMod(IEventBus modBus, Dist dist)
    {
        DFTMGameTests tests = new DFTMGameTests();
        for (Method method : TESTS) {TEST_FUNCTIONS.register(name(method), () -> helper -> run(tests, method, helper));}
        TEST_FUNCTIONS.register(modBus);
        modBus.addListener(DFTMGameTestMod::registerTests);
        if (dist == Dist.CLIENT && Boolean.getBoolean("dontfollowthemap.clientGameTest")) {ClientGameTestContext.start(new DFTMClientGameTest()::runTest);}
    }

    /** Fabric's tests found their environments among the data driven ones, which this event can't look up: they are defined here (each one is a batch of tests run together). */
    private static void registerTests(RegisterGameTestsEvent event)
    {
        Map<String, TestEnvironmentDefinition> definitions = Map.of("default", new TestEnvironmentDefinition.AllOf(), "survival_players", new TestEnvironmentDefinition.AllOf(),
                "herobrine_fight", new TestEnvironmentDefinition.AllOf(), "herobrine_shield", new TestEnvironmentDefinition.AllOf(), "herobrine_walls", new TestEnvironmentDefinition.AllOf(),
                "survival_no_random_ticks", new TestEnvironmentDefinition.SetGameRules(new GameRuleMap.Builder().set(GameRules.RANDOM_TICK_SPEED, 0).build()),
                "survival_no_tnt", new TestEnvironmentDefinition.SetGameRules(new GameRuleMap.Builder().set(GameRules.TNT_EXPLODES, false).build()));
        Map<Identifier, Holder<TestEnvironmentDefinition>> environments = new HashMap<>();
        definitions.forEach((name, definition) -> environments.put(DontFollowTheMap.id(name), event.registerEnvironment(DontFollowTheMap.id(name), definition)));
        for (Method method : TESTS)
        {
            GameTest test = method.getAnnotation(GameTest.class);
            Holder<TestEnvironmentDefinition> environment = Objects.requireNonNull(environments.get(Identifier.parse(test.environment())), () -> "Unknown test environment " + test.environment());
            TestData<Holder<TestEnvironmentDefinition>> data = new TestData<>(environment, Identifier.parse(test.structure()),
                    test.maxTicks(), test.setupTicks(), test.required(), test.rotation(), test.manualOnly(), test.maxAttempts(), test.requiredSuccesses(), test.skyAccess());
            Identifier id = id(method);
            event.registerTest(id, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id), data));
        }
    }

    /** The padding of a test (gametest/mixin): none for the tests that are not these ones (vanilla's always_pass), as in 26.3. */
    public static int padding(TestInstanceBlockEntity test) {return test.test().map(key -> PADDINGS.getOrDefault(key.identifier(), 0)).orElse(0);}

    /** As Fabric does: what the test throws (its failed assertions) is thrown as it is. */
    private static void run(DFTMGameTests tests, Method method, GameTestHelper helper)
    {
        try {method.invoke(tests, helper);}
        catch (InvocationTargetException e) {throw e.getCause() instanceof RuntimeException exception ? exception : new RuntimeException(e.getCause());}
        catch (IllegalAccessException e) {throw new IllegalStateException(e);}
    }

    /** Fabric's: dftmgame_tests_ then the method's name in snake case. */
    private static String name(Method method) {return (DFTMGameTests.class.getSimpleName() + "_" + method.getName()).replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);}

    private static Identifier id(Method method) {return Identifier.fromNamespaceAndPath(MODID, name(method));}
}
