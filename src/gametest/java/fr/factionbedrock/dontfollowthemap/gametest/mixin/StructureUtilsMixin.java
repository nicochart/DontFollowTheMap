package fr.factionbedrock.dontfollowthemap.gametest.mixin;

import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Nothing cleared when a test's structure is placed: its room is, when the test starts, as 1.21.11 clears it (DFTMGameTests.setUp).
 * 1.20.1 would dig into the ground around, putting back the layers of its own flat world.
 */
@Mixin(StructureUtils.class)
public class StructureUtilsMixin
{
    @Redirect(method = "spawnStructure", at = @At(value = "INVOKE", target = "Lnet/minecraft/gametest/framework/StructureUtils;clearSpaceForStructure(Lnet/minecraft/world/level/levelgen/structure/BoundingBox;ILnet/minecraft/server/level/ServerLevel;)V"))
    private static void dontfollowthemap$clearedWhenStarted(BoundingBox structure, int ground, ServerLevel level) {}
}
