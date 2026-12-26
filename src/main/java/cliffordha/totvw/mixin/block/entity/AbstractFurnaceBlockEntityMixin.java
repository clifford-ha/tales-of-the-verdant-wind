package cliffordha.totvw.mixin.block.entity;

import cliffordha.totvw.registry.VWBlocks;
import cliffordha.totvw.registry.VWItems;
import cliffordha.totvw.util.EffectManager;
import cliffordha.totvw.util.SoundPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(AbstractFurnaceBlockEntity.class)
public class AbstractFurnaceBlockEntityMixin {
    @Unique
    private static final DustParticleOptions SEDIMENT_DUST = new DustParticleOptions(0x74BFB6, 1.0f);

    @Inject(method = "serverTick", at = @At("HEAD"))
    private static void onTick(ServerLevel level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity entity, CallbackInfo ci) {
        if (level.getGameTime() % 40 == 0) {
            if (level.getRandom().nextDouble() < 0.15) {
                evaporateNearbyVerixiumFluid(level, pos);
            }
            ItemStack fuel = entity.getItem(1);
            ItemStack ingredient = entity.getItem(0);
            boolean hasIngredient = !ingredient.isEmpty();
            boolean hasFuel = !fuel.isEmpty();
            RandomSource random = level.getRandom();
            if (entity.litTimeRemaining > 0 || hasFuel && hasIngredient && ingredient.is(VWItems.VERIXIUM_FLUID_BUCKET)) {
                List<LivingEntity> entities = level.getEntitiesOfClass(
                        LivingEntity.class,
                        new AABB(pos).inflate(random.nextIntBetweenInclusive(6, 12)),
                        test -> !(test instanceof Monster)
                );
                for (LivingEntity mob : entities) {
                    if (random.nextFloat() < 0.7f) mob.heal(1f);
                    EffectManager.sendParticles(SEDIMENT_DUST, level, mob.blockPosition(), 12, 1);
                }
            }
        }
    }

    @Unique
    private static void evaporateNearbyVerixiumFluid(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (level.getRandom().nextDouble() < 0.7) continue;
            BlockPos relativePos = pos.relative(direction);
            if (level.getBlockState(relativePos).is(VWBlocks.VERIXIUM_FLUID)) {
                level.destroyBlock(relativePos, false);
                SoundPlayer.playSound(SoundEvents.LAVA_EXTINGUISH, level, SoundSource.BLOCKS, pos);
                EffectManager.sendParticles(SEDIMENT_DUST, level, relativePos, 12, 1);
            }
        }
    }
}
