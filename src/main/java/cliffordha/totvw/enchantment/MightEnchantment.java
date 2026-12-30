package cliffordha.totvw.enchantment;

import cliffordha.totvw.datagen.VWDamageTypes;
import cliffordha.totvw.entity.skill.SkillCD;
import cliffordha.totvw.entity.skill.SkillManager;
import cliffordha.totvw.entity.skill.WolfSkills;
import cliffordha.totvw.entity.wolf.WolfEffects;
import cliffordha.totvw.entity.wolf.WolfEnchantmentRecord;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.util.SoundPlayer;
import cliffordha.totvw.util.TextPopup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;

import static cliffordha.totvw.util.EffectManager.*;
import static cliffordha.totvw.util.EffectManager.removeEffect;
import static cliffordha.totvw.util.EffectManager.sendParticles;
import static cliffordha.totvw.util.StateGetter.cooldownFromBase;

public class MightEnchantment extends EnchantmentEffect implements EnchantmentManager{
    public MightEnchantment(ServerLevel level, Wolf wolf, LivingEntity target, boolean exclusive) {
        super(level, wolf, target, exclusive);
        record = WolfEnchantmentRecord.of(wolf);
        enchantmentLevel = record.getMight();
    }

    @Override
    public void tick() {

    }

    @Override
    public String getRunner() {
        return "Might";
    }

    @Override
    public void postAttack() {
        addOrStackEffect(wolf, MobEffects.ABSORPTION, 3, 30, 0, false);
        float bleedingDMG = 0;

        if (enchantmentLevel >= 3) {
            boolean checkHealth = target.getHealth() > 3 && target.getHealth() <= target.getMaxHealth() * 0.6f;
            if (checkHealth && !SkillManager.isOnCooldown(wolf, WolfSkills.RUPTURE)) {
                if (target.hasEffect(MobEffects.STRENGTH)) {
                    replaceEffect(target, MobEffects.STRENGTH, MobEffects.WEAKNESS);
                } else {
                    addEffect(target, MobEffects.WEAKNESS, 10, 0);
                }
                float finalDMG;
                if (wolf.getOwner() instanceof LivingEntity owner) {
                    if (wolf.distanceTo(owner) < 4) {
                        finalDMG = wolf.getHealth() * 0.2f;
                    } else {
                        finalDMG = wolf.getHealth() * 0.35f;
                    }
                } else {
                    finalDMG = wolf.getMaxHealth() * 1.8f;
                }
                float decreaseTime = record.hasBenediction() ? 0.75f: 1.0f;
                int finalCD = cooldownFromBase(level, SkillCD.BASE_RUPTURE, decreaseTime);
                bleedingDMG += finalDMG;
                sendParticles(ParticleTypes.EXPLOSION_EMITTER, level, target.blockPosition().below(), 1, 0);
                if (exclusive) SoundPlayer.playSound(SoundEvents.PLAYER_ATTACK_CRIT, target, SoundSource.PLAYERS);

                TextPopup.showBold(wolf, target, "RUPTURED! " + Mth.floor(finalDMG), VWColors.MIGHT, 1.7f + level.getRandom().nextFloat());

                SkillManager.startCooldown(wolf, WolfSkills.RUPTURE, finalCD);
            }
        }
        if (enchantmentLevel >= 5) {
            removeEffect(target, MobEffects.RESISTANCE);
            bleedingDMG += wolf.getMaxHealth() * 0.10f;
        }
        WolfEffects.applyFinalDamage(wolf, target, VWDamageTypes.BLEEDING, bleedingDMG, true);
    }
}
