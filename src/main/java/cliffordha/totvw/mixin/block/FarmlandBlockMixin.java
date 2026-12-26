package cliffordha.totvw.mixin.block;

import cliffordha.totvw.registry.VWItems;
import cliffordha.totvw.attachment.Runestone;
import cliffordha.totvw.attachment.VWAttachment;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FarmlandBlock.class)
public class FarmlandBlockMixin {

    @Inject(method = "turnToBaseBlock", at = @At("HEAD"), cancellable = true)
    private void onEntityStep(Entity sourceEntity, BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
        if (!(level instanceof ServerLevel)) return;
        boolean isWolf = sourceEntity instanceof Wolf wolf && Runestone.hasEfflorescence(wolf);
        boolean isPlayer = sourceEntity instanceof Player player && (
                player.getAttachedOrElse(VWAttachment.VERDANT_BLOOM_STACK, 0) > 0
                || player.getInventory().contains(VWItems.EFFLORESCENCE_RUNESTONE_PLATE.getDefaultInstance()));

        if (isWolf || isPlayer) {
            ci.cancel();
        }
    }
}
