package cliffordha.totvw.fluid;

import cliffordha.totvw.registry.VWBlocks;
import cliffordha.totvw.registry.VWParticles;
import cliffordha.totvw.tag.VWBiomeTags;
import cliffordha.totvw.util.ExtUtil;

import cliffordha.totvw.util.RK;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;

import java.util.Optional;
import java.util.OptionalDouble;

import static cliffordha.totvw.util.ExtUtil.*;

public class VerixiumFluid extends FlowingFluid {
    private static final Direction[] ALL_DIRECTIONS = { Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN, Direction.UP};

    public VerixiumFluid() {
        super(
                Fluid.Properties.of()
                        .bucketItem(RK.create("verixium_fluid_bucket"))
                        .drag(0.6f)
                        .fogType(FogType.ATMOSPHERIC)
                        .supportsBoats()

        );
    }

    @Override
    public void animateTick(final Level level, final BlockPos pos, final FluidState fluidState, final RandomSource random) {
        double glowX = (double)pos.getX() + random.nextDouble() * 9.0 - 3.0;
        double glowY = (double)pos.getY() + random.nextDouble() * 3.0;
        double glowZ = (double)pos.getZ() + random.nextDouble() * 9.0 - 3.0;

        if (random.nextDouble() <= 0.1) {
            level.addParticle(VWParticles.VERDANT_BIOMES_AMBIENCE, glowX, glowY, glowZ, 3D, 1D, 3D);
        }
    }

    @Override
    public void tick(ServerLevel level, BlockPos pos, BlockState blockState, FluidState fluidState) {
        level.scheduleTick(pos, this, 20);
        convertToDeepslate(level, pos);

        double randomD = level.getRandom().nextDouble();
        float randomF = level.getRandom().nextFloat();
        if (ExtUtil.isInBiome(level, pos, BiomeTags.IS_NETHER) && randomF < 0.33f) {
            level.destroyBlock(pos, false);
            level.addParticle(ParticleTypes.SMOKE, (double)pos.getX() + randomD, (double)pos.getY() + randomD, (double)pos.getZ() + randomD, 0.0F, 0.0F, 0.0F);
            level.playLocalSound(pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.2F + randomF * 0.2F, 0.9F + randomF * 0.15F, false);
        }
        super.tick(level, pos, blockState, fluidState);
    }

    @Override
    protected void randomTick(ServerLevel level, BlockPos pos, FluidState fluidState, RandomSource random) {
        if (random.nextFloat() < 0.33f) transformAdjacentBlocks(level, pos);
        super.randomTick(level, pos, fluidState, random);
    }

    @Override
    protected boolean isRandomlyTicking() {return true;}

    private static void convertToDeepslate(ServerLevel level, BlockPos pos) {
        for (Direction direction : ALL_DIRECTIONS) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (neighborState.is(Blocks.WATER)) {
                sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()), level, pos, 6);
                level.setBlock(neighborPos, Blocks.DEEPSLATE.defaultBlockState(), Block.UPDATE_CLIENTS);
                level.playSound(null, pos, SoundEvents.DEEPSLATE.breakSound().get(), SoundSource.AMBIENT, 0.2F + level.getRandom().nextFloat() * 0.2F, 0.9F + level.getRandom().nextFloat() * 0.15F);
            } else if (neighborState.is(Blocks.LAVA)) {
                sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()), level, pos, 6);
                level.setBlock(neighborPos, Blocks.DEEPSLATE.defaultBlockState(), Block.UPDATE_CLIENTS);
                level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.AMBIENT, 0.2F + level.getRandom().nextFloat() * 0.2F, 0.9F + level.getRandom().nextFloat() * 0.15F);
            }
        }
    }
    private static void transformAdjacentBlocks(ServerLevel level, BlockPos pos) {
        double xx = pos.getX();
        double yy = (double)pos.getY() + (double)1.0F;
        double zz = pos.getZ();
        float random = level.getRandom().nextFloat();

        for (Direction direction : ALL_DIRECTIONS) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (neighborState.is(Blocks.GLASS) && random < 0.67f) {
                level.setBlock(neighborPos, VWBlocks.IRIDESCENT_GLASS.defaultBlockState(), Block.UPDATE_CLIENTS);
                level.addParticle(ParticleTypes.GUST_EMITTER_LARGE, xx, yy, zz, 0.0F, 0.0F, 0.0F);
                level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.AMBIENT, 0.2F + level.getRandom().nextFloat() * 0.2F, 0.9F + level.getRandom().nextFloat() * 0.15F);
            } else if (neighborState.is(Blocks.GLASS_PANE) && random < 0.67f) {
                level.setBlock(neighborPos, VWBlocks.IRIDESCENT_GLASS_PANE.defaultBlockState(), Block.UPDATE_CLIENTS);
                level.addParticle(ParticleTypes.GUST_EMITTER_LARGE, xx, yy, zz, 0.0F, 0.0F, 0.0F);
                level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.AMBIENT, 0.2F + level.getRandom().nextFloat() * 0.2F, 0.9F + level.getRandom().nextFloat() * 0.15F);
            }
        }
    }

    @Override
    public ParticleOptions getDripParticle() {
        return VWParticles.VERDANT_BIOMES_AMBIENCE;
    }

    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction) {
        return false;
    }

    @Override
    protected boolean canConvertToSource(ServerLevel world) {
        float random = world.getRandom().nextFloat();
        if (random < 0.007f) {
            return world.getGameRules().get(GameRules.WATER_SOURCE_CONVERSION);
        } else {
            return false;
        }
    }

    @Override
    protected void beforeDestroyingBlock(final LevelAccessor level, final BlockPos pos, final BlockState state) {
        BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, blockEntity);
    }

    @Override
    protected void entityInside(Level world,  BlockPos pos,  Entity entity, InsideBlockEffectApplier handler) {
        handler.apply(InsideBlockEffectType.EXTINGUISH);
        handler.apply(InsideBlockEffectType.CLEAR_FREEZE);

        if (!(world instanceof ServerLevel) || !(entity instanceof LivingEntity livingEntity)) return;

        if (world.getGameTime() % 60 == 0) {
            if (ExtUtil.isInBiome(livingEntity, VWBiomeTags.IS_VERDANT_BIOMES)) {
                if (livingEntity.is(EntityTypeTags.UNDEAD) || livingEntity.is(EntityTypeTags.ILLAGER)) return;
                if (livingEntity.hasEffect(MobEffects.WITHER)) {
                    livingEntity.removeEffect(MobEffects.POISON);
                    livingEntity.removeEffect(MobEffects.WITHER);
                }
            }
            whoIsThis(livingEntity);
        }
    }
    public static int setTime(int min,  int sec) {
        return ((min * (20 * 60)) + (sec * 20));
    }
    private static void whoIsThis(LivingEntity entity) {
        int bossTime;
        int bossAmp;
        int time;
        int amplifier;
        if (entity.level().getBiome(entity.blockPosition()).is(VWBiomeTags.IS_VERDANT_BIOMES)) {
            bossTime = 90;
            bossAmp = 1;
            time = 12;
            amplifier = 0;
        } else {
            bossTime = 40;
            bossAmp = 0;
            time = 3;
            amplifier = -1;
        }
        switch (entity) {
            case Warden warden -> {
                addHiddenEffect(warden, MobEffects.WITHER, bossTime, bossAmp);
                if ((warden.level().getDifficulty() == Difficulty.HARD)) return;
                evaluateSlowness(warden);
            }
            case Player player -> {
                addHiddenEffect(player, MobEffects.REGENERATION, time, amplifier);
                if (player.isCreative() || player.isSpectator()) return;
                evaluateSlowness(player);
            }
            case Wolf wolf -> {
                addHiddenEffect(wolf, MobEffects.REGENERATION, Mth.ceil(time * 1.4), amplifier);
                if (wolf.isBaby()) return;
                evaluateSlowness(wolf);
            }
            case Sniffer sniffer -> addHiddenEffect(sniffer, MobEffects.REGENERATION, time, amplifier);
            case Villager villager -> {
                addHiddenEffect(villager, MobEffects.REGENERATION, Mth.ceil(time * 1.2), amplifier);
                if (villager.isBaby()) return;
                evaluateSlowness(villager);
            }
            case WanderingTrader wanderingTrader -> {
                addHiddenEffect(wanderingTrader, MobEffects.REGENERATION, Mth.ceil(time * 1.2), amplifier);
                if (wanderingTrader.isBaby()) return;
                evaluateSlowness(wanderingTrader);
            }
            default -> {
                evaluateSlowness(entity);
                if (entity.is(EntityTypeTags.UNDEAD)) return;
                addHiddenEffect(entity, MobEffects.REGENERATION, time, amplifier);
            }
        }
    }
    private static void evaluateSlowness(LivingEntity livingEntity) {
        int defaultDuration;
        int defaultAmp;
        boolean inVerdantBiome = isInBiome(livingEntity, VWBiomeTags.IS_VERDANT_BIOMES);
        boolean inForest = isInBiome(livingEntity, BiomeTags.IS_FOREST);
        boolean inEnd = isDimension(livingEntity, Level.END);
        if (inVerdantBiome) {
            defaultDuration = 3;
            defaultAmp = 0;
        } else if (inForest) {
            defaultDuration = 30;
            defaultAmp = 0;
        } else if (inEnd) {
            defaultDuration = 12;
            defaultAmp = 1;
        } else {
            defaultDuration = 45;
            defaultAmp = 2;
        }
        addHiddenEffect(livingEntity, MobEffects.SLOWNESS, defaultDuration, defaultAmp);
    }

    @Override
    protected int getSlopeDistance(LevelReader level, BlockPos pos, int pass, Direction from, BlockState state, SpreadContext context) {
        return 1;
    }

    @Override
    public OptionalDouble dripstoneTransferProbability() {
        return OptionalDouble.of(0.02);
    }

    @Override
    protected int getSpreadDelay(Level level, BlockPos pos, FluidState oldFluidState, FluidState newFluidState) {
        return 2;
    }

    @Override
    public boolean canEntitySprintInFluid(LivingEntity entity) {
        return false;
    }

    @Override
    protected int getSlopeFindDistance(LevelReader world) {
        return 2;
    }

    @Override
    protected  BlockState createLegacyBlock( FluidState state) {
        return VWBlocks.VERIXIUM_FLUID.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state)); }

    @Override
    public int getDropOff(LevelReader world) {
        return 1;
    }

    @Override
    public int getTickDelay(LevelReader world) {
        return 5;
    }

    @Override
    protected float getExplosionResistance() {
        return 100.0F;
    }

    @Override
    public  Optional<SoundEvent> getPickupSound() {
        return Optional.of(SoundEvents.BUCKET_FILL);
    }
}