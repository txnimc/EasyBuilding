package ol1v3.easybuilding.mixin.client;

// The reach-around outline on 1.21.x: a box like the game's block outline, drawn after the level.
//? if >=1.21 <26.1 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ol1v3.easybuilding.client.Indicator;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LegacyReachOutlineMixin {
    @Shadow
    @Final
    private RenderBuffers renderBuffers;

    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void easy_building$reachOutline(net.minecraft.client.DeltaTracker delta, boolean outline, Camera camera,
            net.minecraft.client.renderer.GameRenderer gameRenderer, net.minecraft.client.renderer.LightTexture light,
            Matrix4f frustum, Matrix4f projection, CallbackInfo ci) {
        PoseStack pose = new PoseStack();
        pose.mulPose(frustum);
        draw(pose, camera);
    }

    private void draw(PoseStack pose, Camera camera) {
        BlockPos spot = Indicator.outlineTarget();
        if (spot == null) return;
        Vec3 cam = camera.getPosition();
        AABB box = new AABB(spot.getX(), spot.getY(), spot.getZ(), spot.getX() + 1, spot.getY() + 1, spot.getZ() + 1)
            .move(-cam.x, -cam.y, -cam.z).inflate(0.002);
        VertexConsumer lines = renderBuffers.bufferSource().getBuffer(RenderType.lines());
        boolean red = Indicator.obstructed(spot);
        LevelRenderer.renderLineBox(pose, lines, box, red ? 1f : 0f, red ? 0.33f : 0f, red ? 0.33f : 0f, 0.4f);
        renderBuffers.bufferSource().endBatch(RenderType.lines());
    }
}
*///?}
