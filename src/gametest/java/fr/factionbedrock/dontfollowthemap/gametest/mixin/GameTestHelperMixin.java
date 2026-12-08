package fr.factionbedrock.dontfollowthemap.gametest.mixin;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The test area (see GameTestInfoMixin), which 1.20.1's helper keeps to itself. */
@Mixin(GameTestHelper.class)
public interface GameTestHelperMixin
{
    @Invoker("getBounds")
    AABB dontfollowthemap$getBounds();
}
