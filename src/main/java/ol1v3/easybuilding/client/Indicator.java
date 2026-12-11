package ol1v3.easybuilding.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * What shows that a reach-around placement is possible: an outline of the spot the block will go (drawn by the game's
 * own block outline, see mixin/client/*OutlineMixin) and a mark around the crosshair, which fades and widens in over a
 * few frames. Both turn red when something stands in the spot.
 */
public final class Indicator {
    /** For the playtests: frames drawn with the crosshair mark showing. */
    public static long shown;
    private static long appearedAt = -1;

    private Indicator() {
    }

    /** Where the outline goes this frame, or null. */
    public static BlockPos outlineTarget() {
        EasyBuildingConfig config = EasyBuildingConfig.get();
        if (config == null || !config.outline.get()) return null;
        BlockHitResult target = ReachAround.target(Minecraft.getInstance());
        return target == null ? null : target.getBlockPos().relative(target.getDirection());
    }

    public static boolean obstructed(BlockPos spot) {
        var level = Minecraft.getInstance().level;
        return level != null && !level.isUnobstructed(null, Shapes.block().move(spot.getX(), spot.getY(), spot.getZ()));
    }

    public static void draw(GuiGraphicsExtractor graphics) {
        EasyBuildingConfig config = EasyBuildingConfig.get();
        Minecraft minecraft = Minecraft.getInstance();
        BlockHitResult target = config == null || config.crosshair.get() == EasyBuildingConfig.IndicatorStyle.OFF ? null : ReachAround.target(minecraft);
        if (target == null || minecraft.player == null || !minecraft.options.getCameraType().isFirstPerson()) {
            appearedAt = -1;
            return;
        }
        String text = switch (config.crosshair.get()) {
            case QUARK -> "<  >";
            case CUSTOM -> config.customIndicator.get();
            default -> "-   -";
        };
        // fade in over 5 frames-worth of milliseconds (about a tenth of a second)
        long now = System.currentTimeMillis();
        if (appearedAt < 0) appearedAt = now;
        float in = Math.min(1f, (now - appearedAt) / 100f);
        int alpha = Math.max(8, (int) (255 * in * in));
        BlockPos spot = target.getBlockPos().relative(target.getDirection());
        int rgb = obstructed(spot) ? 0xFF5555 : config.indicatorColor.get();
        int x = graphics.guiWidth() / 2 - minecraft.font.width(text) / 2;
        int y = graphics.guiHeight() / 2 - 4;
        //? if >=26.1 {
        graphics.text(minecraft.font, text, x, y, alpha << 24 | rgb, false);
        //?} else {
        /*graphics.drawString(minecraft.font, text, x, y, alpha << 24 | rgb, false);
        *///?}
        shown++;
    }
}
