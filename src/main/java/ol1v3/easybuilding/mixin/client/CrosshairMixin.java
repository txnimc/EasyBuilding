package ol1v3.easybuilding.mixin.client;

import ol1v3.easybuilding.legacy.GuiGraphicsExtractor;
import ol1v3.easybuilding.client.Indicator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The reach-around indicator, drawn after the crosshair. 26.3 moved the HUD from Gui to Hud. */
@Mixin(net.minecraft.client.gui.Gui.class)
public abstract class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("RETURN"))
    private void easy_building$indicator(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Indicator.draw(graphics);
    }
}
