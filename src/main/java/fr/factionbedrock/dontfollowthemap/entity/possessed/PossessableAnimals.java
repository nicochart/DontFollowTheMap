package fr.factionbedrock.dontfollowthemap.entity.possessed;

import fr.factionbedrock.dontfollowthemap.config.DFTMConfig;
import fr.factionbedrock.dontfollowthemap.mixin.LivingEntityMixin;
import fr.factionbedrock.dontfollowthemap.registry.DFTMEntities;
import fr.factionbedrock.dontfollowthemap.registry.DFTMSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/** The animals Herobrine can take over, and how each one becomes its possessed self (and back) without anything showing. */
public class PossessableAnimals
{
    public static final Kind<Sheep> SHEEP = new Kind<>(Sheep.class, EntityType.SHEEP, DFTMEntities.POSSESSED_SHEEP.get(), config -> config.possessedSheep,
            DFTMSounds.POSSESSED_SHEEP_AMBIENT.get(), DFTMSounds.POSSESSED_SHEEP_ATTACK.get(), (from, to) ->
            {
                to.setColor(from.getColor());
                to.setSheared(from.isSheared());
            });
    //cows, pigs and chickens have no variants in 1.20.1
    public static final Kind<Cow> COW = new Kind<>(Cow.class, EntityType.COW, DFTMEntities.POSSESSED_COW.get(), config -> config.possessedCows,
            DFTMSounds.POSSESSED_COW_AMBIENT.get(), DFTMSounds.POSSESSED_COW_ATTACK.get(), (from, to) -> {});
    //its saddle is no equipment in 1.20.1: the conversion doesn't keep it
    public static final Kind<Pig> PIG = new Kind<>(Pig.class, EntityType.PIG, DFTMEntities.POSSESSED_PIG.get(), config -> config.possessedPigs,
            DFTMSounds.POSSESSED_PIG_AMBIENT.get(), DFTMSounds.POSSESSED_PIG_ATTACK.get(), (from, to) -> {if (from.isSaddled()) {to.equipSaddle(null);}});
    public static final Kind<Chicken> CHICKEN = new Kind<>(Chicken.class, EntityType.CHICKEN, DFTMEntities.POSSESSED_CHICKEN.get(), config -> config.possessedChickens,
            DFTMSounds.POSSESSED_CHICKEN_AMBIENT.get(), DFTMSounds.POSSESSED_CHICKEN_ATTACK.get(), (from, to) -> to.eggTime = from.eggTime);
    public static final List<Kind<?>> ALL = List.of(SHEEP, COW, PIG, CHICKEN);

    /** The kinds the config allows the haunting to possess. */
    public static List<Kind<?>> enabled()
    {
        DFTMConfig config = DFTMConfig.get();
        return ALL.stream().filter(kind -> kind.enabled().test(config)).toList();
    }

    @Nullable public static Kind<?> byPlainType(EntityType<?> type)
    {
        for (Kind<?> kind : ALL) {if (kind.plainType() == type) {return kind;}}
        return null;
    }

    /** A plain adult animal of one of these kinds, free to move: not leashed, ridden, riding, or without AI. */
    public static boolean canBePossessed(Animal animal, Collection<Kind<?>> kinds)
    {
        Kind<?> kind = byPlainType(animal.getType());
        return kind != null && kinds.contains(kind) && animal.isAlive() && !animal.isBaby() && !animal.isLeashed() && !animal.isPassenger() && !animal.isVehicle() && !animal.isNoAi()
                && !(animal instanceof Chicken chicken && chicken.isChickenJockey());
    }

    /** Herobrine takes over this animal and makes it stare at the victim. Returns the possessed animal, or null if this animal can't be possessed. */
    @Nullable public static Animal possess(Animal animal, Player victim)
    {
        Kind<?> kind = byPlainType(animal.getType());
        return kind == null ? null : kind.possess(animal, victim);
    }

    /**
     * One kind of possessable animal. Its possessed entity extends the plain one, so that the vanilla renderer, model, variants,
     * sounds and loot all apply to it; copyLooks carries over everything that makes this particular animal look like itself.
     */
    public record Kind<A extends Animal>(Class<A> animalClass, EntityType<A> plainType, EntityType<? extends A> possessedType, Predicate<DFTMConfig> enabled,
                                         SoundEvent ambientSound, SoundEvent attackSound, BiConsumer<A, A> copyLooks)
    {
        @Nullable public Animal possess(Animal animal, Player victim)
        {
            A possessed = this.convert(this.animalClass.cast(animal), this.possessedType);
            if (possessed != null) {((PossessedAnimal) possessed).getPossession().setVictim(victim);}
            return possessed;
        }

        public void release(Animal possessed) {this.convert(this.animalClass.cast(possessed), this.plainType);}

        /**
         * What 1.21.11's Mob.convertTo does to a single mob, equipment kept (1.20.1's keeps less: neither the motion, the leash, the effects, the age, the tags nor the team),
         * but for what can't be on these animals or shows nowhere, and the drop chances that 1.20.1 keeps to itself. As there, this animal's looks are carried over
         * before the new one joins the level (1.20.1's adds it first: it would show its default looks for a tick), and Forge's conversion event lets other mods
         * carry over what they attached to it.
         */
        @Nullable private <T extends A> T convert(A from, EntityType<T> type)
        {
            T to = type.create(from.level());
            if (to == null) {return null;}
            Entity passenger = from.getFirstPassenger(), vehicle = from.getVehicle();
            to.copyPosition(from);
            to.setDeltaMovement(from.getDeltaMovement());
            if (passenger != null) {passenger.stopRiding(); passenger.startRiding(to, true);}
            if (vehicle != null) {from.stopRiding(); to.startRiding(vehicle, true);}
            for (EquipmentSlot slot : EquipmentSlot.values())
            {
                ItemStack stack = from.getItemBySlot(slot);
                if (!stack.isEmpty()) {to.setItemSlot(slot, stack.copyAndClear());}
            }
            to.fallDistance = from.fallDistance;
            //how long a player's blow still counts (for the experience it drops), not whose it was: as 1.21.11
            ((LivingEntityMixin) to).dontfollowthemap$setLastHurtByPlayerMemoryTime(((LivingEntityMixin) from).dontfollowthemap$getLastHurtByPlayerMemoryTime());
            to.yBodyRot = from.yBodyRot;
            to.setOnGround(from.onGround());
            if (from.isLeashed()) {to.setLeashedTo(from.getLeashHolder(), true);}
            from.getActiveEffects().forEach(effect -> to.addEffect(new MobEffectInstance(effect)));
            //after its effects: 1.20.1's absorption adds up as it starts
            to.setAbsorptionAmount(from.getAbsorptionAmount());
            to.setAge(from.getAge());
            to.setNoAi(from.isNoAi());
            if (from.isPersistenceRequired()) {to.setPersistenceRequired();}
            if (from.hasCustomName())
            {
                to.setCustomName(from.getCustomName());
                to.setCustomNameVisible(from.isCustomNameVisible());
            }
            to.setInvulnerable(from.isInvulnerable());
            to.setNoGravity(from.isNoGravity());
            to.setPortalCooldown(from.getPortalCooldown());
            to.setSilent(from.isSilent());
            from.getTags().forEach(to::addTag);
            if (from.getTeam() instanceof PlayerTeam team)
            {
                from.level().getScoreboard().addPlayerToTeam(to.getStringUUID(), team);
                from.level().getScoreboard().removePlayerFromTeam(from.getStringUUID(), team);
            }
            this.copy(from, to);
            ForgeEventFactory.onLivingConvert(from, to);
            from.level().addFreshEntity(to);
            from.discard();
            return to;
        }

        private void copy(A from, A to)
        {
            to.setHealth(from.getHealth());
            to.setYHeadRot(from.getYHeadRot());
            this.copyLooks.accept(from, to);
        }
    }
}
