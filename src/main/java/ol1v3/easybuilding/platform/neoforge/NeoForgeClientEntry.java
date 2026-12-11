package ol1v3.easybuilding.platform.neoforge;

//? neoforge {
/*import ol1v3.easybuilding.EasyBuilding;
import ol1v3.easybuilding.EasyBuildingClient;
import ol1v3.easybuilding.client.ConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// A second @Mod class for the client only: a dedicated server never loads it.
@Mod(value = EasyBuilding.MOD_ID, dist = Dist.CLIENT)
public final class NeoForgeClientEntry {
    public NeoForgeClientEntry(ModContainer container) {
        EasyBuildingClient.init();
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigScreen(parent));
    }
}
*///?}
