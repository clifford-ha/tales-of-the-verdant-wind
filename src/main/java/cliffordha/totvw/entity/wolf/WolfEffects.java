package cliffordha.totvw.entity.wolf;

import cliffordha.totvw.attachment.DamageApplier;
import cliffordha.totvw.datagen.VWDamageTypes;
import cliffordha.totvw.enchantment.*;
import cliffordha.totvw.entity.runestone.RunestoneEffects;
import cliffordha.totvw.registry.VWEffects;
import cliffordha.totvw.attachment.Runestone;
import cliffordha.totvw.attachment.WolfFragmentData;
import cliffordha.totvw.attachment.entity.WolfAttachment;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static cliffordha.totvw.util.EffectManager.*;
import static cliffordha.totvw.util.StateGetter.*;

public class WolfEffects {
    public static void onPostAttack(Wolf wolf, ServerLevel level, @Nullable LivingEntity linkVictim, boolean exclusive) {
        var victim = exclusive ? WolfBehaviors.CURRENT_VICTIM.get() : linkVictim;
        if (victim == null) return;

        WolfEnchantmentRecord enchantment = WolfEnchantmentRecord.of(wolf);
        List<EnchantmentManager> managers = new ArrayList<>();

        List<Wolf> babyWolves = level.getEntitiesOfClass(Wolf.class, scanArea(wolf, 12), t -> WolfAttachment.isFamilyRelated(wolf, t) && t.isBaby());

        if (enchantment.hasMending()) {
            managers.add(new MendingEnchantment(level, wolf, victim));
        }

        boolean HAS_ANY_DEFENSE = enchantment.hasBlastProtection() || enchantment.hasFireProtection() || enchantment.hasProjectileProtection() && enchantment.hasProtection();
        if (exclusive && HAS_ANY_DEFENSE) {
            //CASE 4
            buffForBabyWolves(wolf, babyWolves, enchantment, 4);
        }

        if (wolf.hasAttached(WolfAttachment.FRAGMENT_DATA) && WolfFragmentData.getExtension(wolf) < 6) {
            WolfFragmentData.addLifespan(wolf, 15);
            WolfFragmentData.addExtension(wolf, 1);
        }

        // ordered
        if (enchantment.hasIgnition()) {
            managers.add(new IgnitionEnchantment(level, wolf, victim, exclusive));

        } else if (enchantment.hasArcticWinds()) {
            managers.add(new ArcticWindsEnchantment(level, wolf, victim, exclusive));

        } else if (enchantment.hasWithering()) {
            managers.add(new WitheringEnchantment(level, wolf, victim, exclusive));

        } else if (enchantment.hasPoisoning()) {
            managers.add(new PoisoningEnchantment(level, wolf, victim, exclusive));
        }

        // ordered
        if (enchantment.hasOozing() && exclusive) {
            managers.add(new OozingEnchantment(level, wolf, victim));

        } else if (enchantment.hasLifting()) {
            managers.add(new LiftingEnchantment(level, wolf, victim, exclusive));
        }

        if (enchantment.hasBloodLust() && exclusive) {
            managers.add(new BloodlustEnchantment(level, wolf, victim));
        }
        if (enchantment.hasMight()) {
            managers.add(new MightEnchantment(level, wolf, victim, exclusive));
        }

        if (enchantment.hasGnawing() && exclusive) {
            managers.add(new GnawingEnchantment(level, wolf, victim));
        }
        EnchantmentManager.runAll(managers);
    }

    public static void onTick(Wolf wolf, ServerLevel level) {
        boolean armor = !wolf.getBodyArmorItem().getEnchantments().isEmpty();
        if (armor) {
            armorTick(wolf, level);
        }
        Runestone type = Runestone.getType(wolf);
        RunestoneEffects.onTick(wolf, level, type);

        LivingEntity owner = wolf.getOwner();
        if (wolf.hasAttached(WolfAttachment.FRAGMENT_DATA)) {
            if (owner == null || !wolf.isTame()) WitheringEnchantment.unloadFragmentedWolf(level, wolf);

            wolf.unRide();
            wolf.dropLeash();

            int lifespan = WolfFragmentData.getLifespan(wolf);
            if (lifespan > 0) {
                WolfFragmentData.decrementLifespan(wolf);

            } else {

                if (owner != null) {
                    boolean fallback = wolf.distanceTo(owner) > 3 && wolf.getTarget() == null;
                    if (fallback) {
                        wolf.getNavigation().moveTo(owner.getX(), owner.getY(), owner.getZ(), 1, 1.33);
                    } else {
                        WitheringEnchantment.unloadFragmentedWolf(level, wolf);
                    }
                } else WitheringEnchantment.unloadFragmentedWolf(level, wolf);
            }
        }
    }
    private static void armorTick(Wolf wolf, ServerLevel level) {
        LivingEntity player = wolf.getOwner();

        var enchantment = WolfEnchantmentRecord.of(wolf);

        boolean ACTIVE_BENEDICTION = enchantment.hasBenediction();
        int ACTIVE_IGNITION = enchantment.getIgnition();
        int ACTIVE_MIGHT = enchantment.getMight();
        int ACTIVE_FIRE_PROTECTION = enchantment.getFireProtection();

        List<Wolf> babyWolves = level.getEntitiesOfClass(
                Wolf.class,
                scanArea(wolf, 12),
                test -> WolfAttachment.isFamilyRelated(wolf, test) && test.isBaby()
        );
        if (enchantment.hasArcticWinds()) {
            EnchantmentManager.tick(new ArcticWindsEnchantment(level, wolf, null, true));
        } else {
            ArcticWindsEnchantment.removeResidualStacks(wolf);
        }

        if (ACTIVE_BENEDICTION && ACTIVE_IGNITION > 0 && ACTIVE_FIRE_PROTECTION >= 3 && isInBiome(wolf, BiomeTags.IS_NETHER)) {
            addHiddenEffect(wolf, MobEffects.FIRE_RESISTANCE, 3, 8);
            if (player != null && isInBiome(player, BiomeTags.IS_NETHER) && wolf.distanceTo(player) < 24) addHiddenEffect(player, MobEffects.FIRE_RESISTANCE, 3, 8);

            // CASE 2
            buffForBabyWolves(wolf, babyWolves, enchantment, 2);
        }
        if (ACTIVE_MIGHT > 0 && wolf.getTarget() != null) {
            if (!wolf.hasEffect(VWEffects.BLOODLUST)) {
                addEffect(wolf, MobEffects.SPEED, 1, Math.min(ACTIVE_MIGHT - 1, 3));
            }
            addEffect(wolf, VWEffects.AMPLIFIED_MIGHT, ACTIVE_MIGHT * 3, ACTIVE_MIGHT - 1);

            // CASE 1
            buffForBabyWolves(wolf, babyWolves, enchantment, 1);
        }
        if (!enchantment.hasIgnition() && ACTIVE_MIGHT >= 3) {
            if (wolf.isOnFire() && !wolf.isInLava()) {
                wolf.extinguishFire();
            }
        }
    }

    public static void applyFinalDamage(Wolf wolf, Entity victim, ResourceKey<DamageType> type, float damage, boolean fromEnchantment) {
        if (damage <= 0 || victim == null) return;
        if (!(wolf.level() instanceof ServerLevel level)) return;
        boolean hasRunestone = Runestone.hasTether(wolf);
        DamageSource source;
        if (hasRunestone) {
            source = level.damageSources().source(VWDamageTypes.TETHER_PROXY, wolf, wolf);
        } else source = level.damageSources().source(type, wolf, wolf);

        Optional<ResourceKey<DamageType>> sourceType = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getResourceKey(source.type());
        float finalDamage = fromEnchantment ? damage : Mth.ceil(wolf.getAttributeValue(Attributes.ATTACK_DAMAGE));
        if (sourceType.isPresent()) {
            DamageApplier.queue(victim, sourceType.get(), finalDamage, wolf.getUUID());
        }
    }
    public static void buffForBabyWolves(Wolf parent, List<Wolf> babyWolves, WolfEnchantmentRecord enchants, int stat) {
        if (babyWolves.isEmpty()) return;
        for (Wolf wolf : babyWolves) {
            switch (stat) {
                //ARMOR TICK
                case 1 -> {
                    addEffect(wolf, VWEffects.AMPLIFIED_MIGHT, enchants.getMight() * 3, 0);
                    addEffect(wolf, MobEffects.ABSORPTION, enchants.getMight() + 4, 0);
                }
                case 2 -> {
                    if (isInBiome(wolf, BiomeTags.IS_NETHER) && wolf.distanceTo(parent) < 24) {
                        addHiddenEffect(wolf, MobEffects.FIRE_RESISTANCE, 3, 8);
                    }
                }

                // ON-ATTACK
                case 3 -> {
                    float heal = enchants.getGnawing() == 1 ? wolf.getMaxHealth() * 0.15f : wolf.getMaxHealth() * 0.30f;
                    wolf.heal(heal);
                }
                case 4 -> {
                    Holder<MobEffect> effect;
                    int amp;
                    if (enchants.getBlastProtection() > 0 || enchants.getProtection() > 0) {
                        amp = enchants.getBlastProtection() > 0 ? 2 : 0;
                        effect = MobEffects.RESISTANCE;
                    } else {
                        amp = 1;
                        effect = MobEffects.FIRE_RESISTANCE;
                    }
                    addEffect(wolf, effect, enchants.getMight() * 3, amp);
                }
                default -> {
                }
            }
        }
    }


}
