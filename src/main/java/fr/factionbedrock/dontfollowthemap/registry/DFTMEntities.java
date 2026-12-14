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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Eye heights are set by the entities themselves. */
public class DFTMEntities
{
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DontFollowTheMap.MODID);

    //not saved: apparitions, the thief and the imitator only stay for a little while
    public static final RegistryObject<EntityType<HerobrineApparitionEntity>> APPARITION = register("apparition", EntityType.Builder.of(HerobrineApparitionEntity::new, MobCategory.MISC).sized(0.6F, 1.8F).fireImmune().noSave().noSummon().clientTrackingRange(10));
    public static final RegistryObject<EntityType<UnseenEntity>> UNSEEN = register("unseen", EntityType.Builder.of(UnseenEntity::new, MobCategory.MISC).sized(0.6F, 1.8F).fireImmune().noSave().noSummon().clientTrackingRange(8));
    public static final RegistryObject<EntityType<ImitatorEntity>> IMITATOR = register("imitator", EntityType.Builder.of(ImitatorEntity::new, MobCategory.MISC).sized(0.6F, 1.8F).fireImmune().noSave().noSummon().clientTrackingRange(10));
    //Herobrine as an enderman (not saved either), as tall as a plain one
    public static final RegistryObject<EntityType<EndermanDisguiseEntity>> DISGUISED_ENDERMAN = register("disguised_enderman", EntityType.Builder.of(EndermanDisguiseEntity::new, MobCategory.MISC).sized(0.6F, 2.9F).fireImmune().noSave().noSummon().clientTrackingRange(8));
    public static final RegistryObject<EntityType<HerobrineEntity>> HEROBRINE = register("herobrine", EntityType.Builder.of(HerobrineEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).fireImmune().clientTrackingRange(10));
    //possessed animals: exactly the size of the plain ones
    public static final RegistryObject<EntityType<PossessedSheepEntity>> POSSESSED_SHEEP = register("possessed_sheep", EntityType.Builder.of(PossessedSheepEntity::new, MobCategory.CREATURE).sized(0.9F, 1.3F).clientTrackingRange(10));
    public static final RegistryObject<EntityType<PossessedCowEntity>> POSSESSED_COW = register("possessed_cow", EntityType.Builder.of(PossessedCowEntity::new, MobCategory.CREATURE).sized(0.9F, 1.4F).clientTrackingRange(10));
    public static final RegistryObject<EntityType<PossessedPigEntity>> POSSESSED_PIG = register("possessed_pig", EntityType.Builder.of(PossessedPigEntity::new, MobCategory.CREATURE).sized(0.9F, 0.9F).clientTrackingRange(10));
    public static final RegistryObject<EntityType<PossessedChickenEntity>> POSSESSED_CHICKEN = register("possessed_chicken", EntityType.Builder.of(PossessedChickenEntity::new, MobCategory.CREATURE).sized(0.4F, 0.7F).clientTrackingRange(10));

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> register(String name, EntityType.Builder<T> builder)
    {
        return ENTITIES.register(name, () -> builder.build(name));
    }

    public static void registerAttributes(EntityAttributeCreationEvent event)
    {
        event.put(APPARITION.get(), HerobrineApparitionEntity.createAttributes().build());
        event.put(UNSEEN.get(), UnseenEntity.createAttributes().build());
        event.put(IMITATOR.get(), ImitatorEntity.createAttributes().build());
        event.put(DISGUISED_ENDERMAN.get(), EndermanDisguiseEntity.createAttributes().build());
        event.put(HEROBRINE.get(), HerobrineEntity.createAttributes().build());
        event.put(POSSESSED_SHEEP.get(), PossessedSheepEntity.createAttributes().build());
        event.put(POSSESSED_COW.get(), PossessedCowEntity.createAttributes().build());
        event.put(POSSESSED_PIG.get(), PossessedPigEntity.createAttributes().build());
        event.put(POSSESSED_CHICKEN.get(), PossessedChickenEntity.createAttributes().build());
    }
}
