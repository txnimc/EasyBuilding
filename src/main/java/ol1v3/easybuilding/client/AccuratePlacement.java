package ol1v3.easybuilding.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ArmorStandItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.HangingEntityItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ScaffoldingBlockItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import ol1v3.easybuilding.mixin.client.KeyMappingAccessor;
import ol1v3.easybuilding.mixin.client.MinecraftAccessor;

import java.util.ArrayList;
import java.util.List;

/**
 * Accurate placement: while the use key is held, place exactly once each time the crosshair reaches a new spot, at
 * any speed, instead of vanilla's one placement every 4 ticks wherever the crosshair happens to be.
 * <p>
 * Runs right after every crosshair update (each frame, and each tick). While it is in charge, vanilla's own use-key
 * handling is held back ({@link #holdVanillaUse}) and every placement goes through the game's normal use code, so the
 * server sees ordinary clicks. The logic follows Accurate Block Placement Reborn (MIT License, Clayborn, Flourick,
 * KadTheHunter, schwar; see THIRD_PARTY_NOTICES.md), reworked for every loader and version this mod supports.
 */
public final class AccuratePlacement {
    /** While true, a use-key press that vanilla starts on its own is cancelled. */
    public static boolean holdVanillaUse;

    private static BlockPos lastSeen, lastPlaced;
    private static Vec3 playerAtLastPlace;
    private static boolean waitingOnCooldown = true;
    private static final List<HitResult> backfill = new ArrayList<>();
    private static InteractionHand hand;

    private AccuratePlacement() {
    }

    public static void afterPick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!Compat.accuratePlacement()) {
            reset();
            holdVanillaUse = false;
            return;
        }
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || minecraft.hitResult == null || minecraft.gameMode == null) return;

        holdVanillaUse = false;
        boolean freshPress = ((KeyMappingAccessor) minecraft.options.keyUse).easy_building$clickCount() > 0;
        if (freshPress) reset();

        ItemStack stack = heldItem(player);
        if (stack == null || player.isUsingItem()) return;

        // the crosshair target, or the reach-around spot when the crosshair finds nothing
        BlockHitResult blockHit;
        if (minecraft.hitResult.getType() == HitResult.Type.BLOCK) blockHit = (BlockHitResult) minecraft.hitResult;
        else if ((blockHit = ReachAround.target(minecraft)) == null) return;

        BlockPos hitPos = blockHit.getBlockPos();
        Block target = minecraft.level.getBlockState(hitPos).getBlock();
        Item item = stack.getItem();

        // leave clicks that do something to the block to vanilla, unless sneaking (vanilla then places too)
        if (Usability.isActivatable(target) && !(target instanceof StairBlock) && !player.isShiftKeyDown()) return;
        // while placing a row, never open a container or bed the crosshair sweeps over
        if ((target instanceof BaseEntityBlock || target instanceof BedBlock) && !freshPress && minecraft.options.keyUse.isDown()) return;
        if (item instanceof ScaffoldingBlockItem && target instanceof ScaffoldingBlock) return;
        //? if >=26.4 {
        if (target instanceof ComposterBlock && stack.has(net.minecraft.core.component.DataComponents.COMPOSTABLE)) return;
        //?} else {
        /*if (target instanceof ComposterBlock && ComposterBlock.COMPOSTABLES.containsKey(item)) return;
        *///?}
        if (player.getMainHandItem().getItem() instanceof BoneMealItem && target instanceof BonemealableBlock) return;

        if (!freshPress && !minecraft.options.keyUse.isDown()) return;

        holdVanillaUse = true;
        MinecraftAccessor game = (MinecraftAccessor) minecraft;
        BlockPlaceContext placement = new BlockPlaceContext(new UseOnContext(player, hand, blockHit));
        BlockPos placedAt = placement.getClickedPos();
        Block before = minecraft.level.getBlockState(placedAt).getBlock();
        Direction face = placement.getClickedFace();

        // a spot is new when it isn't the one just looked at or just placed against, or when the player builds a
        // line toward themselves and has stepped a block back since the last placement
        boolean fresh = (lastSeen == null || !lastSeen.equals(hitPos)) && (lastPlaced == null || !lastPlaced.equals(hitPos));
        if (!fresh && lastPlaced != null && playerAtLastPlace != null && lastPlaced.equals(hitPos)) {
            Direction.Axis axis = face.getAxis();
            double now = player.position().get(axis);
            double then = playerAtLastPlace.get(axis);
            double placed = lastPlaced.get(axis) + (face == Direction.WEST || face == Direction.NORTH ? 1.0 : 0.0);
            fresh = Math.abs(then - now) >= 0.99 && Math.abs(then - placed) < Math.abs(now - placed);
        }
        boolean onCooldown = waitingOnCooldown && game.easy_building$rightClickDelay() > 0;

        if (freshPress || (fresh && !onCooldown)) {
            if (waitingOnCooldown && !freshPress) {
                // the first repeat: place what was swept over while waiting for vanilla's first cooldown
                waitingOnCooldown = false;
                HitResult current = minecraft.hitResult;
                for (HitResult missed : backfill) {
                    minecraft.hitResult = missed;
                    use(game);
                }
                backfill.clear();
                minecraft.hitResult = current;
            }

            boolean once = !freshPress;
            while (once || minecraft.options.keyUse.consumeClick()) {
                once = false;
                use(game);
                if (before != minecraft.level.getBlockState(placedAt).getBlock()) {
                    lastPlaced = placedAt;
                    if (playerAtLastPlace == null) {
                        playerAtLastPlace = player.position();
                    } else {
                        // step the remembered position by exactly one block so rounding never drifts out of reach
                        Vec3 stepped = playerAtLastPlace.add(face.getStepX(), face.getStepY(), face.getStepZ());
                        Vec3 at = player.position();
                        playerAtLastPlace = switch (face.getAxis()) {
                            case X -> new Vec3(stepped.x, at.y, at.z);
                            case Y -> new Vec3(at.x, stepped.y, at.z);
                            case Z -> new Vec3(at.x, at.y, stepped.z);
                        };
                    }
                }
            }
        } else if (fresh) {
            backfill.add(minecraft.hitResult.getType() == HitResult.Type.BLOCK ? minecraft.hitResult : blockHit);
        }
        lastSeen = hitPos;
    }

    private static void use(MinecraftAccessor game) {
        boolean held = holdVanillaUse;
        holdVanillaUse = false;
        game.easy_building$startUseItem();
        holdVanillaUse = held;
    }

    private static void reset() {
        lastSeen = null;
        lastPlaced = null;
        playerAtLastPlace = null;
        waitingOnCooldown = true;
        backfill.clear();
    }

    /** The first hand holding something accurate placement handles, or null. */
    private static ItemStack heldItem(LocalPlayer player) {
        for (InteractionHand h : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(h);
            if (stack.isEmpty()) continue;
            if (!handles(stack)) {
                // vanilla tries this hand first: if it has a use of its own (food, a shield), that is what happens
                if (Usability.hasOwnUse(stack)) return null;
                continue;
            }
            hand = h;
            return stack;
        }
        return null;
    }

    private static boolean handles(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof BlockItem) return true;
        EasyBuildingConfig config = EasyBuildingConfig.get();
        if (config.tools.get() && (isTool(stack) || item instanceof FlintAndSteelItem)) return true;
        if (config.buckets.get() && item instanceof BucketItem) return true;
        if (config.armorStands.get() && item instanceof ArmorStandItem) return true;
        if (config.itemFrames.get() && item instanceof HangingEntityItem) return true;
        return config.spawnEggs.get() && item instanceof SpawnEggItem;
    }

    /** Axes, shovels and hoes: what strips logs, makes paths and tills. */
    private static boolean isTool(ItemStack stack) {
        //? if >=26.4 {
        return stack.has(net.minecraft.core.component.DataComponents.BLOCK_TRANSFORMER);
        //?} else {
        /*Item item = stack.getItem();
        return item instanceof net.minecraft.world.item.AxeItem || item instanceof net.minecraft.world.item.ShovelItem
            || item instanceof net.minecraft.world.item.HoeItem;
        *///?}
    }
}
