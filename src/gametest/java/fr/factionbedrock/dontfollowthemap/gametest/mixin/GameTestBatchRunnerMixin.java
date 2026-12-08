package fr.factionbedrock.dontfollowthemap.gametest.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import fr.factionbedrock.dontfollowthemap.gametest.DFTMGameTests;
import net.minecraft.gametest.framework.GameTestBatchRunner;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The tests set apart by their padding too (gametest/Padding), as in 26.3: 1.20.1 lines them up by the size of their structure alone. */
@Mixin(GameTestBatchRunner.class)
public class GameTestBatchRunnerMixin
{
    @ModifyExpressionValue(method = "createStructuresForBatch", at = @At(value = "INVOKE", target = "Lnet/minecraft/gametest/framework/StructureUtils;getStructureBounds(Lnet/minecraft/world/level/block/entity/StructureBlockEntity;)Lnet/minecraft/world/phys/AABB;"))
    private AABB dontfollowthemap$withPadding(AABB structure, @Local GameTestInfo test) {return structure.inflate(DFTMGameTests.padding(test));}
}
