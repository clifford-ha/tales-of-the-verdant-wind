package cliffordha.totvw.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

public class EffectManager {
    public static void addEffect(LivingEntity entity, Holder<MobEffect> effect, int sec, int amp) {
        entity.addEffect(new MobEffectInstance(effect, sec > 0 ? TimeManager.tickSeconds(sec) : sec, amp));
    }
    public static void restartEffect(LivingEntity entity, Holder<MobEffect> effect, int sec, int amp) {
        entity.removeEffect(effect);
        addEffect(entity, effect, sec, amp);
    }
    public static void replaceEffect(LivingEntity entity, Holder<MobEffect> effect, Holder<MobEffect> replace) {
        MobEffectInstance existing = entity.getEffect(effect);
        if (existing != null) {
            int currentAmp = existing.getAmplifier();
            int currentSec = Mth.ceil(existing.getDuration() / 20.0f);
            addEffect(entity, replace, currentSec, currentAmp);
            entity.removeEffect(effect);
        }
    }
    public static void rewriteEffect(LivingEntity entity, Holder<MobEffect> effect, int sec) {
        MobEffectInstance existing = entity.getEffect(effect);
        if (existing != null) {
            int remaining = Mth.ceil(existing.getDuration() / 20.0f);
            if (remaining <= sec) {
                entity.removeEffect(effect);
            } else {
                entity.removeEffect(effect);
                addEffect(entity, effect, sec, 0);
            }
        }
    }
    public static void addOrStackEffect(LivingEntity entity, Holder<MobEffect> effect, int sec, int maxSec, int amp, boolean durationOnly) {
        addOrStackEffect(entity, effect, sec, maxSec, amp, durationOnly ? amp : 4, durationOnly);
    }
    public static void addOrStackEffect(LivingEntity entity, Holder<MobEffect> effect, int sec, int maxSec, int amp, int maxAmp, boolean durationOnly) {
        MobEffectInstance existing = entity.getEffect(effect);
        if (existing != null) {
            int currentAmp = existing.getAmplifier();
            int currentSec = Mth.ceil(existing.getDuration() / 20.0f);
            int durationStack;
            if (durationOnly) {
                durationStack = Math.min(currentSec + sec, maxSec);
                restartEffect(entity, effect, durationStack, currentAmp);
            } else if (amp < currentAmp) {
                durationStack = Math.min(currentSec + sec, maxSec);
                restartEffect(entity, effect, durationStack, Math.min(currentAmp, maxAmp));
            } else {
                durationStack = Math.min(currentSec + Mth.ceil(sec * 0.5f), maxSec);
                restartEffect(entity, effect, durationStack, Math.min(currentAmp + 1, maxAmp));
            }
        } else {
            addEffect(entity, effect, sec, amp);
        }
    }
    public static void addOrStackEffect(LivingEntity entity, Holder<MobEffect> effect, int sec, int amp) {
        addOrStackEffect(entity, effect, sec, 60 * 5, amp, 4, false);
    }
    public static void addOrStackEffect(LivingEntity entity, Holder<MobEffect> effect, int sec, int amp, boolean durationOnly) {
        addOrStackEffect(entity, effect, sec, 60 * 5, amp, durationOnly ? amp : 4, durationOnly);
    }
    public static void addHiddenEffect(LivingEntity entity, Holder<MobEffect> effect, int sec, int amp) {
        if (entity.hasEffect(effect)) return;
        entity.addEffect(new MobEffectInstance(effect, TimeManager.tickSeconds(sec), amp, false, false));
    }
    public static boolean removeEffect(LivingEntity entity, Holder<MobEffect> effect) {
        if (entity.hasEffect(effect)) {
            entity.removeEffect(effect);
            return true;
        }
        return false;
    }

    public static void sendParticles(ParticleOptions type, Level accessor, BlockPos pos, int count, double deviation) {
        sendParticles(type, accessor, pos, count, deviation, 0, true);
    }
    public static void sendParticles(ParticleOptions type, Level level, BlockPos pos, int count) {
        sendParticles(type, level, pos, count, 0, 0, true);
    }
    public static void sendParticles(ParticleOptions type, Level accessor, BlockPos pos, int count, double deviation, double yDist, boolean random) {
        for (int i = 0; i < count; i++) {
            double xd =  deviation + (random ? accessor.getRandom().nextDouble() * deviation * 2 - deviation : 0);
            double yd = deviation + (random ? accessor.getRandom().nextDouble() * deviation * 2 - deviation : 0) + yDist;
            double zd = deviation + (random ? accessor.getRandom().nextDouble() * deviation * 2 - deviation : 0);
            double x = pos.getX() + (random ? accessor.getRandom().nextDouble() : 0);
            double y = pos.getY() + (random ? accessor.getRandom().nextDouble() : 0);
            double z = pos.getZ() + (random ? accessor.getRandom().nextDouble() : 0);
            if (accessor instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(type, x, y, z, 1, xd, yd, zd, 0);
            } else {
                accessor.addParticle(type, x, y, z, xd, yd, zd);
            }
        }
    }
    public static void sendParticles(ParticleOptions type, LevelAccessor accessor, BlockPos pos, int count, double deviation, double yDist) {
        if (!(accessor instanceof Level level)) return;
        sendParticles(type, level, pos, count, deviation, yDist, true);
    }
    public static void sendParticles(ParticleOptions type, Level level, BlockPos pos, int count, double deviation, double yDist) {
        sendParticles(type, level, pos, count, deviation, yDist, true);
    }
}
