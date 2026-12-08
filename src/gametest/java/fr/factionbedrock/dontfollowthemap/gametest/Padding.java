package fr.factionbedrock.dontfollowthemap.gametest;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** The room cleared around a test, in blocks: 26.3's @GameTest padding, which 1.20.1 lacks (see mixin/GameTestInfoMixin and DFTMGameTests.setUp). */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Padding
{
    int value();
}
