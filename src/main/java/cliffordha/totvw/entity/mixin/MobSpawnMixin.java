package cliffordha.totvw.entity.mixin;

import cliffordha.totvw.registry.VWEffects;
import cliffordha.totvw.registry.VWIdentifiers;
import cliffordha.totvw.util.EffectManager;
import cliffordha.totvw.worldgen.dimension.VWDimensions;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Monster;

import java.util.List;

import static cliffordha.totvw.util.StateGetter.*;
public class MobSpawnMixin {
    public static void onSpawnEvent(ServerLevel level, LivingEntity entity, DifficultyInstance difficulty, EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        if (isDimension(level, VWDimensions.NOLAYAN) && !(entity instanceof Enemy)) {
            VWEffects.addModifier(
                    entity.getAttributes(),
                    VWIdentifiers.NOLAYAN_ATTRIBUTE_MODIFIERS,
                    Attributes.OXYGEN_BONUS,
                    0.8,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            VWEffects.addMultipleModifier(
                    entity.getAttributes(),
                    VWIdentifiers.NOLAYAN_ATTRIBUTE_MODIFIERS,
                    -0.6, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                    List.of(Attributes.FALL_DAMAGE_MULTIPLIER, Attributes.BURNING_TIME)
            );
        }
        if (entity instanceof Guardian guardian) {
            elderGuardianSpawnEvent(level, guardian);
        }
    }

    private static void elderGuardianSpawnEvent(ServerLevel level, Guardian entity) {
        if (isDimension(level, VWDimensions.NOLAYAN)) {
            boolean isElder = entity instanceof ElderGuardian;
            float health = entity.getMaxHealth();
            float limiter = isElder ? 150 : 75;
            if (health < limiter) {
                setAttribute(entity, Attributes.MAX_HEALTH, limiter);
                entity.setHealth(limiter);
            }
            if (isElder) {
                EffectManager.addOrStackEffect(entity, MobEffects.ABSORPTION, -1, 2);
            }
        }
    }
    private static void setAttribute(LivingEntity entity, Holder<Attribute> attribute, double value) {
        AttributeMap map = entity.getAttributes();
        if (!map.hasAttribute(attribute)) return;

        AttributeInstance attributeHolder = map.getInstance(attribute);
        if (attributeHolder == null) return;
        attributeHolder.setBaseValue(value);
        entity.getAttributes().assignBaseValues(map);
    }
}
