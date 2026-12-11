package ol1v3.easybuilding.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A short line under the crosshair (above it when reaching up) while a reach-around placement is possible, drawn
 * right after the crosshair itself.
 */
public final class Indicator {
    /** For the playtests: frames drawn with the mark showing. */
    public static long shown;

    private Indicator() {
    }

    public static void draw(GuiGraphicsExtractor graphics) {
        EasyBuildingConfig config = EasyBuildingConfig.get();
        if (config == null || !config.indicator.get()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !minecraft.options.getCameraType().isFirstPerson()) return;
        BlockHitResult target = ReachAround.target(minecraft);
        if (target == null) return;
        boolean up = minecraft.player.getXRot() < 0;
        int x = graphics.guiWidth() / 2;
        int y = graphics.guiHeight() / 2 + (up ? -7 : 6);
        graphics.fill(x - 4, y, x + 5, y + 1, 0xC0FFFFFF);
        shown++;
    }
}
