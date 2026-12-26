package cliffordha.totvw.data.networking;

/**
 * Payload for the WolfEventsPayload packet.
 * <p> NOTES: The second index must be listed below
 * <p> RULES: The first index is the wolf's entity id then set the second for ACTIONS defined here:
 * <p> 0 = test, for debugging only, 1 = reserved for other purposes
 */
public final class WolfFlags {

    /**
     * Sending this packet will change the return method of the wolf's benediction.
     */
    public static final int CHANGE_BENEDICTION_RETURN_METHOD = 2;

    /**
     * Remove the saved return point of the benediction settings
     */
    public static final int REMOVE_RETURN_POINT = 3;
}
