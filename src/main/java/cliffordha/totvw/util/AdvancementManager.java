package cliffordha.totvw.util;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.datagen.VWAdvancements;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public class AdvancementManager {
    public static void award(Player player, String advancementID) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        AdvancementHolder holder = getAdvancement(serverPlayer, advancementID);
        if (holder == null) {
            TOTVW.sendError("Cannot award the specified advancement: datapack might be missing!");
            return;
        }

        AdvancementProgress progress = serverPlayer.getAdvancements().getOrStartProgress(holder);
        if (progress.isDone()) return;

        List<String> remaining = new ArrayList<>();
        progress.getRemainingCriteria().forEach(remaining::add);
        for (String criterion : remaining) {
            serverPlayer.getAdvancements().award(holder, criterion);
        }
    }
    public static void revoke(Player player, String advancementID) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        AdvancementHolder holder = getAdvancement(serverPlayer, advancementID);
        if (holder == null) {
            TOTVW.sendError("Cannot revoke the specified advancement: datapack might be missing!");
            return;
        }

        AdvancementProgress progress = serverPlayer.getAdvancements().getOrStartProgress(holder);
        if (!progress.isDone()) return;

        List<String> remaining = new ArrayList<>();
        progress.getRemainingCriteria().forEach(remaining::add);
        for (String criterion : remaining) {
            serverPlayer.getAdvancements().revoke(holder, criterion);
        }
    }

    public static boolean hasAdvancement(Player player, String advancementID) {
        if (!(player instanceof ServerPlayer serverPlayer)) return false;
        AdvancementHolder holder = getAdvancement(serverPlayer, advancementID);
        if (holder == null) {
            return false;
        }
        AdvancementProgress progress = serverPlayer.getAdvancements().getOrStartProgress(holder);
        return progress.isDone();
    }

    private static AdvancementHolder getAdvancement(ServerPlayer player, String advancementID) {
        ServerLevel level = player.level();
        return level.getServer()
                .getAdvancements()
                .get(VWAdvancements.getConstructedID(advancementID));
    }
}
