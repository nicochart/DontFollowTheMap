package fr.factionbedrock.dontfollowthemap.registry;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Herobrine's own sounds, then vanilla sound files reshaped (pitch, volume) in assets/dontfollowthemap/sounds.json. */
public class DFTMSounds
{
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, DontFollowTheMap.MODID);

    //original sounds (assets/dontfollowthemap/sounds, made with tools/sounds/HerobrineSounds.kdenlive)
    public static final RegistryObject<SoundEvent> HEROBRINE_AMBIENT = register("entity.herobrine.ambient");
    public static final RegistryObject<SoundEvent> HEROBRINE_APPEAR = register("entity.herobrine.appear");
    public static final RegistryObject<SoundEvent> HEROBRINE_FIGHT_MUSIC = register("music.herobrine_fight");
    //reshaped vanilla sounds
    public static final RegistryObject<SoundEvent> VANISH = register("entity.herobrine.vanish");
    public static final RegistryObject<SoundEvent> STING = register("entity.herobrine.sting");
    public static final RegistryObject<SoundEvent> WHISPER = register("ambient.whisper");
    public static final RegistryObject<SoundEvent> BLINK = register("entity.herobrine.blink");
    public static final RegistryObject<SoundEvent> HEROBRINE_HURT = register("entity.herobrine.hurt");
    public static final RegistryObject<SoundEvent> HEROBRINE_DEATH = register("entity.herobrine.death");
    public static final RegistryObject<SoundEvent> HEROBRINE_CALL = register("entity.herobrine.call");
    public static final RegistryObject<SoundEvent> POSSESSED_SHEEP_AMBIENT = register("entity.possessed_sheep.ambient");
    public static final RegistryObject<SoundEvent> POSSESSED_SHEEP_ATTACK = register("entity.possessed_sheep.attack");
    public static final RegistryObject<SoundEvent> POSSESSED_COW_AMBIENT = register("entity.possessed_cow.ambient");
    public static final RegistryObject<SoundEvent> POSSESSED_COW_ATTACK = register("entity.possessed_cow.attack");
    public static final RegistryObject<SoundEvent> POSSESSED_PIG_AMBIENT = register("entity.possessed_pig.ambient");
    public static final RegistryObject<SoundEvent> POSSESSED_PIG_ATTACK = register("entity.possessed_pig.attack");
    public static final RegistryObject<SoundEvent> POSSESSED_CHICKEN_AMBIENT = register("entity.possessed_chicken.ambient");
    public static final RegistryObject<SoundEvent> POSSESSED_CHICKEN_ATTACK = register("entity.possessed_chicken.attack");
    public static final RegistryObject<SoundEvent> UNSEEN_STEAL = register("entity.unseen.steal");
    public static final RegistryObject<SoundEvent> SEAL_REFUSE = register("block.seal.refuse");
    public static final RegistryObject<SoundEvent> SEAL_BREAK = register("block.seal.break");
    public static final RegistryObject<SoundEvent> GRAVE_WAKE = register("ambient.grave_wake");

    private static RegistryObject<SoundEvent> register(String name) {return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(DontFollowTheMap.id(name)));}
}
