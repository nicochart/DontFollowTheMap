package fr.factionbedrock.dontfollowthemap.gametest.mixin;

import fr.factionbedrock.dontfollowthemap.gametest.DFTMGameTests;
import net.minecraft.gametest.framework.GameTestBatchRunner;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The tests set apart by their padding too (gametest/Padding), as in 26.3: 1.20.1 lines them up by the size of their structure alone. */
@Mixin(GameTestBatchRunner.class)
public class GameTestBatchRunnerMixin
{
    /** The test whose structure is being placed (its name is asked for first). */
    @Unique private GameTestInfo dontfollowthemap$test;

    @Redirect(method = "createStructuresForBatch", at = @At(value = "INVOKE", target = "Lnet/minecraft/gametest/framework/GameTestInfo;getStructureName()Ljava/lang/String;"))
    private String dontfollowthemap$placing(GameTestInfo test)
    {
        this.dontfollowthemap$test = test;
        return test.getStructureName();
    }

    @Redirect(method = "createStructuresForBatch", at = @At(value = "INVOKE", target = "Lnet/minecraft/gametest/framework/StructureUtils;getStructureBounds(Lnet/minecraft/world/level/block/entity/StructureBlockEntity;)Lnet/minecraft/world/phys/AABB;"))
    private AABB dontfollowthemap$withPadding(StructureBlockEntity structure) {return StructureUtils.getStructureBounds(structure).inflate(DFTMGameTests.padding(this.dontfollowthemap$test));}
}
