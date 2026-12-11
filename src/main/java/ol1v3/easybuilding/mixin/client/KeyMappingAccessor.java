package ol1v3.easybuilding.mixin.client;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {
    /** Presses not yet handled: above zero on the frame a press starts. */
    @Accessor("clickCount")
    int easy_building$clickCount();

    @Accessor("clickCount")
    void easy_building$setClickCount(int count);
}
