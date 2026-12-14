package fr.factionbedrock.dontfollowthemap.gametest.mixin;

import fr.factionbedrock.dontfollowthemap.gametest.DFTMGameTestMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestBatch;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.gametest.framework.GameTestTicker;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;

/**
 * The world of the server tests, as in 26.3: a flat sandstone desert (data/dontfollowthemap_gametest/worldgen/world_preset/flat_all_dimensions),
 * the tests standing on it at y 4, somewhere new each run as in 1.21.11 (1.20.1: always at 0, -60, 0, on the grass of the flat preset,
 * among what the tests of the previous runs left there).
 */
@Mixin(GameTestServer.class)
public class GameTestServerMixin
{
    //lambda$create$1: the lambda that loads the world (the annotation processor doesn't see lambdas)
    @SuppressWarnings("target")
    @Redirect(method = "lambda$create$1(Lnet/minecraft/world/level/LevelSettings;Lnet/minecraft/server/WorldLoader$DataLoadContext;)Lnet/minecraft/server/WorldLoader$DataLoadOutput;", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/presets/WorldPresets;FLAT:Lnet/minecraft/resources/ResourceKey;", opcode = Opcodes.GETSTATIC))
    private static ResourceKey<WorldPreset> dontfollowthemap$flatAllDimensions()
    {
        return ResourceKey.create(Registries.WORLD_PRESET, new ResourceLocation(DFTMGameTestMod.MODID, "flat_all_dimensions"));
    }

    //anywhere in the world, and the spawn there, as 1.21.11 picks the place (the level is one of the arguments)
    @ModifyArg(method = "startTests", at = @At(value = "INVOKE", target = "Lnet/minecraft/gametest/framework/GameTestRunner;runTestBatches(Ljava/util/Collection;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Rotation;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/gametest/framework/GameTestTicker;I)Ljava/util/Collection;"), index = 1)
    private BlockPos dontfollowthemap$somewhereNew(Collection<GameTestBatch> batches, BlockPos corner, Rotation rotation, ServerLevel level, GameTestTicker ticker, int testsPerRow)
    {
        BlockPos start = new BlockPos(level.random.nextIntBetweenInclusive(-14999992, 14999992), 4, level.random.nextIntBetweenInclusive(-14999992, 14999992));
        level.setDefaultSpawnPos(start, 0.0F);
        return start;
    }
}
