package ol1v3.easybuilding.mixin.client;

import net.minecraft.client.Minecraft;
import ol1v3.easybuilding.client.AccuratePlacement;
import ol1v3.easybuilding.client.Keys;
import ol1v3.easybuilding.client.ReachAround;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    /** Vanilla's own use-key press is held back while accurate placement is in charge; otherwise reach-around may step in. */
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void easy_building$beforeUse(CallbackInfo ci) {
        if (AccuratePlacement.holdVanillaUse) {
            ci.cancel();
            return;
        }
        ReachAround.beforeUse((Minecraft) (Object) this);
    }

    @Inject(method = "startUseItem", at = @At("RETURN"))
    private void easy_building$afterUse(CallbackInfo ci) {
        ReachAround.afterUse((Minecraft) (Object) this);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void easy_building$tick(CallbackInfo ci) {
        Keys.tick();
    }

    // 26.1 moved the crosshair update from GameRenderer to Minecraft (GameRendererMixin before that)
    //? if >=26.1 {
    @Inject(method = "pick", at = @At("RETURN"))
    private void easy_building$afterPick(float partialTicks, CallbackInfo ci) {
        AccuratePlacement.afterPick();
    }
    //?}
}
