package cliffordha.totvw.entity.runestone;

import cliffordha.totvw.attachment.HavocData;
import cliffordha.totvw.attachment.HavocType;
import cliffordha.totvw.attachment.VWAttachment;
import cliffordha.totvw.attachment.entity.PlayerAttachment;
import cliffordha.totvw.attachment.record.IntegerRecord;
import cliffordha.totvw.datagen.VWAdvancements;
import cliffordha.totvw.datagen.VWDamageTypes;
import cliffordha.totvw.effect.HavocEffect;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.registry.VWEffects;
import cliffordha.totvw.registry.VWEnchantments;
import cliffordha.totvw.registry.VWSounds;
import cliffordha.totvw.util.AdvancementManager;
import cliffordha.totvw.util.SoundPlayer;
import cliffordha.totvw.util.StateGetter;
import cliffordha.totvw.util.TimeManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import static cliffordha.totvw.util.EffectManager.*;
import static cliffordha.totvw.util.MessageSender.sendToChat;
import static cliffordha.totvw.util.StateGetter.isDimension;

public class HavocManager {
    public static void havocTick(Wolf wolf, ServerLevel level) {
        LivingEntity owner = wolf.getOwner();

        if (owner == null) return;
        if (!(owner instanceof Player player)) return;

        int cdHavoc = player.getAttachedOrElse(PlayerAttachment.CD_HAVOC, 0);

        boolean inNether = isDimension(wolf, Level.NETHER) || isDimension(owner, Level.NETHER);
        if (owner.hasEffect(VWEffects.HAVOC)) {
            if (level.getGameTime() % 60 == 0 && !StateGetter.isSameDimension(wolf, player)) {
                if (inNether) return;
                owner.removeEffect(VWEffects.HAVOC);
            }
        } else {

            boolean applied = StateGetter.isSameDimension(wolf, player) || inNether;
            if (cdHavoc <= 0 && applied) {
                addEffect(player, VWEffects.HAVOC, 60, 0);

            }
        }
    }
    public static void getHavocForPlayer(Player player, Entity source, float damage) {
        if (!(source instanceof LivingEntity attacker)) return;
        int CD = player.getAttachedOrElse(PlayerAttachment.CD_HAVOC, 0);
        if (CD > 0) return;

        if (!HavocType.isNone(player)) return;
        HavocData data;

        boolean noTotem = !player.getItemBySlot(EquipmentSlot.OFFHAND).is(Items.TOTEM_OF_UNDYING)
                || !player.getItemBySlot(EquipmentSlot.MAINHAND).is(Items.TOTEM_OF_UNDYING);
        boolean isVoid = damage >= player.getHealth() * 0.6f && noTotem;

        if (isVoid) {
            data = new HavocData(HavocType.VOID, 2);
            setPlayerHavocStat(player, data, 12);

        } else {
            boolean isObliteration = getEntityArmors(attacker) > 2;
            if (isObliteration) {
                data = new HavocData(HavocType.EXPULSION, 2);
                setPlayerHavocStat(player, data, 30);
            } else {
                data = new HavocData(HavocType.ANNIHILATION, 6);
                setPlayerHavocStat(player, data, 60);
            }
        }

        SoundPlayer.playSound(VWSounds.WOLF_SKILL_PARALYZE, player, SoundSource.PLAYERS);
        sendToChat(player, VWColors.HAVOC_PARTICLE, true, "Activated Havoc: " + data.type().getName());
        sendParticles(HavocEffect.HAVOC_PARTICLE, player.level(), player.blockPosition(), 32, 3);
    }
    public static void triggerHavocPenalty(LivingEntity attacker, HavocType type) {
        if (attacker == null) return;

        attacker.removeAllEffects();
        if (attacker.getHealth() > 4) {
            attacker.setHealth(4);
        }
        ServerLevel level = (ServerLevel) attacker.level();
        int duration = type == HavocType.VOID ? TimeManager.minToSec(5) : TimeManager.minToSec(2) + 30;
        attacker.hurtServer(level, VWDamageTypes.havoc(level), 4f);
        addEffect(attacker, VWEffects.PARALYZE, 10, 0);
        addEffect(attacker, MobEffects.GLOWING, duration, 0);
        sendParticles(HavocEffect.HAVOC_PARTICLE, attacker.level(), attacker.blockPosition(), 24, 0.5);
    }
    public static void havocPlayerOnAttack(ServerLevel level, Player player, LivingEntity victim) {
        if (!(player.hasEffect(VWEffects.HAVOC) && !HavocType.isNone(player))) return;
        if (victim == null) return;
        if (victim instanceof Wolf) return;

        HavocData data = HavocData.getData(player);
        HavocType type = data.type();

        sendParticles(HavocEffect.HAVOC_PARTICLE, level, victim.blockPosition().above(), 32, 1);
        if (type == HavocType.ANNIHILATION) {
            addOrStackEffect(victim, MobEffects.WEAKNESS, 6, 1, true);
            addOrStackEffect(victim, MobEffects.HUNGER, 12, 0, true);
            rewriteEffect(victim, MobEffects.RESISTANCE, 3);
            rewriteEffect(victim, MobEffects.FIRE_RESISTANCE, 3);

        } else if (type == HavocType.EXPULSION) {
            if (victim instanceof Player p) {
                Inventory inventory = p.getInventory();
                for (int i = 0; i < inventory.getContainerSize(); i++) {
                    ItemStack stack = inventory.getItem(i);
                    boolean isItem = stack.is(Items.SHIELD)
                            || stack.is(ItemTags.CHEST_ARMOR)
                            || stack.is(ItemTags.HEAD_ARMOR)
                            || stack.is(ItemTags.LEG_ARMOR)
                            || stack.is(ItemTags.FOOT_ARMOR)
                            || stack.is(ItemTags.WEAPON_ENCHANTABLE)
                            || stack.is(Items.TOTEM_OF_UNDYING);
                    if (isItem) {
                        inventory.removeItem(stack);
                        SoundPlayer.playSound(SoundEvents.ITEM_BREAK.value(), victim, SoundSource.PLAYERS);

                        if (stack.is(Items.TOTEM_OF_UNDYING) && player instanceof ServerPlayer serverPlayer) {
                            AdvancementManager.award(serverPlayer, VWAdvancements.POSTMORTAL_ACCESS_DENIED);
                        }
                        break;
                    }
                }
            } else {
                addEffect(victim, VWEffects.PARALYZE, 2, 0);
            }
            addOrStackEffect(player, MobEffects.SPEED, 6, 0, true);
            victim.knockback(1.3, victim.getXRot(), victim.getYHeadRot(), level.damageSources().explosion(null), 2);

        } else if (type == HavocType.VOID) {
            victim.teleportTo(victim.getX(), -200, victim.getZ());
            addOrStackEffect(player, MobEffects.SLOWNESS, 3, 0, true);
            addOrStackEffect(player, MobEffects.POISON, 15, 0, false);
            IntegerRecord.updateRecord(player, IntegerRecord.VOID_SENT, 1);
        }

        HavocData.decrementUsageCount(player);
        int newUsage = HavocData.getUsageCount(player);

        if (newUsage < 1) {
            sendToChat(player, true, "Havoc has been removed");
            player.removeEffect(VWEffects.HAVOC);
        } else {
            sendToChat(player, true, type.name() + ": " + newUsage + " point(s) left");
        }
    }

    private static void setPlayerHavocStat(Player player, HavocData data, int duration) {
        int extra = VWEnchantments.getBenediction(player) ? 1 : 0;
        int sec = extra > 0 ? 15 : 0;
        restartEffect(player, VWEffects.HAVOC, duration + sec, 0);
        player.setAttached(VWAttachment.HAVOC_DATA, data.addUsageCount(extra));
    }
    private static int getEntityArmors(LivingEntity victim) {
        int count = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = victim.getItemBySlot(slot);
            if (stack.is(ItemTags.ARMOR_ENCHANTABLE) || stack.is(Items.SHIELD) || stack.is(Items.TOTEM_OF_UNDYING)) {
                count++;
            }
        }
        return count;
    }
}
