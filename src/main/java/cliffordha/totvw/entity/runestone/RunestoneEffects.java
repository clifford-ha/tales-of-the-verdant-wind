package cliffordha.totvw.entity.runestone;

import cliffordha.totvw.attachment.*;
import cliffordha.totvw.effect.HavocEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.wolf.Wolf;

import static cliffordha.totvw.util.EffectManager.sendParticles;

public class RunestoneEffects {
    public static void onTick(Wolf wolf, ServerLevel level, Runestone type) {
        tickParticle(level, wolf.blockPosition(), type);

        switch (type) {
            case HAVOC -> HavocManager.havocTick(wolf, level);
            case EFFLORESCENCE -> EfflorescenceManager.efflorescenceTick(wolf, level);
            default -> {}
        }
    }
    private static void tickParticle(ServerLevel level, BlockPos pos, Runestone type) {
        if (type == Runestone.EMPTY) return;
        ParticleOptions t = null;
        int n = 0;
        switch (type) {
            case TETHER -> {
                t = ParticleTypes.ENCHANT;
                n = 4;
            }
            case HAVOC -> {
                t = HavocEffect.HAVOC_PARTICLE;
                n = 6;
            }
            case EFFLORESCENCE -> {
                t = ParticleTypes.GLOW;
                n = 2;
            }
            default -> {}
        }
        if (t != null) {
            sendParticles(t, level, pos, n, 0.5);
        }
    }
}
