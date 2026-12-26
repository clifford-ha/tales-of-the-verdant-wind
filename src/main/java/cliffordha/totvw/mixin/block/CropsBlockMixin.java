package cliffordha.totvw.mixin.block;

import cliffordha.totvw.item.custom.EfflorescenceRunestonePlate;
import cliffordha.totvw.attachment.Runestone;
import cliffordha.totvw.attachment.VWAttachment;
import cliffordha.totvw.util.EffectManager;
import cliffordha.totvw.util.StateGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(CropBlock.class)
public abstract class CropsBlockMixin {
    @Unique
    private static boolean alwaysTick = false;

    @Inject(method = "randomTick", at = @At("TAIL"))
    private void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        AABB scan = new AABB(pos).inflate(16);
        List<Wolf> wolves = level.getEntitiesOfClass(
                Wolf.class,
                scan,
                Runestone::hasEfflorescence
        ).stream().limit(1).toList();

        List<Player> players = level.getEntities(
                EntityTypes.PLAYER,
                scan,
                test -> test.getAttachedOrElse(VWAttachment.VERDANT_BLOOM_STACK, 0) > 0
        ).stream().limit(1).toList();

        boolean wolfIsPresent = !wolves.isEmpty();
        boolean playerIsPresent = !players.isEmpty();

        LivingEntity entity;

        if (wolfIsPresent) {
            entity = wolves.getFirst();
            checkTick(entity, level, pos, random);

        } else if (playerIsPresent) {
            entity = players.getFirst();
            checkTick(entity, level, pos, random);

        } else {
            alwaysTick = false;
        }
    }

    @Unique
    private void checkTick(LivingEntity entity, ServerLevel level, BlockPos pos, RandomSource random) {
        for (Direction direction : Direction.values()) {
            CropBlock block = getCropBlock(pos.relative(direction), level);
            if (random.nextBoolean()) continue;
            applyBonemeal(block, level, pos.relative(direction));
        }

        if (entity instanceof Player player) {
            int stack = player.getAttachedOrElse(VWAttachment.VERDANT_BLOOM_STACK, 0);
            if (stack > 0) {
                player.setAttached(VWAttachment.VERDANT_BLOOM_STACK, Math.max(0, stack - 1));
            } else {
                player.removeAttached(VWAttachment.VERDANT_BLOOM_STACK);
            }
        }

        alwaysTick = true;
        particle(level, pos);
    }

    @Unique
    private static CropBlock getCropBlock(BlockPos pos, ServerLevel level) {
        return level.getBlockState(pos).getBlock() instanceof CropBlock ? (CropBlock) level.getBlockState(pos).getBlock() : null;
    }
    @Unique
    private static void applyBonemeal(CropBlock block, ServerLevel level, BlockPos pos) {
        if (block == null) return;
        block.growCrops(level, pos, level.getBlockState(pos));
        particle(level, pos);
    }
    @Unique
    private static void particle(ServerLevel level, BlockPos pos) {
        EffectManager.sendParticles(ParticleTypes.GLOW, level, pos, 12, 0.6);
    }

    // other FlourishingFlora-related growth accelerators
    @Inject(method = "isRandomlyTicking", at = @At("TAIL"), cancellable = true)
    private void growthSpeed(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        CropBlock crop = (CropBlock) (Object) this;
        if (alwaysTick && crop.getAge(state) < crop.getMaxAge()) {
            cir.setReturnValue(true);
        }
    }
    @Inject(method = "hasSufficientLight", at = @At("TAIL"), cancellable = true)
    private static void bypassLightRequirements(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (alwaysTick) {
            cir.setReturnValue(true);
        }
    }
    @Inject(method = "entityInside", at = @At("HEAD"))
    private void wolfNear(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise, CallbackInfo ci) {
        if (!(entity.level() instanceof ServerLevel serverLevel)) return;

        CropBlock crop = (CropBlock) (Object) this;

        boolean shouldGrowByWolf = crop.getAge(state) < crop.getMaxAge()
                && entity instanceof Wolf wolf
                && Runestone.hasEfflorescence(wolf);

        boolean shouldGrowByPlayer = crop.getAge(state) < crop.getMaxAge()
                && entity instanceof Player player
                && player.getAttachedOrElse(VWAttachment.VERDANT_BLOOM_STACK, 0) > 0
                && player.getInventory().contains(new ItemStack(Items.BONE_MEAL));

        if (shouldGrowByWolf || shouldGrowByPlayer) {
            crop.growCrops(serverLevel, pos, state);
            particle(serverLevel, pos);

            if (serverLevel.getRandom().nextFloat() < 0.2f && entity instanceof Player player) {
                int currentStack = player.getAttachedOrElse(VWAttachment.VERDANT_BLOOM_STACK, 0);
                player.setAttached(VWAttachment.VERDANT_BLOOM_STACK, Math.max(0, currentStack - 1));

                if (player.isCreative()) return;
                ItemStack stack = EfflorescenceRunestonePlate.getBonemeal(player);
                boolean amount = StateGetter.isInBiome(player, BiomeTags.HAS_DESERT_PYRAMID);
                if (stack != null) {
                    stack.shrink(amount ? 2 : 1);
                }
            }
        }
    }
}
