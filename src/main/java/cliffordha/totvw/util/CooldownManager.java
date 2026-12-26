package cliffordha.totvw.util;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CooldownManager {
    public boolean hasCooldown(Player player, ItemStack stack) {
        return player.getCooldowns().isOnCooldown(stack);
    }
    public boolean hasCooldown(Player player, Item item) {
        return player.getCooldowns().isOnCooldown(item.getDefaultInstance());
    }
    public void addCooldown(Player player, ItemStack stack, int ticks) {
        player.getCooldowns().addCooldown(stack, ticks);
    }
    public void addCooldown(Player player, Item item, int ticks) {
        player.getCooldowns().addCooldown(item.getDefaultInstance(), ticks);
    }

    public static CooldownManager INSTANCE = new CooldownManager();
}
