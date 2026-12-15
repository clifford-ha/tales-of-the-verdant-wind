package cliffordha.totvw.util;

import cliffordha.totvw.TOTVW;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class RK {
    public static ResourceKey<Item> create(String name) {
        return ResourceKey.create(Registries.ITEM, TOTVW.registerID(name));
    }
}
