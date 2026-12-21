package cliffordha.totvw.util;

import cliffordha.totvw.config.VWConfig;
import cliffordha.totvw.registry.VWSounds;
import cliffordha.totvw.registry.attachments.PlayerPrefs;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

import static cliffordha.totvw.util.StateGetter.random;

public class SoundPlayer {
    public static void playNotification(Player player) {
        if (!player.getAttachedOrElse(PlayerPrefs.ENABLE_NOTIFIERS, VWConfig.get().SYNCED_ENABLE_NOTIFIERS)) return;
        player.level().playSound(null, player.blockPosition(), VWSounds.NOTIFY, SoundSource.PLAYERS);
    }
    public static void playStaticSound(LevelAccessor accessor, BlockPos pos, SoundEvent sound, SoundSource source, boolean local) {
        if (local) {
            if (!(accessor instanceof Level level && level.isClientSide())) return;
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), sound, source, 1.0f, 1.0f, false);
        } else {
            if (!(accessor instanceof ServerLevel level)) return;
            level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), sound, source, 1.0f, 1.0f);
        }
    }
    public static void playStaticSound(LivingEntity entity, SoundEvent sound, SoundSource source, boolean local) {
        if (local) {
            if (!(entity.level() instanceof Level level && level.isClientSide())) return;
            level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), sound, source, 1.0f, 1.0f, false);
        } else {
            if (!(entity.level() instanceof ServerLevel level)) return;
            BlockPos pos = entity.blockPosition();
            level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), sound, source, 1.0f, 1.0f);
        }
    }
    public static void playSound(LivingEntity entity, SoundEvent sound, SoundSource source, boolean local) {
        playSound(entity, sound, source, 0.3f + random.nextFloat(), 0.5f + random.nextFloat(), local);
    }
    public static void playSound(LivingEntity entity, SoundEvent sound, SoundSource source, float volume, float pitch, boolean local) {
        if (local) {
            if (!(entity.level() instanceof Level level && level.isClientSide())) return;
            level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), sound, source, volume, pitch, false);
        } else {
            if (!(entity.level() instanceof ServerLevel level)) return;
            BlockPos pos = entity.blockPosition();
            level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), sound, source, volume, pitch);
        }
    }
}
