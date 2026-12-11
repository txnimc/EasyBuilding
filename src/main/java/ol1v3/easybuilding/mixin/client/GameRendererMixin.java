package ol1v3.easybuilding.mixin.client;

// Before 26.1 the crosshair update is GameRenderer.pick (MinecraftMixin has it since)
//? if <26.1 {
/*import net.minecraft.client.renderer.GameRenderer;
import ol1v3.easybuilding.client.AccuratePlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "pick(F)V", at = @At("RETURN"))
    private void easy_building$afterPick(float partialTicks, CallbackInfo ci) {
        AccuratePlacement.afterPick();
    }
}
*///?}
