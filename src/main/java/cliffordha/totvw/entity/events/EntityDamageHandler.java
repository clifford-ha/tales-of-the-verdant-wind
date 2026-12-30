package cliffordha.totvw.entity.events;

import cliffordha.totvw.attachment.*;
import cliffordha.totvw.attachment.entity.PlayerAttachment;
import cliffordha.totvw.attachment.entity.WolfAttachment;
import cliffordha.totvw.enchantment.ArcticWindsEnchantment;
import cliffordha.totvw.enchantment.WitheringEnchantment;
import cliffordha.totvw.entity.runestone.HavocManager;
import cliffordha.totvw.util.AtrocityManager;
import cliffordha.totvw.entity.mechanics.VerdantWindBlessing;
import cliffordha.totvw.item.events.VWItemBlessings;
import cliffordha.totvw.registry.VWEffects;
import cliffordha.totvw.registry.VWEnchantments;
import cliffordha.totvw.util.CooldownManager;
import cliffordha.totvw.util.StateGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class EntityDamageHandler {
    public static boolean allowDamageEvent(LivingEntity entity, DamageSource source, float damage) {
        Entity attacker = source.getEntity();

        if (entity.hasEffect(VWEffects.WIND_VEIL)) {
            return windVeilEffect(entity, source, damage);
        }

        boolean attackerIsLive = attacker instanceof LivingEntity;

        if (attackerIsLive) {
            if (ArcticWindsEnchantment.frostBoundStack(attacker) > 0) return false;
            if (attacker.getAttachedOrElse(VWAttachment.LIFT_DURATION, 0) > 0) return false;
        }

        if (entity instanceof Wolf wolf) {
            boolean isPeer = attacker instanceof Wolf peer && wolf.getOwner() == peer.getOwner();
            boolean isAccidentalDMG = wolf.getOwner() instanceof LivingEntity owner && attacker instanceof LivingEntity mob && owner == mob;
            boolean fromFireOrIce = source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FREEZING);
            boolean isInsideBlock = source.is(DamageTypes.IN_WALL) && VWEnchantments.getArcticWinds(wolf) > 0;

            if (isInsideBlock && wolf.level().getBlockState(wolf.blockPosition()).is(BlockTags.ICE)) {
                ArcticWindsEnchantment.breakIceBlocks(wolf, wolf.blockPosition(), 0);
                return false;
            }

            if (isPeer || isAccidentalDMG) {
                return false;
            }

            if (wolf.hasAttached(WolfAttachment.FRAGMENT_DATA)) {
                if (!(attacker instanceof LivingEntity)) return false;
                if (WolfFragmentData.getHits(wolf) <= 0) {
                    WitheringEnchantment.unloadFragmentedWolf((ServerLevel) wolf.level(), wolf);
                    return false;
                }
                WolfFragmentData.decrementHit(wolf);
                return false;
            }

            if (attacker instanceof Player player) {
                if (wolf.getOwner() instanceof Player owner && PlayerAttachment.isTrusted(owner, player)) {
                    return false;

                } else {
                    return !WolfAttachment.isTrusted(wolf, player);
                }
            }

            if (fromFireOrIce && ArcticWindsEnchantment.negateFreezingOrFireDMG(wolf, source)) {
                return false;
            }

            boolean allow = VerdantWindBlessing.triggerBenediction(wolf, source, damage);
            if (!allow) retaliate(wolf, source);
            return allow;

        } else if (entity instanceof Player player) {
            boolean disableAccidentalDMG = attacker instanceof Wolf wolf && wolf.getOwner() == player;

            if (attacker instanceof Player other && PlayerAttachment.isTrusted(player, other)) {
                return false;
            }

            if (attacker instanceof Wolf wolf && WolfAttachment.isTrusted(wolf, player)) {
                return false;
            }

            if (source.is(DamageTypeTags.IS_EXPLOSION) && VWItemBlessings.negateExplosionDamage(player)) {
                return false;

            } else if (disableAccidentalDMG) {
                return false;

            } else if (source.is(DamageTypeTags.IS_FIRE) && ArcticWindsEnchantment.negateFireDamageForOwner(player, (ServerLevel) player.level(), source, damage)) {
                return false;

            } else {
                boolean allow = VerdantWindBlessing.triggerBenediction(player, source, damage);
                if (!allow) retaliate(player, source);
                return allow;
            }

        } else {
            return true;
        }
    }
    public static void afterDamageEvent(LivingEntity victim, DamageSource damageSource, float baseDMG, float damage, boolean blocked) {
        Entity attacker = damageSource.getEntity();

        if (attacker instanceof Player player) {
            if (victim.is(EntityTypes.WOLF) || victim.is(EntityTypes.VILLAGER) || victim.is(EntityTypes.WANDERING_TRADER)) {
                AtrocityManager.processAtrocity(player, victim, false);
            }
        }
        if (victim instanceof Player player) {
            if (attacker instanceof Player attackerPlayer) {
                updateNearbyWolvesOnDamage(player, attackerPlayer, false);
                PlayerAttachment.removeTrustedPlayer(player, attackerPlayer);
                PlayerAttachment.removeTrustedPlayer(attackerPlayer, player);
            }
        }
        if (victim instanceof Wolf wolf && attacker instanceof Player player) {
            if (wolf.getOwner() == player) return;

            if (wolf.isTame() && wolf.getOwner() != null && wolf.getOwner() != player) {
                WolfAttachment.addPlayerToAggressors(wolf, player);
            }
        }
    }

    private static boolean windVeilEffect(LivingEntity entity, DamageSource damageSource, float damage) {
        if (!(entity.level() instanceof ServerLevel level)) return true;
        if (entity instanceof Monster) return true;

        if (damageSource.getEntity() instanceof LivingEntity attacker
                && !attacker.is(EntityTypes.WOLF)
                && (entity instanceof Player || entity instanceof Wolf)) {
            RandomSource random = level.getRandom();
            DamageSource dmg = level.damageSources().magic();

            if (VWEnchantments.getBenediction(entity) && random.nextFloat() < 0.6f) {
                attacker.hurtServer(level, dmg, Math.max(2, attacker.getHealth() * 0.15f));
                if (attacker instanceof Player player && !player.getMainHandItem().isEmpty()) {
                    CooldownManager.INSTANCE.addCooldown(player, player.getMainHandItem(), 60);
                }
                attacker.knockback(Math.max(1, attacker.getMaxHealth() * 0.05f), -attacker.getYHeadRot(), -entity.getYHeadRot(), dmg, 0);
                level.playSound(null, entity.blockPosition(), SoundEvents.THORNS_HIT, SoundSource.PLAYERS);
                for (int i = 0; i < random.nextIntBetweenInclusive(1, 5); i++) {
                    level.sendParticles(ParticleTypes.ENCHANT, entity.getX(), entity.getY(), entity.getZ(), 3, 0, 0, 0, 0);
                }
            }

            if (entity instanceof Player player && player.hasEffect(VWEffects.HAVOC)) {
                HavocManager.getHavocForPlayer(player, attacker, damage);
            }
            retaliate(entity, damageSource);
        }
        return false;
    }
    private static void retaliate(LivingEntity victim, DamageSource source) {
        if (!(victim.level() instanceof ServerLevel level)) return;
        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker.is(EntityTypes.WOLF)) return;

        if (victim instanceof Wolf wolf) {
            wolf.setTarget(attacker);

        } else if (victim instanceof Player player) {
            for (Wolf wolf : level.getEntities(EntityTypes.WOLF, StateGetter.scanArea(player, 16), w -> w.getOwner() == player)) {
                wolf.setTarget(attacker);
            }
        }
    }
    static void updateNearbyWolvesOnDamage(Player player, Player attacker, boolean isDeath) {
        if (!(player.level() instanceof ServerLevel level)) return;

        if (isDeath) {
            for (ServerLevel serverLevel : level.getServer().getAllLevels()) {
                serverLevel.getAllEntities().forEach(e -> {
                    if (e instanceof Wolf wolf && wolf.getOwner() == player) {
                        WolfAttachment.removeTrustedPlayer(wolf, attacker);
                    }
                });
            }
            return;
        }

        List<Wolf> wolves = level.getEntitiesOfClass(Wolf.class, StateGetter.scanArea(player, 16), wolf -> wolf.getOwner() == player);
        if (wolves.isEmpty()) return;

        for (Wolf wolf : wolves) {
            WolfAttachment.removeTrustedPlayer(wolf, attacker);
        }
    }
}
