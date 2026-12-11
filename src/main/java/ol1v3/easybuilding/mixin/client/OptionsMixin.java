package ol1v3.easybuilding.mixin.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import ol1v3.easybuilding.client.Keys;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

/** Adds the toggle keys to the game's list before the options are read, so their bindings are saved and loaded like any other. */
@Mixin(Options.class)
public abstract class OptionsMixin {
    @Mutable
    @Final
    @Shadow
    public KeyMapping[] keyMappings;

    @Inject(method = "load", at = @At("HEAD"))
    private void easy_building$addKeys(CallbackInfo ci) {
        for (KeyMapping key : keyMappings) if (key == Keys.TOGGLE_ACCURATE) return;
        int start = keyMappings.length;
        keyMappings = Arrays.copyOf(keyMappings, start + Keys.ALL.length);
        System.arraycopy(Keys.ALL, 0, keyMappings, start, Keys.ALL.length);
    }
}
