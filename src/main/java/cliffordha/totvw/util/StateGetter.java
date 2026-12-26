package cliffordha.totvw.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

public class StateGetter {
    public static @Nullable Player resolveRecipient(Entity entity) {
        return switch (entity) {
            case Player player -> player;
            case Wolf wolf when wolf.getOwner() instanceof Player player -> player;
            case null, default -> null;
        };
    }

    public static boolean isInBiome(LivingEntity entity, TagKey<Biome> biome) {
        return entity.level().getBiome(entity.blockPosition()).is(biome);
    }
    public static boolean isInBiome(LivingEntity entity, ResourceKey<Biome> biome) {
        return entity.level().getBiome(entity.blockPosition()).is(biome);
    }
    public static boolean isInBiome(LevelAccessor level, BlockPos pos, TagKey<Biome> biome) {
        return level.getBiome(pos).is(biome);
    }
    public static boolean isDimension(LivingEntity entity, ResourceKey<Level> dimension) {
        return entity.level().dimension().equals(dimension);
    }
    public static boolean isDimension(ServerLevel level, ResourceKey<Level> dimension) {
        return level.dimension().equals(dimension);
    }
    public static boolean isSameDimension(LivingEntity from, LivingEntity to) {
        return from.level().dimension().equals(to.level().dimension());
    }

    public static boolean isSolidBelow(BlockPos pos, LevelAccessor level) {
        return !level.getBlockState(pos).isAir();
    }
    public static boolean isBlockState(LevelAccessor level, BlockPos pos, Block block) {
        return level.getBlockState(pos).is(block);
    }

    public static String getEntityID(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }
    public static boolean isEqualEntityID(String test, Entity type) {
        return getEntityID(type).equals(test);
    }

    /** note: generic **/
    public static RandomSource random = RandomSource.create();

    public static boolean isDifficulty(LevelAccessor level, Difficulty difficulty) {
        return level.getDifficulty() == difficulty;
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

    public static int setDifficultyBasedValue(LevelAccessor level, int peacefulCD, int easyCD, int normalCD, int hardCD) {
        int finalCD;
        switch (level.getDifficulty()) {
            case PEACEFUL -> finalCD = peacefulCD;
            case EASY -> finalCD = easyCD;
            case NORMAL -> finalCD = normalCD;
            default -> finalCD = hardCD;
        }
        return finalCD;
    }
    public static int cooldownFromBase(LevelAccessor level, int base, float... reductions) {
        int finalCD;
        switch (level.getDifficulty()) {
            case PEACEFUL -> finalCD = Mth.ceil(base * 0.7f);
            case EASY -> finalCD = Mth.ceil(base * 0.85);
            case NORMAL -> finalCD = base;
            default -> finalCD = Mth.ceil(base * 1.3f);
        }
        if (reductions.length == 0) {
            return finalCD;
        }
        return Mth.ceil(finalCD * reductions[0]);
    }
    public static float setDifficultyBasedValue(LevelAccessor level, float peacefulCD, float easyCD, float normalCD, float hardCD) {
        float finalCD;
        switch (level.getDifficulty()) {
            case PEACEFUL -> finalCD = peacefulCD;
            case EASY -> finalCD = easyCD;
            case NORMAL -> finalCD = normalCD;
            default -> finalCD = hardCD;
        }
        return finalCD;
    }

    public static AABB scanArea(Entity entity, int range) {
        return entity.getBoundingBox().inflate(range);
    }
    private static boolean isWater(BlockState state) {
        return state.getFluidState().is(Fluids.WATER);
    }
}