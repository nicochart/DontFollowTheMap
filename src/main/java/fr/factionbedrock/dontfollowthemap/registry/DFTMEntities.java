package fr.factionbedrock.dontfollowthemap.registry;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import fr.factionbedrock.dontfollowthemap.entity.EndermanDisguiseEntity;
import fr.factionbedrock.dontfollowthemap.entity.HerobrineApparitionEntity;
import fr.factionbedrock.dontfollowthemap.entity.HerobrineEntity;
import fr.factionbedrock.dontfollowthemap.entity.ImitatorEntity;
import fr.factionbedrock.dontfollowthemap.entity.UnseenEntity;
import fr.factionbedrock.dontfollowthemap.entity.possessed.PossessedChickenEntity;
import fr.factionbedrock.dontfollowthemap.entity.possessed.PossessedCowEntity;
import fr.factionbedrock.dontfollowthemap.entity.possessed.PossessedPigEntity;
import fr.factionbedrock.dontfollowthemap.entity.possessed.PossessedSheepEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Built by Fabric: 1.20.1's own builder looks the saved ones up in the game's data fixers, and logs an error for each modded one. Eye heights are set by the entities themselves. */
public class DFTMEntities
{
    //not saved: apparitions, the thief and the imitator only stay for a little while
    public static final EntityType<HerobrineApparitionEntity> APPARITION = register("apparition", FabricEntityTypeBuilder.create(MobCategory.MISC, HerobrineApparitionEntity::new).dimensions(EntityDimensions.scalable(0.6F, 1.8F)).fireImmune().disableSaving().disableSummon().trackRangeChunks(10));
    public static final EntityType<UnseenEntity> UNSEEN = register("unseen", FabricEntityTypeBuilder.create(MobCategory.MISC, UnseenEntity::new).dimensions(EntityDimensions.scalable(0.6F, 1.8F)).fireImmune().disableSaving().disableSummon().trackRangeChunks(8));
    public static final EntityType<ImitatorEntity> IMITATOR = register("imitator", FabricEntityTypeBuilder.create(MobCategory.MISC, ImitatorEntity::new).dimensions(EntityDimensions.scalable(0.6F, 1.8F)).fireImmune().disableSaving().disableSummon().trackRangeChunks(10));
    //Herobrine as an enderman (not saved either), as tall as a plain one
    public static final EntityType<EndermanDisguiseEntity> DISGUISED_ENDERMAN = register("disguised_enderman", FabricEntityTypeBuilder.create(MobCategory.MISC, EndermanDisguiseEntity::new).dimensions(EntityDimensions.scalable(0.6F, 2.9F)).fireImmune().disableSaving().disableSummon().trackRangeChunks(8));
    public static final EntityType<HerobrineEntity> HEROBRINE = register("herobrine", FabricEntityTypeBuilder.create(MobCategory.MONSTER, HerobrineEntity::new).dimensions(EntityDimensions.scalable(0.6F, 1.8F)).fireImmune().trackRangeChunks(10));
    //possessed animals: exactly the size of the plain ones
    public static final EntityType<PossessedSheepEntity> POSSESSED_SHEEP = register("possessed_sheep", FabricEntityTypeBuilder.create(MobCategory.CREATURE, PossessedSheepEntity::new).dimensions(EntityDimensions.scalable(0.9F, 1.3F)).trackRangeChunks(10));
    public static final EntityType<PossessedCowEntity> POSSESSED_COW = register("possessed_cow", FabricEntityTypeBuilder.create(MobCategory.CREATURE, PossessedCowEntity::new).dimensions(EntityDimensions.scalable(0.9F, 1.4F)).trackRangeChunks(10));
    public static final EntityType<PossessedPigEntity> POSSESSED_PIG = register("possessed_pig", FabricEntityTypeBuilder.create(MobCategory.CREATURE, PossessedPigEntity::new).dimensions(EntityDimensions.scalable(0.9F, 0.9F)).trackRangeChunks(10));
    public static final EntityType<PossessedChickenEntity> POSSESSED_CHICKEN = register("possessed_chicken", FabricEntityTypeBuilder.create(MobCategory.CREATURE, PossessedChickenEntity::new).dimensions(EntityDimensions.scalable(0.4F, 0.7F)).trackRangeChunks(10));

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String name, FabricEntityTypeBuilder<T> builder)
    {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, DontFollowTheMap.id(name), builder.build());
    }

    public static void registerAttributes()
    {
        FabricDefaultAttributeRegistry.register(APPARITION, HerobrineApparitionEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(UNSEEN, UnseenEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(IMITATOR, ImitatorEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(DISGUISED_ENDERMAN, EndermanDisguiseEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(HEROBRINE, HerobrineEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(POSSESSED_SHEEP, PossessedSheepEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(POSSESSED_COW, PossessedCowEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(POSSESSED_PIG, PossessedPigEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(POSSESSED_CHICKEN, PossessedChickenEntity.createAttributes());
    }

    public static void load() {}
}
