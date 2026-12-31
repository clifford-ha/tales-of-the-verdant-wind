package cliffordha.totvw.attachment;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.attachment.entity.*;
import cliffordha.totvw.attachment.record.IntegerRecord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Collection;
import java.util.List;

public class VWAttachment {
    private static final AttachmentUtil registry = new AttachmentUtil();
    public static final AttachmentType<Boolean> HAS_VERDANT_OMEN = registry.registerBool("has_verdant_omen");

    public static final AttachmentType<Integer> PRESSURE_DIFFERENCE = registry.registerInt("pressure_difference");
    public static final AttachmentType<Boolean> HAS_IMPLODED = registry.registerBool("has_imploded");

    public static final AttachmentType<Integer> VERDANT_BLOOM_STACK = registry.registerInt("verdant_bloom_stack");
    public static final AttachmentType<Integer> SCORCHING_HEAT = registry.registerInt("scorching_heat");

    public static final AttachmentType<BlockPos> LAST_OVERWORLD_POS = registry.registerBlockPos("last_overworld_pos", true);
    public static final AttachmentType<BlockPos> LAST_NOLAYAN_POS = registry.registerBlockPos("last_nolayan_pos", true);
    public static final AttachmentType<Boolean> HAS_ENTERED_NOLAYAN = registry.registerBool("has_entered_nolayan", true);

    public static final AttachmentType<Integer> ARCTIC_AFFLICTION = registry.registerInt("arctic_affliction");
    public static final AttachmentType<Integer> FROST_BOUND_TIMER = registry.registerInt("frost_bound_timer");
    public static final AttachmentType<BlockPos> FROST_BOUND_POS = registry.registerBlockPos("frost_bound_pos");

    public static final AttachmentType<Collection<MobEffectInstance>> MOB_EFFECTS = registry.registerEffectsCollection("mob_effects");
    public static final AttachmentType<HavocData> HAVOC_DATA = registry.registerHavocData("havoc_data");
    public static final AttachmentType<Integer> LIFT_DURATION = registry.registerUnsyncedInt("list_duration");

    public static final AttachmentType<WakingFog> WAKING_FOG = registry.registerWakingFog("waking_fog");
    public static final AttachmentType<List<IntegerRecord>> MOB_RECORD = registry.registerMobRecord("mob_record");

    public static final AttachmentType<List<DamageApplier>> DAMAGE_APPLIER = registry.registerDamageApplier("damage_applier");



    public static final List<AttachmentType<?>> WOLF_ATTACHMENTS = List.of(
            WolfAttachment.IS_VERDANT_TYPE,
            WolfAttachment.IS_VILLAGE_GUARD,

            WolfAttachment.CD_BLESSING_OF_THE_VERDANT_WIND,
            WolfAttachment.CD_BLOODLUST_SKILL_PARALYZE,
            WolfAttachment.CD_MIGHT_SKILL_RUPTURE,
            WolfAttachment.CD_IGNORE_HIGH_DAMAGE,

            WolfAttachment.NOTIFY_MIGHT_SKILL_RUPTURE,
            WolfAttachment.NOTIFY_BLOODLUST_SKILL_PARALYZE,
            WolfAttachment.NOTIFY_BLESSING_OF_THE_VERDANT_WIND,
            WolfAttachment.BENEDICTION,
            WolfAttachment.SOUL_ID,
            WolfAttachment.FAMILY_ID,
            WolfAttachment.TRY_SAVE_POINTS,
            WolfAttachment.TRY_SAVE_STATUS,
            WolfAttachment.RETURN_POINT,
            WolfAttachment.AGGRESSOR_LIST,
            WolfAttachment.TRUSTED_PLAYERS,
            WolfAttachment.TETHERED_ENTITY_TYPES,
            WolfAttachment.RUNESTONE_TYPE,
            WolfAttachment.TETHER_DATA,
            WolfAttachment.ATTACK_CYCLE,
            WolfAttachment.FLASH_FREEZE_STACK,
            WolfAttachment.FRAGMENT_DATA,
            WolfAttachment.CD_WOLF_FRAGMENT_SUMMON
    );
    public static final List<AttachmentType<?>> PLAYER_ATTACHMENTS = List.of(
            PlayerAttachment.RANDOM_INT_10,
            PlayerAttachment.CD_ALLIANCE_REQUEST,
            PlayerAttachment.BLOCK_ALLIANCE_REQUEST,

            PlayerAttachment.RECEIVED_ENCHANTMENTS_HANDBOOK,
            PlayerAttachment.RECEIVED_EFFECTS_HANDBOOK,
            PlayerAttachment.RECEIVED_ITEMS_HANDBOOK,
            PlayerAttachment.RECEIVED_FEATURES_HANDBOOK,

            PlayerAttachment.GENESIS_RUNESTONE_ACQUISITION_COUNT,
            PlayerAttachment.TETHER_RUNESTONE_ACQUISITION_COUNT,

            PlayerAttachment.WOLF_SOULS,
            PlayerAttachment.VILLAGER_ATROCITY_COUNT,
            PlayerAttachment.WOLF_ATROCITY_COUNT,
            PlayerAttachment.CD_BLESSING_OF_THE_VERDANT_WIND,
            PlayerAttachment.CD_HAVOC,
            PlayerAttachment.NOTIFY_BLESSING_OF_THE_VERDANT_WIND,
            PlayerAttachment.TRUSTED_PLAYERS,
            PlayerAttachment.ARMOR_DATA,
            PlayerAttachment.EQUIPMENTS,
            PlayerAttachment.EXPLOSION_RES,

            PlayerAttachment.WAKING_FOG_STRENGTH,
            PlayerAttachment.COLOR_FADE
    );
    public static final List<AttachmentType<?>> VILLAGER_ATTACHMENTS = List.of(
            VillagerAttachment.IS_VERDANT_TYPE,
            VillagerAttachment.CD_HEAL_OTHERS,
            VillagerAttachment.CD_HEAL_WOLF,
            VillagerAttachment.CD_HEAL_IRON_GOLEM,
            VillagerAttachment.CD_DISCOUNT_REROLL,
            VillagerAttachment.DISCOUNT_MODIFIER
    );
    public static final List<AttachmentType<?>> MISC_ATTACHMENTS = List.of(
            HAS_VERDANT_OMEN,
            PRESSURE_DIFFERENCE,
            HAS_IMPLODED,
            VERDANT_BLOOM_STACK,
            SCORCHING_HEAT,
            LAST_OVERWORLD_POS,
            LAST_NOLAYAN_POS,
            HAS_ENTERED_NOLAYAN,
            ARCTIC_AFFLICTION,
            FROST_BOUND_TIMER,
            FROST_BOUND_POS,
            MOB_EFFECTS,
            HAVOC_DATA,
            LIFT_DURATION,
            WAKING_FOG,
            MOB_RECORD
    );
    public static final List<AttachmentType<?>> PLAYER_PREFS = List.of(
            PlayerPrefs.SHOW_ATROCITY_COUNTER,
            PlayerPrefs.ENABLE_NOTIFIERS,
            PlayerPrefs.SHOW_WOLF_EFFECT_INDICATORS,

            PlayerPrefs.BENEDICTION_HEALTH_THRESHOLD,
            PlayerPrefs.BENEDICTION_SHARE_STACK,
            PlayerPrefs.BENEDICTION_ALWAYS_TRIGGER_BLESSING,
            PlayerPrefs.BENEDICTION_TELEPORT_AFTER_SAVE,
            PlayerPrefs.BENEDICTION_WOLF_TP_METHOD,
            PlayerPrefs.BENEDICTION_PLAYER_TP_METHOD,
            PlayerPrefs.BENEDICTION_WOLF_TP_ALL
    );
    public static final int TOTAL = WOLF_ATTACHMENTS.size() + PLAYER_ATTACHMENTS.size() + VILLAGER_ATTACHMENTS.size() + MISC_ATTACHMENTS.size() + PLAYER_PREFS.size();


    public static void register() {
        TOTVW.sendClassRegisterLog(
                "Custom Attachments (" +
                        "Wolf: " + WOLF_ATTACHMENTS.size() + ", " +
                        "Villager: " + VILLAGER_ATTACHMENTS.size() + ", " +
                        "Player: " + PLAYER_ATTACHMENTS.size() + ", " +
                        "Misc: " + MISC_ATTACHMENTS.size() + ", " +
                        "PlayerPrefs: " + PLAYER_PREFS.size() + "): " +
                        TOTAL + " in total has been"
        );
    }
}