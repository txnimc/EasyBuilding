package ol1v3.easybuilding.playtest;

import net.minecraft.world.level.block.Block;

/** A block with an integration for an optional mod. The missing_api check loads a copy of it whose API is missing. */
public class BlockWithApi extends Block {
    public BlockWithApi(Properties properties) {
        super(properties);
    }

    public void addInfo(OptionalApi api) {
    }
}
