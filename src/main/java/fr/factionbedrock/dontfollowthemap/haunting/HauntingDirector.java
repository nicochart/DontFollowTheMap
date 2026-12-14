package fr.factionbedrock.dontfollowthemap.haunting;

import fr.factionbedrock.dontfollowthemap.config.DFTMConfig;
import fr.factionbedrock.dontfollowthemap.entity.HerobrineApparitionEntity;
import fr.factionbedrock.dontfollowthemap.entity.HerobrineEntity;
import fr.factionbedrock.dontfollowthemap.entity.ImitatorEntity;
import fr.factionbedrock.dontfollowthemap.entity.UnseenEntity;
import fr.factionbedrock.dontfollowthemap.entity.possessed.PossessableAnimals;
import fr.factionbedrock.dontfollowthemap.entity.possessed.PossessedAnimal;
import fr.factionbedrock.dontfollowthemap.item.SealMaps;
import fr.factionbedrock.dontfollowthemap.mixin.LivingEntityMixin;
import fr.factionbedrock.dontfollowthemap.registry.DFTMAttachments;
import fr.factionbedrock.dontfollowthemap.registry.DFTMSounds;
import fr.factionbedrock.dontfollowthemap.util.DFTMAdvancements;
import fr.factionbedrock.dontfollowthemap.util.Players;
import fr.factionbedrock.dontfollowthemap.world.SealShrines;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Decides when something happens to whom. Once per second, each haunted player whose next event is due gets one
 * (picked according to their stage); the other events answer what the player does (killing, sleeping, mining).
 */
public class HauntingDirector
{
    private static final int UPDATE_INTERVAL = 20;
    private static final long RETRY_DELAY = 20L * 30L;
    private static final long MAP_REPLACEMENT_DELAY = HauntingData.DAY * 2L;

    public enum Event {SIGHTING, STALK, TORCHES, SIGN, BUILD, POSSESSION, IMITATOR, ENDERMAN}

    /** Players whose next mined drops will be stolen no matter what (set by the command, kept until it happens). */
    private static final Set<UUID> FORCED_THEFTS = new HashSet<>();

    public static void registerEvents()
    {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {if (event.phase == TickEvent.Phase.END) {onServerTick(event.getServer());}});
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) ->
        {
            DelayedTasks.clear();
            FORCED_THEFTS.clear();
            TunnelWatcher.clear();
            HauntedSync.clear();
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) ->
        {
            if (!(event.getEntity() instanceof ServerPlayer player)) {return;}
            HauntedSync.forget(player);
            TunnelWatcher.forget(player);
        });
        //last, and only if nothing cancelled them: they are about to happen then (a death is also played out on clients)
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (LivingDeathEvent event) -> {if (!event.getEntity().level().isClientSide()) {onDeath(event.getEntity(), event.getSource());}});
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (BlockEvent.BreakEvent event) -> {if (event.getPlayer() instanceof ServerPlayer serverPlayer) {onBlockBroken(serverPlayer, event.getPos());}});
        //the game checks whether they can sleep after this event: they are looked at once it has put them to bed, a tick later
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (PlayerSleepInBedEvent event) ->
        {
            BlockPos bedPos = event.getPos();
            if (event.getResultStatus() == null && event.getEntity() instanceof ServerPlayer player) {DelayedTasks.schedule(player, 1, () -> {if (player.getSleepingPos().map(bedPos::equals).orElse(false)) {onStartSleeping(player, bedPos);}});}
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerWakeUpEvent event) -> {if (event.getEntity() instanceof ServerPlayer player) {player.getSleepingPos().ifPresent(bedPos -> onWakeUp(player, bedPos));}});
        MinecraftForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> {if (event.getEntity() instanceof ItemEntity item) {SealMaps.onItemLoaded(item);}});
    }

    /** The overworld game time: always ticking, saved with the world, the same for every dimension. */
    public static long now(MinecraftServer server) {return server.overworld().getGameTime();}

    public static boolean canBeHaunted(ServerPlayer player)
    {
        DFTMConfig config = DFTMConfig.get();
        return config.enabled && Players.isInTheGame(player) && (config.hauntCreativePlayers || !player.isCreative());
    }

    private static void onServerTick(MinecraftServer server)
    {
        DelayedTasks.tick(server);
        if (server.getTickCount() % UPDATE_INTERVAL != 0) {return;}
        for (ServerLevel level : server.getAllLevels())
        {
            if (DFTMAttachments.TORCH_SWAPS.has(level))
            {
                TorchSwaps swaps = TorchSwaps.get(level);
                if (!swaps.isEmpty()) {swaps.tick(level, level.getGameTime());}
            }
        }
        SealShrines.tick(server.overworld());
        long now = now(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            WorldPeace.catchUp(player);
            HauntedSync.update(player, canBeHaunted(player) && HauntingData.get(player).stage(now) != HauntingData.QUIET);
            SealMaps.throwAwayWorthless(player);
            //only the time spent in the overworld counts, and only there do scheduled events happen
            if (player.level().dimension() == Level.OVERWORLD && canBeHaunted(player)) {updatePlayer(player, now);}
        }
    }

    private static void updatePlayer(ServerPlayer player, long now)
    {
        HauntingData data = HauntingData.get(player);
        if (data.peaceUntil <= now) {data.hauntTicks += UPDATE_INTERVAL;}
        //the map advancement, once it is in their inventory (checked every 5 seconds, only while it matters)
        if (data.hasMapBeenDelivered() && data.sealState == HauntingData.SEALED && (now / UPDATE_INTERVAL) % 5 == 0 && SealMaps.hasSealMap(player)) {DFTMAdvancements.award(player, "the_map");}
        int stage = data.stage(now);
        if (stage == HauntingData.QUIET) {return;}
        if (DFTMConfig.get().whispers) {updateWhispers(player, data, stage, now);}
        if (data.nextEventTime == 0L) {data.nextEventTime = now + nextDelay(stage, player.getRandom()) / 2L;}
        if (now < data.nextEventTime) {return;}
        boolean happened = runScheduledEvent(player, data, stage);
        data.nextEventTime = now + (happened ? nextDelay(stage, player.getRandom()) : RETRY_DELAY);
    }

    /** The whispers have their own clock: there is always one within the stage's delay (twice as long by day), whatever else happens. */
    public static void updateWhispers(ServerPlayer player, HauntingData data, int stage, long now)
    {
        if (data.nextWhisperTime == 0L) {data.nextWhisperTime = now + whisperDelay(stage, player.level().isDay(), player.getRandom());}
        if (now < data.nextWhisperTime) {return;}
        HauntEvents.whisper(player);
        data.nextWhisperTime = now + whisperDelay(stage, player.level().isDay(), player.getRandom());
    }

    /** Ticks before the next scheduled event: 5 to 10 minutes when watched, 3 to 7 when haunted, 2 to 5 when hunted. */
    private static long nextDelay(int stage, RandomSource random)
    {
        int minMinutes = switch (stage) {case HauntingData.WATCHED -> 5; case HauntingData.HAUNTED -> 3; default -> 2;};
        int maxMinutes = switch (stage) {case HauntingData.WATCHED -> 10; case HauntingData.HAUNTED -> 7; default -> 5;};
        return (long) (Mth.nextInt(random, minMinutes * 60 * 20, maxMinutes * 60 * 20) / DFTMConfig.get().eventFrequency);
    }

    /** Ticks before the next whisper: the same delays as the events, doubled by day (in clear daylight). */
    public static long whisperDelay(int stage, boolean day, RandomSource random) {return nextDelay(stage, random) * (day ? 2L : 1L);}

    public static boolean isMapDue(ServerPlayer player, HauntingData data, long now)
    {
        if (data.sealState != HauntingData.SEALED) {return false;}
        return !data.hasMapBeenDelivered() || (now - data.mapDeliveredAt > MAP_REPLACEMENT_DELAY && !SealMaps.hasSealMap(player));
    }

    private static boolean runScheduledEvent(ServerPlayer player, HauntingData data, int stage)
    {
        //when the map is due, the next sighting leaves it behind
        long now = now(player.level().getServer());
        if (stage >= HauntingData.HAUNTED && isMapDue(player, data, now) && DFTMConfig.get().sightings && HauntEvents.sighting(player, stage, true)) {return true;}

        //some events rather happen at home
        boolean atHome = player.level().getChunkAt(player.blockPosition()).getInhabitedTime() >= HauntSpots.MIN_HOME_INHABITED_TIME;
        List<Event> candidates = new ArrayList<>();
        List<Integer> weights = new ArrayList<>();
        for (Event event : Event.values())
        {
            int weight = weight(event, stage, atHome);
            if (weight > 0) {candidates.add(event); weights.add(weight);}
        }
        //weighted draw without replacement: if the drawn event can't happen right now, try another one
        RandomSource random = player.getRandom();
        while (!candidates.isEmpty())
        {
            int total = weights.stream().mapToInt(Integer::intValue).sum(), roll = random.nextInt(total), index = 0;
            while (roll >= weights.get(index)) {roll -= weights.get(index); index++;}
            if (run(player, candidates.get(index), stage)) {return true;}
            candidates.remove(index);
            weights.remove(index);
        }
        return false;
    }

    private static int weight(Event event, int stage, boolean atHome)
    {
        DFTMConfig config = DFTMConfig.get();
        boolean enabled = switch (event)
        {
            case SIGHTING, STALK -> config.sightings;
            case TORCHES -> config.torchSwaps;
            case SIGN -> config.signs;
            case BUILD -> config.builds;
            case POSSESSION -> !PossessableAnimals.enabled().isEmpty();
            case IMITATOR -> config.imitators;
            case ENDERMAN -> config.tntEndermen;
        };
        if (!enabled) {return 0;}
        return switch (stage)
        {
            case HauntingData.WATCHED -> switch (event) {case SIGHTING -> 6; case TORCHES -> 3; default -> 0;};
            case HauntingData.HAUNTED -> switch (event) {case SIGHTING -> 5; case TORCHES, SIGN -> 3; case BUILD, POSSESSION, IMITATOR -> 2; case ENDERMAN -> atHome ? 3 : 1; default -> 0;};
            default -> switch (event) {case SIGHTING, STALK, TORCHES, BUILD, POSSESSION, IMITATOR -> 3; case SIGN -> 2; case ENDERMAN -> atHome ? 3 : 1;};
        };
    }

    /** Runs one event right now (also used by the command). */
    public static boolean run(ServerPlayer player, Event event, int stage)
    {
        return switch (event)
        {
            case SIGHTING -> HauntEvents.sighting(player, stage, false);
            case STALK -> HauntEvents.stalk(player);
            case TORCHES -> HauntEvents.swapTorches(player, 2 + 2 * Math.max(0, stage - 1));
            case SIGN -> HauntEvents.placeSign(player);
            case BUILD -> HauntEvents.build(player);
            case POSSESSION -> HauntEvents.possessAnimal(player, PossessableAnimals.enabled()) != null;
            case IMITATOR -> HauntEvents.imitator(player);
            case ENDERMAN -> HauntEvents.tntEnderman(player);
        };
    }

    /**
     * Whether this reaction to what the player does happens now: its option is on and they can be haunted; unless it is certain,
     * they are also far enough in, it isn't on cooldown, and its chance says so. Once it happened, its cooldown starts (HauntingData.startCooldown).
     */
    private static boolean rolls(ServerPlayer player, Reaction reaction, long now, boolean certain)
    {
        if (!reaction.isEnabled() || !canBeHaunted(player)) {return false;}
        if (certain) {return true;}
        HauntingData data = HauntingData.get(player);
        int stage = data.stage(now);
        if (stage < reaction.minStage() || data.isOnCooldown(reaction, now)) {return false;}
        return player.getRandom().nextDouble() < reaction.chance(stage);
    }

    private static void onDeath(LivingEntity entity, net.minecraft.world.damagesource.DamageSource source)
    {
        //the player it is credited to, as for its drops: burnt or fallen to death after their blow, it is theirs too
        ServerPlayer player = source.getEntity() instanceof ServerPlayer killer ? killer : ((LivingEntityMixin) entity).dontfollowthemap$getLastHurtByPlayerMemoryTime() > 0 && ((LivingEntityMixin) entity).dontfollowthemap$getLastHurtByPlayer() instanceof ServerPlayer hurter ? hurter : null;
        if (player == null || player.level() != entity.level() || entity instanceof Player || entity instanceof HerobrineApparitionEntity || entity instanceof HerobrineEntity || entity instanceof UnseenEntity || entity instanceof ImitatorEntity) {return;}
        long now = now(player.level().getServer());
        //an animal he had taken over: he is there, always (whatever the cooldown, and their stage: it may come from an egg or the command)
        if (rolls(player, Reaction.KILL_APPARITION, now, entity instanceof PossessedAnimal) && HauntEvents.killApparition(player, entity.position())) {HauntingData.get(player).startCooldown(Reaction.KILL_APPARITION, now);}
    }

    private static void onStartSleeping(LivingEntity entity, BlockPos bedPos)
    {
        if (!(entity instanceof ServerPlayer player)) {return;}
        long now = now(player.level().getServer());
        if (!rolls(player, Reaction.BED_SCARE, now, false)) {return;}
        HauntingData.get(player).startCooldown(Reaction.BED_SCARE, now);
        //let the screen fade to black first
        DelayedTasks.schedule(player, Mth.nextInt(player.getRandom(), 30, 55), () ->
        {
            if (player.isSleeping() && player.getSleepingPos().map(bedPos::equals).orElse(false)) {HauntEvents.bedScare(player, bedPos);}
        });
    }

    /** No event changes where a player wakes up: one woken up in a grave is moved into it once the game stood them up by their bed (DelayedTasks, same tick). */
    private static void onWakeUp(ServerPlayer player, BlockPos bedPos)
    {
        //only after a full night: not when leaving the bed, nor when woken up by a monster (or by Herobrine himself)
        if (!player.isSleepingLongEnough() || !player.level().isDay() || !canBeHaunted(player)) {return;}
        HauntingData data = HauntingData.get(player);
        long now = now(player.level().getServer());
        if (data.stage(now) >= HauntingData.HAUNTED && isMapDue(player, data, now))
        {
            DelayedTasks.schedule(player, 20, () -> {if (player.isAlive()) {SealEvents.slipMapIntoPocket(player);}});
            return;
        }
        if (!rolls(player, Reaction.GRAVE, now, false)) {return;}
        BlockPos grave = GraveDigger.dig(player.serverLevel(), bedPos, player);
        if (grave == null) {return;}
        data.startCooldown(Reaction.GRAVE, now);
        Vec3 wakeUpPos = Vec3.atBottomCenterOf(grave);
        DelayedTasks.schedule(player, 1, () -> player.teleportTo(wakeUpPos.x, wakeUpPos.y, wakeUpPos.z));
        DelayedTasks.schedule(player, 2, () ->
        {
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60));
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), DFTMSounds.GRAVE_WAKE.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
            player.displayClientMessage(Component.translatable("message.dontfollowthemap.grave").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true);
            DFTMAdvancements.award(player, "rest_in_peace");
        });
    }

    /** The drops of the next block this player breaks will be stolen, whatever the config, their stage, the chance or the cooldown (used by the command). */
    public static void forceNextTheft(ServerPlayer player) {FORCED_THEFTS.add(player.getUUID());}

    private static void onBlockBroken(ServerPlayer player, BlockPos pos)
    {
        if (player.level().dimension() == Level.OVERWORLD)
        {
            long now = now(player.level().getServer());
            TunnelWatcher.onBlockBroken(player, pos, now);
            if (wallUpTunnel(player, now)) {return;}
        }
        steal(player, pos);
    }

    /** Digging a straight tunnel: once in a while, the tunnel is walled up behind the player, and Herobrine waits behind the wall. */
    private static boolean wallUpTunnel(ServerPlayer player, long now)
    {
        //the chance first: it is cheaper than looking for a tunnel in what they broke
        if (!rolls(player, Reaction.TUNNEL, now, false)) {return false;}
        Direction forward = TunnelWatcher.diggingDirection(player, now);
        if (forward == null || !HauntEvents.wallUpTunnel(player, forward)) {return false;}
        HauntingData.get(player).startCooldown(Reaction.TUNNEL, now);
        return true;
    }

    private static void steal(ServerPlayer player, BlockPos pos)
    {
        boolean forced = FORCED_THEFTS.contains(player.getUUID());
        if (!forced && (player.isCreative() || player.level().dimension() != Level.OVERWORLD || !rolls(player, Reaction.THEFT, now(player.level().getServer()), false))) {return;}
        //the drops appear during the break: look for them on the next tick
        DelayedTasks.schedule(player, 1, () ->
        {
            //a forced theft happens once, even if several blocks were broken at the same time
            if (forced && !FORCED_THEFTS.contains(player.getUUID())) {return;}
            //nothing dropped (creative, nothing to drop...) or nowhere to come from: a forced theft waits for the next block
            if (UnseenEntity.comeForDrops(player, pos))
            {
                HauntingData.get(player).startCooldown(Reaction.THEFT, now(player.level().getServer()));
                FORCED_THEFTS.remove(player.getUUID());
            }
        });
    }
}
