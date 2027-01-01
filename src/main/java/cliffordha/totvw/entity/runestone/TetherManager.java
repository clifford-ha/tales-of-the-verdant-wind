package cliffordha.totvw.entity.runestone;

import cliffordha.totvw.attachment.DamageApplier;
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
    public static void processLinkStatus(Wolf wolf, LivingEntity victim, ServerLevel level) {
        TetherData data = TetherData.of(wolf);
        List<String> entities = new ArrayList<>(data.tetheredEntities());

        if (victim != null) {
            updateLinkRecord(wolf, victim, entities, level);
        }

        for (String entity : entities) {
            int LINK_LIMIT = VWEnchantments.getBenediction(wolf) ? 15 : 7;
            int SCAN_SIZE = VWEnchantments.getEnhancementKit(wolf) ? 15 : 10;
            int MIGHT_ADDITIONAL = VWEnchantments.getMight(wolf);

            List<Entity> scanned = level.getEntities(
                    wolf,
                    scanArea(wolf, SCAN_SIZE + MIGHT_ADDITIONAL),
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
    private static void applyLinkToPlayer(Wolf wolf, Player player, ServerLevel level) {
        if (TetherData.isTetherBlacklisted(wolf, player)) return;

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
    private static void applyLink(Wolf wolf, LivingEntity target, ServerLevel level) {
        if (wolf.isWearingBodyArmor()) {
            WolfEffects.onPostAttack(wolf, level, target, false);
        } else {
            DamageApplier.queue(target, VWDamageTypes.TETHER_PROXY, Mth.ceil(wolf.getAttributeValue(Attributes.ATTACK_DAMAGE)), wolf.getUUID());
        }
    }
    private static void updateLinkRecord(Wolf wolf, LivingEntity victim, List<String> entities, ServerLevel level) {
        if (victim instanceof Wolf) return;
        if (TetherData.isTetherBlacklisted(wolf, victim)) return;

        List<String> newEntities = new ArrayList<>(entities);

        for (String type : entities) {
            if (TetherData.isTetherBlacklisted(wolf, victim) && entities.contains(getEntityID(victim))) {
                newEntities.remove(type);
            } else {

                int cycle = WolfAttachment.getAttackCycle(wolf) - 1;
                List<Entity> scanner = level.getEntities(wolf,
                        scanArea(wolf, 12),
                        test -> isEqualEntityID(type, test)
                ).stream().limit(1).toList();

                if (scanner.isEmpty() && (cycle == 0 || cycle == 3)) {
                    newEntities.remove(type);
                }
            }
        }
        TetherData data = TetherData.of(wolf);
        wolf.setAttached(WolfAttachment.TETHER_DATA, data.updateEntities(List.copyOf(newEntities)));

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
        data = TetherData.of(wolf);
        wolf.setAttached(WolfAttachment.TETHER_DATA, data.updateEntities(List.copyOf(newEntities)));
    }
}
