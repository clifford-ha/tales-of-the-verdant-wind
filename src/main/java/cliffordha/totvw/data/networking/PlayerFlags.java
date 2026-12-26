package cliffordha.totvw.data.networking;

/**
 * Payload for the PlayerEventsPayload packet.
 * <p> NOTES: The second index must be listed below
 * <p> ACTIONS defined here:
 * <p> 0 = test, for debugging only, 1 = reserved for other purposes
 */
public final class PlayerFlags {
    public static final int SCREEN_FADE_IN = 2;
    public static final int SCREEN_FADE_OUT = 3;
    public static final int SCREEN_FADE_IN_FAST = 4;
    public static final int SCREEN_FADE_OUT_FAST = 5;
    public static final int SCREEN_FADE_IN_SLOW = 6;
    public static final int SCREEN_FADE_OUT_SLOW = 7;
}
