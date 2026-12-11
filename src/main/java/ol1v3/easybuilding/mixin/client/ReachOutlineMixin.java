package ol1v3.easybuilding.mixin.client;

// The reach-around outline from 26.1 on: when the crosshair outlines nothing, the game's own block outline is given
// the reach-around spot (a full block), so it looks like the outline of a block you look at. Before 26.1: LegacyReachOutlineMixin.
//? if >=26.1 {
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.Shapes;
import ol1v3.easybuilding.client.Indicator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.4 {
@Mixin(net.minecraft.client.renderer.extract.LevelExtractor.class)
//?} else {
/*@Mixin(net.minecraft.client.renderer.LevelRenderer.class)
*///?}
public abstract class ReachOutlineMixin {
    @Inject(method = "extractBlockOutline", at = @At("RETURN"))
    private void easy_building$reachOutline(Camera camera, LevelRenderState state, CallbackInfo ci) {
        if (state.blockOutlineRenderState != null) return;
        BlockPos spot = Indicator.outlineTarget();
        if (spot == null) return;
        boolean highContrast = Minecraft.getInstance().options.highContrastBlockOutline().get();
        state.blockOutlineRenderState = new BlockOutlineRenderState(spot, false, highContrast, Shapes.block());
    }
}
//?}
