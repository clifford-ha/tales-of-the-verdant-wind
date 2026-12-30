package cliffordha.totvw.enchantment;

import cliffordha.totvw.entity.wolf.WolfEnchantmentRecord;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;

import static cliffordha.totvw.util.EffectManager.addOrStackEffect;

public class OozingEnchantment extends EnchantmentEffect implements EnchantmentManager {
    public OozingEnchantment(ServerLevel level, Wolf wolf, LivingEntity target) {
        super(level, wolf, target, true);
        record = WolfEnchantmentRecord.of(wolf);
        enchantmentLevel = record.getOozing();
    }

    @Override
    public void tick() {

    }

    @Override
    public String getRunner() {
        return "Oozing";
    }

    @Override
    public void postAttack() {
        int defaultTime;
        if (record.getBloodlust() > 0) {
            defaultTime = (int) ((record.getBloodlust() * 1.50) * 60);
        } else if (record.getMight() > 0) {
            defaultTime = (int) ((record.getMight() * 1.25) * 60);
        } else {
            defaultTime = 60;
        }
        addOrStackEffect(target, MobEffects.OOZING, defaultTime, 1, false);
    }
}
