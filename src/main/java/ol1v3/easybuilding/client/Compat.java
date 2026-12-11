package ol1v3.easybuilding.client;

import ol1v3.easybuilding.EasyBuilding;
import ol1v3.easybuilding.platform.Platform;

/**
 * Which half of the mod is on. A feature another installed mod already does turns itself off here instead of the two
 * placing twice for one click: Accurate Block Placement (Reborn, its forks) for accurate placement, Reacharound and
 * Quark for reach-around (Quark's reach-around can be kept with ours on by the "With Quark" option).
 */
public final class Compat {
    private static Boolean otherAccurate, reacharound, quark;

    private Compat() {
    }

    public static boolean accuratePlacement() {
        EasyBuildingConfig config = EasyBuildingConfig.get();
        return config != null && config.accuratePlacement.get() && !otherAccurate();
    }

    public static boolean reachAround() {
        EasyBuildingConfig config = EasyBuildingConfig.get();
        if (config == null || !config.reachAround.get()) return false;
        if (reacharound == null) {
            Platform platform = Platform.get();
            reacharound = platform.isModLoaded("reacharound");
            quark = platform.isModLoaded("quark");
            if (reacharound) EasyBuilding.LOG.info("Reacharound is installed: Easy Building leaves reach-around to it");
            else if (quark) EasyBuilding.LOG.info("Quark is installed: Easy Building's reach-around is off unless \"With Quark\" is on");
        }
        return !reacharound && (!quark || config.withQuark.get());
    }

    public static boolean otherAccurate() {
        if (otherAccurate == null) {
            Platform platform = Platform.get();
            otherAccurate = platform.isModLoaded("accurateblockplacement") || platform.isModLoaded("accurate_block_placement");
            if (otherAccurate) EasyBuilding.LOG.info("Another Accurate Block Placement is installed: Easy Building leaves accurate placement to it");
        }
        return otherAccurate;
    }
}
