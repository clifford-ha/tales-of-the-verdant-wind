package cliffordha.totvw.entity.runestone;

import cliffordha.totvw.attachment.Runestone;
import cliffordha.totvw.attachment.TetherData;
import cliffordha.totvw.attachment.entity.WolfAttachment;
import cliffordha.totvw.datagen.VWDamageTypes;
import cliffordha.totvw.entity.wolf.WolfEffects;
import cliffordha.totvw.registry.VWEnchantments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

import static cliffordha.totvw.util.StateGetter.getEntityID;
import static cliffordha.totvw.util.StateGetter.isEqualEntityID;
import static cliffordha.totvw.util.StateGetter.scanArea;

public class TetherManager {
    public static void reapplyLinkStatus(Wolf wolf, LivingEntity victim) {
        if (!Runestone.hasTether(wolf)) return;
        if (!VWEnchantments.getBenediction(wolf)) return;

        if (!(wolf.level() instanceof ServerLevel level)) return;
        processLinkStatus(wolf, victim, level);
    }
    public static void processLinkStatus(Wolf wolf, LivingEntity victim, ServerLevel level) {
        TetherData data = wolf.getAttachedOrElse(WolfAttachment.TETHER_DATA, TetherData.EMPTY);
        List<String> entities = new ArrayList<>(data.tetheredEntities());

        if (victim != null) {
            updateLinkRecord(wolf, victim, entities, level);
        }

        for (String entity : entities) {
            int LINK_LIMIT = VWEnchantments.getBenediction(wolf) ? 16 : 9;
            int SCAN_SIZE = VWEnchantments.getEnhancementKit(wolf) ? 16 : 12;

            int MIGHT_ADDITIONAL = VWEnchantments.getMight(wolf);
            if (MIGHT_ADDITIONAL > 0) SCAN_SIZE += MIGHT_ADDITIONAL * 2;

            List<Entity> scanned = level.getEntities(
                    wolf,
                    scanArea(wolf, Math.min(SCAN_SIZE, 24)),
                    test -> isEqualEntityID(entity, test)
            ).stream().limit(LINK_LIMIT).toList();


            if (scanned.isEmpty()) return;

            for (Entity mob : scanned) {
                if (!(mob instanceof LivingEntity target)) continue;
                if (target == victim) continue;

                if (target instanceof Player player) {
                    applyLinkToPlayer(wolf, player, level);
                } else {
                    applyLink(wolf, target, level);
                }
            }
        }
    }
    static void applyLinkToPlayer(Wolf wolf, Player player, ServerLevel level) {
        if (WolfAttachment.isTetherBlacklisted(wolf, player)) return;

        if (wolf.getOwner() != null && wolf.getOwner() == player) {
            return;
        } else {
            boolean isAggressor = WolfAttachment.isListedAggressor(wolf, player.getUUID());
            if (!isAggressor) {
                return;
            }
        }

        applyLink(wolf, player, level);
    }
    static void applyLink(Wolf wolf, LivingEntity target, ServerLevel level) {
        if (wolf.isWearingBodyArmor()) {
            WolfEffects.onPostAttack(wolf, level, target, false);
        } else {
            target.hurtServer(level, VWDamageTypes.tetherProxy(level), Mth.ceil(wolf.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)));
        }
    }
    static void updateLinkRecord(Wolf wolf, LivingEntity victim, List<String> entities, ServerLevel level) {
        if (victim instanceof Wolf) return;
        if (WolfAttachment.isTetherBlacklisted(wolf, victim)) return;

        List<String> newEntities = new ArrayList<>(entities);

        for (String type : entities) {
            if (WolfAttachment.isTetherBlacklisted(wolf, victim) && entities.contains(getEntityID(victim))) {
                newEntities.remove(type);
            } else {

                int cycle = wolf.getAttachedOrElse(WolfAttachment.ATTACK_CYCLE, 0) - 1;
                List<Entity> scanner = level.getEntities(wolf,
                        scanArea(wolf, 12),
                        test -> isEqualEntityID(type, test)
                ).stream().limit(1).toList();

                if (scanner.isEmpty() && (cycle == 0 || cycle == 3)) {
                    newEntities.remove(type);
                }
            }
        }
        TetherData data = wolf.getAttachedOrElse(WolfAttachment.TETHER_DATA, TetherData.EMPTY);
        wolf.setAttached(WolfAttachment.TETHER_DATA, data.updateEntities(data, List.copyOf(newEntities)));

        String targetType = getEntityID(victim);
        if (newEntities.contains(targetType)) return;

        if (newEntities.size() >= 2) {
            if (level.getRandom().nextBoolean()) {
                newEntities.removeFirst();
            } else {
                newEntities.removeLast();
            }
        }
        newEntities.add(targetType);
        data = wolf.getAttachedOrElse(WolfAttachment.TETHER_DATA, TetherData.EMPTY);
        wolf.setAttached(WolfAttachment.TETHER_DATA, data.updateEntities(data, List.copyOf(newEntities)));
    }
}
