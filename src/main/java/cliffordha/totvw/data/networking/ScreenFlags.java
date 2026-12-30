package cliffordha.totvw.data.networking;

import com.mojang.serialization.Codec;

/**
 * Payload for the PlayerEventsPayload packet.
 * <p> NOTES: The second index must be listed below
 * <p> ACTIONS defined here:
 * <p> 0 = test, for debugging only, 1 = reserved for other purposes
 */
public enum ScreenFlags {
    INVALID(-1),
    TEST(0),
    DEBUG(1),

    FADE_IN(2),
    FADE_OUT(3),
    FADE_IN_FAST(4),
    FADE_OUT_FAST(5),
    FADE_IN_SLOW(6),
    FADE_OUT_SLOW(7)
    ;

    public static final Codec<ScreenFlags> CODEC = Codec.INT.xmap(ScreenFlags::getFlag, ScreenFlags::ordinal);

    private static ScreenFlags getFlag(Integer integer) {
        return ScreenFlags.values()[integer];
    }

    ScreenFlags(int flag) {

    }
}
