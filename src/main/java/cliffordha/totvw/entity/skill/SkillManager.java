package cliffordha.totvw.entity.skill;

import cliffordha.totvw.attachment.AttachmentUtil;
import cliffordha.totvw.config.VWConfig;
import cliffordha.totvw.attachment.PlayerPrefs;
import cliffordha.totvw.attachment.entity.PlayerAttachment;
import cliffordha.totvw.attachment.entity.WolfAttachment;
import cliffordha.totvw.util.MessageSender;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;

import java.util.List;

import static cliffordha.totvw.util.SoundPlayer.*;

public class SkillManager {
    public static void startCooldown(LivingEntity entity, SkillDefinition skill, int duration) {
        if (!VWConfig.get().SERVER_SKILL_COOLDOWNS) return;
        if (entity instanceof Wolf wolf) {
            wolf.setAttached(skill.cooldown(), duration);
            wolf.setAttached(skill.notifier(), 1);
        } else if (entity instanceof Player player) {
            player.setAttached(skill.cooldown(), duration);
            player.setAttached(skill.notifier(), 1);
        }
    }

    public static boolean isOnCooldown(LivingEntity entity, SkillDefinition skill) {
        return entity.getAttachedOrElse(skill.cooldown(), 0) > 0;
    }

    @SafeVarargs
    public static void depleteCooldown(LivingEntity entity, AttachmentType<Integer>... skillList) {
        for (AttachmentType<Integer> skillCD : skillList) {
            depleteCooldown(entity, skillCD);
        }
    }

    public static void depleteCooldown(LivingEntity entity, AttachmentType<Integer> skillCD) {
        int current = entity.getAttachedOrElse(skillCD, 0);
        if (current <= 0) {
            entity.removeAttached(skillCD);
            return;
        }
        entity.setAttached(skillCD, current - 1);
    }

    public static void playNotification(LivingEntity entity) {
        if (entity instanceof Player player) {
            if (cannotPlaySound(player)) return;
            playNotif(player);

        } else if (entity instanceof Wolf wolf && wolf.getOwner() instanceof Player player) {
            if (cannotPlaySound(player)) return;
            playNotif(player);
        }
    }
    private static boolean cannotPlaySound(Player player) {
        return !player.getAttachedOrElse(PlayerPrefs.ENABLE_NOTIFIERS, VWConfig.get().SYNCED_ENABLE_NOTIFIERS);
    }

    public static void processCDNotify(LivingEntity entity, SkillDefinition... skill) {
        for (SkillDefinition s : skill) {
            processCDNotify(entity, s);
        }
    }
    public static void processCDNotify(LivingEntity entity, SkillDefinition skill) {
        int cd = entity.getAttachedOrElse(skill.cooldown(), 0);
        int notifyFlag = entity.getAttachedOrElse(skill.notifier(), 0);

        if (notifyFlag == 1 && cd == 0) {
            if (entity instanceof Wolf wolf) {
                MessageSender.sendToChat(wolf, false, wolf.getPlainTextName() + ": " + skill.skillName() + " is ready!");
            } else if (entity instanceof Player player) {
                MessageSender.sendToChat(player, false, skill.skillName() + " is ready!");
            }
            playNotif(entity);
            entity.removeAttached(skill.notifier());
        }
    }

    public static void setPlayerConfiguration(Player player) {
        AttachmentUtil.removeAllIf(player, List.of(
                PlayerAttachment.CD_BLESSING_OF_THE_VERDANT_WIND,
                PlayerAttachment.CD_HAVOC
        ));
    }
    public static void setPlayerOtherConfiguration(Player player) {
        AttachmentUtil.removeAllIf(player, List.of(
                PlayerAttachment.VILLAGER_ATROCITY_COUNT,
                PlayerAttachment.WOLF_ATROCITY_COUNT
        ));
    }

    public static void resetWolfCooldowns(Wolf wolf) {
        AttachmentUtil.removeAllIf(wolf, List.of(
                WolfAttachment.CD_BLESSING_OF_THE_VERDANT_WIND,
                WolfAttachment.CD_BLOODLUST_SKILL_PARALYZE,
                WolfAttachment.CD_MIGHT_SKILL_RUPTURE,
                WolfAttachment.CD_IGNORE_HIGH_DAMAGE,
                WolfAttachment.CD_WOLF_FRAGMENT_SUMMON
        ));
    }
}