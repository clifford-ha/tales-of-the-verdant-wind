package cliffordha.totvw.registry.attachments;

import cliffordha.totvw.registry.attachments.entity.PlayerAttachment;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.player.Player;

import static cliffordha.totvw.util.StateGetter.random;

public record WakingFog(int level, long duration, long cooldown) {
    public static final WakingFog DEFAULT = new WakingFog(0, 0, 0);
    public static final Codec<WakingFog> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.INT.fieldOf("level").forGetter(WakingFog::level),
                    Codec.LONG.fieldOf("duration").forGetter(WakingFog::duration),
                    Codec.LONG.fieldOf("cooldown").forGetter(WakingFog::cooldown)
            ).apply(instance, WakingFog::new)
    );

    public WakingFog incrementLevel() {
        return new WakingFog(Math.clamp(level + 1, 0, 3), duration, cooldown);
    }
    public WakingFog decrementLevel() {
        return new WakingFog(Math.clamp(level - 1, 0, 3), duration, cooldown);
    }
    public WakingFog decrementDuration() {
        return new WakingFog(level, Math.max(duration - 1, 0), cooldown);
    }
    public WakingFog setNewDuration() {
        return new WakingFog(level, 180 + random.nextInt(120), 0);
    }

    public WakingFog decrementNextTick() {
        return new WakingFog(0, 0, Math.max(cooldown - 1, 0));
    }
    public WakingFog setNextTick() {
        return new WakingFog(0, 0, (60 * 5) + random.nextInt(180));
    }

    public static void updateFogStrength(Player player, float amount) {
        float fogStrength = player.getAttachedOrElse(PlayerAttachment.WAKING_FOG_STRENGTH, 0f);
        player.setAttached(PlayerAttachment.WAKING_FOG_STRENGTH, Math.max((fogStrength) + amount, 0f));
    }
}
