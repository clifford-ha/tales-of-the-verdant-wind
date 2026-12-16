package cliffordha.totvw.mixin;

import cliffordha.totvw.registry.VWItems;
import cliffordha.totvw.util.ExtUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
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
public class AbstractFurnaceMixin {
    @Unique
    private static final DustParticleOptions SEDIMENT_DUST = new DustParticleOptions(0x74BFB6, 1.0f);

    @Inject(method = "serverTick", at = @At("HEAD"))
    private static void onTick(ServerLevel level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity entity, CallbackInfo ci) {
        if (level.getGameTime() % 40 == 0) {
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
                    //ExtUtil.sendParticles(SEDIMENT_DUST, level, mob.blockPosition(), 12, 1);
                    level.sendParticles(SEDIMENT_DUST, mob.getX(), mob.getY(), mob.getZ(), 12, 1, 1, 1, 1);
                }
            }
        }
    }
}
