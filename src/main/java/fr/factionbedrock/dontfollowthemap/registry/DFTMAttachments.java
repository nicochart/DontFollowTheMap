package fr.factionbedrock.dontfollowthemap.registry;

import com.mojang.serialization.Codec;
import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import fr.factionbedrock.dontfollowthemap.haunting.HauntingData;
import fr.factionbedrock.dontfollowthemap.haunting.TorchSwaps;
import fr.factionbedrock.dontfollowthemap.haunting.WorldPeace;
import fr.factionbedrock.dontfollowthemap.world.SealShrines;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/** Data kept on players (a capability) and on levels (saved data). */
public class DFTMAttachments
{
    /** On players. */
    public static final PlayerAttachment<HauntingData> HAUNTING = new PlayerAttachment<>("haunting", HauntingData.CODEC, HauntingData::new);
    /** On server levels: torches that were turned into redstone torches and must be put back. */
    public static final LevelAttachment<TorchSwaps> TORCH_SWAPS = new LevelAttachment<>("torch_swaps", TorchSwaps.CODEC, TorchSwaps::new);
    /** On the overworld: Herobrine's defeats, which bring peace to every player. */
    public static final LevelAttachment<WorldPeace> WORLD_PEACE = new LevelAttachment<>("world_peace", WorldPeace.CODEC, () -> new WorldPeace(0, 0L));
    /** On the overworld: the seal shrines, built on demand. */
    public static final LevelAttachment<SealShrines> SEAL_SHRINES = new LevelAttachment<>("seal_shrines", SealShrines.CODEC, SealShrines::new);

    private static final Capability<PlayerValues> PLAYER_VALUES = CapabilityManager.get(new CapabilityToken<>() {});

    public static void register(IEventBus modBus)
    {
        modBus.addListener((RegisterCapabilitiesEvent event) -> event.register(PlayerValues.class));
        MinecraftForge.EVENT_BUS.addGenericListener(Entity.class, (AttachCapabilitiesEvent<Entity> event) -> {if (event.getObject() instanceof ServerPlayer) {event.addCapability(DontFollowTheMap.id("attachments"), new PlayerValues());}});
        //on to the player's next life, whatever ended the last one
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.Clone event) ->
        {
            event.getOriginal().reviveCaps();
            event.getOriginal().getCapability(PLAYER_VALUES).ifPresent(original -> event.getEntity().getCapability(PLAYER_VALUES).ifPresent(values -> values.values.putAll(original.values)));
            event.getOriginal().invalidateCaps();
        });
    }

    /** A value saved under its name: read back with its codec, made anew by its initializer when missing or unreadable. */
    private abstract static class Attachment<T>
    {
        protected final String name;
        private final Codec<T> codec;
        protected final Supplier<T> initializer;

        private Attachment(String name, Codec<T> codec, Supplier<T> initializer)
        {
            this.name = name;
            this.codec = codec;
            this.initializer = initializer;
        }

        protected void write(CompoundTag tag, T value) {this.codec.encodeStart(NbtOps.INSTANCE, value).resultOrPartial(DontFollowTheMap.LOGGER::error).ifPresent(encoded -> tag.put(this.name, encoded));}

        protected T read(CompoundTag tag) {return tag.contains(this.name) ? this.codec.parse(NbtOps.INSTANCE, tag.get(this.name)).resultOrPartial(DontFollowTheMap.LOGGER::error).orElseGet(this.initializer) : this.initializer.get();}
    }

    public static class PlayerAttachment<T> extends Attachment<T>
    {
        private static final List<PlayerAttachment<?>> ALL = new ArrayList<>();

        private PlayerAttachment(String name, Codec<T> codec, Supplier<T> initializer)
        {
            super(name, codec, initializer);
            ALL.add(this);
        }

        @SuppressWarnings("unchecked") public T get(ServerPlayer player) {return (T) values(player).computeIfAbsent(this, attachment -> this.initializer.get());}

        public void set(ServerPlayer player, T value) {values(player).put(this, value);}

        @SuppressWarnings("unchecked") private void writeValue(CompoundTag tag, Object value) {this.write(tag, (T) value);}

        private static Map<PlayerAttachment<?>, Object> values(ServerPlayer player) {return player.getCapability(PLAYER_VALUES).orElseThrow(IllegalStateException::new).values;}
    }

    /** The player attachments' values on one player, saved with them. */
    private static class PlayerValues implements ICapabilitySerializable<CompoundTag>
    {
        private final Map<PlayerAttachment<?>, Object> values = new HashMap<>();
        private final LazyOptional<PlayerValues> self = LazyOptional.of(() -> this);

        @Override public <C> LazyOptional<C> getCapability(Capability<C> capability, @Nullable Direction side) {return PLAYER_VALUES.orEmpty(capability, this.self);}

        @Override public CompoundTag serializeNBT()
        {
            CompoundTag tag = new CompoundTag();
            this.values.forEach((attachment, value) -> attachment.writeValue(tag, value));
            return tag;
        }

        @Override public void deserializeNBT(CompoundTag tag)
        {
            for (PlayerAttachment<?> attachment : PlayerAttachment.ALL) {if (tag.contains(attachment.name)) {this.values.put(attachment, attachment.read(tag));}}
        }
    }

    /** Saved in the level's data folder, as dontfollowthemap_[name].dat. */
    public static class LevelAttachment<T> extends Attachment<T>
    {
        private LevelAttachment(String name, Codec<T> codec, Supplier<T> initializer) {super(name, codec, initializer);}

        public T get(ServerLevel level) {return level.getDataStorage().computeIfAbsent(this::load, () -> new LevelValue<>(this, this.initializer.get()), this.fileName()).value;}

        public boolean has(ServerLevel level) {return this.getExisting(level).isPresent();}

        public Optional<T> getExisting(ServerLevel level) {return Optional.ofNullable(level.getDataStorage().get(this::load, this.fileName())).map(saved -> saved.value);}

        public void set(ServerLevel level, T value) {level.getDataStorage().set(this.fileName(), new LevelValue<>(this, value));}

        private LevelValue<T> load(CompoundTag tag) {return new LevelValue<>(this, this.read(tag));}

        private String fileName() {return DontFollowTheMap.MODID + "_" + this.name;}
    }

    /** Written again on every save of its level: its value changes in place. */
    private static class LevelValue<T> extends SavedData
    {
        private final LevelAttachment<T> attachment;
        private final T value;

        private LevelValue(LevelAttachment<T> attachment, T value)
        {
            this.attachment = attachment;
            this.value = value;
        }

        @Override public CompoundTag save(CompoundTag tag)
        {
            this.attachment.write(tag, this.value);
            return tag;
        }

        @Override public boolean isDirty() {return true;}
    }
}
