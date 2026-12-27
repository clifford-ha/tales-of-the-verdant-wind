package cliffordha.totvw.util;

import cliffordha.totvw.registry.VWItems;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemManager {
    public static int getDamageValue(ItemStack stack) {
        if (!stack.is(VWItems.EMPTY) && stack.isDamageableItem()) {
            return stack.getDamageValue();
        }
        return 0;
    }
    public static int getMaxDamageValue(ItemStack stack) {
        if (stack != null && !stack.is(VWItems.EMPTY) && stack.isDamageableItem()) {
            return stack.getMaxDamage();
        }
        return 0;
    }
    public static void addToInventory(Player player, Item itemToAdd, LivingEntity dropFrom) {
        ItemStack item = new ItemStack(itemToAdd);
        Inventory inv = player.getInventory();
        int slot = inv.getFreeSlot();

        if (slot >= 0) {
            inv.setItem(slot, item);
        } else {
            LivingEntity mob = dropFrom != null ? dropFrom : player;
            mob.drop(item, false, Prediction.SERVER_ONLY);
        }
    }
    public static void addToInventory(Player player, Item itemToAdd) {
        ItemStack item = new ItemStack(itemToAdd);
        Inventory inv = player.getInventory();
        int slot = inv.getFreeSlot();

        if (slot >= 0) {
            inv.setItem(slot, item);
        } else {
            player.drop(item, false, Prediction.SERVER_ONLY);
        }
    }
    public static void consumeItem(Player player, ItemStack itemStack) {
        if (player.isCreative()) return;
        itemStack.shrink(1);
    }
    public static void consumeItem(Player player, ItemStack itemStack, int amount) {
        if (player.isCreative()) return;
        itemStack.shrink(amount);
    }
}
