package ol1v3.easybuilding.platform.fabric;

//? fabric {
import ol1v3.easybuilding.EasyBuildingClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EasyBuildingClient.init();
    }
}
//?}
