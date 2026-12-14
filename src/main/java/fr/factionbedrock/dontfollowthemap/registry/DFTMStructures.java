package fr.factionbedrock.dontfollowthemap.registry;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import fr.factionbedrock.dontfollowthemap.world.SealPiece;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** The seal shrine is not part of the world generation: it is built on demand (see SealShrines), from this piece. */
public class DFTMStructures
{
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, DontFollowTheMap.MODID);

    public static final RegistryObject<StructurePieceType> SEAL_PIECE = STRUCTURE_PIECES.register("seal", () -> (StructurePieceType.ContextlessType) SealPiece::new);
}
