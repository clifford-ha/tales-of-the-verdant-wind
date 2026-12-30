package cliffordha.totvw.enchantment;

import cliffordha.totvw.attachment.VWAttachment;
import cliffordha.totvw.entity.wolf.WolfEnchantmentRecord;
import cliffordha.totvw.util.TextPopup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.Level;

import static cliffordha.totvw.util.StateGetter.isDimension;

public class LiftingEnchantment extends EnchantmentEffect implements EnchantmentManager {
    public LiftingEnchantment(ServerLevel level, Wolf wolf, LivingEntity target, boolean exclusive) {
        super(level, wolf, target, exclusive);
        record = WolfEnchantmentRecord.of(wolf);
        enchantmentLevel = record.getLifting();
    }

    @Override
    public void tick() {

    }

    @Override
    public String getRunner() {
        return "Lifting";
    }

    @Override
    public void postAttack() {
        if (target.hasEffect(MobEffects.LEVITATION)) {
            double str = level.getRandom().nextDouble();
            target.knockback(str, enchantmentLevel, str, level.damageSources().flyIntoWall(), enchantmentLevel);
        } else {
            boolean strong = target.getY() > 196 || isDimension(target, Level.END);
            int amp = strong ? enchantmentLevel * 10 : enchantmentLevel * 4;
            target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, strong ? 15 : 10, amp, true, false, false));
            target.setAttached(VWAttachment.LIFT_DURATION, strong ? 40 : 30);
            for (int i = 0; i < enchantmentLevel; i++) {
                TextPopup.show(wolf, target, "^", 3.0f);
            }
        }
    }
}
