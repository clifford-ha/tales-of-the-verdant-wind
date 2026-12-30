package cliffordha.totvw.attachment.entity;

import cliffordha.totvw.attachment.AttachmentUtil;
import cliffordha.totvw.attachment.ColorFade;
import cliffordha.totvw.attachment.ArmorData;
import cliffordha.totvw.attachment.NameHolder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerAttachment {
    private static final AttachmentUtil registry = new AttachmentUtil("player_");

    public static final AttachmentType<Integer> RANDOM_INT_10 = registry.registerUnsyncedInt("random_int_10");
    public static final AttachmentType<Integer> CD_ALLIANCE_REQUEST = registry.registerUnsyncedInt("cd_alliance_request");
    public static final AttachmentType<Boolean> BLOCK_ALLIANCE_REQUEST = registry.registerBool("block_alliance_request");

    public static final AttachmentType<Integer> RECEIVED_ENCHANTMENTS_HANDBOOK = registry.registerInt("received_enchantments_handbook", false);
    public static final AttachmentType<Integer> RECEIVED_EFFECTS_HANDBOOK = registry.registerInt("received_effects_handbook", false);
    public static final AttachmentType<Integer> RECEIVED_ITEMS_HANDBOOK = registry.registerInt("received_items_handbook", false);
    public static final AttachmentType<Integer> RECEIVED_FEATURES_HANDBOOK = registry.registerInt("received_features_handbook", false);

    public static final AttachmentType<List<CompoundTag>> WOLF_SOULS = registry.registerCompoundList("wolf_souls", true);

    public static final AttachmentType<Integer> GENESIS_RUNESTONE_ACQUISITION_COUNT = registry.registerInt("genesis_runestone_acquisition_count", true);
    public static final AttachmentType<Integer> TETHER_RUNESTONE_ACQUISITION_COUNT = registry.registerInt("tether_runestone_acquisition_count", true);

    public static final AttachmentType<Integer> CD_BLESSING_OF_THE_VERDANT_WIND = registry.registerInt("cd_blessing_of_the_verdant_wind", true);
    public static final AttachmentType<Integer> CD_HAVOC = registry.registerInt("cd_havoc", true);
    public static final AttachmentType<Integer> NOTIFY_BLESSING_OF_THE_VERDANT_WIND = registry.registerInt("notify_blessing_of_the_verdant_wind", true);

    public static final AttachmentType<Integer> VILLAGER_ATROCITY_COUNT = registry.registerInt("villager_atrocity_count");
    public static final AttachmentType<Integer> WOLF_ATROCITY_COUNT = registry.registerInt("wolf_atrocity_count");
    public static final AttachmentType<List<NameHolder>> TRUSTED_PLAYERS = registry.registerTrustData("trusted_players", true);

    public static final AttachmentType<ArmorData> ARMOR_DATA = registry.registerArmorData("armor_data");
    public static final AttachmentType<List<ArmorData>> EQUIPMENTS = registry.registerArmorList("equipments");

    public static final AttachmentType<Integer> EXPLOSION_RES = registry.registerInt("explosion_resistance_points");

    //client
    public static final AttachmentType<Float> WAKING_FOG_STRENGTH = registry.registerFloat("waking_fog_strength", false);
    public static final AttachmentType<ColorFade> COLOR_FADE = registry.registerColorFade("color_fade");




    public static boolean hasWolfSoul(Player player) {
        return !player.getAttachedOrElse(WOLF_SOULS, List.of()).isEmpty();
    }
    public static List<NameHolder> getTrustedPlayers(LivingEntity player) {
        return player.getAttachedOrElse(TRUSTED_PLAYERS, List.of());
    }
    public static boolean isTrusted(Player player, Player other) {
        boolean checkA = getTrustedPlayers(player).stream().anyMatch(data -> data.uuid().equals(other.getUUID()));
        boolean checkB = getTrustedPlayers(other).stream().anyMatch(data -> data.uuid().equals(player.getUUID()));

        return checkA && checkB;
    }
    public static void removeTrustedPlayer(Player player, Player other) {
        List<NameHolder> newData = new ArrayList<>(getTrustedPlayers(player));
        newData.removeIf(data -> data.uuid().equals(other.getUUID()));
        player.setAttached(TRUSTED_PLAYERS, List.copyOf(newData));
    }
    public static void removeTrustedPlayer(Player player, UUID other) {
        List<NameHolder> newData = new ArrayList<>(getTrustedPlayers(player));
        newData.removeIf(data -> data.uuid().equals(other));
        player.setAttached(TRUSTED_PLAYERS, List.copyOf(newData));
    }
    public static void addTrustedPlayer(Player player, Player other) {
        List<NameHolder> current = getTrustedPlayers(player);
        if (current.stream().anyMatch(d -> d.uuid().equals(other.getUUID()))) return;
        List<NameHolder> newData = new ArrayList<>(current);
        newData.add(NameHolder.of(other));
        player.setAttached(TRUSTED_PLAYERS, List.copyOf(newData));
    }
}
