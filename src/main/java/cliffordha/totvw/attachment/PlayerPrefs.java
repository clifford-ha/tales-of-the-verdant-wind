package cliffordha.totvw.attachment;

import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public class PlayerPrefs {
    private static AttachmentUtil registry = new AttachmentUtil("prefs_");
    private static AttachmentUtil benedictionRegistry = new AttachmentUtil("benediction_");

    public static final AttachmentType<Boolean> SHOW_ATROCITY_COUNTER = registry.registerBool("show_atrocity_counter", true);
    public static final AttachmentType<Boolean> ENABLE_NOTIFIERS = registry.registerBool("enable_notifiers", true);
    public static final AttachmentType<Boolean> SHOW_WOLF_EFFECT_INDICATORS = registry.registerBool("show_wolf_effect_indicators", true);

    public static final AttachmentType<Integer> BENEDICTION_HEALTH_THRESHOLD = benedictionRegistry.registerInt("health_threshold", true);
    public static final AttachmentType<Boolean> BENEDICTION_SHARE_STACK = benedictionRegistry.registerBool("share_stack", true);
    public static final AttachmentType<Boolean> BENEDICTION_ALWAYS_TRIGGER_BLESSING = benedictionRegistry.registerBool("always_trigger_blessing", true);
    public static final AttachmentType<Boolean> BENEDICTION_TELEPORT_AFTER_SAVE = benedictionRegistry.registerBool("teleport_after_save", true);
    public static final AttachmentType<Integer> BENEDICTION_WOLF_TP_METHOD = benedictionRegistry.registerInt("wolf_tp_method", true);
    public static final AttachmentType<Integer> BENEDICTION_PLAYER_TP_METHOD = benedictionRegistry.registerInt("player_tp_method", true);
    public static final AttachmentType<Boolean> BENEDICTION_WOLF_TP_ALL = benedictionRegistry.registerBool("wolf_tp_all", true);
}
