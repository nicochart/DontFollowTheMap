package fr.factionbedrock.dontfollowthemap.gametest.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** How long an item has yet to be used for: 1.20.1 counts the time a shield takes to come up with it (DFTMGameTests.raiseShield). */
@Mixin(LivingEntity.class)
public interface LivingEntityMixin
{
    @Accessor("useItemRemaining")
    void dontfollowthemap$setUseItemRemaining(int ticks);
}
