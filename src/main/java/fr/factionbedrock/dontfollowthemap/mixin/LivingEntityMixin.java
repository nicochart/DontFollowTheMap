package fr.factionbedrock.dontfollowthemap.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** What 1.20.1 keeps to itself: the player who last hurt a living entity and for how many more ticks it counts (haunting/HauntingDirector, entity/possessed/PossessableAnimals), and its jump (entity/Pursuit). */
@Mixin(LivingEntity.class)
public interface LivingEntityMixin
{
    @Accessor("lastHurtByPlayer") @Nullable Player dontfollowthemap$getLastHurtByPlayer();
    @Accessor("lastHurtByPlayerTime") int dontfollowthemap$getLastHurtByPlayerMemoryTime();
    @Accessor("lastHurtByPlayerTime") void dontfollowthemap$setLastHurtByPlayerMemoryTime(int ticks);
    @Invoker("jumpFromGround") void dontfollowthemap$jumpFromGround();
}
