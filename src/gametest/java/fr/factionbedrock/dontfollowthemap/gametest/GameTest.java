package fr.factionbedrock.dontfollowthemap.gametest;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * A server test, marked as Fabric marks one in 1.21.11 (1.20.1's own @GameTest has no environment and no sky access):
 * DFTMGameTests.tests turns the methods it marks into 1.20.1's tests.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface GameTest
{
    /** The tests of an environment run together, apart from the others (one batch each). */
    String environment() default "minecraft:default";

    int maxTicks() default 20;

    /** No barrier roof over the test area. */
    boolean skyAccess() default false;
}
