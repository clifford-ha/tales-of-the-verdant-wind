package cliffordha.totvw.data.networking;

import com.mojang.serialization.Codec;

/**
 * Payload for the WolfEventsPayload packet.
 * <p> NOTES: The second index must be listed below
 * <p> RULES: The first index is the wolf's entity id then set the second for ACTIONS defined here:
 * <p> 0 = test, for debugging only, 1 = reserved for other purposes
 */
public enum WolfFlags {
    INVALID(-1),
    TEST(0),
    DEBUG(1),
    /**
     * Sending this packet will drop the wolf's runestone, called from main wolf screen
     */
    DROP_RUNESTONE(2),

    /**
     * Sending this packet will change the return method of the wolf's benediction.
     */
    CHANGE_BENEDICTION_RETURN_METHOD(3),

    /**
     * Remove the saved return point of the benediction settings
     */
    REMOVE_RETURN_POINT(4);

    public static final Codec<WolfFlags> CODEC = Codec.INT.xmap(WolfFlags::getFlag, WolfFlags::ordinal);

    WolfFlags(int flag) {
    }

    private static WolfFlags getFlag(Integer integer) {
        return WolfFlags.values()[integer];
    }
}
