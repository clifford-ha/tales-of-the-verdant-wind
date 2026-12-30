package cliffordha.totvw.enchantment;

import cliffordha.totvw.entity.wolf.WolfEnchantmentRecord;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;

public abstract class EnchantmentEffect {
    final ServerLevel level;
    final Wolf wolf;
    final LivingEntity target;
    WolfEnchantmentRecord record;
    int enchantmentLevel;
    final boolean exclusive;

    public EnchantmentEffect(ServerLevel level, Wolf wolf, LivingEntity target, boolean exclusive) {
        this.level = level;
        this.wolf = wolf;
        this.target = target;
        this.exclusive = exclusive;
    }
}
