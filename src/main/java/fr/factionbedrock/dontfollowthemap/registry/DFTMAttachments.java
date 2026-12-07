package fr.factionbedrock.dontfollowthemap.registry;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import fr.factionbedrock.dontfollowthemap.haunting.HauntingData;
import fr.factionbedrock.dontfollowthemap.haunting.TorchSwaps;
import fr.factionbedrock.dontfollowthemap.haunting.WorldPeace;
import fr.factionbedrock.dontfollowthemap.world.SealShrines;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class DFTMAttachments
{
    //saved under a "value" key: NeoForge takes map codecs, these are plain ones
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DontFollowTheMap.MODID);

    /** On players. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<HauntingData>> HAUNTING = ATTACHMENTS.register("haunting", () -> AttachmentType.builder(HauntingData::new).serialize(HauntingData.CODEC.fieldOf("value")).copyOnDeath().build());
    /** On server levels: torches that were turned into redstone torches and must be put back. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<TorchSwaps>> TORCH_SWAPS = ATTACHMENTS.register("torch_swaps", () -> AttachmentType.builder(TorchSwaps::new).serialize(TorchSwaps.CODEC.fieldOf("value")).build());
    /** On the overworld: Herobrine's defeats, which bring peace to every player. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<WorldPeace>> WORLD_PEACE = ATTACHMENTS.register("world_peace", () -> AttachmentType.builder(() -> new WorldPeace(0, 0L)).serialize(WorldPeace.CODEC.fieldOf("value")).build());
    /** On the overworld: the seal shrines, built on demand. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SealShrines>> SEAL_SHRINES = ATTACHMENTS.register("seal_shrines", () -> AttachmentType.builder(SealShrines::new).serialize(SealShrines.CODEC.fieldOf("value")).build());
}
