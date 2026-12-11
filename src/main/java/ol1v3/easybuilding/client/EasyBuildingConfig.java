package ol1v3.easybuilding.client;

import ol1v3.easybuilding.EasyBuilding;
import toni.lib.config.ConfigBase;
import toni.lib.config.ConfigType;

/** config/easy_building-client.toml. The toggle keys write their switch back here, so a toggle survives a restart. */
public final class EasyBuildingConfig extends ConfigBase {
    private static EasyBuildingConfig instance;

    public final ConfigGroup placement = group(0, "accurate_placement", "Accurate Placement",
        "While the use key is held, a block is placed every time the crosshair reaches a new spot, however fast you move.");
    public final ConfigBool accuratePlacement = b(true, "Enabled", "Whether holding the use key places blocks accurately. The toggle key flips this.");
    public final ConfigBool tools = b(true, "Tools", "Axes, shovels, hoes and flint and steel also work this way (strip, path, till, light).");
    public final ConfigBool buckets = b(true, "Buckets", "Buckets also work this way.");
    public final ConfigBool armorStands = b(true, "Armor Stands", "Armor stands also work this way.");
    public final ConfigBool itemFrames = b(true, "Item Frames", "Item frames and paintings also work this way.");
    public final ConfigBool spawnEggs = b(true, "Spawn Eggs", "Spawn eggs also work this way.");

    public final ConfigGroup reach = group(0, "reach_around", "Reach-Around",
        "Look past the edge of the block you stand on and place a block in front of it, without looking at a face.");
    public final ConfigBool reachAround = b(true, "Enabled", "Whether reach-around placement works. The toggle key flips this.");
    public final ConfigBool upwards = b(true, "Upwards", "Also reach around the edge of a ceiling right above your head when looking up.");
    public final ConfigInt minPitch = i(40, 0, 89, "Minimum Pitch",
        "How far down you have to look, in degrees below level, before reach-around takes over.");

    public final ConfigGroup indicators = group(0, "indicators", "Indicators", "What shows that a reach-around placement is possible.");
    public final ConfigBool outline = b(true, "Block Outline", "Outlines the spot the block will go, like the outline of a block you look at.");
    public final ConfigEnum<IndicatorStyle> crosshair = e(IndicatorStyle.DEFAULT, "Crosshair Indicator",
        "A mark around the crosshair: DEFAULT \"-   -\", QUARK \"<  >\", CUSTOM (the text below) or OFF.");
    public final ConfigString customIndicator = s("{   }", "Custom Indicator", "The crosshair mark for the CUSTOM style.");
    public final ConfigInt indicatorColor = i(0xFFFFFF, 0, 0xFFFFFF, "Indicator Color", "Color of the crosshair mark, as RGB (16777215 = white).");
    public final ConfigBool withQuark = b(false, "With Quark",
        "Quark has its own reach-around. When Quark is installed this one stays off unless this is on.");

    public final ConfigGroup other = group(0, "other", "Other");
    public final ConfigBool toggleMessage = b(true, "Toggle Message", "Shows a message above the hotbar when a toggle key is pressed.");
    public final ConfigBool fastBreaking = b(false, "Fast Breaking",
        "Removes the short pause between breaking one block and starting on the next. Some servers treat this as cheating.");

    public enum IndicatorStyle { DEFAULT, QUARK, CUSTOM, OFF }

    public static EasyBuildingConfig get() {
        return instance;
    }

    public static void register() {
        if (instance == null) instance = ConfigBase.register(EasyBuilding.MOD_ID, ConfigType.CLIENT, EasyBuildingConfig::new);
    }

    @Override
    public String getName() {
        return "client";
    }
}
