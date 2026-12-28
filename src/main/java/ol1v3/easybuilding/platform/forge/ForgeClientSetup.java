package ol1v3.easybuilding.platform.forge;

// Forge, client only: the settings screen behind the mods list's Config button. Each version has its own name for it.
//? forge {
/*import ol1v3.easybuilding.client.ConfigScreen;
import net.minecraftforge.fml.ModLoadingContext;

final class ForgeClientSetup {
    private ForgeClientSetup() {
    }

    static void init() {
        //? if >=1.19 {
        ModLoadingContext.get().registerExtensionPoint(net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
            () -> new net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent)));
        //?} else if >=1.17 {
        /^ModLoadingContext.get().registerExtensionPoint(net.minecraftforge.client.ConfigGuiHandler.ConfigGuiFactory.class,
            () -> new net.minecraftforge.client.ConfigGuiHandler.ConfigGuiFactory((minecraft, parent) -> new ConfigScreen(parent)));
        ^///?} else {
        /^ModLoadingContext.get().registerExtensionPoint(net.minecraftforge.fml.ExtensionPoint.CONFIGGUIFACTORY,
            () -> (minecraft, parent) -> new ConfigScreen(parent));
        ^///?}
    }
}
*///?}
