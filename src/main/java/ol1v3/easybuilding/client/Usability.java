package ol1v3.easybuilding.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Whether a block reacts to a right click (chests, doors, levers...) or an item does something of its own when used
 * (food, bows, ender pearls). Both are found by asking whether the class overrides the game's method, looked up by
 * its parameter types so it works under every loader's names (Mojang, intermediary, SRG). Answers are kept per class.
 */
public final class Usability {
    private static final List<Method> BLOCK_USE = new ArrayList<>();
    private static final Method ITEM_USE;

    static {
        for (Method method : BlockBehaviour.class.getDeclaredMethods()) {
            Class<?>[] p = method.getParameterTypes();
            //? if >=1.20.5 {
            boolean withoutItem = p.length == 5 && p[0] == BlockState.class && p[1] == Level.class && p[2] == BlockPos.class
                && p[3] == Player.class && p[4] == BlockHitResult.class;
            boolean withItem = p.length == 7 && p[0] == ItemStack.class && p[1] == BlockState.class && p[2] == Level.class
                && p[3] == BlockPos.class && p[4] == Player.class && p[5] == InteractionHand.class && p[6] == BlockHitResult.class;
            if (withoutItem || withItem) BLOCK_USE.add(method);
            //?} else {
            /*if (p.length == 6 && p[0] == BlockState.class && p[1] == Level.class && p[2] == BlockPos.class
                && p[3] == Player.class && p[4] == InteractionHand.class && p[5] == BlockHitResult.class) BLOCK_USE.add(method);
            *///?}
        }
        Method use = null;
        for (Method method : Item.class.getDeclaredMethods()) {
            Class<?>[] p = method.getParameterTypes();
            if (p.length == 3 && p[0] == Level.class && p[1] == Player.class && p[2] == InteractionHand.class) use = method;
        }
        ITEM_USE = use;
    }

    private static final ClassValue<Boolean> ACTIVATABLE_BLOCKS = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            for (Method method : BLOCK_USE) if (overrides(type, BlockBehaviour.class, method)) return true;
            return false;
        }
    };

    private static final ClassValue<Boolean> USABLE_ITEMS = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            return ITEM_USE != null && overrides(type, Item.class, ITEM_USE);
        }
    };

    private Usability() {
    }

    /** Right-clicking the block does something (opens, toggles, takes the item...). */
    public static boolean isActivatable(Block block) {
        return isActivatable(block.getClass());
    }

    public static boolean isActivatable(Class<? extends Block> type) {
        return ACTIVATABLE_BLOCKS.get(type);
    }

    /** The item has a use of its own when right-clicked (eating, throwing, drawing a bow...). */
    public static boolean hasOwnUse(ItemStack stack) {
        return !stack.isEmpty() && USABLE_ITEMS.get(stack.getItem().getClass());
    }

    private static boolean overrides(Class<?> type, Class<?> base, Method method) {
        for (Class<?> c = type; c != null && c != base; c = c.getSuperclass()) {
            try {
                c.getDeclaredMethod(method.getName(), method.getParameterTypes());
                return true;
            } catch (NoSuchMethodException ignored) {
            } catch (LinkageError e) {
                // the class mentions a mod that isn't installed (an optional integration), so Java can't list its
                // methods. Say yes: the click then goes to the game, which is right for any block or item.
                return true;
            }
        }
        return false;
    }
}
