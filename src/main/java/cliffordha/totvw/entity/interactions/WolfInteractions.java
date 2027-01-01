package cliffordha.totvw.entity.interactions;

import cliffordha.totvw.attachment.TetherData;
import cliffordha.totvw.datagen.VWAdvancements;
import cliffordha.totvw.item.custom.SoulRunestonePlate;
import cliffordha.totvw.registry.*;
import cliffordha.totvw.attachment.ReturnPointData;
import cliffordha.totvw.attachment.Runestone;
import cliffordha.totvw.attachment.entity.PlayerAttachment;
import cliffordha.totvw.attachment.entity.WolfAttachment;
import cliffordha.totvw.tag.VWItemTags;
import cliffordha.totvw.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueOutput;

import java.util.ArrayList;
import java.util.List;

import static cliffordha.totvw.util.MessageSender.sendToChat;

public class WolfInteractions {
    public static InteractionResult handleInteraction(ServerLevel level, Player player, Wolf wolf, ItemStack stack) {
        if (wolf.hasAttached(WolfAttachment.FRAGMENT_DATA)) return InteractionResult.PASS;

        if (wolf.getOwner() == player) {
            return tamedInteraction(level, player, wolf, stack);
        } else {
            return wildInteraction(level, player, wolf, stack);
        }
    }
    
    private static InteractionResult wildInteraction(ServerLevel level, Player player, Wolf wolf, ItemStack stack) {
        int atrocityCount = AtrocityManager.getWolfAC(player);
        if (stack.is(Items.BONE) && !wolf.isAngry() && atrocityCount > 20) {
            sendToChat(player, VWColors.DEFAULT_MUTED, false, "Something is preventing you from taming this wolf. Try again later.\nWolf atrocity count: " + atrocityCount);
            return InteractionResult.FAIL;
            
        } else if (stack.is(VWItemTags.WOLF_ARMOR_ENCHANTABLE) && !wolf.isWearingBodyArmor()) {
            wolf.equipItemIfPossible(level, stack);
            ItemManager.consumeItem(player, stack);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    private static InteractionResult tamedInteraction(ServerLevel level, Player player, Wolf wolf, ItemStack stack) {
        String name = wolf.getPlainTextName();
        
        if (stack.is(ItemTags.BEDS) && player instanceof ServerPlayer serverPlayer) {
            ServerPlayer.RespawnConfig config = serverPlayer.getRespawnConfig();
            if (config == null) {
                sendToChat(player, true, "You must first set your return point before " + name + " can set a return point.");
                return InteractionResult.FAIL;

            } else {
                ReturnPointData data = new ReturnPointData(config.respawnData().dimension(), config.respawnData().pos(), false);
                wolf.setAttached(WolfAttachment.RETURN_POINT, data);
                sendToChat(player, VWColors.VERDANT_WIND, true, name + " has been set to return to " + data.pos().getX() + ", " + data.pos().getY() + ", " + data.pos().getZ());
                player.playSound(VWSounds.NOTIFY);
                return InteractionResult.SUCCESS;
            }

        } else if (stack.is(VWItemTags.RUNESTONE_PLATES)) {
            CooldownManager manager = CooldownManager.INSTANCE;
            if (manager.hasCooldown(player, stack)) return InteractionResult.FAIL;

            InteractionResult updateRunestone;
            if (stack.is(VWItems.SOUL_RUNESTONE_PLATE)) {
                if (player.getAttachedOrElse(PlayerAttachment.WOLF_ATROCITY_COUNT, 0) > 10) {
                    sendToChat(player, VWColors.BLOODLUST_MUTED, true, "The runestone did not respond...");
                    manager.addCooldown(player, stack, 60);
                    return InteractionResult.FAIL;
                }

                int soulCount = player.getAttachedOrElse(PlayerAttachment.WOLF_SOULS, List.of()).size();
                boolean limiter = VWEnchantments.getBenediction(player) || player.isCreative();
                int applyLimit = limiter ? 12 : 5;
                if (soulCount < applyLimit) {
                    List<CompoundTag> souls = new ArrayList<>(player.getAttachedOrElse(PlayerAttachment.WOLF_SOULS, List.of()));

                    wolf.extinguishFire();
                    wolf.stopRiding();
                    wolf.setOrderedToSit(false);
                    if (wolf.hasAttached(WolfAttachment.TETHER_DATA)) {
                        TetherData data = TetherData.of(wolf);
                        wolf.setAttached(WolfAttachment.TETHER_DATA, data.removeAllTethered());
                    }

                    TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, wolf.registryAccess());
                    wolf.save(output);
                    CompoundTag tag = output.buildResult();
                    tag.remove("Pos");

                    souls.add(tag);
                    player.setAttached(PlayerAttachment.WOLF_SOULS, souls);
                    wolf.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);

                    sendToChat(player, VWColors.VERDANT_WIND, true, name + "'s soul has been stored within you.");

                    SoulRunestonePlate.processAdditional(player, souls.size(), false);
                    ItemStack plate = new ItemStack(VWItems.SOUL_RUNESTONE_PLATE);
                    player.getCooldowns().addCooldown(plate, 10);

                    AdvancementManager.award(player, VWAdvancements.A_LIGHT_COMPANION);
                    if (player.getAttachedOrElse(PlayerAttachment.WOLF_SOULS, List.of()).size() >= 5) {
                        AdvancementManager.award(player, VWAdvancements.A_BUNDLE_OF_WOLVES);
                    }
                    return InteractionResult.SUCCESS;

                } else {
                    sendToChat(player, VWColors.BLOODLUST, "You can only store up to " + applyLimit + " wolf souls.");
                    return InteractionResult.FAIL;
                }

            } else if (stack.is(VWItems.TETHER_RUNESTONE_PLATE)) {
                updateRunestone = Runestone.updateRunestone(wolf, player, Runestone.TETHER, stack);
                return updateRunestone;

            } else if (stack.is(VWItems.GENESIS_RUNESTONE_PLATE)) {
                return InteractionResult.PASS;

            } else if (stack.is(VWItems.HAVOC_RUNESTONE_PLATE)) {
                updateRunestone = Runestone.updateRunestone(wolf, player, Runestone.HAVOC, stack);
                return updateRunestone;
                
            } else if (stack.is(VWItems.EFFLORESCENCE_RUNESTONE_PLATE)) {
                updateRunestone = Runestone.updateRunestone(wolf, player, Runestone.EFFLORESCENCE, stack);

                return updateRunestone;
            }
        } else if (stack.is(Items.TOTEM_OF_UNDYING) && VWEnchantments.getBenediction(wolf)) {
            int STACK = wolf.getAttachedOrElse(WolfAttachment.BENEDICTION, 0);
            int STACK_LIMIT = 3;

            if (STACK > STACK_LIMIT) {
                wolf.setAttached(WolfAttachment.BENEDICTION, STACK_LIMIT);
                return InteractionResult.FAIL;
            }

            if (STACK < STACK_LIMIT) {
                wolf.setAttached(WolfAttachment.BENEDICTION, STACK + 1);
                level.playSound(null, wolf.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.NEUTRAL);
                EffectManager.sendParticles(VWParticles.BENEDICTION_TRIGGER, level, wolf.blockPosition(), 12, 0.5);
                sendToChat(player, VWColors.VERDANT_WIND, true, wolf.getPlainTextName() + " Benediction stack " + wolf.getAttachedOrElse(WolfAttachment.BENEDICTION, 0));
                ItemManager.consumeItem(player, stack);
                return InteractionResult.SUCCESS;
            } else {
                sendToChat(player, true, name + " already reached Benediction Stack limit!");
                return InteractionResult.PASS;
            }
        }
        return InteractionResult.PASS;
    }
}
