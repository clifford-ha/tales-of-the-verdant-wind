package cliffordha.totvw.attachment.entity;

import cliffordha.totvw.attachment.*;
import cliffordha.totvw.util.MessageSender;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static cliffordha.totvw.attachment.AttachmentUtil.EMPTY_UUID;

public class WolfAttachment {
    private static final AttachmentUtil registry = new AttachmentUtil("wolf_");

    public static final AttachmentType<ArmorData> ARMOR_DATA = registry.registerArmorData("armor_data");
    
    public static final AttachmentType<Boolean> IS_VERDANT_TYPE = registry.registerBool("is_verdant_type");
    public static final AttachmentType<Boolean> IS_VILLAGE_GUARD = registry.registerBool("is_village_guard");

    public static final AttachmentType<Integer> TRY_SAVE_POINTS = registry.registerInt("try_save_points");
    public static final AttachmentType<Integer> TRY_SAVE_STATUS = registry.registerInt("try_save_status");

    public static final AttachmentType<Integer> CD_BLESSING_OF_THE_VERDANT_WIND = registry.registerInt("cd_blessing_of_the_verdant_wind");
    public static final AttachmentType<Integer> CD_BLOODLUST_SKILL_PARALYZE = registry.registerInt("cd_bloodlust_skill_paralyze");
    public static final AttachmentType<Integer> CD_MIGHT_SKILL_RUPTURE = registry.registerInt("cd_might_skill_rupture");
    public static final AttachmentType<Integer> CD_IGNORE_HIGH_DAMAGE = registry.registerInt("cd_ignored_insurmountable_damage");
    public static final AttachmentType<Integer> CD_WOLF_FRAGMENT_SUMMON = registry.registerInt("cd_wolf_fragment_summon");

    public static final AttachmentType<Integer> NOTIFY_MIGHT_SKILL_RUPTURE = registry.registerInt("notify_might_skill_rupture");
    public static final AttachmentType<Integer> NOTIFY_BLOODLUST_SKILL_PARALYZE = registry.registerInt("notify_bloodlust_skill_paralyze");
    public static final AttachmentType<Integer> NOTIFY_BLESSING_OF_THE_VERDANT_WIND = registry.registerInt("notify_blessing_of_the_verdant_wind");
    public static final AttachmentType<Integer> NOTIFY_WOLF_FRAGMENT_SUMMON = registry.registerInt("notify_wolf_fragment_summon");

    public static final AttachmentType<Integer> BENEDICTION = registry.registerInt("benediction");

    public static final AttachmentType<UUID> SOUL_ID = registry.registerUUID("soul_id");
    public static final AttachmentType<UUID> FAMILY_ID = registry.registerUUID("family_id");

    public static final AttachmentType<ReturnPointData> RETURN_POINT = registry.registerReturnPointData("return_point");
    public static final AttachmentType<List<NameHolder>> AGGRESSOR_LIST = registry.registerTrustData("aggressor_list");
    public static final AttachmentType<List<NameHolder>> TRUSTED_PLAYERS = registry.registerTrustData("trusted_players");
    public static final AttachmentType<List<String>> TETHERED_ENTITY_TYPES = registry.registerStringList("tethered_entity_types");

    public static final AttachmentType<Runestone> RUNESTONE_TYPE = registry.registerRunestone("runestone_type");
    public static final AttachmentType<TetherData> TETHER_DATA = registry.registerTetherData("tether_data");
    public static final AttachmentType<Integer> ATTACK_CYCLE = registry.registerInt("attack_cycle");
    public static final AttachmentType<Integer> FLASH_FREEZE_STACK = registry.registerInt("flash_freeze_stack");

    public static final AttachmentType<WolfFragmentData> FRAGMENT_DATA = registry.registerWitherwolf("fragment_data");




    public static boolean canLoadChunk(Wolf wolf) {
        if (!Runestone.hasTether(wolf)) return false;
        TetherData data = wolf.getAttachedOrElse(TETHER_DATA, TetherData.EMPTY);
        if (data.equals(TetherData.EMPTY)) return false;
        return data.tetherChunkTicks();
    }
    private static List<String> getTetherBlacklist(Wolf wolf) {
        return wolf.getAttachedOrElse(TETHER_DATA, TetherData.EMPTY).blacklistedEntities();
    }
    public static boolean isTetherBlacklisted(Wolf wolf, Entity entity) {
        List<String> blacklist = getTetherBlacklist(wolf);
        if (blacklist.isEmpty()) return false;
        return blacklist.contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
    }

    public static boolean isFamilyRelated(Wolf wolf, Wolf baby) {
        UUID wolfID = wolf.getAttachedOrElse(FAMILY_ID, EMPTY_UUID);
        UUID babyID = baby.getAttachedOrElse(FAMILY_ID, EMPTY_UUID);
        if (wolfID.equals(EMPTY_UUID)) return false;
        if (babyID.equals(EMPTY_UUID)) return false;

        return wolfID.equals(babyID);
    }
    public static boolean isVerdant(Wolf wolf) {
        return wolf.getAttachedOrElse(IS_VERDANT_TYPE, false);
    }
    public static int benedictionStack(Wolf wolf) {
        return wolf.getAttachedOrElse(BENEDICTION, 0);
    }

    /**
     * Only call when a wolf should attack another wolf or player
     */
    public static boolean shouldAttackEntity(Wolf wolf, LivingEntity target) {
        List<NameHolder> TRUSTED = getTrustedPlayers(wolf);
        NameHolder mobData = NameHolder.of(target);
        for (NameHolder data : TRUSTED) {
            if (data.uuid().equals(mobData.uuid())) {
                return false;
            }
        }
        return true;
    }
    public static List<NameHolder> getTrustedPlayers(Wolf wolf) {
        return wolf.getAttachedOrElse(TRUSTED_PLAYERS, List.of());
    }
    public static boolean isTrusted(Wolf wolf, LivingEntity other) {
        return getTrustedPlayers(wolf).stream().anyMatch(data -> data.uuid().equals(other.getUUID()));
    }
    public static void removeTrustedPlayer(Wolf wolf, Entity entity, boolean notify) {
        if (notify) {
            MessageSender.sendToChat(wolf, false, wolf.getPlainTextName() + " removed " + entity.getPlainTextName() + " from trusted players");
        }
        removeTrustedPlayer(wolf, entity);
    }
    public static void removeTrustedPlayer(Wolf wolf, Entity entity) {
        if ((!(entity instanceof LivingEntity attacker))) return;
        List<NameHolder> newData = new ArrayList<>(getTrustedPlayers(wolf));
        newData.removeIf(data -> data.uuid().equals(attacker.getUUID()));
        wolf.setAttached(TRUSTED_PLAYERS, List.copyOf(newData));
    }
    public static void syncTrustedPlayers(Wolf wolf) {
        if (!(wolf.getOwner() instanceof Player player && wolf.distanceTo(player) <= 16)) return;
        wolf.setAttached(TRUSTED_PLAYERS, PlayerAttachment.getTrustedPlayers(player));
        List<NameHolder> aggressors = new ArrayList<>(getAggressors(wolf));
        aggressors.removeIf(getTrustedPlayers(wolf)::contains);
        wolf.setAttached(AGGRESSOR_LIST, List.copyOf(aggressors));
    }
    public static List<NameHolder> getAggressors(Wolf wolf) {
        return wolf.getAttachedOrElse(AGGRESSOR_LIST, List.of());
    }
    public static boolean isListedAggressor(Wolf wolf, UUID aggressor) {
        List<NameHolder> aggressors = getAggressors(wolf);
        if (aggressors.isEmpty()) return false;

        List<NameHolder> check = aggressors.stream().filter(data -> data.uuid().equals(aggressor)).toList();
        return !check.isEmpty();
    }
    public static void addPlayerToAggressors(Wolf wolf, Player player) {
        List<NameHolder> oldPlayerData = getAggressors(wolf);
        List<NameHolder> newPlayerData = new ArrayList<>(oldPlayerData);

        NameHolder mobData = NameHolder.of(player);

        boolean hasPriorData = oldPlayerData.stream().anyMatch(data -> data.uuid().equals(mobData.uuid()));
        if (oldPlayerData.size() >= 6 && !hasPriorData) {
            return;
        }
        if (hasPriorData) {
            var index = oldPlayerData.stream().findFirst().filter(data -> data.uuid().equals(mobData.uuid())).map(oldPlayerData::indexOf).orElse(null);
            if (index == null) return;

            getTrustedPlayers(wolf).removeIf(data -> data.uuid().equals(mobData.uuid()));

            NameHolder data = oldPlayerData.get(index);

            if (!data.sameName(mobData) && data.sameUUID(mobData)) {
                NameHolder update = new NameHolder(mobData.name(), mobData.uuid());

                newPlayerData.set(newPlayerData.indexOf(data), update);
                wolf.setAttached(AGGRESSOR_LIST, List.copyOf(newPlayerData));
            }
        } else {
            newPlayerData.add(mobData);
            wolf.setAttached(AGGRESSOR_LIST, List.copyOf(newPlayerData));
        }
    }
}
