package cliffordha.totvw.util;

import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.attachment.PlayerPrefs;
import cliffordha.totvw.attachment.entity.PlayerAttachment;

import cliffordha.totvw.tag.VWBiomeTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;

public class AtrocityManager {
    public static void processAtrocity(Player player, LivingEntity victim, boolean death) {
        float multiplier = StateGetter.setDifficultyBasedValue(player.level(), 0.5f, 0.75f, 1.0f, 2.0f);
        int maybeAddMore = player.level().getRandom().nextIntBetweenInclusive(0, 3);
        int deduction = Mth.ceil(3 * multiplier) + maybeAddMore;
        int finalDeduction = death ? deduction * 4 : deduction;

        ServerPlayer serverPlayer = (ServerPlayer) player;

        if (victim instanceof Wolf wolf) {
            int current = getWolfAC(player);
            player.setAttached(PlayerAttachment.WOLF_ATROCITY_COUNT, current + finalDeduction);
            showAtrocityCounter(serverPlayer, wolf, getWolfAC(player));

        } else if (victim instanceof Villager || victim instanceof WanderingTrader) {
            if (!StateGetter.isInBiome(player, VWBiomeTags.IS_VERDANT_BIOMES)) return;

            int current = getVillagerAC(player);
            player.setAttached(PlayerAttachment.VILLAGER_ATROCITY_COUNT, current + finalDeduction);
            showAtrocityCounter(serverPlayer, victim, getVillagerAC(player));
        }
    }
    private static void showAtrocityCounter(Player player, LivingEntity victim, int count) {
        if (!PlayerPrefs.showAtrocityCounter(player)) return;
        String from = victim instanceof Wolf ? "Wolf" : "Villager";
        MessageSender.sendToChat(player, VWColors.BLOODLUST_MUTED, true, from + " atrocity count: " + count);
    }

    public static int getWolfAC(Player player) {
        return player.getAttachedOrElse(PlayerAttachment.WOLF_ATROCITY_COUNT, 0);
    }
    public static int getVillagerAC(Player player) {
        return player.getAttachedOrElse(PlayerAttachment.VILLAGER_ATROCITY_COUNT, 0);
    }
}
