package ol1v3.easybuilding.mixin.client;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import ol1v3.easybuilding.client.EasyBuildingConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Fast breaking: no 5-tick pause after a block breaks before the next one starts. Off by default. */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @ModifyConstant(method = "continueDestroyBlock", constant = @Constant(intValue = 5), require = 0)
    private int easy_building$destroyDelay(int delay) {
        EasyBuildingConfig config = EasyBuildingConfig.get();
        return config != null && config.fastBreaking.get() ? 0 : delay;
    }
}
