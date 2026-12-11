package ol1v3.easybuilding.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import toni.lib.config.ConfigBase;

/**
 * Toggle keys for the two features, in the game's controls under Gameplay. Unbound to start with, so they never take
 * a key another mod in a pack already uses. A toggle is saved to the config file.
 */
public final class Keys {
    public static final KeyMapping TOGGLE_ACCURATE = key("key.easy_building.toggle_accurate");
    public static final KeyMapping TOGGLE_REACH = key("key.easy_building.toggle_reach_around");
    public static final KeyMapping[] ALL = { TOGGLE_ACCURATE, TOGGLE_REACH };

    private Keys() {
    }

    private static KeyMapping key(String name) {
        //? if >=1.21.9 {
        return new KeyMapping(name, InputConstants.UNKNOWN.getValue(), KeyMapping.Category.GAMEPLAY);
        //?} else {
        /*return new KeyMapping(name, InputConstants.UNKNOWN.getValue(), "key.categories.gameplay");
        *///?}
    }

    /** Every client tick. */
    public static void tick() {
        EasyBuildingConfig config = EasyBuildingConfig.get();
        if (config == null) return;
        while (TOGGLE_ACCURATE.consumeClick()) toggle(config, config.accuratePlacement, "accurate");
        while (TOGGLE_REACH.consumeClick()) toggle(config, config.reachAround, "reach_around");
    }

    private static void toggle(EasyBuildingConfig config, ConfigBase.ConfigBool option, String name) {
        boolean on = !option.get();
        option.set(on);
        config.save();
        Minecraft minecraft = Minecraft.getInstance();
        if (!config.toggleMessage.get() || minecraft.player == null) return;
        Component message = Component.translatable("message.easy_building." + name + (on ? ".on" : ".off"));
        //? if >=26.1 {
        minecraft.player.sendOverlayMessage(message);
        //?} else {
        /*minecraft.player.displayClientMessage(message, true);
        *///?}
    }
}
