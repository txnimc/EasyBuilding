package ol1v3.easybuilding.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Reach-around placement: when the crosshair finds nothing and you look down past the edge of the block you stand on
 * (or up past the edge of a ceiling), the use key places a block in front of that edge, as if you had clicked the
 * edge's side face. The click sent to the server is an ordinary one on a block in reach, so it works on any server.
 */
public final class ReachAround {
    /** Set while the use key runs with a reach-around click in place of the real crosshair target. */
    /**
     * Looking up, the crosshair passes a ceiling's edge at a shallow angle already (the ceiling is right above your
     * head), so any clear look upward counts; the crosshair finding nothing is what matters.
     */
    private static final float UP_PITCH = 10;
    private static HitResult swapped;
    private static boolean swapping;

    private ReachAround() {
    }

    /** Where a use-key press would place right now, or null. */
    public static BlockHitResult target(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        Level level = minecraft.level;
        if (player == null || level == null || minecraft.gameMode == null || !Compat.reachAround()) return null;
        if (minecraft.hitResult != null && minecraft.hitResult.getType() != HitResult.Type.MISS) return null;
        if (player.isPassenger() || player.isSpectator()) return null;

        EasyBuildingConfig config = EasyBuildingConfig.get();
        float pitch = xRot(player);
        boolean down;
        if (pitch >= config.minPitch.get()) down = true;
        else if (config.upwards.get() && pitch <= -UP_PITCH) down = false;
        else return null;

        ItemStack held = placeableHeld(player);
        if (held == null) return null;

        Direction facing = player.getDirection();
        // the block you stand on, or the block right above your head (a head is a little short of the next block)
        double y = down ? player.getY() - 1.0E-3 : player.getBoundingBox().maxY + 0.5;
        BlockPos support = new BlockPos(player.getX(), y, player.getZ());
        // hanging over the edge (sneaking): the cell under you is empty and the edge is behind you
        if (!isSolid(level, support)) support = support.relative(facing.getOpposite());
        BlockPos target = support.relative(facing);
        if (!isSolid(level, support) || !canBeReplaced(level.getBlockState(target))) return null;
        if (player.getMainHandItem().isEmpty() && Usability.isActivatable(level.getBlockState(support).getBlock())) return null;

        Vec3 hit = Vec3.atCenterOf(support).add(facing.getStepX() * 0.5, heightOnFace(level.getBlockState(support), held, down) - 0.5, facing.getStepZ() * 0.5);
        return new BlockHitResult(hit, facing, support, false);
    }

    /** The use key is about to run: put the reach-around click in place of an empty crosshair. */
    public static void beforeUse(Minecraft minecraft) {
        if (swapping) return;
        BlockHitResult target = target(minecraft);
        if (target == null) return;
        swapped = minecraft.hitResult;
        swapping = true;
        minecraft.hitResult = target;
    }

    public static void afterUse(Minecraft minecraft) {
        if (!swapping) return;
        minecraft.hitResult = swapped;
        swapped = null;
        swapping = false;
    }

    /** The block in the main hand, or in the off hand when the main hand is empty. */
    private static ItemStack placeableHeld(LocalPlayer player) {
        ItemStack main = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (main.getItem() instanceof BlockItem) return main;
        ItemStack off = player.getItemInHand(InteractionHand.OFF_HAND);
        if (main.isEmpty() && off.getItem() instanceof BlockItem) return off;
        return null;
    }

    private static boolean canBeReplaced(BlockState state) {
        return state.getMaterial().isReplaceable();
    }

    private static float xRot(LocalPlayer player) {
        //? if >=1.17 {
        return player.getXRot();
        //?} else {
        /*return player.xRot;
        *///?}
    }

    private static boolean isSolid(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !canBeReplaced(state) && !state.getCollisionShape(level, pos).isEmpty();
    }

    /**
     * Where on the side face to click, from its bottom (0) to its top (1). Slabs keep the half of the slab they are
     * built from, so a path of top slabs stays top slabs; otherwise the lower half going down and the upper half going
     * up, so stairs come out the right way round.
     */
    private static double heightOnFace(BlockState support, ItemStack held, boolean down) {
        if (held.getItem() instanceof BlockItem item && item.getBlock() instanceof SlabBlock && support.hasProperty(BlockStateProperties.SLAB_TYPE)) {
            SlabType type = support.getValue(BlockStateProperties.SLAB_TYPE);
            if (type == SlabType.TOP) return 0.75;
            if (type == SlabType.BOTTOM) return 0.25;
        }
        return down ? 0.25 : 0.75;
    }
}
