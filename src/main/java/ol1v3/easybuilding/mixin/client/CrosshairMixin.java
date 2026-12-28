package ol1v3.easybuilding.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import ol1v3.easybuilding.legacy.GuiGraphics;
import ol1v3.easybuilding.client.Indicator;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The reach-around indicator, drawn after the crosshair. */
@Mixin(Gui.class)
public abstract class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("RETURN"))
    private void easy_building$indicator(PoseStack pose, CallbackInfo ci) {
        Indicator.draw(new GuiGraphics(pose));
    }
}
