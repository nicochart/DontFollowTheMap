package fr.factionbedrock.dontfollowthemap.gametest.mixin;

import fr.factionbedrock.dontfollowthemap.gametest.DFTMGameTestMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.3's test padding (GameTest.padding), which 1.21.11 lacks: the structure is set that far in from the test block on every side,
 * and the room around it is cleared of blocks and entities along with it.
 */
@Mixin(TestInstanceBlockEntity.class)
public class TestInstanceBlockEntityMixin
{
    @Inject(method = "getStructurePos()Lnet/minecraft/core/BlockPos;", at = @At("RETURN"), cancellable = true)
    private void dontfollowthemap$padded(CallbackInfoReturnable<BlockPos> cir)
    {
        int padding = DFTMGameTestMod.padding((TestInstanceBlockEntity)(Object)this);
        cir.setReturnValue(cir.getReturnValue().offset(padding, padding, padding));
    }

    @ModifyArg(method = "placeStructure(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/gametest/framework/StructureUtils;clearSpaceForStructure(Lnet/minecraft/world/level/levelgen/structure/BoundingBox;Lnet/minecraft/server/level/ServerLevel;)V"))
    private BoundingBox dontfollowthemap$clearPadding(BoundingBox structure) {return structure.inflatedBy(DFTMGameTestMod.padding((TestInstanceBlockEntity)(Object)this));}

    @ModifyArg(method = "removeEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private AABB dontfollowthemap$emptyPadding(AABB structure) {return structure.inflate(DFTMGameTestMod.padding((TestInstanceBlockEntity)(Object)this));}
}
