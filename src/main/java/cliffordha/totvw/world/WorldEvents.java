package cliffordha.totvw.world;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.attachment.VWAttachment;
import cliffordha.totvw.attachment.WakingFog;
import cliffordha.totvw.tag.VWBiomeTags;
import cliffordha.totvw.util.MessageSender;
import cliffordha.totvw.util.StateGetter;
import cliffordha.totvw.worldgen.dimension.VWDimensions;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class WorldEvents {
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(WorldEvents::onLevelTick);
        TOTVW.sendClassRegisterLog("World Events");
    }

    private static void onLevelTick(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.players().isEmpty()) continue;
            levelTick(level);
        }
    }

    private static void levelTick(ServerLevel level) {
        if (level.getGameTime() % 20 == 0) {
            ResourceKey<Level> dimension = level.dimension();
            if (dimension.equals(Level.OVERWORLD) || dimension.equals(VWDimensions.NOLAYAN_LEVEL_KEY)) {
                fogTick(level);
            }
        }
    }

    private static RandomSource random = RandomSource.create();

    private static void fogTick(ServerLevel level) {
        WakingFog fog = level.getAttachedOrElse(VWAttachment.WAKING_FOG, WakingFog.DEFAULT);
        if (fog.level() <= 0 && fog.duration() <= 0 && fog.cooldown() <= 0) {
            if (random.nextFloat() < 0.9f) return;
            int fogLevel = level.isRaining() ? 3 : random.nextIntBetweenInclusive(1, 3);
            int initialTime = level.isRaining() ? 240 : 180;

            level.setAttached(VWAttachment.WAKING_FOG, new WakingFog(fogLevel, initialTime + random.nextInt(180), 0));

            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof Player player && StateGetter.isInBiome(player, VWBiomeTags.AFFECTED_BY_THE_WAKING_FOG))) continue;
                MessageSender.sendToChat(player, VWColors.ARCTIC_WINDS, false,
                        "[Level " + level.getAttachedOrElse(VWAttachment.WAKING_FOG, WakingFog.DEFAULT).level() + "] The Waking Fog is approaching..."
                );
            }
            return;
        }
        if (fog.cooldown() > 0) {
            level.setAttached(VWAttachment.WAKING_FOG, fog.decrementNextTick());

        } else {
            if (fog.level() > 0) {
                if (fog.duration() > 0) {
                    level.setAttached(VWAttachment.WAKING_FOG, fog.decrementDuration());
                } else {
                    level.setAttached(VWAttachment.WAKING_FOG, fog.decrementLevel().setNewDuration());
                }
            } else {
                if (random.nextFloat() < 0.9f) return;
                level.setAttached(VWAttachment.WAKING_FOG, fog.setNextTick());
            }
        }
    }
}
