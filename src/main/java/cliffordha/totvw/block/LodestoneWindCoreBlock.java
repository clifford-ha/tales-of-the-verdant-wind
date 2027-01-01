package cliffordha.totvw.block;

import cliffordha.totvw.block.entity.LodestoneWindCoreBlockEntity;
import cliffordha.totvw.registry.*;
import cliffordha.totvw.tag.VWItemTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

import static cliffordha.totvw.block.entity.LodestoneWindCoreBlockEntity.*;
import static cliffordha.totvw.registry.VWEnchantments.entityEnchantmentLVL;
import static cliffordha.totvw.util.MessageSender.*;

@SuppressWarnings("NullableProblems")
public class LodestoneWindCoreBlock extends BaseEntityBlock {
    public static final MapCodec<LodestoneWindCoreBlock> CODEC = MapCodec.unit(() -> new LodestoneWindCoreBlock(Properties.of()));

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public LodestoneWindCoreBlock(Properties properties) {
        super(properties);
    }

    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(ACTIVE, false).setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVE);
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience, @Nullable Entity breaker) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof LodestoneWindCoreBlockEntity core)) return;
        int energy = core.getAttachedOrElse(WIND_ENERGY, 0);
        if (energy > 0) {
            int residue = (int) Math.max(Math.floor((double) energy / 350) * 0.80f, 0);
            if (residue <= 1) return;
            popResource(level, pos, new ItemStack(VWItems.VERIXIUM_POWDER, residue));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof LodestoneWindCoreBlockEntity core)) return;
        if (state.getValue(ACTIVE)) {
            int bound = random.nextIntBetweenInclusive(14, 18);
            if (level.getGameTime() % 20 * bound == 0) {
                float pitch = random.nextIntBetweenInclusive(20, 100) * 0.01f;
                level.playLocalSound(pos, VWSounds.LODESTONE_WIND_CORE_AMBIENT, SoundSource.BLOCKS, 0.1f, pitch, false);
            }
            float randomPos = level.getRandom().nextFloat();
            if (core.getAttachedOrElse(WIND_ENERGY, 0) < 60000) {
                level.addParticle(VWParticles.VERIXIUM_POWDER_RAIN,
                        pos.getX() + randomPos, pos.getY() + 1, pos.getZ() + randomPos, 0.0D, 0.0D, 0.0D);
            } else {
                for (Direction direction : Direction.values()) {
                    if (level.getBlockState(pos.relative(direction)).isAir()) {
                        level.addParticle(VWParticles.VERIXIUM_POWDER_RAIN,
                                pos.relative(direction).getX() + randomPos, pos.relative(direction).getY() + 1, pos.relative(direction).getZ() + randomPos, 0.0D, 0.0D, 0.0D);
                    }
                }
            }
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof LodestoneWindCoreBlockEntity core)) return InteractionResult.PASS;
        boolean onSwitch = entityEnchantmentLVL(player, EquipmentSlot.CHEST, VWEnchantments.BENEDICTION_OF_THE_VERDANT_MOUNTAINS) > 0 && itemStack.isEmpty();

        int energy = core.getAttachedOrElse(LodestoneWindCoreBlockEntity.WIND_ENERGY, 0);
        if (onSwitch || itemStack.is(VWItems.VERIXIUM_PAPER)) {
            if (!level.isClientSide()) {
                BlockState activeState = state.cycle(ACTIVE);
                level.setBlockAndUpdate(pos, activeState);
                if (activeState.getValue(ACTIVE)) {
                    level.scheduleTick(pos, this, 20);
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (itemStack.is(VWItemTags.LODESTONE_WIND_CORE_ENERGY_SOURCES) && state.getValue(ACTIVE)) {
            if (energy >= ENERGY_LIMIT) {
                sendToChat(player, true, "Maximum amount of energy already reached!");
                return InteractionResult.SUCCESS;
            }

            if (!level.isClientSide()) {
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
                int amount;
                if (itemStack.is(VWItems.VERIXIUM_POWDER)) {
                    amount = 350;
                } else if (itemStack.is(VWBlocks.VERIXIUM_POWDER_BLOCK.asItem())) {
                    amount = 3150;
                } else if (itemStack.is(Items.WIND_CHARGE)) {
                    amount = 75;
                } else amount = 0;

                if (amount == 0) return InteractionResult.PASS;

                addEnergy(core, amount);
                int stat = energy + amount;
                sendToChat(player, getIndicatorColor(core), true, "Lodestone Wind Core: " + Math.min(ENERGY_LIMIT, stat) + " energy");
            }

            level.playSound(null, pos, SoundEvents.SAND.placeSound().get(), SoundSource.BLOCKS);

            return InteractionResult.SUCCESS;
        }

        if (itemStack.isEmpty() && state.getValue(ACTIVE)) {
            if (energy > 0) {
                sendToChat(player, getIndicatorColor(core), true, "Lodestone Wind Core: " + core.getAttachedOrElse(WIND_ENERGY, 0) + " energy remaining.");
            } else {
                sendToChat(player, true, "Needs an energy entityID to function.");
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public static int getIndicatorColor(BlockEntity entity) {
        int current = entity.getAttachedOrElse(WIND_ENERGY, 0);
        if (current < 250) {
            return VWColors.INDICATOR_20;
        } else if (current < 500) {
            return VWColors.INDICATOR_40;
        } else if (current < 1000) {
            return VWColors.INDICATOR_60;
        } else if (current < 2000) {
            return VWColors.INDICATOR_80;
        }
        return VWColors.INDICATOR_100;
    }


    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof LodestoneWindCoreBlockEntity core)) return;
        if (state.getValue(ACTIVE)) {
            int energy = core.getAttachedOrElse(WIND_ENERGY, 0);
            if (energy > 0) {
                int deviation = random.nextIntBetweenInclusive(0, 10);
                int newEnergy = energy - deviation;
                if (newEnergy < 0) newEnergy = 0;
                core.setAttached(WIND_ENERGY, newEnergy);
            }
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(ACTIVE) && random.nextDouble() < 0.75) {
            level.setBlockAndUpdate(pos, state.cycle(ACTIVE));
        }
        super.randomTick(state, level, pos, random);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(ACTIVE);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new LodestoneWindCoreBlockEntity(worldPosition, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
        BlockEntityTicker ticker;
        if (level instanceof ServerLevel serverLevel) {
            ticker = createTickerHelper(
                    type,
                    VWBlockEntityTypes.LODESTONE_WIND_CORE,
                    (inner, pos, state, entity)
                            -> LodestoneWindCoreBlockEntity.serverTick(serverLevel, state.getValue(ACTIVE), entity)
            );
        } else {
            ticker = null;
        }
        return ticker;
    }
}