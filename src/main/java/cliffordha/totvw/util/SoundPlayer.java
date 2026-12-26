package cliffordha.totvw.util;

import cliffordha.totvw.config.VWConfig;
import cliffordha.totvw.registry.VWSounds;
import cliffordha.totvw.attachment.PlayerPrefs;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SoundPlayer {
    public static void playNotif(Entity entity) {
        entity.level().playSound(entity, entity.blockPosition(), VWSounds.NOTIFY, SoundSource.PLAYERS);
        Player player = StateGetter.resolveRecipient(entity);
        if (player == null) return;
        if (!player.getAttachedOrElse(PlayerPrefs.ENABLE_NOTIFIERS, VWConfig.get().SYNCED_ENABLE_NOTIFIERS)) return;
        player.level().playSound(player, player.blockPosition(), VWSounds.NOTIFY, SoundSource.PLAYERS);
    }
    public static void playSound(SoundEvent sound, Entity entity, SoundSource source) {
        RandomSource random = entity.level().getRandom();
        BlockPos pos = entity.blockPosition();
        entity.level().playSound(null, pos.getX(), pos.getY(), pos.getZ(), sound, source, 0.5f + random.nextFloat(), 0.7f + random.nextFloat());
    }
    public static void playSound(SoundEvent sound, Level level, SoundSource source, BlockPos pos) {
        RandomSource random = level.getRandom();
        level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), sound, source, 0.5f + random.nextFloat(), 0.7f + random.nextFloat());
    }
    public static void playSound(SoundEvent sound, Level level, SoundSource source, BlockPos pos, float volume, float pitch) {
        level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), sound, source, volume, pitch);
    }
}
