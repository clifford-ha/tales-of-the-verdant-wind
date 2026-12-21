package cliffordha.totvw.entity.wolf;

import cliffordha.totvw.config.VWConfig;
import cliffordha.totvw.entity.TickCondition;
import cliffordha.totvw.entity.skill.WolfSkills;
import cliffordha.totvw.entity.skills.RevivalByProxy;
import cliffordha.totvw.entity.skills.RunestoneEffects;
import cliffordha.totvw.entity.skills.VerdantWindBlessing;
import cliffordha.totvw.networking.VWNetworking;
import cliffordha.totvw.registry.*;
import cliffordha.totvw.registry.attachments.Runestone;
import cliffordha.totvw.registry.attachments.PlayerPrefs;
import cliffordha.totvw.registry.attachments.TetherData;
import cliffordha.totvw.registry.attachments.entity.WolfAttachment;
import cliffordha.totvw.tag.VWBiomeTags;
import cliffordha.totvw.util.MessageSender;
import cliffordha.totvw.util.TextFormat;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static cliffordha.totvw.entity.skill.SkillManager.*;
import static cliffordha.totvw.util.EffectManager.*;
import static cliffordha.totvw.util.StateGetter.*;

public class VWWolfBehaviors {
    public static final SoundEvent[] DISTANT_HOWL_SOUNDS = {VWSounds.WOLF_HOWL_A, VWSounds.WOLF_HOWL_B1, VWSounds.WOLF_HOWL_B2, VWSounds.WOLF_HOWL_B3};

    private static final List<WolfBehaviorRule> ON_DAMAGE_RULES = new ArrayList<>();
    private static final List<WolfBehaviorRule> TICK_RULES = new ArrayList<>();

    public static void registerModWolfBehaviors() {
        registerTamedRules();
        registerWildRules();
        registerSharedRules();

        wolfEvents();
    }

    private static void registerTamedRules() {
        TICK_RULES.add(WolfBehaviorRule.forTamed(TickCondition.tick(), ((wolf, level) -> {
            LivingEntity owner = wolf.getOwner();

            if (owner != null) {
                ChunkPos pos = wolf.chunkPosition();
                boolean tethered = WolfAttachment.tetherChunkTicks(wolf);
                int radius = level.getServer().getPlayerList().getSimulationDistance() * 16;
                boolean farFromOwner = wolf.distanceTo(owner) > Math.max(radius - 16, 16);

                if (tethered || farFromOwner) {
                    level.getChunkSource().addTicketAndLoadWithRadius(
                            TicketType.PORTAL,
                            pos,
                            tethered ? 1 : 0
                    );
                }
            }

            if (!wolf.getActiveEffects().isEmpty()) VWNetworking.syncWolfEffects(wolf);
            if (wolf.isWearingBodyArmor()) VWNetworking.syncWolfArmor(wolf);


            if (!VWConfig.get().SERVER_WOLF_BEHAVIOUR_EXTENSIONS) return;
            boolean checkAirSupply = wolf.getAirSupply() <= wolf.getMaxAirSupply() * 0.5;
            if (wolf.isUnderWater() && checkAirSupply && wolf.unableToMoveToOwner() && !wolf.hasAttached(WolfAttachment.TIMER_AIR_SUPPLY)) {
                warnOwner(wolf, level);
            }

            if (owner instanceof Player player) {
                if (wolf.isInLava()) {
                    wolf.tryToTeleportToOwner();
                }

                if (player.getHealth() > player.getMaxHealth() * 0.5 && Runestone.hasTether(wolf) && (wolf.getTarget() == null || wolf.distanceTo(wolf.getTarget()) > 20)) {
                    TetherData data = TetherData.of(wolf);
                    if (data.autoAttackTethered() && !data.tetheredEntities().isEmpty()) {
                        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, scanArea(wolf, 8),
                                e -> data.tetheredEntities().contains(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString()));
                        if (!entities.isEmpty()) wolf.setTarget(entities.getFirst());
                    }
                }
            }
        })));
    }
    private static void registerWildRules() {
        TICK_RULES.add(WolfBehaviorRule.forWild(TickCondition.tick(0, 3), (wolf, level) -> {
            if (WolfAttachment.isVerdant(wolf)) {
                List<Monster> monsters = level.getEntitiesOfClass(Monster.class, wolf.getBoundingBox().inflate(12), z -> wolf.getTarget() == null && z.getTarget() != null && z.getTarget().is(EntityTypes.VILLAGER));
                if (monsters.isEmpty()) {
                    if (!(wolf.getAttachedOrElse(WolfAttachment.TRY_SAVE_STATUS, 0) > 0 && !wolf.isAngry())) return;
                    if (!level.getRandom().nextBoolean()) return;
                    wolf.setAttached(WolfAttachment.TRY_SAVE_STATUS, 0);
                    return;
                }

                for (Monster monster : monsters) {
                    wolf.setTarget(monster);
                    wolf.setAttached(WolfAttachment.TRY_SAVE_STATUS, 1);
                }
            }
        }));
        ON_DAMAGE_RULES.add(WolfBehaviorRule.forWild(TickCondition.alwaysTrue(), (wolf, level) -> {
            boolean hardMode = level.getDifficulty() == Difficulty.HARD || level.getServer().isHardcore();
            var victim = CURRENT_VICTIM.get();
            if (victim == null) return;

            if (wolf.isAngry() && VWConfig.get().SERVER_WOLF_BEHAVIOUR_EXTENSIONS) {
                int additional = isInBiome(wolf, VWBiomeTags.IS_VERDANT_BIOMES) ? 3 : 0;
                int duration = (hardMode ? 7 : 3) + additional;
                int amplifier = hardMode ? 1 : 0;
                addEffect(victim, MobEffects.WEAKNESS, duration, amplifier);
                addHiddenEffect(wolf, MobEffects.SPEED, duration, amplifier);
            }

            if (victim instanceof Monster) {
                int TRY_SAVE_STATUS = wolf.getAttachedOrElse(WolfAttachment.TRY_SAVE_STATUS, 0);
                int points = wolf.getAttachedOrElse(WolfAttachment.TRY_SAVE_POINTS, 0);

                if (TRY_SAVE_STATUS == 1) {
                    wolf.setAttached(WolfAttachment.TRY_SAVE_POINTS, Math.min(points + 1, 12));
                }
            }
        }));
    }
    private static void registerSharedRules() {
        ON_DAMAGE_RULES.add(WolfBehaviorRule.forAny(TickCondition.alwaysTrue(), (wolf, level) -> {
            if (wolf.isWearingBodyArmor()) {
                WolfEffects.onPostAttack(wolf, level, null, true);
            }
            if (Runestone.hasRunestone(wolf)) {
                onAttackRunestoneEffects(wolf, level);
            }
        }));
        TICK_RULES.add(WolfBehaviorRule.forTamed(TickCondition.tick(0, 3), (wolf, level) ->  {
            LivingEntity owner = wolf.getOwner();
            if (owner == null) return;

            WolfAttachment.syncTrustedPlayers(wolf);

            float HEALTH_THRESHOLD = owner.getAttachedOrElse(PlayerPrefs.BENEDICTION_HEALTH_THRESHOLD,
                    VWConfig.get().SYNCED_BENEDICTION_HEALTH_THRESHOLD) * 0.01f;

            if (wolf.getHealth() <= wolf.getMaxHealth() * HEALTH_THRESHOLD) {
                VerdantWindBlessing.triggerBenedictionFromTick(wolf);
            }

            if (VWConfig.get().SERVER_WOLF_BEHAVIOUR_EXTENSIONS) {
                boolean shouldBiteOffLeash = wolf.isAngry()
                        && wolf.getTarget() != null
                        && wolf.distanceTo(wolf.getTarget()) < 6;

                if (shouldBiteOffLeash) {
                    RevivalByProxy.untetherWolf(wolf);
                }

                boolean tryToTeleport = wolf.isInWater() && wolf.distanceToSqr(owner) > 6;
                if (tryToTeleport) {
                    wolf.tryToTeleportToOwner();
                }
            }
        }));
        TICK_RULES.add(WolfBehaviorRule.forAny(TickCondition.tick(0, 30), (wolf, level) -> {
            if (!isInBiome(wolf, VWBiomeTags.FOREST_WHERE_WOLVES_HOWL)) return;
            if (wolf.isAngry()) return;
            if (wolf.level().getMaxLocalRawBrightness(wolf.blockPosition()) > 11) return;

            if (level.getRandom().nextFloat() < 0.05f) {
                SoundEvent sound = DISTANT_HOWL_SOUNDS[level.getRandom().nextInt(DISTANT_HOWL_SOUNDS.length)];
                level.playSound(null, wolf.blockPosition(), sound, SoundSource.AMBIENT, 0.2f + level.getRandom().nextFloat() * 0.5f, 0.8f + level.getRandom().nextFloat() * 0.4f);
            }
        }
        ));
        TICK_RULES.add(WolfBehaviorRule.forAny(TickCondition.tick(1, 0), (player, level) -> {
            if (player.getHealth() <= player.getMaxHealth() * 0.8) {
                runNaturalHealOnTick(player, level);
            }
        }));
        TICK_RULES.add(WolfBehaviorRule.forAny(TickCondition.tick(), (wolf, level) -> {
            WolfEffects.onTick(wolf, level);

            if (wolf.isBaby() && wolf.isOnFire()) {
                List<Wolf> parents = level.getEntitiesOfClass(
                        Wolf.class,
                        scanArea(wolf, 16),
                        test -> WolfAttachment.isFamilyRelated(wolf, test)
                                && (VWEnchantments.getIgnition(test) > 0 || VWEnchantments.getMight(test) >= 3));

                if (!parents.isEmpty()) {
                    if (wolf.distanceTo(parents.getFirst()) > 6) wolf.getNavigation().moveTo(parents.getFirst(), 1.1);
                    wolf.extinguishFire();
                }
            }

            if (VWConfig.get().SERVER_OTHER_COOLDOWNS) {
                depleteCooldown(wolf, WolfAttachment.TIMER_AIR_SUPPLY);
            }
            if (VWConfig.get().SERVER_SKILL_COOLDOWNS) {
                depleteCooldown(wolf, WolfAttachment.CD_BLESSING_OF_THE_VERDANT_WIND);
                depleteCooldown(wolf, WolfAttachment.CD_BLOODLUST_SKILL_PARALYZE);
                depleteCooldown(wolf, WolfAttachment.CD_MIGHT_SKILL_RUPTURE);
                depleteCooldown(wolf, WolfAttachment.CD_IGNORE_HIGH_DAMAGE);
                depleteCooldown(wolf, WolfAttachment.CD_WOLF_FRAGMENT_SUMMON);
            } else resetWolfCooldowns(wolf);

            processCDNotify(wolf, WolfSkills.VERDANT_BLESSING);
            processCDNotify(wolf, WolfSkills.PARALYZER);
        }));
    }


    private static void warnOwner(Wolf wolf, ServerLevel level) {
        if (wolf.getAirSupply() <= wolf.getMaxAirSupply() * 0.5 && wolf.getAirSupply() > 0.0f) {
            wolf.makeSound(new SoundEvent(Identifier.withDefaultNamespace("entity.wolf.whine"), Optional.of(16.0f)));
            MessageSender.sendToChat(wolf, VWColors.MIGHT_MUTED, TextFormat.nameWrap(wolf) + " My air supply is about to run out...");
            playNotification(wolf);
        }

        wolf.setAttached(WolfAttachment.TIMER_AIR_SUPPLY, 3);
        wolf.setAttached(WolfAttachment.NOTIFY_AIR_SUPPLY, 1);
    }
    public static void runPlayerBlessing(Wolf wolf, LivingEntity player, ServerLevel level) {
        VerdantWindBlessing.applyBenedictionEffects(player, false);

        player.heal(VerdantWindBlessing.triggerHeal(wolf, player));
        MessageSender.sendToChat(wolf, VWColors.VERDANT_WIND, true, wolf.getPlainTextName() + " has granted you the §nVerdant Wind's Blessing§r");

        sendParticles(VWParticles.BENEDICTION_TRIGGER, level, player.blockPosition(), 6, 0.5);
        VerdantWindBlessing.verdantBlessingAfterEffects(level, wolf);
    }
    // manually set victim for each runestone
    public static void onAttackRunestoneEffects(Wolf wolf, ServerLevel level) {
        var victim = VWWolfBehaviors.CURRENT_VICTIM.get();

        if (Runestone.hasTether(wolf)) {
            RunestoneEffects.processLinkStatus(wolf, victim, level);

        }
    }
    private static void runNaturalHealOnTick(Wolf wolf, ServerLevel level) {
        boolean inVerdantBiomes = level.getBiome(wolf.blockPosition()).is(VWBiomeTags.IS_VERDANT_BIOMES);
        float healNatural = (inVerdantBiomes ? 2.0f : 1.0f) + Math.max(level.getRandom().nextInt(), 2);
        float healAdditional = wolf.getOwner() != null ? 1.0f : 0.0f;
        wolf.heal(healNatural + healAdditional);
    }

    public static final ThreadLocal<LivingEntity> CURRENT_VICTIM = new ThreadLocal<>();
    public static void wolfEvents() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register(
                (victim, damageSource, _, _, _) -> getWolfVictimThread(victim,  damageSource)
        );
        ServerLivingEntityEvents.AFTER_DEATH.register(VWWolfBehaviors::getWolfVictimThread);

        if (TICK_RULES.isEmpty()) return;
        ServerTickEvents.END_SERVER_TICK.register((MinecraftServer server) -> {
            for (var serverLevel : server.getAllLevels()) {
                serverLevel.getEntities(
                        EntityTypes.WOLF,
                        _ -> true
                ).forEach(wolf -> {
                    for (WolfBehaviorRule rule : TICK_RULES) {
                        if (rule.isApplicableTo(wolf)) {
                            rule.evaluate(wolf, serverLevel);
                        }
                    }
                });
            }
        });
    }
    private static void getWolfVictimThread(LivingEntity victim, DamageSource damageSource) {
        Entity directEntity = damageSource.getEntity();
        if (!(directEntity instanceof Wolf wolf)) return;
        if (!(wolf.level() instanceof ServerLevel serverLevel)) return;

        int cycle = wolf.getAttachedOrElse(WolfAttachment.ATTACK_CYCLE, 0);
        if (cycle < 5) {
            wolf.setAttached(WolfAttachment.ATTACK_CYCLE, cycle + 1);
        } else {
            wolf.setAttached(WolfAttachment.ATTACK_CYCLE, 0);
        }

        CURRENT_VICTIM.set(victim);
        try {
            for (WolfBehaviorRule rule : ON_DAMAGE_RULES) {
                if (rule.isApplicableTo(wolf)) {
                    rule.evaluate(wolf, serverLevel);
                }
            }
        } finally {
            CURRENT_VICTIM.remove();
        }
    }
}
