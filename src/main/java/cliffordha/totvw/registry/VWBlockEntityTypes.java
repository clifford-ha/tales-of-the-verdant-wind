package cliffordha.totvw.registry;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.block.entity.LodestoneWindCoreBlockEntity;
import cliffordha.totvw.block.extension.entity.ModHangingSignBlockEntity;
import cliffordha.totvw.block.extension.entity.ModShelfBlockEntity;
import cliffordha.totvw.block.extension.entity.ModSignBlockEntity;
import cliffordha.totvw.block.entity.StorageBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.Set;

public class VWBlockEntityTypes {
    public static final ArrayList<Pair<Identifier, BlockEntityType<?>>> BLOCK_ENTITY_TYPES = new ArrayList<>();

    public static final BlockEntityType<ModSignBlockEntity> SIGN = create("sign",
            new BlockEntityType<>(ModSignBlockEntity::new,
                    Set.of(VWBlocks.VERDANT_SPRUCE_SIGN, VWBlocks.VERDANT_SPRUCE_WALL_SIGN)));

    public static final BlockEntityType<ModHangingSignBlockEntity> HANGING_SIGN = create("hanging_sign",
            new BlockEntityType<>(ModHangingSignBlockEntity::new,
                    Set.of(VWBlocks.VERDANT_SPRUCE_HANGING_SIGN, VWBlocks.VERDANT_SPRUCE_WALL_HANGING_SIGN)));

    public static final BlockEntityType<ModShelfBlockEntity> SHELF = create("shelf",
            new BlockEntityType<>(ModShelfBlockEntity::new,
                    Set.of(VWBlocks.VERDANT_SPRUCE_SHELF)));

    public static final BlockEntityType<StorageBlockEntity> STORAGE_BOX = create("storage_box",
            new BlockEntityType<>(StorageBlockEntity::new,
                    Set.of(VWBlocks.VERDANT_SPRUCE_STORAGE_BOX)));

    public static final BlockEntityType<LodestoneWindCoreBlockEntity> LODESTONE_WIND_CORE = create("lodestone_wind_core",
            new BlockEntityType<>(LodestoneWindCoreBlockEntity::new,
                    Set.of(VWBlocks.LODESTONE_WIND_CORE)));

    private static <T extends BlockEntityType<?>> T create(String name, T blockEntityType) {
        BLOCK_ENTITY_TYPES.add(new Pair<>(TOTVW.registerID(name), blockEntityType));
        return blockEntityType;
    }

    public static void register() {
        for (Pair<Identifier, BlockEntityType<?>> entry : BLOCK_ENTITY_TYPES) {
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, entry.getA(), entry.getB());
        }
    }
}