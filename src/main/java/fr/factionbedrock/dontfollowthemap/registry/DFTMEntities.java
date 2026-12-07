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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class DFTMEntities
{
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, DontFollowTheMap.MODID);

    //not saved: apparitions, the thief and the imitator only stay for a little while
    public static final DeferredHolder<EntityType<?>, EntityType<HerobrineApparitionEntity>> APPARITION = register("apparition", EntityType.Builder.of(HerobrineApparitionEntity::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F).fireImmune().noSave().noSummon().clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<UnseenEntity>> UNSEEN = register("unseen", EntityType.Builder.of(UnseenEntity::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F).fireImmune().noSave().noSummon().clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ImitatorEntity>> IMITATOR = register("imitator", EntityType.Builder.of(ImitatorEntity::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F).fireImmune().noSave().noSummon().clientTrackingRange(10));
    //Herobrine as an enderman (not saved either), as tall as a plain one
    public static final DeferredHolder<EntityType<?>, EntityType<EndermanDisguiseEntity>> DISGUISED_ENDERMAN = register("disguised_enderman", EntityType.Builder.of(EndermanDisguiseEntity::new, MobCategory.MISC).sized(0.6F, 2.9F).eyeHeight(2.55F).passengerAttachments(2.80625F).fireImmune().noSave().noSummon().clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<HerobrineEntity>> HEROBRINE = register("herobrine", EntityType.Builder.of(HerobrineEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).eyeHeight(1.62F).fireImmune().clientTrackingRange(10));
    //possessed animals: exactly the size of the plain ones
    public static final DeferredHolder<EntityType<?>, EntityType<PossessedSheepEntity>> POSSESSED_SHEEP = register("possessed_sheep", EntityType.Builder.of(PossessedSheepEntity::new, MobCategory.CREATURE).sized(0.9F, 1.3F).eyeHeight(1.235F).passengerAttachments(1.2375F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<PossessedCowEntity>> POSSESSED_COW = register("possessed_cow", EntityType.Builder.of(PossessedCowEntity::new, MobCategory.CREATURE).sized(0.9F, 1.4F).eyeHeight(1.3F).passengerAttachments(1.36875F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<PossessedPigEntity>> POSSESSED_PIG = register("possessed_pig", EntityType.Builder.of(PossessedPigEntity::new, MobCategory.CREATURE).sized(0.9F, 0.9F).passengerAttachments(0.86875F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<PossessedChickenEntity>> POSSESSED_CHICKEN = register("possessed_chicken", EntityType.Builder.of(PossessedChickenEntity::new, MobCategory.CREATURE).sized(0.4F, 0.7F).eyeHeight(0.644F).passengerAttachments(new Vec3(0.0D, 0.7D, -0.1D)).clientTrackingRange(10));

    private static <T extends net.minecraft.world.entity.Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, EntityType.Builder<T> builder)
    {
        return ENTITIES.register(name, id -> builder.build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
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
