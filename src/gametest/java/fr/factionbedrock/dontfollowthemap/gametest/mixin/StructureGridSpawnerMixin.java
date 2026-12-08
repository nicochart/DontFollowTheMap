package fr.factionbedrock.dontfollowthemap.gametest.mixin;

import fr.factionbedrock.dontfollowthemap.gametest.DFTMGameTestMod;
import net.minecraft.gametest.framework.StructureGridSpawner;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The tests set apart by their padding too (GameTest.padding), as in 26.3: 1.21.11 lines them up by the size of their structure alone. */
@Mixin(StructureGridSpawner.class)
public class StructureGridSpawnerMixin
{
    @Redirect(method = "spawnStructure", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/TestInstanceBlockEntity;getStructureBounds()Lnet/minecraft/world/phys/AABB;"))
    private AABB dontfollowthemap$withPadding(TestInstanceBlockEntity test) {return test.getStructureBounds().inflate(DFTMGameTestMod.padding(test));}
}
