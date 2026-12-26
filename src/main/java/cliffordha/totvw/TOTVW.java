package cliffordha.totvw;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class TOTVW {
    public static final String MOD_ID = "tales-of-the-verdant-wind";
    public static final String MOD_NAME_LONG = "Tales of the Verdant Wind";
    public static final String MOD_NAME = "TOTVW";
    static final String CLIENT_ARGS = "--user CliffordHA --uuid bbc3dd88-dc6f-4476-9e17-2a1124508504";
    public static final UUID TEST_UUID = UUID.fromString("bbc3dd88-dc6f-4476-9e17-2a1124508504");

    public static final String VERSION = FabricLoader.getInstance().getModContainer(TOTVW.MOD_ID).get().getMetadata().getVersion().getFriendlyString();


    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);
    private static final Logger ID_LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static boolean IN_DEVELOPMENT = TalesOfTheVerdantWind.IN_DEVELOPMENT;

    public static void sendStat(String stat) {
        ID_LOGGER.info(stat);
    }

    public static void sendClassRegisterLog(String className) {
        if (!IN_DEVELOPMENT) return;
        TOTVW.LOGGER.info("{} registered!", className);
    }

    public static void sendInfo(String info) {
        TOTVW.LOGGER.info(info);
    }
    public static void sendWarning(String info) {
        TOTVW.LOGGER.warn(info);
    }
    public static void sendError(String info) {
        TOTVW.LOGGER.error(info);
    }

    public static Identifier registerID(String key) {
        return Identifier.fromNamespaceAndPath(MOD_ID, key);
    }
}
