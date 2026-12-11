package ol1v3.easybuilding;


/** Client-only setup, called by each loader's client entry after {@link EasyBuilding#init}. Never runs on a dedicated server. */
public final class EasyBuildingClient {
    private EasyBuildingClient() {
    }

    public static void init() {
        EasyBuilding.LOG.info("{} client ready", EasyBuilding.NAME);
    }
}
