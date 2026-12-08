package fr.factionbedrock.dontfollowthemap.entity.possessed;

import fr.factionbedrock.dontfollowthemap.config.DFTMConfig;
import fr.factionbedrock.dontfollowthemap.registry.DFTMEntities;
import fr.factionbedrock.dontfollowthemap.registry.DFTMSounds;
import net.minecraft.sounds.SoundEvent;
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
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/** The animals Herobrine can take over, and how each one becomes its possessed self (and back) without anything showing. */
public class PossessableAnimals
{
    public static final Kind<Sheep> SHEEP = new Kind<>(Sheep.class, EntityType.SHEEP, DFTMEntities.POSSESSED_SHEEP, config -> config.possessedSheep,
            DFTMSounds.POSSESSED_SHEEP_AMBIENT, DFTMSounds.POSSESSED_SHEEP_ATTACK, (from, to) ->
            {
                to.setColor(from.getColor());
                to.setSheared(from.isSheared());
            });
    //cows, pigs and chickens have no variants in 1.20.1
    public static final Kind<Cow> COW = new Kind<>(Cow.class, EntityType.COW, DFTMEntities.POSSESSED_COW, config -> config.possessedCows,
            DFTMSounds.POSSESSED_COW_AMBIENT, DFTMSounds.POSSESSED_COW_ATTACK, (from, to) -> {});
    //its saddle is no equipment in 1.20.1: the conversion doesn't keep it
    public static final Kind<Pig> PIG = new Kind<>(Pig.class, EntityType.PIG, DFTMEntities.POSSESSED_PIG, config -> config.possessedPigs,
            DFTMSounds.POSSESSED_PIG_AMBIENT, DFTMSounds.POSSESSED_PIG_ATTACK, (from, to) -> {if (from.isSaddled()) {to.equipSaddle(null);}});
    public static final Kind<Chicken> CHICKEN = new Kind<>(Chicken.class, EntityType.CHICKEN, DFTMEntities.POSSESSED_CHICKEN, config -> config.possessedChickens,
            DFTMSounds.POSSESSED_CHICKEN_AMBIENT, DFTMSounds.POSSESSED_CHICKEN_ATTACK, (from, to) -> to.eggTime = from.eggTime);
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
         * What Mob.convertTo does (equipment kept), except that this animal's looks are carried over before the new one joins the level:
         * 1.20.1's convertTo adds it first, and it would show its default looks for a tick.
         */
        @Nullable private <T extends A> T convert(A from, EntityType<T> type)
        {
            T to = type.create(from.level());
            if (to == null) {return null;}
            to.copyPosition(from);
            to.setBaby(from.isBaby());
            to.setNoAi(from.isNoAi());
            if (from.hasCustomName())
            {
                to.setCustomName(from.getCustomName());
                to.setCustomNameVisible(from.isCustomNameVisible());
            }
            if (from.isPersistenceRequired()) {to.setPersistenceRequired();}
            to.setInvulnerable(from.isInvulnerable());
            for (EquipmentSlot slot : EquipmentSlot.values())
            {
                ItemStack stack = from.getItemBySlot(slot);
                if (!stack.isEmpty()) {to.setItemSlot(slot, stack.copyAndClear());}
            }
            this.copy(from, to);
            from.level().addFreshEntity(to);
            if (from.isPassenger())
            {
                Entity vehicle = from.getVehicle();
                from.stopRiding();
                to.startRiding(vehicle, true);
            }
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
