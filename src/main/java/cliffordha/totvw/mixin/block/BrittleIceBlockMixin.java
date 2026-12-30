package cliffordha.totvw.mixin.block;

import cliffordha.totvw.enchantment.ArcticWindsEnchantment;
import cliffordha.totvw.registry.VWEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.block.BrittleIceBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BrittleIceBlock.class)
public class BrittleIceBlockMixin {

    @Inject(method = "shouldEntityIncreaseCracking", at = @At("HEAD"), cancellable = true)
    private void entityOnTop(Entity entity, BlockPos pos, ServerLevel level, CallbackInfoReturnable<Boolean> cir) {
        boolean isWolfWithArcticWinds = entity instanceof Wolf wolf
                && VWEnchantments.getArcticWinds(wolf) > 0;
        boolean entityHasArcticDebuff = entity instanceof LivingEntity livingEntity
                && (ArcticWindsEnchantment.afflictionStack(livingEntity) > 0 || ArcticWindsEnchantment.frostBoundStack(livingEntity) > 0);
        cir.setReturnValue(!(entityHasArcticDebuff || isWolfWithArcticWinds));
    }
}
