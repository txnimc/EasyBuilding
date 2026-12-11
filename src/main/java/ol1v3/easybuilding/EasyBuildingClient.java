package ol1v3.easybuilding;

import ol1v3.easybuilding.client.EasyBuildingConfig;

/** Client-only setup, called by each loader's client entry after {@link EasyBuilding#init}. Never runs on a dedicated server. */
public final class EasyBuildingClient {
    private EasyBuildingClient() {
    }

    public static void init() {
        EasyBuildingConfig.register();
        EasyBuilding.LOG.info("{} client ready", EasyBuilding.NAME);
    }
}
