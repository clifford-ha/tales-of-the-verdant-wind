package cliffordha.totvw.entity.events;

import cliffordha.totvw.attachment.HavocData;
import cliffordha.totvw.attachment.HavocType;
import cliffordha.totvw.attachment.Runestone;
import cliffordha.totvw.attachment.entity.PlayerAttachment;
import cliffordha.totvw.entity.runestone.HavocManager;
import cliffordha.totvw.entity.runestone.TetherManager;
import cliffordha.totvw.util.AtrocityManager;
import cliffordha.totvw.entity.mechanics.RevivalByProxy;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.registry.VWEffects;
import cliffordha.totvw.registry.VWEnchantments;
import cliffordha.totvw.registry.VWItems;
import cliffordha.totvw.tag.VWBiomeTags;
import cliffordha.totvw.util.EffectManager;
import cliffordha.totvw.util.ItemManager;
import cliffordha.totvw.util.MessageSender;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;

import java.util.List;

import static cliffordha.totvw.util.StateGetter.*;

public class EntityDeathHandler {
    public static void afterDeathEvent(LivingEntity entity, DamageSource damageSource) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        Entity attacker = damageSource.getEntity();

        if (attacker != null) {
            switch (attacker) {
                case Wolf wolf -> {
                    if (Runestone.hasTether(wolf) && VWEnchantments.getBenediction(wolf)) {
                        TetherManager.processLinkStatus(wolf, entity, level);
                    }
                }
                case Player player -> {
                    if (entity instanceof Player victim) {
                        EntityDamageHandler.updateNearbyWolvesOnDamage(victim, player, true);

                    } else if (entity instanceof ElderGuardian guardian) {
                        List<Wolf> tamedWolf = level.getEntitiesOfClass(Wolf.class, scanArea(guardian, 16), t -> t.getOwner() == player);
                        double chance = tamedWolf.isEmpty() ? 0.03 : 0.2;
                        if (!tamedWolf.isEmpty()) {
                            for (Wolf wolf : tamedWolf) {
                                wolf.setHealth(wolf.getMaxHealth());
                            }
                            player.setHealth(player.getMaxHealth());

                        }
                        if (level.getRandom().nextDouble() < chance) {
                            ItemManager.addToInventory(player, VWItems.TETHER_RUNESTONE_PLATE);
                        }
                    }
                    if (entity.is(EntityTypes.WOLF) || entity.is(EntityTypes.VILLAGER) || entity.is(EntityTypes.WANDERING_TRADER)) {
                        AtrocityManager.processAtrocity(player, entity, true);
                    }
                }
                default -> {}
            }
        }

        boolean checkWardenStat = entity instanceof Warden warden && isInBiome(warden, VWBiomeTags.IS_VERDANT_BIOMES);

        Player wardenSlayer = attacker instanceof Player getPlayer ? getPlayer : (attacker instanceof Wolf wolf && wolf.getOwner() instanceof Player owner ? owner : null);
        if (checkWardenStat && wardenSlayer != null) {
            int acquisition = wardenSlayer.getAttachedOrElse(PlayerAttachment.GENESIS_RUNESTONE_ACQUISITION_COUNT, 0);
            boolean shouldGrant = VWEnchantments.getBenediction(wardenSlayer) && acquisition < 2;
            if (shouldGrant) {
                ItemManager.addToInventory(wardenSlayer, VWItems.GENESIS_RUNESTONE_PLATE);
                wardenSlayer.setAttached(PlayerAttachment.GENESIS_RUNESTONE_ACQUISITION_COUNT, acquisition + 1);

                EffectManager.sendParticles(ParticleTypes.EXPLOSION_EMITTER, level, wardenSlayer.blockPosition(), 12, 3);
                MessageSender.sendToChat(wardenSlayer, VWColors.VERDANT_WIND, false, "Verdant Wind's Benediction: You have been granted a Genesis Runestone Plate.");
            }
        }

        if (entity instanceof Player player) {
            HavocType type = HavocData.getType(player);
            boolean hasType = HavocType.isAnnihilation(player) || HavocType.isVoid(player);
            boolean havocPenalty = player.hasEffect(VWEffects.HAVOC) && hasType;

            if (havocPenalty && attacker instanceof LivingEntity getAttacker) {
                HavocManager.triggerHavocPenalty(getAttacker, type);
            }
        }
    }

    public static boolean allowDeath(LivingEntity entity, DamageSource source, float damage) {
        if (entity instanceof ServerPlayer player) {
            return RevivalByProxy.allowPlayerDeath(player, source, damage);
        }
        return false;
    }
}
