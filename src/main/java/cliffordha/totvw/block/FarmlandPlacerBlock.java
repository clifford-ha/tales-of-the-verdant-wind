package cliffordha.totvw.block;

import cliffordha.totvw.registry.VWBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public class FarmlandPlacerBlock extends Block {
    public FarmlandPlacerBlock(Properties properties) {
        super(properties);
    }

    private static boolean initCropList = false;
    private static List<CropBlock> cropList = new ArrayList<>();
    private static boolean initLanternList = false;
    private static List<LanternBlock> lanternList = new ArrayList<>();
    private static boolean initCopperChestList = false;
    private static List<CopperChestBlock> copperChestList = new ArrayList<>();

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        initiateBlockLists(level);
        tick(state, level, pos, random);
        initiateTickToSides(level, pos, false);
    }
    private void initiateBlockLists(ServerLevel level) {
        if (!initCropList) {
            Registry<Block> blockHolder = level.registryAccess().lookupOrThrow(Registries.BLOCK);
            for (Holder<Block> block : blockHolder.getOrThrow(BlockTags.CROPS)) {
                if (block.value() instanceof CropBlock cropBlock) {
                    cropList.add(cropBlock);
                }
            }
            initCropList = true;
        }
        if (!initLanternList) {
            Registry<Block> blockHolder = level.registryAccess().lookupOrThrow(Registries.BLOCK);
            for (Holder<Block> block : blockHolder.getOrThrow(BlockTags.LANTERNS)) {
                if (block.value() instanceof LanternBlock lanternBlock) {
                    lanternList.add(lanternBlock);
                }
            }
            initLanternList = true;
        }
        if (!initCopperChestList) {
            Registry<Block> blockHolder = level.registryAccess().lookupOrThrow(Registries.BLOCK);
            for (Holder<Block> block : blockHolder.getOrThrow(BlockTags.COPPER_CHESTS)) {
                if (block.value() instanceof CopperChestBlock copperChestBlock) {
                    copperChestList.add(copperChestBlock);
                }
            }
            initCopperChestList = true;
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isClientSide()) {
            initiateBlockLists(level);
            level.scheduleTick(pos, this, 0);

            if (level.getGameTime() % 20 == 0) {
                initiateTickToSides(level, pos, false);
                BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();

                for (Direction direction : Direction.values()) {
                    if (direction == Direction.UP || direction == Direction.DOWN) continue;
                    BlockPos relativePos = pos.relative(direction);
                    if (isAir(relativePos, level)) {
                        boolean skip = false;
                        for (int step = 0; step < 4; step++) {
                            BlockState check = level.getBlockState(relativePos.below(step));
                            if (check.is(VWBlocks.FARMLAND_PLACER) || check.is(Blocks.FARMLAND) || check.is(BlockTags.CROPS) || check.is(BlockTags.LANTERNS) || check.is(Blocks.DEEPSLATE_BRICK_SLAB)) {
                                skip = true;
                                break;
                            }
                        }
                        if (skip) continue;
                        level.setBlockAndUpdate(relativePos, deepslate);
                    }
                }
                if (level.getBlockState(pos.above()).isAir()) {

                    if (random.nextFloat() < 0.1f) {
                        convertToWaterSource(level, pos);

                    } else {
                        float chance = level.getLightEngine().getRawBrightness(pos.above(), 0) <= 10 || !level.canSeeSky(pos.above()) ? 0.2f : 0.1f;
                        if (random.nextFloat() < chance) {
                            boolean valid = false;
                            for (BlockState block : level.getBlockStates(new AABB(pos).inflate(3)).toList()) {
                                if (block.is(BlockTags.LANTERNS)) {
                                    valid = true;
                                    break;
                                }
                            }
                            if (valid) {
                                placeCrops(level, pos, random);
                                return;
                            }

                            level.setBlockAndUpdate(pos, Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState());

                            if (random.nextDouble() < 0.01) {
                                CopperChestBlock chestBlock = copperChestList.get(random.nextInt(copperChestList.size()));
                                if (chestBlock == null) return;
                                level.setBlockAndUpdate(pos.above(), chestBlock.defaultBlockState());
                            } else {
                                LanternBlock lantern = lanternList.get(random.nextInt(lanternList.size()));
                                if (lantern == null) return;
                                level.setBlockAndUpdate(pos.above(), lantern.defaultBlockState());
                            }

                        } else {
                            placeCrops(level, pos, random);
                        }
                    }
                } else {
                    level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
                }
            }
        }
    }
    private static void placeCrops(ServerLevel level, BlockPos pos, RandomSource random) {
        boolean valid = false;
        for (BlockState block : level.getBlockStates(new AABB(pos).inflate(3)).toList()) {
            if (block.is(BlockTags.LANTERNS)) {
                valid = true;
                break;
            }
        }
        if (level.getLightEngine().getRawBrightness(pos.above(), 0) > 10 || level.canSeeSky(pos.above())) {
            valid = true;
        }
        if (!valid) return;
        level.setBlockAndUpdate(pos, Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, random.nextInt(FarmlandBlock.MAX_MOISTURE)));
        if (isAir(pos.above(), level)) {
            Block randomCrop = cropList.get(random.nextInt(cropList.size()));
            if (!(randomCrop instanceof CropBlock cropBlock)) return;

            level.setBlockAndUpdate(pos.above(), cropBlock.defaultBlockState());

            int growth = random.nextInt(cropBlock.getMaxAge());
            for (int i = 0; i < growth; i++) {
                BlockState cropState = level.getBlockState(pos.above());
                if (cropState.getBlock() != cropBlock || cropBlock.isMaxAge(cropState)) break;
                cropBlock.growCrops(level, pos.above(), cropState);
            }
        }
    }
    private static void convertToWaterSource(ServerLevel level, BlockPos pos) {
        boolean surroundedByBlock = !isAir(pos.north(), level) && !isAir(pos.south(), level) && !isAir(pos.east(), level) && !isAir(pos.west(), level);
        if (surroundedByBlock) {
            BlockState state = level.getRandom().nextFloat() < 0.95f ?
                    Blocks.DEEPSLATE_BRICK_SLAB
                            .defaultBlockState()
                            .setValue(SlabBlock.WATERLOGGED, true)
                            .setValue(SlabBlock.TYPE, SlabType.TOP)
                    : VWBlocks.VERIXIUM_FLUID.defaultBlockState();
            level.setBlockAndUpdate(pos, state);
        }
    }
    private static FarmlandPlacerBlock getCropBlock(BlockPos pos, ServerLevel level) {
        return level.getBlockState(pos).getBlock() instanceof FarmlandPlacerBlock ? (FarmlandPlacerBlock) level.getBlockState(pos).getBlock() : null;
    }
    private static boolean isAir(BlockPos pos, ServerLevel level) {
        return level.getBlockState(pos).isAir();
    }
    private static void initiateTickToSides(ServerLevel level, BlockPos pos, boolean stop) {
        for (Direction direction : Direction.values()) {
            BlockPos relativePos = pos.relative(direction);
            FarmlandPlacerBlock crop = getCropBlock(relativePos, level);
            forceTick(crop, level, relativePos);

            if (!stop) initiateTickToSides(level, relativePos, true);
        }
    }
    private static void forceTick(FarmlandPlacerBlock block, ServerLevel level, BlockPos pos) {
        if (block == null) return;
        level.scheduleTick(pos, block, 0);
    }
}
