package cliffordha.totvw.attachment;

import cliffordha.totvw.config.VWConfig;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.LivingEntity;

public class PlayerPrefs {
    private static final AttachmentUtil registry = new AttachmentUtil("prefs_");
    private static final AttachmentUtil benedictionRegistry = new AttachmentUtil("benediction_");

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
    
    public static boolean showAtrocityCounter(LivingEntity player) {
        return player.getAttachedOrElse(SHOW_ATROCITY_COUNTER, VWConfig.get().SYNCED_SHOW_ATROCITY_COUNTER);
    }
    public static boolean enableNotifiers(LivingEntity player) {
        return player.getAttachedOrElse(ENABLE_NOTIFIERS, VWConfig.get().SYNCED_ENABLE_NOTIFIERS);
    }
    public static boolean showWolfEffectIndicators(LivingEntity player) {
        return player.getAttachedOrElse(SHOW_WOLF_EFFECT_INDICATORS, VWConfig.get().SYNCED_SHOW_WOLF_EFFECT_INDICATORS);
    }
    
    public static int benedictionHealthThreshold(LivingEntity player) {
        return player.getAttachedOrElse(BENEDICTION_HEALTH_THRESHOLD, VWConfig.get().SYNCED_BENEDICTION_HEALTH_THRESHOLD);
    }
    public static boolean benedictionShareStack(LivingEntity player) {
        return player.getAttachedOrElse(BENEDICTION_SHARE_STACK, VWConfig.get().SYNCED_WOLF_SHARES_BENEDICTION_STACK);
    }
    public static boolean alwaysTriggerBlessing(LivingEntity player) {
        return player.getAttachedOrElse(BENEDICTION_ALWAYS_TRIGGER_BLESSING, VWConfig.get().SYNCED_ALWAYS_TRIGGER_BLESSING);
    }
    public static boolean teleportAfterSave(LivingEntity player) {
        return player.getAttachedOrElse(BENEDICTION_TELEPORT_AFTER_SAVE, VWConfig.get().SYNCED_TELEPORT_AFTER_SAVE);
    }
    public static int benedictionWolfTPMethod(LivingEntity player) {
        return player.getAttachedOrElse(BENEDICTION_WOLF_TP_METHOD, VWConfig.get().SYNCED_WOLF_TP_METHOD);
    }
    public static int benedictionPlayerTPMethod(LivingEntity player) {
        return player.getAttachedOrElse(BENEDICTION_PLAYER_TP_METHOD, VWConfig.get().SYNCED_PLAYER_TP_METHOD);
    }
    public static boolean benedictionWolfTPAll(LivingEntity player) {
        return player.getAttachedOrElse(BENEDICTION_WOLF_TP_ALL, VWConfig.get().SYNCED_WOLF_TP_ALL);
    }
   
}
