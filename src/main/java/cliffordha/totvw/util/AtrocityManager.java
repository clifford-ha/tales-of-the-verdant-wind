package cliffordha.totvw.util;

import cliffordha.totvw.config.VWConfig;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.attachment.PlayerPrefs;
import cliffordha.totvw.attachment.entity.PlayerAttachment;

import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class AtrocityManager {
    public static void processAtrocity(Player player, LivingEntity victim, boolean death) {
        Level level = player.level();

        float multiplier = StateGetter.setDifficultyBasedValue(level, 0.5f, 0.75f, 1.0f, 2.0f);
        int maybeAddMore = level.getRandom().nextIntBetweenInclusive(0, 3);
        int deduction = Mth.ceil(3 * multiplier) + maybeAddMore;
        int finalDeduction = death ? deduction * 4 : deduction;

        ServerPlayer serverPlayer = (ServerPlayer) player;

        if (victim instanceof Wolf wolf) {
            AttachmentType<Integer> W_COUNTER = PlayerAttachment.WOLF_ATROCITY_COUNT;

            int current = player.getAttachedOrElse(W_COUNTER, 0);
            player.setAttached(W_COUNTER, current + finalDeduction);

            showAtrocityCounter(serverPlayer, wolf, player.getAttachedOrElse(W_COUNTER, 0));
        } else if (victim instanceof Villager || victim instanceof WanderingTrader) {
            AttachmentType<Integer> V_COUNTER = PlayerAttachment.VILLAGER_ATROCITY_COUNT;

            int current = player.getAttachedOrElse(V_COUNTER, 0);
            player.setAttached(V_COUNTER, current + finalDeduction);

            showAtrocityCounter(serverPlayer, victim, player.getAttachedOrElse(V_COUNTER, 0));
        }
    }
    private static void showAtrocityCounter(Player player, LivingEntity victim, int count) {
        if (!player.getAttachedOrElse(PlayerPrefs.SHOW_ATROCITY_COUNTER, VWConfig.get().SYNCED_SHOW_ATROCITY_COUNTER)) return;
        if (victim instanceof Wolf) {
            MessageSender.sendToChat(player, VWColors.BLOODLUST_MUTED, true, "Wolf atrocity count: " + count);
        } else if (victim instanceof Villager || victim instanceof WanderingTrader) {
            MessageSender.sendToChat(player, VWColors.BLOODLUST_MUTED, true, "Villager atrocity count: " + count);
        }
    }

    public static int getWolfAtrocityCount(Player player) {
        return player.getAttachedOrElse(PlayerAttachment.WOLF_ATROCITY_COUNT, 0);
    }
    public static int getVillagerAtrocityCount(Player player) {
        return player.getAttachedOrElse(PlayerAttachment.VILLAGER_ATROCITY_COUNT, 0);
    }
}
