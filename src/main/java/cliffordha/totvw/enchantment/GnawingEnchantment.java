package cliffordha.totvw.enchantment;

import cliffordha.totvw.attachment.entity.WolfAttachment;
import cliffordha.totvw.entity.MobEnchantmentRecord;
import cliffordha.totvw.entity.wolf.WolfEffects;
import cliffordha.totvw.entity.wolf.WolfEnchantmentRecord;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.util.NumberValidator;
import cliffordha.totvw.util.TextPopup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;

import java.util.List;

public class GnawingEnchantment extends EnchantmentEffect implements EnchantmentManager {
    public GnawingEnchantment(ServerLevel level, Wolf wolf, LivingEntity target) {
        super(level, wolf, target, true);
        record = WolfEnchantmentRecord.of(wolf);
        enchantmentLevel = record.getGnawing();
    }

    @Override
    public void tick() {

    }

    @Override
    public void postAttack() {
        float heal = enchantmentLevel == 1 ? wolf.getMaxHealth() * 0.15f : wolf.getMaxHealth() * 0.30f;
        wolf.heal(heal);

        // CASE 3
        List<Wolf> babyWolves = level.getEntitiesOfClass(Wolf.class, wolf.getBoundingBox().inflate(16), test ->
                test.isBaby() && WolfAttachment.isFamilyRelated(wolf, test));

        WolfEffects.buffForBabyWolves(wolf, babyWolves, record, 3);

        if (wolf.getOwner() instanceof LivingEntity owner && owner.getHealth() < owner.getMaxHealth()) {
            float healStrength = getHealStrength(MobEnchantmentRecord.of(owner));
            float baseCap = enchantmentLevel > 1 ? owner.getMaxHealth() * 0.4f : owner.getMaxHealth() * 0.2f;
            double computedHeal = NumberValidator.getDouble(Math.min(baseCap, healStrength));
            owner.heal((float) computedHeal);
            TextPopup.showBold(wolf, owner, "+" + computedHeal, VWColors.GNAWING, 1.4 + level.getRandom().nextDouble());
        }
    }

    @Override
    public String getRunner() {
        return  "Gnawing";
    }

    private static float getHealStrength(MobEnchantmentRecord enchants) {
        float amount;
        if (enchants.blastProtection() > 0) {
            amount = enchants.blastProtection() * 1.6f;

        } else if (enchants.fireProtection() > 0) {
            amount = enchants.fireProtection() * 1.3f;

        } else if (enchants.projectileProtection() > 0 || enchants.protection() > 0) {
            amount = enchants.projectileProtection() + enchants.protection();

        } else {
            amount = 1f;
        }

        if (enchants.hasBenediction()) amount *= 1.20f;
        return amount;
    }
}
