package cliffordha.totvw.enchantment;

import cliffordha.totvw.entity.wolf.WolfEnchantmentRecord;
import cliffordha.totvw.util.EffectManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;

public class PoisoningEnchantment extends EnchantmentEffect implements EnchantmentManager {
    public PoisoningEnchantment(ServerLevel level, Wolf wolf, LivingEntity target, boolean exclusive) {
        super(level, wolf, target, exclusive);
        record = WolfEnchantmentRecord.of(wolf);
        enchantmentLevel = record.getPoisoning();
    }

    @Override
    public void tick() {

    }

    @Override
    public String getRunner() {
        return "Poisoning";
    }

    @Override
    public void postAttack() {
        if (enchantmentLevel >= 3) {
            EffectManager.removeEffect(target, MobEffects.REGENERATION);
        }
        EffectManager.addOrStackEffect(target, MobEffects.POISON, (enchantmentLevel * 2), Math.min(enchantmentLevel - 1, 2), true);
    }
}
