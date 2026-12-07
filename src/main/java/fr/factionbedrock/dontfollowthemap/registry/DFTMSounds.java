package fr.factionbedrock.dontfollowthemap.registry;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Herobrine's own sounds, then vanilla sound files reshaped (pitch, volume) in assets/dontfollowthemap/sounds.json. */
public class DFTMSounds
{
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, DontFollowTheMap.MODID);

    //original sounds (assets/dontfollowthemap/sounds, made with tools/sounds/HerobrineSounds.kdenlive)
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_AMBIENT = register("entity.herobrine.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_APPEAR = register("entity.herobrine.appear");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_FIGHT_MUSIC = register("music.herobrine_fight");
    //reshaped vanilla sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> VANISH = register("entity.herobrine.vanish");
    public static final DeferredHolder<SoundEvent, SoundEvent> STING = register("entity.herobrine.sting");
    public static final DeferredHolder<SoundEvent, SoundEvent> WHISPER = register("ambient.whisper");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLINK = register("entity.herobrine.blink");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_HURT = register("entity.herobrine.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_DEATH = register("entity.herobrine.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEROBRINE_CALL = register("entity.herobrine.call");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSSESSED_SHEEP_AMBIENT = register("entity.possessed_sheep.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSSESSED_SHEEP_ATTACK = register("entity.possessed_sheep.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSSESSED_COW_AMBIENT = register("entity.possessed_cow.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSSESSED_COW_ATTACK = register("entity.possessed_cow.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSSESSED_PIG_AMBIENT = register("entity.possessed_pig.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSSESSED_PIG_ATTACK = register("entity.possessed_pig.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSSESSED_CHICKEN_AMBIENT = register("entity.possessed_chicken.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSSESSED_CHICKEN_ATTACK = register("entity.possessed_chicken.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> UNSEEN_STEAL = register("entity.unseen.steal");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_REFUSE = register("block.seal.refuse");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_BREAK = register("block.seal.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> GRAVE_WAKE = register("ambient.grave_wake");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {return SOUNDS.register(name, SoundEvent::createVariableRangeEvent);}
}
