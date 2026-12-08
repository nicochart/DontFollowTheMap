package fr.factionbedrock.dontfollowthemap.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TntBlock;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** A TNT lit by someone, as a player lights it (entity/TntPrank): in 1.21.11, only the block itself can say who lit it. */
@Mixin(TntBlock.class)
public interface TntBlockMixin
{
    @Invoker("prime")
    static boolean dontfollowthemap$prime(Level level, BlockPos pos, @Nullable LivingEntity source) {throw new AssertionError();}
}
