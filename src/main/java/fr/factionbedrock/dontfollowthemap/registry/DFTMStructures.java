package fr.factionbedrock.dontfollowthemap.registry;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import fr.factionbedrock.dontfollowthemap.world.SealPiece;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The seal shrine is not part of the world generation: it is built on demand (see SealShrines), from this piece. */
public class DFTMStructures
{
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES = DeferredRegister.create(BuiltInRegistries.STRUCTURE_PIECE, DontFollowTheMap.MODID);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> SEAL_PIECE = STRUCTURE_PIECES.register("seal", () -> (StructurePieceType.ContextlessType) SealPiece::new);
}
