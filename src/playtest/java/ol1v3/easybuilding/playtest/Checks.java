package ol1v3.easybuilding.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ol1v3.comparator.api.CheckSet;
import ol1v3.easybuilding.client.AccuratePlacement;
import ol1v3.easybuilding.client.ConfigScreen;
import ol1v3.easybuilding.client.EasyBuildingConfig;
import ol1v3.easybuilding.client.Indicator;
import ol1v3.easybuilding.client.Keys;
import ol1v3.easybuilding.mixin.client.KeyMappingAccessor;
import ol1v3.easybuilding.client.ReachAround;
import ol1v3.easybuilding.client.Usability;
import ol1v3.easybuilding.platform.Platform;

import java.io.InputStream;
import java.lang.invoke.MethodHandles;
import java.nio.charset.StandardCharsets;

/**
 * Easy Building's playtest checks (`java <name> [argument]` in dev/playtest scripts). Dev runs only, never in the
 * release jar. Comparator calls {@link #register()} once the test world has loaded.
 */
public final class Checks implements CheckSet {
    private static long indicatorMark;

    @Override
    public void register() {
        ol1v3.comparator.api.Checks.register("platform", () -> ol1v3.comparator.api.Checks.result(Platform.get() != null,
            "platform " + (Platform.get() == null ? "missing" : Platform.get().loader())));

        // `java reach_target 1 -40 0`: a use-key press would place at that block; `java reach_target none`: it wouldn't
        ol1v3.comparator.api.Checks.registerWithArgument("reach_target", argument -> {
            BlockHitResult target = ReachAround.target(Minecraft.getInstance());
            String where = target == null ? "none" : target.getBlockPos().relative(target.getDirection()).toShortString();
            String wanted = argument.trim().equals("none") ? "none" : String.join(", ", argument.trim().split("\\s+"));
            return ol1v3.comparator.api.Checks.result(where.equals(wanted), "target " + where + ", hit "
                + (target == null ? "-" : target.getLocation() + " on " + target.getDirection()));
        });

        // `java stone 4 1 -40 0 12 -40 0`: exactly that many stone blocks in the box (client world); `<4` fewer, `>3` more
        ol1v3.comparator.api.Checks.registerWithArgument("stone", argument -> {
            String[] p = argument.trim().split("\\s+");
            char op = Character.isDigit(p[0].charAt(0)) ? '=' : p[0].charAt(0);
            int wanted = Integer.parseInt(op == '=' ? p[0] : p[0].substring(1));
            BlockPos a = new BlockPos(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
            BlockPos b = new BlockPos(Integer.parseInt(p[4]), Integer.parseInt(p[5]), Integer.parseInt(p[6]));
            var level = Minecraft.getInstance().level;
            int count = 0;
            StringBuilder at = new StringBuilder();
            for (BlockPos pos : BlockPos.betweenClosed(a, b)) {
                if (level.getBlockState(pos).is(Blocks.STONE)) {
                    count++;
                    at.append(' ').append(pos.toShortString().replace(" ", ""));
                }
            }
            return ol1v3.comparator.api.Checks.result(op == '<' ? count < wanted : op == '>' ? count > wanted : count == wanted, count + " stone:" + at);
        });

        ol1v3.comparator.api.Checks.register("indicator_mark", () -> {
            indicatorMark = Indicator.shown;
            return ol1v3.comparator.api.Checks.result(true, "frames " + indicatorMark);
        });
        ol1v3.comparator.api.Checks.register("indicator_shown", () -> {
            long frames = Indicator.shown - indicatorMark;
            return ol1v3.comparator.api.Checks.result(frames > 0, frames + " frames with the indicator since the mark");
        });

        // `java press_toggle accurate`: one press of a toggle key, which starts unbound (handled on the next tick)
        ol1v3.comparator.api.Checks.registerWithArgument("press_toggle", argument -> {
            var key = argument.trim().equals("accurate") ? Keys.TOGGLE_ACCURATE : Keys.TOGGLE_REACH;
            ((KeyMappingAccessor) key).easy_building$setClickCount(1);
            return ol1v3.comparator.api.Checks.result(true, "pressed " + key.getName());
        });

        // `java outline 1 -40 0`: the reach-around outline is on that spot
        ol1v3.comparator.api.Checks.registerWithArgument("outline", argument -> {
            var spot = Indicator.outlineTarget();
            String where = spot == null ? "none" : spot.toShortString();
            return ol1v3.comparator.api.Checks.result(where.equals(String.join(", ", argument.trim().split("\\s+"))), "outline " + where);
        });

        ol1v3.comparator.api.Checks.register("open_config", () -> {
            Minecraft minecraft = Minecraft.getInstance();
            //? if >=26.3 {
            minecraft.gui.setScreen(new ConfigScreen(null));
            //?} else {
            /*minecraft.setScreen(new ConfigScreen(null));
            *///?}
            return ol1v3.comparator.api.Checks.result(true, "opened");
        });

        // a block class that mentions a mod that isn't installed counts as one with a use of its own, without a crash
        ol1v3.comparator.api.Checks.register("missing_api", () -> {
            try {
                boolean activatable = Usability.isActivatable(blockWithMissingApi());
                return ol1v3.comparator.api.Checks.result(activatable, "activatable " + activatable);
            } catch (Throwable t) {
                return ol1v3.comparator.api.Checks.result(false, t.toString());
            }
        });

        // hold use with a block in hand on a block that fails when asked whether it can be replaced: no crash, and
        // the game's own click (which would crash the same way) is held back
        ol1v3.comparator.api.Checks.register("failing_block", () -> {
            Minecraft minecraft = Minecraft.getInstance();
            var before = minecraft.hitResult;
            try {
                minecraft.hitResult = new FailingHit(minecraft.player.blockPosition().below());
                minecraft.options.keyUse.setDown(true);
                AccuratePlacement.afterPick();
                return ol1v3.comparator.api.Checks.result(AccuratePlacement.holdVanillaUse, "game's click held back " + AccuratePlacement.holdVanillaUse);
            } catch (Throwable t) {
                return ol1v3.comparator.api.Checks.result(false, t.toString());
            } finally {
                minecraft.options.keyUse.setDown(false);
                minecraft.hitResult = before;
            }
        });

        // `java accurate off`: the config switch as the toggle key left it
        ol1v3.comparator.api.Checks.registerWithArgument("accurate", argument -> {
            boolean on = EasyBuildingConfig.get().accuratePlacement.get();
            return ol1v3.comparator.api.Checks.result(on == argument.trim().equals("on"), "accurate placement " + (on ? "on" : "off"));
        });
    }

    /** {@link BlockWithApi} with its API renamed to one that doesn't exist (names of the same length). */
    private static Class<? extends Block> blockWithMissingApi() throws Exception {
        try (InputStream in = BlockWithApi.class.getResourceAsStream("BlockWithApi.class")) {
            String bytes = new String(in.readAllBytes(), StandardCharsets.ISO_8859_1)
                .replace("BlockWithApi", "BlockWithGap").replace("OptionalApi", "OptionalGap");
            return MethodHandles.lookup().defineClass(bytes.getBytes(StandardCharsets.ISO_8859_1)).asSubclass(Block.class);
        }
    }

    /** A crosshair target that fails while a placement on it is worked out, as a broken block's canBeReplaced does. */
    private static final class FailingHit extends BlockHitResult {
        FailingHit(BlockPos pos) {
            super(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        }

        @Override
        public BlockPos getBlockPos() {
            boolean placing = StackWalker.getInstance().walk(frames -> frames.anyMatch(f -> f.getClassName().equals(BlockPlaceContext.class.getName())));
            if (placing) throw new ArrayIndexOutOfBoundsException("Index -1 out of bounds for length 4");
            return super.getBlockPos();
        }
    }
}
