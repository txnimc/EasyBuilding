package ol1v3.easybuilding.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import ol1v3.easybuilding.client.Indicator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The reach-around indicator, drawn after the crosshair. 26.3 moved the HUD from Gui to Hud. */
//? if >=26.3 {
@Mixin(net.minecraft.client.gui.Hud.class)
//?} else {
/*@Mixin(net.minecraft.client.gui.Gui.class)
*///?}
public abstract class CrosshairMixin {
    //? if >=26.3 {
    @Inject(method = "extractCrosshair", at = @At("RETURN"))
    private void easy_building$indicator(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    //?} else if >=26.1 {
    /*@Inject(method = "extractCrosshair", at = @At("RETURN"))
    private void easy_building$indicator(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta, CallbackInfo ci) {
    *///?} else if >=1.21 {
    /*@Inject(method = "renderCrosshair", at = @At("RETURN"))
    private void easy_building$indicator(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta, CallbackInfo ci) {
    *///?} else {
    /*@Inject(method = "renderCrosshair", at = @At("RETURN"))
    private void easy_building$indicator(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    *///?}
        Indicator.draw(graphics);
    }
}
