package cliffordha.totvw.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class RKTools {
    public static ResourceKey<Block> getBlock(Block block) {
        return ResourceKey.create(Registries.BLOCK, getID(block));
    }
    public static ResourceKey<Item> getItem(Item item) {
        return ResourceKey.create(Registries.ITEM, getID(item));
    }

    private static Identifier getID(Item item) {
        return BuiltInRegistries.ITEM.getKey(item);
    }
    private static Identifier getID(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block);
    }
}
