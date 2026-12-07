package fr.factionbedrock.dontfollowthemap.entity;

import fr.factionbedrock.dontfollowthemap.haunting.HauntSpots;
import fr.factionbedrock.dontfollowthemap.registry.DFTMSounds;
import fr.factionbedrock.dontfollowthemap.util.Facing;
import fr.factionbedrock.dontfollowthemap.util.HauntEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Herobrine's part of the TNT his enderman disguise put down (see EndermanDisguiseEntity), once the disguise is dropped. */
public class TntPrank
{
    public enum Ending
    {
        /** Nobody touched the TNT: he lights it with a flint and steel, as a player would (so not when the tnt_explodes game rule says no), and he is gone. */
        LIGHT,
        /** It was broken before he could light it: caught with his flint and steel in hand, he is gone. */
        CAUGHT,
        /**
         * The player lit it themselves: he pours water on it (it breaks nothing in the water), takes his water back once it went off,
         * and brings them a TNT of their own: "DIY".
         */
        DOUSE
    }

    /** LIGHT: he lights it this long after showing himself, and is gone this long after. CAUGHT: he is gone this long after showing himself. */
    private static final int LIGHT_TICKS = 10, GONE_AFTER_LIGHT_TICKS = 10, CAUGHT_TICKS = 15;
    /**
     * DOUSE: the water goes on the TNT this long after he shows himself; he takes it back this long after it went off; he walks to the player
     * for this long at most (then a blink takes him there); he holds their TNT up this long before dropping it, and is gone this long after.
     */
    private static final int POUR_TICKS = 6, TAKE_BACK_TICKS = 20, WALK_TICKS = 20 * 10, SHOW_TICKS = 10, GONE_AFTER_GIFT_TICKS = 30;
    private static final double WALKING_SPEED = 0.93D, GIVING_DISTANCE = 2.5D;

    private final HerobrineApparitionEntity herobrine;
    private final Ending ending;
    private final BlockPos tnt;
    /** DOUSE: the TNT the player lit, and the water he poured on it. */
    @Nullable private final PrimedTnt lit;
    @Nullable private BlockPos water;
    private int ticks;
    /** DOUSE: when the TNT went off, when he got to the player (-1: not yet). */
    private int wentOffAt = -1, arrivedAt = -1;

    public TntPrank(HerobrineApparitionEntity herobrine, Ending ending, BlockPos tnt, @Nullable PrimedTnt lit)
    {
        this.herobrine = herobrine;
        this.ending = ending;
        this.tnt = tnt.immutable();
        this.lit = lit;
        this.hold(new ItemStack(ending == Ending.DOUSE ? Items.WATER_BUCKET : Items.FLINT_AND_STEEL));
    }

    public Ending getEnding() {return this.ending;}

    public void tick(ServerLevel level, ServerPlayer target)
    {
        this.ticks++;
        switch (this.ending)
        {
            case LIGHT -> this.light(level);
            case CAUGHT ->
            {
                Facing.turn(this.herobrine, Vec3.atCenterOf(this.tnt));
                if (this.ticks >= CAUGHT_TICKS) {this.herobrine.vanish(level, true);}
            }
            case DOUSE -> this.douse(level, target);
        }
    }

    private void light(ServerLevel level)
    {
        Facing.turn(this.herobrine, Vec3.atCenterOf(this.tnt));
        if (this.ticks == LIGHT_TICKS)
        {
            this.herobrine.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT);
            level.playSound(null, this.tnt, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
            //lit as a player lights it (TntBlock.useItemOn): what blows up is up to the game rules, not to mob griefing
            if (level.getBlockState(this.tnt).is(Blocks.TNT) && TntBlock.prime(level, this.tnt, this.herobrine, new ItemStack(Items.FLINT_AND_STEEL)))
            {
                level.setBlock(this.tnt, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE);
            }
        }
        else if (this.ticks >= LIGHT_TICKS + GONE_AFTER_LIGHT_TICKS) {this.herobrine.vanish(level, true);}
    }

    private void douse(ServerLevel level, ServerPlayer target)
    {
        //the water on the TNT, right away
        if (this.ticks <= POUR_TICKS)
        {
            BlockPos at = this.lit != null && !this.lit.isRemoved() ? this.lit.blockPosition() : this.tnt;
            Facing.turn(this.herobrine, Vec3.atCenterOf(at));
            if (this.ticks == POUR_TICKS) {this.pour(level, at);}
            return;
        }
        //until it goes off
        if (this.wentOffAt < 0)
        {
            if (this.water != null) {Facing.turn(this.herobrine, Vec3.atCenterOf(this.water));}
            if (this.lit == null || this.lit.isRemoved()) {this.wentOffAt = this.ticks;}
            return;
        }
        //his water back in his bucket
        if (this.ticks <= this.wentOffAt + TAKE_BACK_TICKS)
        {
            if (this.water != null) {Facing.turn(this.herobrine, Vec3.atCenterOf(this.water));}
            if (this.ticks == this.wentOffAt + TAKE_BACK_TICKS) {this.takeBack(level);}
            return;
        }
        //then to the player, with a TNT of their own
        if (this.arrivedAt < 0)
        {
            if (this.herobrine.distanceTo(target) > GIVING_DISTANCE && this.ticks < this.wentOffAt + TAKE_BACK_TICKS + WALK_TICKS)
            {
                if (this.ticks % 10 == 0) {this.herobrine.getNavigation().moveTo(target, WALKING_SPEED);}
                return;
            }
            if (this.herobrine.distanceTo(target) > GIVING_DISTANCE) {this.blinkTo(level, target);}
            this.herobrine.getNavigation().stop();
            ItemStack diy = new ItemStack(Items.TNT);
            diy.set(DataComponents.CUSTOM_NAME, Component.literal("DIY"));
            this.hold(diy);
            this.arrivedAt = this.ticks;
            return;
        }
        if (this.ticks == this.arrivedAt + SHOW_TICKS) {this.give(level, target);}
        else if (this.ticks >= this.arrivedAt + SHOW_TICKS + GONE_AFTER_GIFT_TICKS) {this.herobrine.vanish(level, true);}
    }

    private void pour(ServerLevel level, BlockPos at)
    {
        this.herobrine.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT);
        level.playSound(null, at, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (level.getBlockState(at).canBeReplaced() && level.getFluidState(at).isEmpty())
        {
            level.setBlock(at, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
            level.gameEvent(this.herobrine, GameEvent.FLUID_PLACE, at);
            this.water = at;
        }
        this.hold(new ItemStack(Items.BUCKET));
    }

    private void takeBack(ServerLevel level)
    {
        BlockPos at = this.water;
        if (at == null || !level.getFluidState(at).isSourceOfType(Fluids.WATER)) {return;}
        this.herobrine.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT);
        level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        level.playSound(null, at, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(this.herobrine, GameEvent.FLUID_PICKUP, at);
        this.hold(new ItemStack(Items.WATER_BUCKET));
    }

    /** Couldn't walk there in time: in a blink, right in front of them. */
    private void blinkTo(ServerLevel level, ServerPlayer target)
    {
        Vec3 way = this.herobrine.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
        Vec3 spot = target.position().add(way.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, target.getYRot()).scale(2.0D) : way.normalize().scale(2.0D));
        BlockPos room = HauntSpots.findRoomForHerobrineDown(level, Mth.floor(spot.x), Mth.floor(spot.z), Mth.floor(target.getY()) + 1, Mth.floor(target.getY()) - 2);
        if (room == null) {return;}
        HauntEffects.puffOfSmoke(level, this.herobrine.position(), 15, DFTMSounds.BLINK.get(), 0.6F, 1.3F);
        this.herobrine.teleportTo(room.getX() + 0.5D, room.getY(), room.getZ() + 0.5D);
        this.herobrine.faceTowards(target);
    }

    /** The TNT in his hand thrown at their feet, as a player drops an item. */
    private void give(ServerLevel level, ServerPlayer target)
    {
        ItemStack diy = this.herobrine.getMainHandItem().copy();
        Vec3 from = this.herobrine.getEyePosition().subtract(0.0D, 0.3D, 0.0D);
        Vec3 way = target.position().subtract(this.herobrine.position()).multiply(1.0D, 0.0D, 1.0D);
        way = way.lengthSqr() < 1.0E-4D ? Vec3.ZERO : way.normalize();
        ItemEntity item = new ItemEntity(level, from.x, from.y, from.z, diy);
        item.setDeltaMovement(way.x * 0.3D, 0.1D, way.z * 0.3D);
        item.setPickUpDelay(20);
        level.addFreshEntity(item);
        this.herobrine.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT);
        this.herobrine.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
    }

    private void hold(ItemStack stack)
    {
        this.herobrine.setItemSlot(EquipmentSlot.MAINHAND, stack);
        this.herobrine.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }
}
