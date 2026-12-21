package cliffordha.totvw.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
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

    public static void sendParticles(ParticleOptions type, LevelAccessor level, BlockPos pos, int count, double deviation) {
        for (int i = 0; i < count; i++) {
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(type, pos.getX(), pos.getY(), pos.getZ(), 1, deviation, deviation, deviation, 0);
            } else {
                level.addParticle(type, pos.getX(), pos.getY(), pos.getZ(), deviation, deviation, deviation);
            }
        }
    }
    public static void sendParticles(ParticleOptions type, ServerLevel level, BlockPos pos, int count) {
        for (int i = 0; i < count; i++) {
            level.sendParticles(type, pos.getX(), pos.getY(), pos.getZ(), 1, 0, 0, 0, 0);
        }
    }
    public static void sendParticles(ParticleOptions type, ServerLevel level, BlockPos pos, int count, double deviation, float yDist) {
        for (int i = 0; i < count; i++) {
            level.sendParticles(type, pos.getX(), pos.getY(), pos.getZ(), 1, deviation, yDist, deviation, 0);
        }
    }
}
