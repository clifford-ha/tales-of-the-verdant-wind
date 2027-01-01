package cliffordha.totvw.enchantment;

import cliffordha.totvw.datagen.VWAdvancements;
import cliffordha.totvw.datagen.VWDamageTypes;
import cliffordha.totvw.entity.wolf.WolfEffects;
import cliffordha.totvw.entity.wolf.WolfEnchantmentRecord;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.attachment.Runestone;
import cliffordha.totvw.attachment.VWAttachment;
import cliffordha.totvw.util.AdvancementManager;
import cliffordha.totvw.util.EffectManager;
import cliffordha.totvw.util.SoundPlayer;
import cliffordha.totvw.util.TextPopup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import static cliffordha.totvw.util.StateGetter.isDimension;

public class IgnitionEnchantment extends EnchantmentEffect implements EnchantmentManager {
    public IgnitionEnchantment(ServerLevel level, Wolf wolf, LivingEntity target, boolean exclusive) {
        super(level, wolf, target, exclusive);
        record = WolfEnchantmentRecord.of(wolf);
        enchantmentLevel = record.getIgnition();
    }

    @Override
    public void tick() {
        
    }

    @Override
    public String getRunner() {
        return  "Ignition";
    }

    @Override
    public void postAttack() {
        ArcticWindsEnchantment arcticEnchantment = new ArcticWindsEnchantment(level, wolf, target, exclusive);
        int burnTime = enchantmentLevel * 3;

        boolean inNether = isDimension(wolf, Level.NETHER);
        int heatMultiplier = inNether || level.getBiome(wolf.blockPosition()).value().getBaseTemperature() > 1.8f ? 2 : 1;

        int bonus = Runestone.hasHavoc(wolf) ? 3 : 0;
        int computedTime = (burnTime * heatMultiplier) + bonus;

        if (enchantmentLevel >= 3) {
            EffectManager.removeEffect(target, MobEffects.FIRE_RESISTANCE);
        }

        int scorchingPoint = target.getAttachedOrElse(VWAttachment.SCORCHING_HEAT, 0);
        float scorchingDamage = 2;

        int arcticAffliction = ArcticWindsEnchantment.afflictionStack(target);
        if (scorchingPoint > 6 && level.getRandom().nextFloat() < arcticAffliction * 0.035) {
            arcticEnchantment.applyThermalBurn(computedTime);
            return;
        }

        if (target.fireImmune()) {
            scorchingDamage += (scorchingPoint + 1) * 2;

        } else {
            scorchingDamage += enchantmentLevel;
            if (level.isRainingAt(wolf.blockPosition()) && scorchingPoint >= 6) {
                arcticEnchantment.applyThermalBurn(scorchingDamage);
                target.setAttached(VWAttachment.SCORCHING_HEAT, scorchingPoint - (enchantmentLevel - 1));
                return;
            }

            target.igniteForSeconds(computedTime + scorchingPoint);

        }
        if (scorchingPoint >= 9) {
            scorchingDamage += enchantmentLevel * computedTime;

            EffectManager.sendParticles(ParticleTypes.LAVA, level, target.blockPosition(), enchantmentLevel, 0.5);
            if (exclusive) SoundPlayer.playSound(SoundEvents.FIRE_EXTINGUISH, target, SoundSource.HOSTILE);

            target.removeAttached(VWAttachment.SCORCHING_HEAT);

        } else {
            target.setAttached(VWAttachment.SCORCHING_HEAT, Math.min(scorchingPoint + enchantmentLevel, 9));
        }

        if (scorchingDamage > 4) {
            if (scorchingDamage > 30) {
                TextPopup.showBold(wolf, target, "Scorched! " + Mth.floor(scorchingDamage), VWColors.IGNITION, 1.3f + level.getRandom().nextFloat());
            } else {
                TextPopup.show(wolf, target, "Scorched! " + Mth.floor(scorchingDamage), VWColors.IGNITION);
            }
            EffectManager.sendParticles(ParticleTypes.LAVA, level, target.blockPosition(), enchantmentLevel, 0.5);
        }
        WolfEffects.applyFinalDamage(wolf, target, VWDamageTypes.SCORCHING_HEAT, scorchingDamage, true);

        if (!(wolf.getOwner() instanceof Player player)) return;
        if (inNether && scorchingDamage >= 30) {
            AdvancementManager.award(player, VWAdvancements.CHARRED_TO_THE_MAX);
        }
    }
}
