package cliffordha.totvw.entity.runestone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.chunk.LevelChunk;

import static cliffordha.totvw.util.EffectManager.sendParticles;

public class EfflorescenceManager {
    public static void efflorescenceTick(Wolf wolf, ServerLevel level) {
        LevelChunk chunk = wolf.level().getChunkAt(wolf.blockPosition());
        if (chunk.isEmpty()) return;

        if (level.getRandom().nextBoolean()) return;
        efflorescenceCropTick(level, wolf.blockPosition(), 0);
    }
    private static void efflorescenceCropTick(ServerLevel level, BlockPos pos, int step) {
        for (Direction direction : Direction.values()) {
            if (level.getRandom().nextBoolean()) continue;
            pos = pos.relative(direction);

            if (level.getBlockState(pos).getBlock() instanceof CropBlock block) {
                block.growCrops(level, pos, level.getBlockState(pos));
                sendParticles(ParticleTypes.GLOW, level, pos, 12, 0.6);
            }
            if (step < 3) efflorescenceCropTick(level, pos, step + 1);
        }
    }
}
