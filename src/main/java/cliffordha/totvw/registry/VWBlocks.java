package cliffordha.totvw.registry;

import cliffordha.totvw.block.*;
import cliffordha.totvw.TOTVW;
import cliffordha.totvw.block.extension.*;
import cliffordha.totvw.world.tree.VWTreeGrowers;

import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.BlockFamilies;
import net.minecraft.data.BlockFamily;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import static cliffordha.totvw.registry.VWBlocks.Util.*;

public class VWBlocks {

    public static final BlockSetType VERDANT_SPRUCE_SET = registerBlockSetType("verdant_spruce", BlockSetType.DEFAULT_WOOD);
    public static final WoodType VERDANT_SPRUCE_WOOD_TYPE = registerWoodType("verdant_spruce", WoodType.SPRUCE, VERDANT_SPRUCE_SET);

    public final static Block VERIXIUM_DEEPSLATE_ORE = registerBlock("verixium_deepslate_ore",
            properties -> new VerixiumOreBlock(properties
                    .sound(BlockSoundSets.DEEPSLATE)
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .lightLevel(_ -> 9)
                    .strength(3.5F, 60F))
    );
    public final static Block VERIXIUM_STONE_ORE = registerBlock("verixium_stone_ore",
            properties -> new VerixiumOreBlock(properties
                    .sound(BlockSoundSets.STONE)
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .lightLevel(_ -> 9)
                    .strength(3.0F, 30F))
    );
    public final static Block VERIXIUM_POWDER_BLOCK = registerBlock("verixium_powder_block",
            properties -> new VerixiumPowderBlock(new ColorRGBA(VWColors.VERDANT_WIND), properties
                    .sound(BlockSoundSets.SAND)
                    .mapColor(MapColor.DIAMOND)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .lightLevel(_ -> 15)
                    .pushReaction(PushReaction.POPPED)
                    .strength(1.5F, 90F))
    );
    public static final Block VERIXIUM_FLUID = registerBlockCopy("verixium_fluid",
            (properties) -> new LiquidBlock(VWFluids.VERIXIUM_FLUID, properties
                    .mapColor(MapColor.COLOR_CYAN)
                    .lightLevel(_ -> 13)
                    .noLootTable()
                    .liquid()
            ),
            Blocks.WATER
    );
    public static final Block VERDANT_SPRUCE_LEAVES = registerBlockCopy("verdant_spruce_leaves",
            properties -> new VerdantSpruceLeavesBlock( 0.00f, ParticleTypes.ASH, properties.mapColor(MapColor.WARPED_WART_BLOCK)),
            Blocks.SPRUCE_LEAVES
    );
    public static final Block VERDANT_SPRUCE_SAPLING = registerBlockCopy("verdant_spruce_sapling",
            properties -> new ModSaplingBlock(VWTreeGrowers.VERDANT, BlockTags.GRASS_BLOCKS, properties.mapColor(MapColor.WARPED_WART_BLOCK)),
            Blocks.SPRUCE_SAPLING
    );
    public static final Block POTTED_VERDANT_SPRUCE_SAPLING = registerBlockCopy( "potted_verdant_spruce_sapling",
            properties -> new FlowerPotBlock(VERDANT_SPRUCE_SAPLING, properties.mapColor(MapColor.WARPED_WART_BLOCK)),
            Blocks.POTTED_SPRUCE_SAPLING
    );
    public final static Block VERDANT_MOSS_BLOCK = registerBlockCopy("verdant_moss_block",
            properties -> new GrassBlock(properties.mapColor(MapColor.WARPED_WART_BLOCK)),
            Blocks.MOSS_BLOCK
    );
    public final static Block VERDANT_SPRUCE_PLANKS = registerBlockCopy("verdant_spruce_planks",
            properties -> new Block(properties.mapColor(MapColor.WARPED_STEM)),
            Blocks.SPRUCE_PLANKS
    );
    public final static Block VERDANT_SPRUCE_SLAB = registerBlockCopy("verdant_spruce_slab",
            properties -> new SlabBlock(properties.mapColor(MapColor.WARPED_STEM)),
            VERDANT_SPRUCE_PLANKS
    );
    public final static Block VERDANT_SPRUCE_STAIRS = registerBlockCopy("verdant_spruce_stairs",
            properties -> new StairBlock(VERDANT_SPRUCE_PLANKS.defaultBlockState(), properties.mapColor(MapColor.WARPED_STEM)),
            Blocks.SPRUCE_STAIRS
    );
    public final static Block VERDANT_SPRUCE_BUTTON = registerBlockCopy("verdant_spruce_button",
            properties -> new ButtonBlock(VERDANT_SPRUCE_SET, 10, properties.mapColor(MapColor.WARPED_STEM)),
            Blocks.SPRUCE_BUTTON
    );
    public final static Block VERDANT_SPRUCE_PRESSURE_PLATE = registerBlockCopy("verdant_spruce_pressure_plate",
            properties -> new PressurePlateBlock(VERDANT_SPRUCE_SET, properties.mapColor(MapColor.WARPED_STEM)),
            Blocks.SPRUCE_PRESSURE_PLATE
    );
    public final static Block VERDANT_SPRUCE_FENCE = registerBlockCopy("verdant_spruce_fence",
            properties -> new FenceBlock(properties.mapColor(MapColor.WARPED_STEM)),
            Blocks.SPRUCE_FENCE
    );
    public final static Block VERDANT_SPRUCE_FENCE_GATE = registerBlockCopy("verdant_spruce_fence_gate",
            properties -> new FenceGateBlock(VERDANT_SPRUCE_WOOD_TYPE, properties.mapColor(MapColor.WARPED_STEM)),
            Blocks.SPRUCE_FENCE_GATE
    );
    public final static Block VERDANT_SPRUCE_TRAPDOOR = registerBlockCopy("verdant_spruce_trapdoor",
            properties -> new TrapDoorBlock(VERDANT_SPRUCE_SET, properties.mapColor(MapColor.WARPED_NYLIUM)),
            Blocks.SPRUCE_TRAPDOOR
    );
    public final static Block VERDANT_SPRUCE_DOOR = registerBlockCopy("verdant_spruce_door",
            properties -> new DoorBlock(VERDANT_SPRUCE_SET, properties.mapColor(MapColor.WARPED_NYLIUM)),
            Blocks.SPRUCE_DOOR
    );
    public final static Block VERDANT_SPRUCE_LOG = registerBlockCopy("verdant_spruce_log",
            properties -> new RotatedPillarBlock(properties.mapColor(MapColor.WARPED_NYLIUM)),
            Blocks.SPRUCE_LOG
    );
    public final static Block VERDANT_SPRUCE_WOOD = registerBlockCopy("verdant_spruce_wood",
            properties -> new RotatedPillarBlock(properties.mapColor(MapColor.WARPED_NYLIUM)),
            Blocks.SPRUCE_WOOD
    );
    public final static Block STRIPPED_VERDANT_SPRUCE_LOG = registerBlockCopy("stripped_verdant_spruce_log",
            RotatedPillarBlock::new,
            VERDANT_SPRUCE_LOG
    );
    public final static Block STRIPPED_VERDANT_SPRUCE_WOOD = registerBlockCopy("stripped_verdant_spruce_wood",
            RotatedPillarBlock::new,
            VERDANT_SPRUCE_WOOD
    );
    public static final Block VERDANT_SPRUCE_SIGN = registerBlockCopy("verdant_spruce_sign",
            properties -> new ModStandingSignBlock(VERDANT_SPRUCE_WOOD_TYPE, properties.mapColor(MapColor.WARPED_STEM)),
            Blocks.SPRUCE_SIGN,
            false
    );
    public static final Block VERDANT_SPRUCE_HANGING_SIGN = registerBlockCopy("verdant_spruce_hanging_sign",
            properties -> new ModCeilingHangingSignBlock(VERDANT_SPRUCE_WOOD_TYPE, properties.mapColor(MapColor.WARPED_STEM)),
            Blocks.SPRUCE_HANGING_SIGN,
            false
    );
    public static final Block VERDANT_SPRUCE_WALL_SIGN = registerBlock("verdant_spruce_wall_sign",
            properties -> new ModWallSignBlock(VERDANT_SPRUCE_WOOD_TYPE, properties),
            BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_WALL_SIGN)
                    .overrideDescription(VERDANT_SPRUCE_SIGN.getDescriptionId())
                    .overrideLootTable(VERDANT_SPRUCE_SIGN.getLootTable()),
            false
    );
    public static final Block VERDANT_SPRUCE_WALL_HANGING_SIGN = registerBlock("verdant_spruce_wall_hanging_sign",
            properties -> new ModWallHangingSignBlock(VERDANT_SPRUCE_WOOD_TYPE, properties),
            BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_WALL_HANGING_SIGN)
                    .overrideDescription(VERDANT_SPRUCE_HANGING_SIGN.getDescriptionId())
                    .overrideLootTable(VERDANT_SPRUCE_HANGING_SIGN.getLootTable()),
            false
    );
    public static final Block VERDANT_SPRUCE_SHELF = registerBlockCopy("verdant_spruce_shelf",
            properties -> new ModShelfBlock(properties.mapColor(MapColor.WARPED_STEM)),
            Blocks.SPRUCE_SHELF
    );
    public static final Block VERDANT_SPRUCE_STORAGE_BOX = registerBlockCopy("verdant_spruce_storage_box",
            properties -> new StorageBlock(properties.mapColor(MapColor.WARPED_NYLIUM)),
            Blocks.BARREL
    );

    public final static Block IRIDESCENT_GLASS = registerBlockCopy("iridescent_glass",
            properties -> new TransparentBlock(properties.lightLevel(_ -> 9)),
            Blocks.GLASS
    );
    public final static Block IRIDESCENT_GLASS_PANE = registerBlockCopy("iridescent_glass_pane",
            properties -> new StainedGlassPaneBlock(DyeColor.CYAN, properties.lightLevel(_ -> 9)),
            Blocks.GLASS_PANE
    );
    public final static Block LODESTONE_WIND_CORE = registerBlock("lodestone_wind_core",
            properties -> new LodestoneWindCoreBlock(properties
                    .strength(50.0f, 100.0f)
                    .sound(BlockSoundSets.STONE)
                    .mapColor(MapColor.STONE)
                    .pushReaction(PushReaction.IMMOVEABLE)
                    .lightLevel((state) -> state.getValue(LodestoneWindCoreBlock.ACTIVE) ? 15 : 0)
            )
    );



    public static final Block AIR_PLACEHOLDER = registerBlockCopy("air_placeholder", Block::new, Blocks.AIR);
    public static final Block FARMLAND_PLACER = registerBlock("farmland_placer",
            properties -> new FarmlandPlacerBlock(properties
                    .sound(BlockSoundSets.GRASS)
                    .mapColor(MapColor.DIRT)
                    .strength(1.0f, 1.0f)
            )
    );


    public static final BlockFamily VERDANT_SPRUCE_FAMILY = BlockFamilies.familyBuilder(VERDANT_SPRUCE_PLANKS)
            .log(VERDANT_SPRUCE_LOG)
            .strippedLog(STRIPPED_VERDANT_SPRUCE_LOG)
            .stairs(VERDANT_SPRUCE_STAIRS)
            .slab(VERDANT_SPRUCE_SLAB)
            .fence(VERDANT_SPRUCE_FENCE)
            .fenceGate(VERDANT_SPRUCE_FENCE_GATE)
            .button(VERDANT_SPRUCE_BUTTON)
            .pressurePlate(VERDANT_SPRUCE_PRESSURE_PLATE)
            .sign(VERDANT_SPRUCE_SIGN, VERDANT_SPRUCE_WALL_SIGN)
            .hangingSign(VERDANT_SPRUCE_HANGING_SIGN, VERDANT_SPRUCE_WALL_HANGING_SIGN)
            .door(VERDANT_SPRUCE_DOOR)
            .trapdoor(VERDANT_SPRUCE_TRAPDOOR)
            .recipeGroupPrefix("wooden")
            .recipeUnlockedBy("has_planks")
            .getFamily();

    public static List<Block> VERIXIUM_BLOCKS = List.of(
            VERIXIUM_STONE_ORE,
            VERIXIUM_DEEPSLATE_ORE,
            VERIXIUM_FLUID,
            VERIXIUM_POWDER_BLOCK
    );
    public static List<Block> VERDANT_BLOCKS = List.of(
            VERDANT_SPRUCE_LOG,
            STRIPPED_VERDANT_SPRUCE_LOG,
            VERDANT_SPRUCE_LEAVES,
            VERDANT_SPRUCE_WOOD,
            STRIPPED_VERDANT_SPRUCE_WOOD,
            VERDANT_SPRUCE_PLANKS,
            VERDANT_SPRUCE_SLAB,
            VERDANT_SPRUCE_STAIRS,

            VERDANT_SPRUCE_DOOR,
            VERDANT_SPRUCE_TRAPDOOR,
            VERDANT_SPRUCE_FENCE,
            VERDANT_SPRUCE_FENCE_GATE,
            VERDANT_SPRUCE_SIGN,
            VERDANT_SPRUCE_WALL_SIGN,
            VERDANT_SPRUCE_BUTTON,
            VERDANT_SPRUCE_PRESSURE_PLATE,
            VERDANT_SPRUCE_SHELF,
            VERDANT_SPRUCE_WALL_SIGN,
            VERDANT_SPRUCE_WALL_HANGING_SIGN,
            VERDANT_SPRUCE_STORAGE_BOX
    );
    public static List<Block> MISC_BLOCKS = List.of(
            IRIDESCENT_GLASS,
            IRIDESCENT_GLASS_PANE,
            LODESTONE_WIND_CORE
    );


    public static void register() {
        TOTVW.sendClassRegisterLog("Blocks");
    }
    
    public static class Util {
        public static BlockSetType registerBlockSetType(String name, BlockSetType blockSetType) {
            return BlockSetTypeBuilder.copyOf(blockSetType).build();
        }
        public static WoodType registerWoodType(String name, WoodType woodType, BlockSetType blockSetType) {
            return WoodTypeBuilder.copyOf(woodType).build(TOTVW.registerID(name), blockSetType);
        }

        public static Block registerBlockCopy(String name, Function<BlockBehaviour.Properties, Block> blockFactory, Block block, boolean register, Component... tooltips) {
            return registerBlock(name, blockFactory, BlockBehaviour.Properties.ofFullCopy(block), register, tooltips);
        }
        public static Block registerBlockCopy(String name, Function<BlockBehaviour.Properties, Block> blockFactory, Block block, Component... tooltips) {
            return registerBlock(name, blockFactory, BlockBehaviour.Properties.ofFullCopy(block), true, tooltips);
        }

        public static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> blockFactory, Component... tooltips) {
            return registerBlock(name, blockFactory, BlockBehaviour.Properties.of(), true, tooltips);
        }
        public static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> blockFactory, boolean register, Component... tooltips) {
            return registerBlock(name, blockFactory, BlockBehaviour.Properties.of(), register, tooltips);
        }

        public static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties settings, boolean register, Component... tooltips) {
            ResourceKey<Block> blockKey = keyOfBlock(name);
            Block block = blockFactory.apply(settings.setId(blockKey));
            if (register) {
                ResourceKey<Item> itemKey = keyOfItem(name);
                BlockItem blockItem = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()){
                    @Override
                    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
                        for (var component : tooltips) {
                            builder.accept(component);
                        }
                        super.appendHoverText(itemStack, context, display, builder, tooltipFlag);
                    }
                };
                Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);}
            return Registry.register(BuiltInRegistries.BLOCK, blockKey, block);}

        private static ResourceKey<Block> keyOfBlock(String name) {
            return ResourceKey.create(Registries.BLOCK, TOTVW.registerID(name));
        }
        private static ResourceKey<Item> keyOfItem(String name) {
            return ResourceKey.create(Registries.ITEM, TOTVW.registerID(name));
        }
    }
}