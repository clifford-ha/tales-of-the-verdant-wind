package cliffordha.totvw.util;

import cliffordha.totvw.config.VWConfig;
import cliffordha.totvw.registry.attachments.PlayerPrefs;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public class MessageSender {
    private static @Nullable Player resolveRecipient(LivingEntity entity) {
        return switch (entity) {
            case Player player -> player;
            case Wolf wolf when wolf.getOwner() instanceof Player player -> player;
            case null, default -> null;
        };
    }
    private static void sendToMain(Player player, boolean overlay, String msg) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.literal(msg), overlay);
        } else {
            if (overlay) {
                player.sendOverlayMessage(Component.literal(msg));
            } else {
                player.sendSystemMessage(Component.literal(msg));
            }
        }
    }
    private static void sendToMain(Player player, int color, String msg) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.literal(msg).withColor(color), false);
        } else {
            player.sendSystemMessage(Component.literal(msg).withColor(color));
        }
    }
    private static void sendToMain(Player player, int color, boolean overlay, String msg) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.literal(msg).withColor(color), overlay);
        } else {
            if (overlay) {
                player.sendOverlayMessage(Component.literal(msg).withColor(color));
            } else {
                player.sendSystemMessage(Component.literal(msg).withColor(color));
            }
        }
    }

    public static void sendToChat(LivingEntity entity, boolean overlay, String... msg) {
        Player player = resolveRecipient(entity);
        if (player == null) return;
        if (!player.getAttachedOrElse(PlayerPrefs.ENABLE_NOTIFIERS, VWConfig.get().SYNCED_ENABLE_NOTIFIERS)) return;
        sendToMain(player, overlay, String.join("\n", msg));
    }
    public static void sendToChat(LivingEntity entity, int color, String... msg) {
        Player player = resolveRecipient(entity);
        if (player == null) return;
        if (!player.getAttachedOrElse(PlayerPrefs.ENABLE_NOTIFIERS, VWConfig.get().SYNCED_ENABLE_NOTIFIERS)) return;
        sendToMain(player, color, String.join("\n", msg));
    }
    public static void sendToChat(LivingEntity entity, int color, boolean overlay, String... msg) {
        Player player = resolveRecipient(entity);
        if (player == null) return;
        if (!player.getAttachedOrElse(PlayerPrefs.ENABLE_NOTIFIERS, VWConfig.get().SYNCED_ENABLE_NOTIFIERS)) return;
        sendToMain(player, color, overlay, String.join("\n", msg));
    }
}
