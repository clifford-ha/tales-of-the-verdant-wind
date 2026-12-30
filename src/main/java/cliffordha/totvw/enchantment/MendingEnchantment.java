package cliffordha.totvw.enchantment;

import cliffordha.totvw.entity.wolf.WolfEnchantmentRecord;
import cliffordha.totvw.util.SoundPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import static cliffordha.totvw.util.EffectManager.sendParticles;

public class MendingEnchantment extends EnchantmentEffect implements EnchantmentManager {
    public MendingEnchantment(ServerLevel level, Wolf wolf, LivingEntity target) {
        super(level, wolf, target, true);
        record = WolfEnchantmentRecord.of(wolf);
        enchantmentLevel = record.getMending();
    }

    @Override
    public void tick() {

    }

    @Override
    public String getRunner() {
        return  "Mending";
    }

    @Override
    public void postAttack() {
        float conversion = record.hasBenediction() ? 0.25f : 0.1f;
        int dmg = Mth.ceil(wolf.getAttributeValue(Attributes.ATTACK_DAMAGE) * conversion) + 2;
        ItemStack itemStack = wolf.getBodyArmorItem();

        if (itemStack.isDamaged()) {
            int toRepairFromXpAmount = EnchantmentHelper.modifyDurabilityToRepairFromXp(level, itemStack, dmg);
            int repair = Math.min(toRepairFromXpAmount, itemStack.getDamageValue());
            itemStack.setDamageValue(itemStack.getDamageValue() - repair);
            if (level.getRandom().nextFloat() < 0.33f) {
                sendParticles(ParticleTypes.GLOW, level, wolf.blockPosition(), 3, 0.5);
                SoundPlayer.playSound(SoundEvents.WOLF_ARMOR_REPAIR, wolf, SoundSource.NEUTRAL);
            }
        }
    }
}
