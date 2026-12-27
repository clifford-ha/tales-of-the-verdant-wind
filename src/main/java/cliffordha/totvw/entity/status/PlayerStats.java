package cliffordha.totvw.entity.status;

import cliffordha.totvw.attachment.HavocData;
import cliffordha.totvw.attachment.NameHolder;
import cliffordha.totvw.attachment.entity.PlayerAttachment;
import cliffordha.totvw.util.ItemManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

import static cliffordha.totvw.attachment.ArmorData.getEquipments;

public record PlayerStats(
        String name,
        String UUID,

        boolean hasHelmet,
        boolean hasChestplate,
        boolean hasLeggings,
        boolean hasBoots,
        boolean hasWeaponInMainhand,
        boolean hasShield,

        int helmetDurability,
        int chestplateDurability,
        int leggingsDurability,
        int bootsDurability,
        int mainhandDurability,
        int offHandDurability,

        int maxHelmetDurability,
        int maxChestplateDurability,
        int maxLeggingsDurability,
        int maxBootsDurability,
        int maxMainhandDurability,
        int maxShieldDurability,

        int wolfSouls,
        int wolfAtrocityCount,
        int villagerAtrocityCount,

        int genesisRunestoneAcquisitionCount,

        HavocData havocData,

        List<NameHolder> trustedPlayers,

        boolean receivedEnchantmentsHandbook,
        boolean receivedItemsHandbook,
        boolean receivedFeaturesHandbook,
        boolean receivedEffectsHandbook
) {
    public static PlayerStats valueOf(Player player) {
        List<CompoundTag> souls = player.getAttachedOrElse(PlayerAttachment.WOLF_SOULS, List.of());

        boolean enchantmentHandbook = player.getAttachedOrElse(PlayerAttachment.RECEIVED_ENCHANTMENTS_HANDBOOK, 0) > 0;
        boolean itemHandbook = player.getAttachedOrElse(PlayerAttachment.RECEIVED_ITEMS_HANDBOOK, 0) > 0;
        boolean featureHandbook = player.getAttachedOrElse(PlayerAttachment.RECEIVED_FEATURES_HANDBOOK, 0) > 0;
        boolean effectHandbook = player.getAttachedOrElse(PlayerAttachment.RECEIVED_EFFECTS_HANDBOOK, 0) > 0;

        ItemStack helmet = getEquipments(player, EquipmentSlot.HEAD);
        ItemStack chestplate = getEquipments(player, EquipmentSlot.CHEST);
        ItemStack leggings = getEquipments(player, EquipmentSlot.LEGS);
        ItemStack boots = getEquipments(player, EquipmentSlot.FEET);
        ItemStack mainhand = getEquipments(player, EquipmentSlot.MAINHAND);
        ItemStack shield = getEquipments(player, EquipmentSlot.OFFHAND);

        boolean hasHelmet = helmet != null;
        boolean hasChestplate = chestplate != null;
        boolean hasLeggings = leggings != null;
        boolean hasBoots = boots != null;
        boolean hasItemInMainhand = mainhand != null;
        boolean hasOffhandItem = shield != null;

        int helmetDurability = hasHelmet ? ItemManager.getDamageValue(helmet) : 0;
        int chestplateDurability = hasChestplate ? ItemManager.getDamageValue(chestplate) : 0;
        int leggingsDurability = hasLeggings ? ItemManager.getDamageValue(leggings) : 0;
        int bootsDurability = hasBoots ? ItemManager.getDamageValue(boots) : 0;
        int mainhandDurability = hasItemInMainhand ? ItemManager.getDamageValue(mainhand) : 0;
        int offHandDurability = hasOffhandItem ? ItemManager.getDamageValue(shield) : 0;

        int maxHelmetDurability = hasHelmet ? ItemManager.getMaxDamageValue(helmet) : 0;
        int maxChestplateDurability = hasChestplate ? ItemManager.getMaxDamageValue(chestplate) : 0;
        int maxLeggingsDurability = hasLeggings ? ItemManager.getMaxDamageValue(leggings) : 0;
        int maxBootsDurability = hasBoots ? ItemManager.getMaxDamageValue(boots) : 0;
        int maxMainhandDurability = hasItemInMainhand ? ItemManager.getMaxDamageValue(mainhand) : 0;
        int maxOffhandDurability = hasOffhandItem ? ItemManager.getMaxDamageValue(shield) : 0;

        return new PlayerStats(
                player.getPlainTextName(),
                player.getStringUUID(),

                hasHelmet,
                hasChestplate,
                hasLeggings,
                hasBoots,
                hasItemInMainhand,
                hasOffhandItem,

                helmetDurability,
                chestplateDurability,
                leggingsDurability,
                bootsDurability,
                mainhandDurability,
                offHandDurability,

                maxHelmetDurability,
                maxChestplateDurability,
                maxLeggingsDurability,
                maxBootsDurability,
                maxMainhandDurability,
                maxOffhandDurability,

                souls.size(),
                player.getAttachedOrElse(PlayerAttachment.WOLF_ATROCITY_COUNT, 0),
                player.getAttachedOrElse(PlayerAttachment.VILLAGER_ATROCITY_COUNT, 0),

                player.getAttachedOrElse(PlayerAttachment.GENESIS_RUNESTONE_ACQUISITION_COUNT, 0),

                HavocData.getData(player),

                PlayerAttachment.getTrustedPlayers(player),

                enchantmentHandbook,
                itemHandbook,
                featureHandbook,
                effectHandbook
        );
    }
}
