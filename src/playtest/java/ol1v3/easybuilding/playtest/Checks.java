package ol1v3.easybuilding.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import ol1v3.comparator.api.CheckSet;
import ol1v3.easybuilding.client.ConfigScreen;
import ol1v3.easybuilding.client.EasyBuildingConfig;
import ol1v3.easybuilding.client.Indicator;
import ol1v3.easybuilding.client.Keys;
import ol1v3.easybuilding.mixin.client.KeyMappingAccessor;
import ol1v3.easybuilding.client.ReachAround;
import ol1v3.easybuilding.platform.Platform;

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

        // `java stone 4 1,-40,0 12,-40,0`: exactly that many stone blocks in the box (client world); `<4` fewer, `>3` more.
        // Commas, as Comparator moves the first three numbers in a row to the flat world of 1.16.5 by itself: this does it for both corners
        ol1v3.comparator.api.Checks.registerWithArgument("stone", argument -> {
            String[] p = argument.trim().split("\\s+");
            char op = Character.isDigit(p[0].charAt(0)) ? '=' : p[0].charAt(0);
            int wanted = Integer.parseInt(op == '=' ? p[0] : p[0].substring(1));
            BlockPos a = corner(p[1]), b = corner(p[2]);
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
            minecraft.setScreen(new ConfigScreen(null));
            return ol1v3.comparator.api.Checks.result(true, "opened");
        });

        // the settings screen's buttons: click, and scroll over one with more than two values
        ol1v3.comparator.api.Checks.register("config_click", () -> {
            var screen = Minecraft.getInstance().screen;
            EasyBuildingConfig config = EasyBuildingConfig.get();
            double left = screen.width / 2.0 - 80, right = screen.width / 2.0 + 80;
            boolean before = config.accuratePlacement.get();
            screen.mouseClicked(left, 38, 0);
            boolean clicked = config.accuratePlacement.get();
            screen.mouseClicked(left, 38, 0);
            int pitch = config.minPitch.get();
            screen.mouseClicked(right, 82, 0);
            int next = config.minPitch.get();
            screen.mouseScrolled(right, 82, 1);
            return ol1v3.comparator.api.Checks.result(clicked != before && config.accuratePlacement.get() == before
                && next == pitch + 5 && config.minPitch.get() == pitch, "accurate " + before + " > " + clicked + " > "
                + config.accuratePlacement.get() + ", pitch " + pitch + " > " + next + " > " + config.minPitch.get());
        });

        // puts the mouse over the first button, for a picture of its tooltip (dev runs have Mojang's field names)
        ol1v3.comparator.api.Checks.register("config_hover", () -> {
            Minecraft minecraft = Minecraft.getInstance();
            double scale = minecraft.getWindow().getGuiScale();
            try {
                for (String name : new String[] { "xpos", "ypos" }) {
                    var field = net.minecraft.client.MouseHandler.class.getDeclaredField(name);
                    field.setAccessible(true);
                    field.setDouble(minecraft.mouseHandler, (name.equals("xpos") ? minecraft.screen.width / 2.0 - 80 : 38) * scale);
                }
                return ol1v3.comparator.api.Checks.result(true, "mouse moved");
            } catch (ReflectiveOperationException e) {
                return ol1v3.comparator.api.Checks.result(false, e.toString());
            }
        });

        // `java accurate off`: the config switch as the toggle key left it
        ol1v3.comparator.api.Checks.registerWithArgument("accurate", argument -> {
            boolean on = EasyBuildingConfig.get().accuratePlacement.get();
            return ol1v3.comparator.api.Checks.result(on == argument.trim().equals("on"), "accurate placement " + (on ? "on" : "off"));
        });
    }

    /** x,y,z in the modern flat world (ground at -61); 64 higher below 1.18. */
    private static BlockPos corner(String text) {
        String[] p = text.split(",");
        int y = Integer.parseInt(p[1]);
        //? if <1.18
        //y += 64;
        return new BlockPos(Integer.parseInt(p[0]), y, Integer.parseInt(p[2]));
    }
}
