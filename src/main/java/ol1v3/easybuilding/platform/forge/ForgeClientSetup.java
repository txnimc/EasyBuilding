package ol1v3.easybuilding.platform.forge;

// Forge 1.20.1, client only: the settings screen behind the mods list's Config button.
//? forge {
/*import ol1v3.easybuilding.client.ConfigScreen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;

final class ForgeClientSetup {
    private ForgeClientSetup() {
    }

    static void init() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
            () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent)));
    }
}
*///?}
