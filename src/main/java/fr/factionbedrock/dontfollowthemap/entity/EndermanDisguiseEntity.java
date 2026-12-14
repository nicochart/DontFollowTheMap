package fr.factionbedrock.dontfollowthemap.entity;

import fr.factionbedrock.dontfollowthemap.haunting.HauntSpots;
import fr.factionbedrock.dontfollowthemap.registry.DFTMEntities;
import fr.factionbedrock.dontfollowthemap.util.Facing;
import fr.factionbedrock.dontfollowthemap.util.Players;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Herobrine as an enderman, a TNT in its hands (HauntEvents.tntEnderman). It shows up right in front of its player, with an enderman's teleport,
 * stares at them, puts the TNT down between them, and stares at it: a few seconds later, Herobrine himself lights it (see TntPrank).
 * Hit by a player, it turns into his stalker. The TNT broken in time, Herobrine shows himself, flint and steel in hand, and is gone;
 * lit by someone else, he puts it out... and brings them one. Nothing else about it is an enderman's: it doesn't attack, wander, teleport away,
 * nor mind water or daylight.
 */
public class EndermanDisguiseEntity extends EnderMan
{
    /** It stares at its player this long before putting the TNT down, then at the TNT this long before Herobrine lights it. */
    public static final int STARE_TICKS = 30, WATCH_TICKS = 60;
    /** With something in the way of the TNT (its player stepped there...), it waits this long at most, then leaves with it. */
    private static final int PUT_DOWN_PATIENCE = 40;

    @Nullable private UUID targetId;
    @Nullable private BlockPos tnt;
    private boolean putDown;
    private int ticks;

    public EndermanDisguiseEntity(EntityType<? extends EndermanDisguiseEntity> type, Level level)
    {
        super(type, level);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {return EnderMan.createAttributes();}

    /** Standing there (feet), after this player, with its TNT for that spot: an enderman's arrival. */
    public static EndermanDisguiseEntity spawn(ServerLevel level, Vec3 feet, ServerPlayer target, BlockPos tnt)
    {
        EndermanDisguiseEntity enderman = new EndermanDisguiseEntity(DFTMEntities.DISGUISED_ENDERMAN.get(), level);
        enderman.targetId = target.getUUID();
        enderman.tnt = tnt.immutable();
        enderman.setCarriedBlock(Blocks.TNT.defaultBlockState());
        enderman.moveTo(feet.x, feet.y, feet.z, 0.0F, 0.0F);
        Facing.turn(enderman, target.getEyePosition());
        level.addFreshEntity(enderman);
        level.playSound(null, feet.x, feet.y, feet.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.PORTAL, feet.x, feet.y + 1.4D, feet.z, 64, 0.4D, 1.2D, 0.4D, 0.4D);
        level.gameEvent(enderman, GameEvent.TELEPORT, feet);
        return enderman;
    }

    /** Whether it comes for that player. */
    public boolean isAfter(ServerPlayer player) {return player.getUUID().equals(this.targetId);}

    @Nullable public BlockPos getTnt() {return this.tnt;}

    /** Whether the TNT is down already. */
    public boolean hasPutDown() {return this.putDown;}

    //none of an enderman's goals: Herobrine drives it (below)
    @Override protected void registerGoals() {}

    //nor its daylight teleports
    @Override protected void customServerAiStep()
    {
        ServerLevel level = (ServerLevel) this.level();
        ServerPlayer target = Players.inLevel(level, this.targetId);
        if (target == null || !Players.isInTheGame(target) || this.distanceToSqr(target) > 48.0D * 48.0D || this.tnt == null)
        {
            this.leave(level);
            return;
        }
        this.ticks++;
        if (!this.putDown)
        {
            Facing.turn(this, target.getEyePosition());
            if (this.ticks >= STARE_TICKS && !this.putDownTnt(level) && this.ticks >= STARE_TICKS + PUT_DOWN_PATIENCE) {this.leave(level);}
            return;
        }
        Facing.turn(this, Vec3.atCenterOf(this.tnt));
        //not there any more: broken, or lit by someone else (it can't be lit by Herobrine yet)
        if (!level.getBlockState(this.tnt).is(Blocks.TNT))
        {
            PrimedTnt lit = this.findLitTnt(level);
            HerobrineApparitionEntity.tntPrank(level, this, target, lit != null ? TntPrank.Ending.DOUSE : TntPrank.Ending.CAUGHT, this.tnt, lit);
        }
        else if (this.ticks >= STARE_TICKS + WATCH_TICKS) {HerobrineApparitionEntity.tntPrank(level, this, target, TntPrank.Ending.LIGHT, this.tnt, null);}
    }

    /** Puts the TNT down on its spot, if nothing is in the way. */
    private boolean putDownTnt(ServerLevel level)
    {
        BlockPos pos = this.tnt;
        BlockState tnt = Blocks.TNT.defaultBlockState();
        if (pos == null || !HauntSpots.isReplaceable(level, pos) || !level.getEntities((Entity) null, new AABB(pos)).isEmpty()) {return false;}
        level.setBlock(pos, tnt, Block.UPDATE_ALL);
        SoundType sound = tnt.getSoundType();
        level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(this, tnt));
        this.setCarriedBlock(null);
        this.putDown = true;
        return true;
    }

    @Nullable private PrimedTnt findLitTnt(ServerLevel level)
    {
        List<PrimedTnt> lit = level.getEntitiesOfClass(PrimedTnt.class, new AABB(this.tnt).inflate(1.0D));
        return lit.isEmpty() ? null : lit.get(0);
    }

    /** Gone the way an enderman goes (with its TNT, if it still has it). */
    private void leave(ServerLevel level)
    {
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.4D, this.getZ(), 64, 0.4D, 1.2D, 0.4D, 0.4D);
        this.discard();
    }

    @Override public boolean hurt(DamageSource source, float damage)
    {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {return super.hurt(source, damage);}
        //hit by a player (or their arrow): Herobrine drops his disguise and comes for them; nothing else hurts it
        if (this.level() instanceof ServerLevel level && source.getEntity() instanceof ServerPlayer player && Players.isInTheGame(player)) {HerobrineApparitionEntity.replace(level, this, player);}
        return false;
    }

    @Override public boolean isSensitiveToWater() {return false;}
    @Override public boolean isPushable() {return false;}
    @Override public void push(Entity entity) {}
    @Override protected void doPush(Entity entity) {}
    @Override public boolean removeWhenFarAway(double distSqr) {return false;}
    @Override public boolean canBeLeashed(Player player) {return false;}
    @Override protected boolean shouldDropLoot() {return false;}
}
