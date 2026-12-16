package cliffordha.totvw.mixin.entity;

import cliffordha.totvw.registry.attachments.entity.WolfAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.wolf.Wolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IronGolem.class)
public class IronGolemEntityMixin {

    @Inject(method = "canAttack", at = @At("HEAD"), cancellable = true)
    private void onTick(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        if (target instanceof Wolf wolf && wolf.getAttachedOrElse(WolfAttachment.TRY_SAVE_POINTS, 0) > 0) {
            cir.setReturnValue(false);
        }
    }
}
