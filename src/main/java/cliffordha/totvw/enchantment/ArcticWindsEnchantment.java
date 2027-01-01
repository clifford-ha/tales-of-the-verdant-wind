package cliffordha.totvw.enchantment;

import cliffordha.totvw.datagen.VWDamageTypes;
import cliffordha.totvw.entity.wolf.WolfEffects;
import cliffordha.totvw.registry.VWParticles;
import cliffordha.totvw.util.EffectManager;
import cliffordha.totvw.util.TextPopup;
import cliffordha.totvw.entity.wolf.WolfEnchantmentRecord;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.registry.VWEnchantments;
import cliffordha.totvw.attachment.VWAttachment;
import cliffordha.totvw.attachment.entity.WolfAttachment;

import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;

import static cliffordha.totvw.util.SoundPlayer.playSound;
import static cliffordha.totvw.util.StateGetter.*;

public class ArcticWindsEnchantment  extends EnchantmentEffect implements EnchantmentManager {
    public ArcticWindsEnchantment(ServerLevel level, Wolf wolf, LivingEntity target, boolean exclusive) {
        super(level, wolf, target, exclusive);
        record = WolfEnchantmentRecord.of(wolf);
        enchantmentLevel = record.getArcticWinds();
    }

    @Override
    public void tick() {
        applyEnvironmentEffects(wolf, level);
        if (flashFreezeStack(wolf) < 100) {
            int generate = isInBiome(wolf, BiomeTags.SPAWNS_COLD_VARIANT_FARM_ANIMALS) ? 2 : 1;
            int add = level.getRandom().nextFloat() < enchantmentLevel * 0.10f ? 1 : 0;
            setFlashFreeze(wolf, generate + add);
        }
        List<Wolf> nearby = level.getEntitiesOfClass(
                Wolf.class,
                scanArea(wolf, 12),
                test -> test.getOwner() == wolf.getOwner()
        );
        if (afflictionStack(wolf) > 0 && VWEnchantments.getArcticWinds(wolf) > 2) {
            setFlashFreeze(wolf, afflictionStack(wolf));
            wolf.setAttached(VWAttachment.ARCTIC_AFFLICTION, 0);

            if (nearby.isEmpty()) return;
            for (Wolf afflicted : nearby) {
                getStacksFromAfflictedFriendlyWolves(wolf, afflicted);
            }
        }
    }

    @Override
    public void postAttack() {
        int flashFreeze = flashFreezeStack(wolf);
        int trigger = inColdEnvironment(target) ? 1 : 2;
        int applyAffliction = inColdEnvironment(target) ? 2 : 1;

        RandomSource random = level.getRandom();

        if (flashFreeze > 0 && afflictionStack(target) < 24) {
            setAffliction(target, applyAffliction + Math.min(enchantmentLevel, 3));
            setFlashFreeze(wolf, -1);
        }

        int scorching = target.getAttachedOrElse(VWAttachment.SCORCHING_HEAT, 0);
        if (scorching >= 3) {
            applyThermalBurn(scorching * trigger);

        } else {
            boolean applyFrostBound = flashFreeze > 0 && random.nextFloat() < enchantmentLevel * 0.21f;
            if (target.isInWaterOrRain()) applyFrostBound = random.nextFloat() < 0.8f;

            if (applyFrostBound) {
                TextPopup.showBold(target, "Frostbound!", VWColors.ARCTIC_WINDS);
                setFrostBound(target, 1);
                if (exclusive) setFlashFreeze(wolf, -trigger);
                setAffliction(target, -trigger);
                playSound(SoundEvents.PLAYER_HURT_FREEZE, target, SoundSource.HOSTILE);
            }
        }

        int affliction = afflictionStack(target);
        if (affliction > 0) {
            if (isDimension(target, Level.NETHER)) {
                if (random.nextFloat() < affliction * 0.06 && affliction >= 9) {
                    float dmg = Math.max(affliction + trigger, affliction * 0.6f);
                    applyThermalBurn(getDMGValue(target, dmg));
                }
            } else {
                if (random.nextFloat() < affliction * 0.025) {
                    int afflictionReduction = inColdEnvironment(target) ? -5 : -7;

                    if (target.isOnFire() || target.isInLava()) {
                        applyThermalBurn(Math.max(affliction + trigger, 4));

                    } else {
                        float damage = getDMGValue(target, Math.clamp(random.nextInt(affliction), 2, 6) + trigger);
                        WolfEffects.applyFinalDamage(wolf, target, VWDamageTypes.WINTERBREEZE_SHOCK, damage, true);
                        TextPopup.showBold(wolf, target, "Wintershock! " + Mth.floor(damage), VWColors.ARCTIC_WINDS,  1.3f + random.nextFloat());
                        setAffliction(target, afflictionReduction);
                        EffectManager.sendParticles(VWParticles.EXT_SNOWFLAKE, level, target.blockPosition(), 2, 1.5);
                    }
                }
            }
        }
        setFlashFreeze(wolf, -trigger);
    }

    @Override
    public String getRunner() {
        return "Arctic Winds";
    }

    private static void getStacksFromAfflictedFriendlyWolves(Wolf wolf, Wolf afflicted) {
        setFlashFreeze(wolf, afflictionStack(afflicted));
        afflicted.removeAttached(VWAttachment.ARCTIC_AFFLICTION);
    }
    public void applyThermalBurn(float initial) {
        float damage =  getDMGValue(target, initial);
        WolfEffects.applyFinalDamage(wolf, target, VWDamageTypes.THERMAL_BURN, damage, true);
        if (afflictionStack(target) > 5) {
            setAffliction(target, -5);
        }
        int scorched = target.getAttachedOrElse(VWAttachment.SCORCHING_HEAT, 0);
        if (scorched >= 3) {
            target.setAttached(VWAttachment.SCORCHING_HEAT, scorched - 3);
        }

        if (damage < 10) {
            TextPopup.show(wolf, target, "Thermal Burn! " + Mth.floor(damage), VWColors.IGNITION);
        } else {
            TextPopup.showBold(wolf, target, "Thermal Burn! " + Mth.floor(damage), VWColors.IGNITION, 1.3f + random.nextFloat());
        }

        EffectManager.sendParticles(ParticleTypes.LAVA, level, target.blockPosition(), 9, 0.5);
        if (exclusive) playSound(SoundEvents.FIRE_EXTINGUISH, target, SoundSource.NEUTRAL);

    }
    private static float getDMGValue(LivingEntity entity, float initial) {
        int affliction = afflictionStack(entity);
        if (affliction > 16 || frostBoundStack(entity) > 0 && random.nextBoolean()) {
            return initial * 2.3f;
        }
        return initial;
    }

    public static void removeResidualStacks(Wolf wolf) {
        if (!isInBiome(wolf, BiomeTags.SPAWNS_COLD_VARIANT_FARM_ANIMALS)) {
            setFlashFreeze(wolf, -1);
        }
    }
    public static void breakIceBlocks(Wolf wolf, BlockPos pos, int steps) {
        if (steps >= 3) return;
        if (!(wolf.level() instanceof ServerLevel level)) return;
        level.destroyBlock(pos, false);
        steps++;
        for (Direction direction : Direction.values()) {
            if (random.nextFloat() < 0.07f) continue;
            if (direction == Direction.DOWN) continue;
            BlockPos relativePos = pos.relative(direction);
            if (level.getBlockState(relativePos).is(BlockTags.ICE)) {
                breakIceBlocks(wolf, relativePos, steps);
            }
        }
    }
    private static void applyEnvironmentEffects(Wolf wolf, ServerLevel level) {
        if (isDimension(wolf, Level.NETHER)) return;
        int enchantmentLVL = VWEnchantments.getArcticWinds(wolf);
        List<Wolf> wolves = level.getEntitiesOfClass(Wolf.class,
                scanArea(wolf, 8),
                test -> VWEnchantments.getArcticWinds(test) > 0);
        EffectManager.sendParticles(ParticleTypes.SNOWFLAKE, level, wolf.blockPosition(), Math.clamp(25 - (wolves.size() * 2L), 4, 24) + enchantmentLVL, 8.0 + enchantmentLVL, -5.0f, false);
    }

    public static boolean negateFireDamageForOwner(Player owner, ServerLevel level, DamageSource source, float dmg) {
        boolean isHurtFromFire = owner.isOnFire() && !owner.isInvulnerableTo(level, source);

        if (isHurtFromFire) {
            List<Wolf> wolves = level.getEntitiesOfClass(Wolf.class,
                    scanArea(owner, 8),
                    wolf -> VWEnchantments.getArcticWinds(wolf) >= 3
                            && flashFreezeStack(wolf) > 10
                            && wolf.getOwner() == owner);

            if (!wolves.isEmpty()) {
                Wolf wolf = wolves.getFirst();
                if (level.getRandom().nextFloat() < 0.7f) {
                    setFlashFreeze(wolf, - Math.clamp(Mth.ceil(dmg), 1, 3));
                    playSound(SoundEvents.FIRE_EXTINGUISH, owner, SoundSource.PLAYERS);
                }
                owner.extinguishFire();
                return true;
            }
        }
        return false;
    }
    public static boolean negateFreezingOrFireDMG(Wolf wolf, DamageSource source) {
        var enchants = WolfEnchantmentRecord.of(wolf);
        if (source.is(DamageTypeTags.IS_FREEZING)) {
            return enchants.hasArcticWinds() || enchants.getIgnition() >= 3;

        } else {
            if (wolf.isOnFire() && !wolf.isInLava()) {
                return enchants.getArcticWinds() >= 3 || enchants.hasIgnition();

            } else if (wolf.isInLava()) {
                if (flashFreezeStack(wolf) > 0) {
                    if (random.nextFloat() < 0.7f) setFlashFreeze(wolf, -1);
                    wolf.extinguishFire();
                    playSound(SoundEvents.FIRE_EXTINGUISH, wolf, SoundSource.PLAYERS);
                    return true;

                } else {
                    return enchants.getIgnition() >= 3 && random.nextFloat() < 0.8f;
                }
            }
        }
        return false;
    }




    public static boolean inColdEnvironment(LivingEntity entity) {
        return isInBiome(entity, BiomeTags.SPAWNS_COLD_VARIANT_FARM_ANIMALS) || isDimension(entity, Level.END);
    }
    public static void setFrostBound(LivingEntity entity, int amount) {
        setStack(entity, VWAttachment.FROST_BOUND_TIMER, amount, 3);
        if (frostBoundStack(entity) > 0) {
            entity.setAttached(VWAttachment.FROST_BOUND_POS, entity.blockPosition());
        } else {
            entity.removeAttached(VWAttachment.FROST_BOUND_POS);
        }
    }
    public static void setAffliction(LivingEntity entity, int amount) {
        setStack(entity, VWAttachment.ARCTIC_AFFLICTION, amount, 24);
    }
    private static void setFlashFreeze(Wolf wolf, int amount) {
        setStack(wolf, WolfAttachment.FLASH_FREEZE_STACK, amount, 50);
    }
    private static void setStack(LivingEntity entity, AttachmentType<Integer> type, int amount, int limit) {
        int current = entity.getAttachedOrElse(type, 0);
        entity.setAttached(type, Math.min((current + (amount)), limit));
        if (entity.getAttachedOrElse(type, 0) <= 0) {
            if (type == VWAttachment.FROST_BOUND_TIMER) {
                entity.removeAttached(VWAttachment.FROST_BOUND_POS);
            }
            entity.removeAttached(type);
        }
    }
    public static int flashFreezeStack(Wolf wolf) {
        return wolf.getAttachedOrElse(WolfAttachment.FLASH_FREEZE_STACK, 0);
    }
    public static int afflictionStack(LivingEntity entity) {
        return entity.getAttachedOrElse(VWAttachment.ARCTIC_AFFLICTION, 0);
    }
    public static int frostBoundStack(Entity entity) {
        if (!(entity instanceof LivingEntity)) return 0;
        return entity.getAttachedOrElse(VWAttachment.FROST_BOUND_TIMER, 0);
    }
}
