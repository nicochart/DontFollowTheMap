package fr.factionbedrock.dontfollowthemap.gametest.mixin;

import fr.factionbedrock.dontfollowthemap.gametest.DFTMGameTests;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.3's test padding (gametest/Padding), which 1.20.1 lacks, on 1.21.11's test area: the structure is set one block above and south of its corner
 * (as 1.21.11 sets it from its test block), and that far further in, without the command block and the button 1.20.1 puts next to it.
 * Its bounds are 1.21.11's (whole blocks, from its first one), whatever becomes of its structure block (it goes when the test starts: DFTMGameTests.setUp).
 */
@Mixin(GameTestInfo.class)
public abstract class GameTestInfoMixin
{
    @Shadow private BlockPos structureBlockPos;
    @Shadow @Nullable private StructureBlockEntity structureBlockEntity;

    @ModifyVariable(method = "spawnStructure", at = @At("HEAD"), argsOnly = true)
    private BlockPos dontfollowthemap$padded(BlockPos corner)
    {
        int padding = DFTMGameTests.padding((GameTestInfo) (Object) this);
        return corner.offset(padding, padding + 1, padding + 1);
    }

    @Redirect(method = "spawnStructure", at = @At(value = "INVOKE", target = "Lnet/minecraft/gametest/framework/StructureUtils;addCommandBlockAndButtonToStartTest(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Rotation;Lnet/minecraft/server/level/ServerLevel;)V"))
    private void dontfollowthemap$noStartButton(BlockPos structure, BlockPos offset, Rotation rotation, ServerLevel level) {}

    @Inject(method = "getStructureBounds", at = @At("HEAD"), cancellable = true)
    private void dontfollowthemap$wholeBlocks(CallbackInfoReturnable<AABB> cir)
    {
        if (this.structureBlockEntity != null) {cir.setReturnValue(new AABB(this.structureBlockPos, this.structureBlockPos.offset(this.structureBlockEntity.getStructureSize())));}
    }
}
