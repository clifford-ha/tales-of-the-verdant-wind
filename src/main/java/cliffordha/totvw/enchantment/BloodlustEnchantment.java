package cliffordha.totvw.enchantment;

import cliffordha.totvw.entity.skill.SkillCD;
import cliffordha.totvw.entity.skill.SkillDefinition;
import cliffordha.totvw.entity.skill.SkillManager;
import cliffordha.totvw.entity.skill.WolfSkills;
import cliffordha.totvw.entity.wolf.WolfEnchantmentRecord;
import cliffordha.totvw.registry.VWEffects;
import cliffordha.totvw.registry.VWSounds;
import cliffordha.totvw.util.SoundPlayer;
import cliffordha.totvw.util.TextPopup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;

import static cliffordha.totvw.util.EffectManager.*;
import static cliffordha.totvw.util.StateGetter.cooldownFromBase;

public class BloodlustEnchantment extends EnchantmentEffect implements EnchantmentManager {
    public BloodlustEnchantment(ServerLevel level, Wolf wolf, LivingEntity target) {
        super(level, wolf, target, true);
        record = WolfEnchantmentRecord.of(wolf);
        enchantmentLevel = record.getBloodlust();
    }

    @Override
    public void tick() {

    }

    @Override
    public void postAttack() {
        if (!wolf.hasEffect(VWEffects.BLOODLUST)) {
            addEffect(wolf, VWEffects.BLOODLUST, 6, enchantmentLevel - 1);

        } else {
            if (enchantmentLevel >= 3) {
                replaceEffect(target, MobEffects.SPEED, MobEffects.SLOWNESS);
            }

            SkillDefinition skill = WolfSkills.PARALYZER;
            boolean checkVictim = target.is(EntityTypes.PLAYER) || target.getMaxHealth() > 20.0;
            boolean isNotParalyzed = !target.hasEffect(VWEffects.PARALYZE) && ArcticWindsEnchantment.frostBoundStack(target) <= 0;
            if (checkVictim && !SkillManager.isOnCooldown(wolf, skill) && isNotParalyzed) {
                int paralyzeTime = 3 + (enchantmentLevel * 3);
                addHiddenEffect(target, VWEffects.PARALYZE, paralyzeTime, 0);

                TextPopup.showBold(wolf, target, "PARALYZED!", 1.7f + level.getRandom().nextFloat());
                SkillManager.startCooldown(wolf, skill, cooldownFromBase(level, SkillCD.BASE_PARALYZE));

                SoundPlayer.playSound(VWSounds.WOLF_SKILL_PARALYZE, target, SoundSource.HOSTILE);
            }
        }
    }

    @Override
    public String getRunner() {
        return "Bloodlust";
    }
}
