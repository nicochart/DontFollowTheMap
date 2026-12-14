package fr.factionbedrock.dontfollowthemap.gametest;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** The game tests: the server ones (DFTMGameTests, found by Forge as a GameTestHolder), and the client one when asked for (-Ddontfollowthemap.clientGameTest=true). */
@Mod(DFTMGameTestMod.MODID)
public class DFTMGameTestMod
{
    public static final String MODID = "dontfollowthemap_gametest";

    public DFTMGameTestMod()
    {
        if (FMLEnvironment.dist == Dist.CLIENT && Boolean.getBoolean("dontfollowthemap.clientGameTest")) {ClientGameTestContext.start(new DFTMClientGameTest()::runTest);}
    }
}
