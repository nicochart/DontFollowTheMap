package fr.factionbedrock.dontfollowthemap.registry;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import fr.factionbedrock.dontfollowthemap.block.SealBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class DFTMBlocks
{
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, DontFollowTheMap.MODID);

    //unbreakable and unmovable, like bedrock (withers and the dragon included: tags wither_immune and dragon_immune): the only way to deal with it is the map
    public static final RegistryObject<SealBlock> SEAL = BLOCKS.register("seal", () -> new SealBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).strength(-1.0F, 3600000.0F).noLootTable()
            .sound(SoundType.DEEPSLATE_TILES).pushReaction(PushReaction.BLOCK).isValidSpawn((state, level, pos, type) -> false)
            .lightLevel(state -> state.getValue(SealBlock.STATE) == SealBlock.State.OPEN ? 7 : state.getValue(SealBlock.STATE) == SealBlock.State.SEALED ? 3 : 0)));
}
