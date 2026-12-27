package cliffordha.totvw.item.custom;

import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.attachment.VWAttachment;
import cliffordha.totvw.util.CooldownManager;
import cliffordha.totvw.util.MessageSender;
import cliffordha.totvw.util.SoundPlayer;
import cliffordha.totvw.util.TimeManager;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class EfflorescenceRunestonePlate extends Item {
    public EfflorescenceRunestonePlate(Properties properties) {
        super(properties);
    }
    private static boolean ACTIVE = false;

    @Override
    public Component getName(ItemStack itemStack) {
        return ACTIVE ? super.getName(itemStack).copy().withStyle(ChatFormatting.BOLD).withColor(VWColors.RUNESTONE_EFFLORESCENCE) : super.getName(itemStack);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        boolean isCreative = player.isCreative();
        ItemStack stack = getBonemeal(player);

        if (!isCreative) {
            if (stack == null || stack.count() < 5) {
                MessageSender.sendToChat(player, true, "You need at least 5 bonemeal to use this!");
                player.getCooldowns().addCooldown(new ItemStack(this), 10);
                return InteractionResult.FAIL;
            } else {
                grantVerdantBloom(player);
                return InteractionResult.SUCCESS;
            }
        } else {
            grantVerdantBloom(player);
        }

        return super.use(level, player, hand);
    }

    private void grantVerdantBloom(Player player) {
        boolean pass = false;
        if (player instanceof ServerPlayer serverPlayer) {
            int currentStacks = serverPlayer.getAttachedOrElse(VWAttachment.VERDANT_BLOOM_STACK, 0);
            if (currentStacks > 450) return;
            serverPlayer.setAttached(VWAttachment.VERDANT_BLOOM_STACK, Math.min(currentStacks + 50, 500));
            MessageSender.sendToChat(serverPlayer, false, "You gained 50 Verdant Bloom stacks!");
            pass = true;
            CooldownManager.INSTANCE.addCooldown(player, this, TimeManager.tickDuration(1, 30));
        }

        if (pass && player.level().isClientSide()) {
            SoundPlayer.playSound(SoundEvents.BONE_MEAL_USE, player, SoundSource.PLAYERS);
        }
    }

    @Override
    public void inventoryTick(ItemStack itemStack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (owner instanceof Player player) {
            getPlayer = player;
            ACTIVE = player.getAttachedOrElse(VWAttachment.VERDANT_BLOOM_STACK, 0) > 0;
        }
        super.inventoryTick(itemStack, level, owner, slot);
    }

    private static Player getPlayer;

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
        if (getPlayer == null) return;
        int amount = getPlayer.getAttachedOrElse(VWAttachment.VERDANT_BLOOM_STACK, 0);
        if (amount > 0) {
            builder.accept(Component.literal("Verdant Bloom Stacks: " + amount).withColor(VWColors.RUNESTONE_EFFLORESCENCE));
        }

        super.appendHoverText(itemStack, context, display, builder, tooltipFlag);
    }

    public static @Nullable ItemStack getBonemeal(Player player) {
        Inventory inventory = player.getInventory();
        return inventory.contains(new ItemStack(Items.BONE_MEAL)) ?
                inventory.getItem(inventory.findSlotMatchingItem(new ItemStack(Items.BONE_MEAL))) : null;
    }
}
