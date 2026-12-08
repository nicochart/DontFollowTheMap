package fr.factionbedrock.dontfollowthemap.gametest;

import net.minecraft.world.level.block.Rotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** A server game test (DFTMGameTestMod registers one per method), with the settings and defaults of Fabric's GameTest annotation. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface GameTest
{
    /** One of the environments DFTMGameTestMod defines. */
    String environment() default DFTMGameTestMod.DEFAULT_ENVIRONMENT;
    /** 8x8x8 blocks of air. */
    String structure() default DFTMGameTestMod.MODID + ":empty";
    int maxTicks() default 20;
    int setupTicks() default 0;
    boolean required() default true;
    Rotation rotation() default Rotation.NONE;
    boolean manualOnly() default false;
    int maxAttempts() default 1;
    int requiredSuccesses() default 1;
    /** Without it, the test is enclosed in barriers. */
    boolean skyAccess() default false;
    /** Layers of empty blocks around the structure, as in 26.3: 1.21.11 has none of its own (gametest/mixin). */
    int padding() default 1;
}
