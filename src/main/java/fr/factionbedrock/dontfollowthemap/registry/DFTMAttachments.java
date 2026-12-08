package fr.factionbedrock.dontfollowthemap.registry;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import fr.factionbedrock.dontfollowthemap.haunting.HauntingData;
import fr.factionbedrock.dontfollowthemap.haunting.TorchSwaps;
import fr.factionbedrock.dontfollowthemap.haunting.WorldPeace;
import fr.factionbedrock.dontfollowthemap.world.SealShrines;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public class DFTMAttachments
{
    /** On players. */
    public static final AttachmentType<HauntingData> HAUNTING = AttachmentRegistry.<HauntingData>builder().persistent(HauntingData.CODEC).copyOnDeath().initializer(HauntingData::new).buildAndRegister(DontFollowTheMap.id("haunting"));
    /** On server levels: torches that were turned into redstone torches and must be put back. */
    public static final AttachmentType<TorchSwaps> TORCH_SWAPS = AttachmentRegistry.<TorchSwaps>builder().persistent(TorchSwaps.CODEC).initializer(TorchSwaps::new).buildAndRegister(DontFollowTheMap.id("torch_swaps"));
    /** On the overworld: Herobrine's defeats, which bring peace to every player. */
    public static final AttachmentType<WorldPeace> WORLD_PEACE = AttachmentRegistry.<WorldPeace>builder().persistent(WorldPeace.CODEC).buildAndRegister(DontFollowTheMap.id("world_peace"));
    /** On the overworld: the seal shrines, built on demand. */
    public static final AttachmentType<SealShrines> SEAL_SHRINES = AttachmentRegistry.<SealShrines>builder().persistent(SealShrines.CODEC).initializer(SealShrines::new).buildAndRegister(DontFollowTheMap.id("seal_shrines"));

    public static void load() {}
}
