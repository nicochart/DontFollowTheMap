package fr.factionbedrock.dontfollowthemap.gametest.mixin;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The world of the server tests, as in 26.3: a flat sandstone desert (data/dontfollowthemap-gametest/worldgen/world_preset/flat_all_dimensions),
 * the tests standing on it at y 4 (1.21.11: on the plains of the flat preset, at y -59).
 */
@Mixin(GameTestServer.class)
public class GameTestServerMixin
{
    //method_40377: the lambda that loads the world (the 1.21.11 jar keeps the intermediary names of lambdas)
    @Redirect(method = "method_40377", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/presets/WorldPresets;FLAT:Lnet/minecraft/resources/ResourceKey;", opcode = Opcodes.GETSTATIC))
    private static ResourceKey<WorldPreset> dontfollowthemap$flatAllDimensions()
    {
        return ResourceKey.create(Registries.WORLD_PRESET, Identifier.fromNamespaceAndPath("dontfollowthemap-gametest", "flat_all_dimensions"));
    }

    @ModifyConstant(method = "startTests", constant = @Constant(intValue = -59))
    private int dontfollowthemap$onTheSandstone(int y) {return 4;}
}
