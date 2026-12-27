package cliffordha.totvw.block;

import cliffordha.totvw.config.VWConfig;
import cliffordha.totvw.datagen.VWDamageTypes;
import cliffordha.totvw.attachment.WakingFog;
import cliffordha.totvw.util.EffectManager;
import cliffordha.totvw.util.TextPopup;
import cliffordha.totvw.enchantment.ArcticWindsEffect;
import cliffordha.totvw.registry.*;
import cliffordha.totvw.attachment.VWAttachment;
import cliffordha.totvw.attachment.entity.PlayerAttachment;
import cliffordha.totvw.attachment.entity.VillagerAttachment;
import cliffordha.totvw.attachment.entity.WolfAttachment;
import cliffordha.totvw.tag.VWBiomeTags;
import cliffordha.totvw.tag.VWEntityTypeTags;
import cliffordha.totvw.tag.VWItemTags;
import cliffordha.totvw.worldgen.dimension.VWDimensions;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static cliffordha.totvw.registry.VWEnchantments.entityEnchantmentLVL;
import static cliffordha.totvw.util.EffectManager.*;
import static cliffordha.totvw.util.MessageSender.*;
import static cliffordha.totvw.util.StateGetter.*;

public class LodestoneWindCoreBlock extends Block {
    public static final MapCodec<LodestoneWindCoreBlock> CODEC = MapCodec.unit(() -> new LodestoneWindCoreBlock(Properties.of()));
    private static final int ENERGY_LIMIT = 100000;
    private static final int STRONG_THRESHOLD = 60000;

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final IntegerProperty WIND_ENERGY = IntegerProperty.create("wind_energy", 0, ENERGY_LIMIT);

    private static final AttributeModifier.Operation ADD = AttributeModifier.Operation.ADD_VALUE;

    public LodestoneWindCoreBlock(Properties properties) {
        super(properties);
    }

    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(ACTIVE, false).setValue(WIND_ENERGY, 0).setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVE, WIND_ENERGY);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(ACTIVE)) {
            int bound = random.nextIntBetweenInclusive(14, 18);
            if (level.getGameTime() % 20 * bound == 0) {
                float pitch = random.nextIntBetweenInclusive(20, 100) * 0.01f;
                level.playLocalSound(pos, VWSounds.LODESTONE_WIND_CORE_AMBIENT, SoundSource.BLOCKS, 0.1f, pitch, false);
            }
            float randomPos = level.getRandom().nextFloat();
            if (state.getValue(WIND_ENERGY) < STRONG_THRESHOLD) {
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
        String pName = player.getPlainTextName();
        boolean onSwitch = entityEnchantmentLVL(player, EquipmentSlot.CHEST, VWEnchantments.BENEDICTION_OF_THE_VERDANT_MOUNTAINS) > 0 && itemStack.isEmpty();

        if (onSwitch || itemStack.is(VWItems.VERIXIUM_PAPER)) {
            if (!level.isClientSide()) {
                BlockState activeState = state.cycle(ACTIVE);
                level.setBlockAndUpdate(pos, activeState);
                if (activeState.getValue(ACTIVE)) {
                    level.scheduleTick(pos, this, 20);
                }
                String stat = level.getBlockState(pos).getValue(ACTIVE) ? "activated" : "deactivated";
                sendToLogger(LOG_ENERGY_UPDATES, "A core at " + getStringPos(pos) + " has been " + stat + " by " + pName + ".");
            }
            return InteractionResult.SUCCESS;
        }

        if (itemStack.is(VWItemTags.LODESTONE_WIND_CORE_ENERGY_SOURCES) && state.getValue(ACTIVE)) {
            if (state.getValue(WIND_ENERGY) >= ENERGY_LIMIT) {
                sendToChat(player, true, "Maximum amount of energy already reached!");
                return InteractionResult.SUCCESS;
            }

            if (!level.isClientSide()) {
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
                int energy;
                if (itemStack.is(VWItems.VERIXIUM_POWDER)) {
                    energy = 350;
                } else if (itemStack.is(VWBlocks.VERIXIUM_POWDER_BLOCK.asItem())) {
                    energy = 3150;
                } else if (itemStack.is(Items.WIND_CHARGE)) {
                    energy = 75;
                } else energy = 0;

                if (energy == 0) return InteractionResult.PASS;

                addEnergy((ServerLevel) level, pos, state, energy);
                int stat = state.getValue(WIND_ENERGY) + energy;
                sendToChat(player, getIndicatorColor(state), true, "Lodestone Wind Core: " + Math.min(ENERGY_LIMIT, stat) + " energy");
            }

            level.playSound(null, pos, SoundEvents.SAND.placeSound().get(), SoundSource.BLOCKS);

            return InteractionResult.SUCCESS;
        }

        if (itemStack.isEmpty() && state.getValue(ACTIVE)) {
            if (state.getValue(WIND_ENERGY) > 0) {
                sendToChat(player, getIndicatorColor(state), true, "Lodestone Wind Core: " + state.getValue(WIND_ENERGY) + " energy remaining.");
            } else {
                sendToChat(player, true, "Needs an energy source to function.");
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static int getIndicatorColor(BlockState state) {
        int current = state.getValue(WIND_ENERGY);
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
    private static void addEnergy(ServerLevel level, BlockPos pos, BlockState state, int value) {
        int compute = state.getValue(WIND_ENERGY) + value;
        int getStat = Math.min(compute, ENERGY_LIMIT);
        level.setBlockAndUpdate(pos, state.setValue(WIND_ENERGY, getStat));
    }
    private static void depleteEnergy(ServerLevel level, BlockPos pos, BlockState state, int value) {
        int compute = state.getValue(WIND_ENERGY) - value;
        int getStat = Math.max(compute, 0);
        level.setBlockAndUpdate(pos, state.setValue(WIND_ENERGY, getStat));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(ACTIVE) && !level.isClientSide()) {
            level.scheduleTick(pos, this, 0);
            // notes: game time based on schedule tickDelay

            int deviation = random.nextIntBetweenInclusive(0, 10);

            if (state.getValue(WIND_ENERGY) < 50) {
                rechargeEnergy(level, pos, state);
            }

            if (state.getValue(WIND_ENERGY) > 0) {
                processEnergyConsumption(level, pos, state);

                if (tickInterval(level, 30 + deviation)) {
                    if (random.nextFloat() > 0.6f) return;
                    randomPositiveEffects(level, state, pos);
                    randomNegativeEffects(level, state, pos);
                }

                if (tickInterval(level, 10)) {
                    scanAndApplyEffects(level, state, pos);
                }

                if (tickInterval(level, 3)) {
                    if (random.nextBoolean()) {
                        removeImplodedStatus(level, state, pos);
                    }
                    if (random.nextFloat() < 0.03f && state.getValue(WIND_ENERGY) > 2000) {
                        transformToVerdantType(level, pos, state);
                    }
                }

                boolean mobGrief = level.getServer().getGameRules().get(GameRules.MOB_GRIEFING);

                if (tickInterval(level, 1)) {
                    showRemainingEnergy(level, pos);

                    if (mobGrief) {
                        List<Ravager> ravagers = level.getEntitiesOfClass(Ravager.class, scanner(pos, 24), e -> e.getTarget() == null);
                        for (Ravager ravager : ravagers) {
                            ravager.getNavigation().moveTo(pos.getX(), pos.getY() - 1, pos.getZ(), 2, 1.4);
                            break;
                        }
                    }
                }
                if (mobGrief && level.getGameTime() % 10 == 0) {
                    List<Ravager> ravagers = level.getEntitiesOfClass(Ravager.class, new AABB(pos).inflate(1), e -> e.getTarget() == null);
                    if (!ravagers.isEmpty()) {
                        level.destroyBlock(pos, true);
                    }
                }
            }

            if (tickInterval(level, 5) && state.getValue(WIND_ENERGY) <= 0 && random.nextFloat() < 0.5f) {
                level.setBlockAndUpdate(pos, state.setValue(ACTIVE, false));
                sendToLogger(LOG_ENERGY_UPDATES, "A core at " + getStringPos(pos) + " has been deactivated due to lack of energy.");
            }
        }
    }

    private static void processEnergyConsumption(ServerLevel level, BlockPos pos, BlockState state) {
        int additionalEnergyLoss = level.getDifficulty() == Difficulty.HARD ? 5 : 0;
        if (tickInterval(level, 10)) {
            int rate;

            if (isDimension(level, VWDimensions.OVERWORLD) || isDimension(level, VWDimensions.NOLAYAN_LEVEL_KEY)) {
                if (isInBiome(level, pos, VWBiomeTags.IS_VERDANT_FOREST)) {
                    rate = 2;
                } else if (level.getBiome(pos).value().getBaseTemperature() > 1.98f) {
                    rate = 15;
                } else if (isInBiome(level, pos, BiomeTags.IS_FOREST)) {
                    rate = 5;
                } else {
                    rate = 10;
                }
            } else if (isDimension(level, VWDimensions.NETHER)) {
                boolean hasCooler = level.getBlockState(pos.below()).is(BlockTags.ICE);
                if (hasCooler) {
                    rate = 10;
                } else {
                    rate = 25;
                }
            } else {
                rate = 10;
            }

            int finalRate= rate + additionalEnergyLoss;

            // Standard rates may apply... Meralco yarn??
            depleteEnergy(level, pos, state, finalRate);
            sendToLogger(LOG_RECORD, "Energy consumed: " + finalRate);
        }
    }

    private static AABB scanner(BlockPos pos, int bound) {
        int yBound = Math.max((int) (bound * 0.75f), 1);
        return new AABB(pos.getX() - bound, pos.getY() - yBound, pos.getZ() - bound, pos.getX() + bound, pos.getY() + yBound, pos.getZ() + bound);
    }

    private void applyDangerousPulse(ServerLevel level, BlockState state, BlockPos pos) {
        AABB dangerousRange = scanner(pos, 3);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, dangerousRange, test ->
                !test.is(VWEntityTypeTags.IGNORES_STRONG_WIND_CORE_PULSE) && !test.is(EntityTypeTags.BOAT));
        float pulse = state.getValue(WIND_ENERGY) * 0.000095f;
        for (LivingEntity entity : entities) {
            boolean hasStrongProtection = entityEnchantmentLVL(entity, EquipmentSlot.CHEST, VWEnchantments.BENEDICTION_OF_THE_VERDANT_MOUNTAINS) > 0
                    || entityEnchantmentLVL(entity, Enchantments.PROTECTION) > 3
                    || entityEnchantmentLVL(entity, Enchantments.BLAST_PROTECTION) > 2;
            if (hasStrongProtection) return;

            if (entity instanceof Player player) {
                applyDangerousPulseToPlayer(level, player, pulse);
            } else {
                entity.hurtServer(level, VWDamageTypes.lodestoneWindCorePulse(level), pulse + entity.getMaxHealth() * 0.15f);
            }
        }
    }
    private void applyDangerousPulseToPlayer(ServerLevel level, Player player, float pulse) {
        if (player.isCreative() || player.isSpectator()) return;
        String dangerousPulseStamp = String.format("%.8s", player.getStringUUID()) + "-" + player.getPlainTextName() + "-dangerousPulse";
        if (!player.entityTags().contains(dangerousPulseStamp)) {
            sendToChat(player, VWColors.BLOODLUST, false, "You are dangerously close to a strongly energized Wind Core!");
            player.entityTags().add(dangerousPulseStamp);
        } else {
            player.entityTags().remove(dangerousPulseStamp);
        }
        player.hurtServer(level, VWDamageTypes.lodestoneWindCorePulse(level), pulse + player.getMaxHealth() * 0.15f);
    }

    private void scanAndApplyEffects(ServerLevel level, BlockState state, BlockPos pos) {
        double rangeMultiplier = state.getValue(WIND_ENERGY) > STRONG_THRESHOLD ? 1.5 : 1;
        AABB standardRange = scanner(pos, Mth.ceil(24 * rangeMultiplier));
        AABB monsterRange = scanner(pos, Mth.ceil(32 * rangeMultiplier));
        AABB shortRange = scanner(pos, Mth.ceil(16 * rangeMultiplier));
        int maxEntity = state.getValue(WIND_ENERGY) > STRONG_THRESHOLD ? 32 : 18;

        int duration = Mth.ceil(9 * rangeMultiplier);

        float heal = isDifficulty(level, Difficulty.HARD) ? 2.0f : 6.0f;

        if (state.getValue(WIND_ENERGY) > STRONG_THRESHOLD) applyDangerousPulse(level, state, pos);

        List<Wolf> wolves = level.getEntitiesOfClass(
                Wolf.class,
                standardRange
        ).stream().limit(maxEntity).toList();

        for (Wolf wolf : wolves) {
            int amp = wolf.isBaby() ? 2 : 0;
            wolf.heal(heal);

            addEffect(wolf, MobEffects.STRENGTH, duration, 0);
            addEffect(wolf, MobEffects.RESISTANCE, duration, amp);
            maybeClearBadEffects(level, wolf);

            VWParticles.showBlessingParticle(wolf, 2);
        }


        List<Player> players = level.getEntitiesOfClass(
                Player.class,
                standardRange,
                test -> test.gameMode() == GameType.SURVIVAL
                        && test.getAttachedOrElse(PlayerAttachment.WOLF_ATROCITY_COUNT, 0) < 20
                        && test.getAttachedOrElse(PlayerAttachment.VILLAGER_ATROCITY_COUNT, 0) < 40
        ).stream().limit(maxEntity).toList();

        for (Player player : players) {
            addEffect(player, MobEffects.STRENGTH, duration, 0);
            maybeClearBadEffects(level, player);
            player.heal(heal);
            VWParticles.showBlessingParticle(player, 0);
        }


        List<Villager> villagers = level.getEntitiesOfClass(
                Villager.class,
                standardRange
        ).stream().limit(maxEntity).toList();

        for (Villager villager : villagers) {
            int amp = villager.isBaby() ? 2 : 0;
            villager.heal(heal);

            addEffect(villager, MobEffects.ABSORPTION, duration, 0);
            addEffect(villager, MobEffects.RESISTANCE, duration, amp);
            maybeClearBadEffects(level, villager);

            VWParticles.showBlessingParticle(villager, 2);

            boolean isCorrectVillager = villager.getAttachedOrElse(VillagerAttachment.IS_VERDANT_TYPE, false)
                    && villager.getVillagerData().profession().is(Predicate.isEqual(VillagerProfession.CLERIC));
            if (isCorrectVillager) {
                float tryChance = random.nextBoolean() ? 0.15f : 0.3f;
                float randomizer = random.nextFloat() + tryChance;
                if (randomizer < 0.5f) helpHealer(villager, VillagerAttachment.CD_HEAL_OTHERS);
                if (randomizer < 0.33f) helpHealer(villager, VillagerAttachment.CD_HEAL_WOLF);
                if (randomizer < 0.33f) helpHealer(villager, VillagerAttachment.CD_HEAL_IRON_GOLEM);
            }
        }


        List<IronGolem> golems = level.getEntitiesOfClass(
                IronGolem.class,
                shortRange
        ).stream().limit(maxEntity).toList();

        for (IronGolem golem : golems) {
            golem.heal(heal);
            addEffect(golem, MobEffects.ABSORPTION, duration, 0);
            maybeClearBadEffects(level, golem);
            VWParticles.showBlessingParticle(golem, 0);
        }


        List<WanderingTrader> traders = level.getEntitiesOfClass(
                WanderingTrader.class,
                shortRange
        ).stream().limit(maxEntity).toList();

        for (WanderingTrader trader : traders) {
            addEffect(trader, MobEffects.ABSORPTION, duration, 0);
            maybeClearBadEffects(level, trader);
            trader.heal(heal);
            VWParticles.showBlessingParticle(trader, 0);
        }


        List<LivingEntity> monsters = level.getEntitiesOfClass(
                LivingEntity.class,
                monsterRange,
                monster -> monster instanceof Enemy
        ).stream().limit(maxEntity).toList();

        for (LivingEntity monster : monsters) {
            boolean shouldPressurize = !monster.getAttachedOrElse(VWAttachment.HAS_IMPLODED, false);
            if (shouldPressurize) {
                addPressureDifferenceToEnemy(monster, level, pos, state);
            }

            removeEffect(monster, MobEffects.INVISIBILITY);

            if (!monster.getAttachedOrElse(VWAttachment.HAS_VERDANT_OMEN, false)) {
                applyVerdantOmen(monster);
                sendParticles(VWParticles.MIGHT_PARALYZE, level, monster.blockPosition(), 24, 0.5);
                //VWParticleEffects.triggerMightParalyzeParticles(monster, 4);
            }

            sendParticles(VWParticles.MIGHT_PARALYZE, level, monster.blockPosition(), 12, 0.5);
            //VWParticleEffects.triggerMightParalyzeParticles(monster, 1);
            float pulseDMG = 2f * (level.getRandom().nextIntBetweenInclusive(1, 2) + level.getRandom().nextFloat());
            monster.hurtServer(level, VWDamageTypes.lodestoneWindCorePulse(level), pulseDMG);
        }

        int G1 = wolves.size() * 2;
        int G2 = villagers.size() * 2;
        int G3 = players.size() * 5;
        int G4 = traders.size() * 5;
        int G5 = monsters.size() * 7;

        float multiplier = level.getDifficulty() == Difficulty.HARD ? 1.2f : 1.0f;

        int finalTotal = (int) ((G1 + G2 + G3 + G4 + G5) * multiplier);
        //sendToServer("Nearby entity count: " + (wolves.size() + villagers.size() + players.size() + traders.size() + monsters.size()) + " Energy Use Total: " + finalTotal);
        if (finalTotal <= 0) return;

        depleteEnergy(level, pos, state, finalTotal);
    }

    private static void helpHealer(Villager villager, AttachmentType<Integer> cd) {
        int currentCD = villager.getAttachedOrElse(cd, 0);
        int computed = currentCD > 5 ? Math.max(currentCD / 2, 0) : currentCD;
        villager.setAttached(cd, computed);
    }

    private static void maybeClearBadEffects(ServerLevel level, LivingEntity entity) {
        if (!(level.getRandom().nextFloat() < 0.33f)) return;

        if (entity instanceof Player player) {
            removeEffect(player, MobEffects.NAUSEA);
            removeEffect(player, MobEffects.BLINDNESS);
        }
        if (level.getRandom().nextBoolean()) {
            removeEffect(entity, MobEffects.WEAKNESS);
            removeEffect(entity, MobEffects.SLOWNESS);
        } else {
            removeEffect(entity, MobEffects.WITHER);
            removeEffect(entity, MobEffects.POISON);
        }
    }

    private static void applyVerdantOmen(LivingEntity monster) {
        float healthDecrease = monster.getMaxHealth() > 150f ? 0.0f : -0.3f;
        Identifier omen = VWIdentifiers.VERDANT_OMEN;

        addAttributeModifier(monster, omen, Attributes.MAX_HEALTH, healthDecrease, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(monster, omen, Attributes.ATTACK_DAMAGE, -1, ADD);
        addAttributeModifier(monster, omen, Attributes.MOVEMENT_SPEED, -0.25f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(monster, omen, Attributes.ATTACK_KNOCKBACK, -0.1f, ADD);

        monster.setAttached(VWAttachment.HAS_VERDANT_OMEN, true);
        monster.level().playSound(null, monster.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.HOSTILE, 1.0F, 1.0F);
    }
    private static void addPressureDifferenceToEnemy(LivingEntity monster, ServerLevel level, BlockPos pos, BlockState state) {
        AttachmentType<Boolean> ATTACHMENT_IMPLODE = VWAttachment.HAS_IMPLODED;
        AttachmentType<Integer> ATTACHMENT_PRESSURE = VWAttachment.PRESSURE_DIFFERENCE;
        boolean hardMode = level.getDifficulty() == Difficulty.HARD;

        int currentPressure = monster.getAttachedOrElse(ATTACHMENT_PRESSURE, 0);

        int additional = level.getBiome(pos).is(VWBiomeTags.IS_VERDANT_BIOMES) ? 5 : 0;
        int wind = level.getRandom().nextIntBetweenInclusive(0, 10);
        int base = hardMode ? 5 : 10;
        int mass;
        if (monster.getMaxHealth() > 100f) {
            mass = 7;
        } else if (monster.getMaxHealth() > 50f) {
            mass = 5;
        } else {
            mass = 3;
        }
        int getPressureDiff = base + wind + additional + mass;
        int finalPressure = hardMode ? (int) (getPressureDiff * 0.75f) : getPressureDiff;

        float baseChance = random.nextFloat();
        float tryChance = (float) ((currentPressure * 0.01) - 0.5f);
        float healthToDMG = hardMode ? monster.getHealth() : monster.getMaxHealth();
        float baseDMG = hardMode ? 10f : 20f;

        String name = monster.getPlainTextName();

        sendToLogger(LOG_RECORD, name + " implosion chance: " + tryChance);

        if (baseChance < tryChance) {
            float finalDMG = baseDMG + healthToDMG * 0.3f;
            monster.hurtServer(level, VWDamageTypes.lodestoneWindCorePulse(level), finalDMG);
            monster.forceAddEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 2), null);
            TextPopup.showBold(monster, "IMPLODED! " + Mth.floor(finalDMG), VWColors.VERDANT_WIND, 2 + tryChance);

            monster.setAttached(ATTACHMENT_IMPLODE, true);
            monster.setAttached(ATTACHMENT_PRESSURE, 0);

            double random = level.getRandom().nextDouble();
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, monster.getX() + random, monster.getY() + random, monster.getZ() + random, 3, random, random, random, 0);
            monster.makeSound(SoundEvents.WIND_CHARGE_BURST.value());

            depleteEnergy(level, pos, state, 750);

            sendToLogger(LOG_ENTITY_EVENT, name + " has been imploded by the Lodestone Wind Core.");
        } else {
            monster.setAttached(ATTACHMENT_PRESSURE, (currentPressure + finalPressure));
        }
        sendToLogger(LOG_ENTITY_EVENT, name + " has a pressure difference of " + monster.getAttachedOrElse(ATTACHMENT_PRESSURE, 0));
    }
    public void turnOff() {
        this.defaultBlockState().setValue(ACTIVE, false);
    }
    public boolean isActive() {
        return this.defaultBlockState().getValue(ACTIVE);
    }
    private void removeImplodedStatus(ServerLevel level, BlockState state, BlockPos pos) {
        AABB test = scanner(pos, 24);
        List<Monster> monsters = level.getEntitiesOfClass(Monster.class, test, mob -> mob.getAttachedOrElse(VWAttachment.HAS_IMPLODED, false));
        if (monsters.isEmpty()) return;
        for (Monster monster : monsters) {
            monster.removeAttached(VWAttachment.HAS_IMPLODED);
            depleteEnergy(level, pos, state, 50);
        }
    }

    private static void transformToVerdantType(ServerLevel level, BlockPos pos, BlockState state) {
        AABB test = scanner(pos, 12);
        List<Wolf> wolves = level.getEntitiesOfClass(Wolf.class, test, wolf -> !WolfAttachment.isVerdant(wolf));
        if (!wolves.isEmpty()) {
            int random = wolves.size() == 1 ? 0 : level.getRandom().nextIntBetweenInclusive(0, wolves.size() - 1);
            Wolf wolf = wolves.get(Math.max(random, 0));

            wolf.setAttached(WolfAttachment.IS_VERDANT_TYPE, true);
            Identifier verdant = VWIdentifiers.VERDANT_WOLF_PERMANENT_MODIFIERS;
            addAttributeModifier(wolf, verdant, Attributes.ATTACK_DAMAGE, 2, ADD);
            addAttributeModifier(wolf, verdant, Attributes.MOVEMENT_SPEED, 0.075, ADD);
            addAttributeModifier(wolf, verdant, Attributes.SCALE, 0.2, ADD);

            sendParticles(VWParticles.BENEDICTION_TRIGGER, level, wolf.blockPosition(), 12, 0.5);

            if (wolf.getOwner() instanceof Player player) {
                int amount = player.experienceLevel < 12 ? 9 : 3;
                player.giveExperienceLevels(amount);
                sendToChat(player, true, wolf.getPlainTextName() + " has been transformed into a verdant wolf!");
            }
            sendToLogger(LOG_ENTITY_CONVERSION, "A core at " + getStringPos(pos) + " converted a nearby wolf into a verdant type.");
        }

        List<Villager> villagers = level.getEntitiesOfClass(Villager.class, test, villager -> !villager.getAttachedOrElse(VillagerAttachment.IS_VERDANT_TYPE, false));
        if (!villagers.isEmpty()) {
            int random = villagers.size() == 1 ? 0 : level.getRandom().nextIntBetweenInclusive(0, villagers.size());
            Villager villager = villagers.get(Math.min(random, 0));

            villager.setAttached(VillagerAttachment.IS_VERDANT_TYPE, true);
            sendParticles(VWParticles.BENEDICTION_TRIGGER, level, villager.blockPosition(), 12, 0.5);
            sendToLogger(LOG_ENTITY_CONVERSION, "A core at " + getStringPos(pos) + " converted a nearby villager into a verdant type.");
        }
        depleteEnergy(level, pos, state, 1000);
    }

    private static void randomNegativeEffects(ServerLevel level, BlockState state, BlockPos pos) {
        boolean isStrong = state.getValue(WIND_ENERGY) > STRONG_THRESHOLD;
        int maxEntity = isStrong ? 32 : 18;
        List<LivingEntity> monsters = level.getEntitiesOfClass(
                LivingEntity.class,
                scanner(pos, 48),
                monster -> monster instanceof Enemy
        ).stream().limit(maxEntity).toList();

        int getRandom = level.getRandom().nextIntBetweenInclusive(1, 5);

        for (LivingEntity monster : monsters) {
            switch (getRandom) {
                case 1 -> addOrStackEffect(monster, MobEffects.SLOWNESS, 30, 0, true);
                case 2 -> addOrStackEffect(monster, MobEffects.WEAKNESS, 30, 1, !isStrong);
                case 3 -> addOrStackEffect(monster, MobEffects.WITHER, 15, 1, !isStrong);
                case 4 -> {
                    if (ArcticWindsEffect.inColdEnv(monster)) {
                        ArcticWindsEffect.setFrostBound(monster, 3);
                    } else {
                        addOrStackEffect(monster, VWEffects.PARALYZE, getRandom + 1, 0, true);
                    }
                }
                case 5 -> addOrStackEffect(monster, MobEffects.GLOWING, 30, 0);
                default -> {}
            }

            depleteEnergy(level, pos, state, 15);
        }
    }
    private static void randomPositiveEffects(ServerLevel level, BlockState state, BlockPos pos) {
        AABB randomBound = scanner(pos, 24);
        int maxEntity = state.getValue(WIND_ENERGY) > STRONG_THRESHOLD ? 32 : 18;
        boolean isStrong = state.getValue(WIND_ENERGY) > STRONG_THRESHOLD;

        RandomSource random = level.getRandom();

        int randomAMP = random.nextIntBetweenInclusive(0, 2);
        int randomDuration = random.nextBoolean() ? 45 : 30;

        List<Wolf> wolves = level.getEntitiesOfClass(
                Wolf.class,
                randomBound
        ).stream().limit(maxEntity).toList();

        if (!wolves.isEmpty()) {
            for (Wolf wolf : wolves) {
                Holder<MobEffect> effect = random.nextBoolean() ? MobEffects.STRENGTH : MobEffects.RESISTANCE;

                addOrStackEffect(wolf, effect, randomDuration, 45, randomAMP, true);
                addOrStackEffect(wolf, VWEffects.AMPLIFIED_MIGHT, randomDuration, 90, 0, 2, !isStrong);
                addOrStackEffect(wolf, VWEffects.BLESSING_OF_THE_VERDANT_WIND, randomDuration, 90, 0, true);

                if (wolf.isAngry() && wolf.getHealth() > wolf.getMaxHealth() * 0.5f) {
                    addOrStackEffect(wolf, VWEffects.BLOODLUST, 15, randomAMP, true);
                }
            }
        }


        List<Villager> villagers = level.getEntitiesOfClass(
                Villager.class,
                randomBound
        ).stream().limit(maxEntity).toList();

        if (!villagers.isEmpty()) {
            for (Villager villager : villagers) {
                int resistanceAMP = (villager.isBaby() || villager.getHealth() < villager.getMaxHealth() * 0.5f) ? 1 : 0;
                Holder<MobEffect> effect = random.nextBoolean() ? MobEffects.ABSORPTION : MobEffects.HEALTH_BOOST;

                addOrStackEffect(villager, effect, randomDuration, randomAMP, !isStrong);
                addOrStackEffect(villager, MobEffects.RESISTANCE, randomDuration, resistanceAMP, true);
                addOrStackEffect(villager, VWEffects.BLESSING_OF_THE_VERDANT_WIND, randomDuration, 90, 0, 2, true);
            }
        }


        List<Player> players = level.getEntitiesOfClass(
                Player.class,
                randomBound
        ).stream().limit(maxEntity).toList();

        if (!players.isEmpty()) {
            for (Player player : players) {
                int CHECK_1 = player.getAttachedOrElse(PlayerAttachment.WOLF_ATROCITY_COUNT, 0);
                int CHECK_2 = player.getAttachedOrElse(PlayerAttachment.VILLAGER_ATROCITY_COUNT, 0);

                String omenStamp = String.format("%.8s", player.getStringUUID()) + "-" + player.getPlainTextName() + "-verdantOmen";

                if ((CHECK_1 + CHECK_2) > 60) {
                    if (player.isCreative() || player.isSpectator()) return;
                    addOrStackEffect(player, MobEffects.WEAKNESS, randomDuration, 2);
                    addOrStackEffect(player, MobEffects.SLOWNESS, randomDuration, 0);

                    if (player.entityTags().contains(omenStamp)) return;
                    sendToChat(player, VWColors.INDICATOR_40, true, "A surge of omen carried by the winds washes upon you...");
                    player.entityTags().add(omenStamp);
                } else {
                    player.entityTags().remove(omenStamp);
                    addOrStackEffect(player, MobEffects.RESISTANCE, randomDuration, 60, 0, randomAMP, !isStrong);
                    addOrStackEffect(player, VWEffects.BLESSING_OF_THE_VERDANT_WIND, randomDuration, 90, 0, 2, true);
                }
            }
        }


        List<WanderingTrader> wanderingTraders = level.getEntitiesOfClass(
                WanderingTrader.class,
                randomBound
        ).stream().limit(maxEntity).toList();

        if (!wanderingTraders.isEmpty()) {
            for (WanderingTrader wanderingTrader : wanderingTraders) {
                addOrStackEffect(wanderingTrader, MobEffects.RESISTANCE, randomDuration, 60, 0, randomAMP, true);
                addOrStackEffect(wanderingTrader, VWEffects.BLESSING_OF_THE_VERDANT_WIND, randomDuration, 90, 0, 2, true);
            }
        }

        if (wolves.isEmpty() && players.isEmpty() && villagers.isEmpty() && wanderingTraders.isEmpty()) return;
        depleteEnergy(level, pos, state, 10);
    }

    private static void rechargeEnergy(ServerLevel level, BlockPos pos, BlockState state) {
        if (!level.getBlockState(pos.above()).is(VWBlocks.VERIXIUM_POWDER_BLOCK)) return;
        level.destroyBlock(pos.above(), false);
        addEnergy(level, pos, state, 1800);
        sendToLogger(LOG_ENERGY_UPDATES, "A core at " + getStringPos(pos) + " has been recharged using the Verixium Powder block.");
    }

    private static void showRemainingEnergy(ServerLevel level, BlockPos pos) {
        AABB test = scanner(pos, 12);
        List<Player> players = level.getEntitiesOfClass(Player.class, test);

        for (Player player : players) {
            if (player.isCrouching() && player.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()) < 7) {
                BlockState state = level.getBlockState(pos);
                int color = getIndicatorColor(state);
                sendToChat(player, color, true, "Lodestone Wind Core: " + level.getBlockState(pos).getValue(WIND_ENERGY) + " energy remaining.");
            }
            float fogStrength = player.getAttachedOrElse(PlayerAttachment.WAKING_FOG_STRENGTH, 0.0f);
            if (fogStrength > 0) {
                WakingFog.updateFogStrength(player, -0.01f);
                EffectManager.sendParticles(VWParticles.VERIXIUM_POWDER_RAIN, level, player.blockPosition(), 3, 0.75);
            }
        }
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience, @Nullable Entity breaker) {
        int energy = state.getValue(WIND_ENERGY);
        if (energy > 0) {
            int residue = (int) Math.max(Math.floor((double) energy / 350) * 0.80f, 0);
            if (residue <= 1) return;
            popResource(level, pos, new ItemStack(VWItems.VERIXIUM_POWDER, residue));
        }
        super.spawnAfterBreak(state, level, pos, tool, dropExperience, breaker);
    }

    private static boolean tickInterval(ServerLevel level, int sec) {
        return level.getGameTime() % Math.max(20 * sec, 0) == 0;
    }

    private static void addAttributeModifier(LivingEntity entity, Identifier attrIdentifier, Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {
        AttributeInstance m = entity.getAttribute(attribute);
        if (m != null && m.getAttribute().equals(attribute) && !m.hasModifier(attrIdentifier)) {
            m.addOrReplacePermanentModifier(new AttributeModifier(attrIdentifier, amount, operation));
        }
    }

    private static String getStringPos(BlockPos pos) {
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    private static final Logger STAT_WINDCORE = LoggerFactory.getLogger("TOTVW/Lodestone Wind Core");
    private static void sendToLogger(String stat, String message) {
        if (stat.equals(LOG_ENERGY_UPDATES) && VWConfig.get().LOG_WINDCORE_ENERGY_CHANGES) {
            stat = LOG_ENERGY_UPDATES;
            sendToServer(stat, message);
        }
        if (stat.equals(LOG_RECORD) && VWConfig.get().LOG_WINDCORE_RECORD) {
            stat = LOG_RECORD;
            sendToServer(stat, message);
        }
        if (stat.equals(LOG_ENTITY_EVENT) && VWConfig.get().LOG_WINDCORE_ENTITY_EVENT) {
            stat = LOG_ENTITY_EVENT;
            sendToServer(stat, message);
        }
        if (stat.equals(LOG_ENTITY_CONVERSION) && VWConfig.get().LOG_WINDCORE_ENTITY_CONVERSION) {
            stat = LOG_ENTITY_CONVERSION;
            sendToServer(stat, message);
        }
    }
    private static void sendToServer(String stat, String message) {
        String statType = "[" + stat + "] ";
        STAT_WINDCORE.info("{}{}", statType, message);
    }
    public static final String LOG_ENERGY_UPDATES = "Energy Updates";
    public static final String LOG_RECORD = "Record";
    public static final String LOG_ENTITY_EVENT = "Entity Event";
    public static final String LOG_ENTITY_CONVERSION = "Entity Conversion";
}