package cliffordha.totvw.entity.player;

import cliffordha.totvw.attachment.*;
import cliffordha.totvw.config.VWConfig;
import cliffordha.totvw.datagen.VWAdvancements;
import cliffordha.totvw.entity.TickCondition;
import cliffordha.totvw.entity.runestone.HavocManager;
import cliffordha.totvw.entity.skill.PlayerSkills;
import cliffordha.totvw.entity.mechanics.VerdantWindBlessing;
import cliffordha.totvw.data.networking.VWNetworking;
import cliffordha.totvw.registry.*;
import cliffordha.totvw.attachment.entity.PlayerAttachment;
import cliffordha.totvw.tag.VWBiomeTags;
import cliffordha.totvw.tag.VWEnchantmentTags;
import cliffordha.totvw.util.AdvancementManager;
import cliffordha.totvw.util.EffectManager;
import cliffordha.totvw.util.MessageSender;
import cliffordha.totvw.util.StateGetter;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.ArrayList;
import java.util.List;

import static cliffordha.totvw.entity.skill.SkillManager.*;
import static cliffordha.totvw.attachment.WakingFog.updateFogStrength;
import static cliffordha.totvw.util.StateGetter.isInBiome;

public class PlayerBehaviors {
    static final List<PlayerBehaviorRule> ON_DAMAGE_RULES = new ArrayList<>();
    static final List<PlayerBehaviorRule> TICK_RULES = new ArrayList<>();

    public static void registerModPlayerBehaviors() {
        registerRules();
        onDamageEvent();
        onTickEvent();
    }
    private static void registerRules() {
        ON_DAMAGE_RULES.add(PlayerBehaviorRule.register(TickCondition.alwaysTrue(), (player, level) -> {
            if (player.getArmorValue() > 0) {
                runEnchantmentsOnDamage(player, level);
            }
            HavocManager.havocPlayerOnAttack(level, player, CURRENT_VICTIM.get());

        }));
        TICK_RULES.add(PlayerBehaviorRule.register(TickCondition.tick(1, 0), ((player, level) -> {
            RandomSource random = level.getRandom();
            player.setAttached(PlayerAttachment.RANDOM_INT_10, random.nextIntBetweenInclusive(1, 10));

            if (player.getHealth() < player.getMaxHealth() && VWEnchantments.getBenediction(player) && isInBiome(player, VWBiomeTags.IS_VERDANT_BIOMES)) {
                player.heal(1.0f);
            }
        })));
        TICK_RULES.add(PlayerBehaviorRule.register(TickCondition.tick(0, 30), (player, _) -> {
            if (VWConfig.get().SERVER_OTHER_COOLDOWNS) {
                depleteCooldown(player, PlayerAttachment.VILLAGER_ATROCITY_COUNT, PlayerAttachment.WOLF_ATROCITY_COUNT);
            }
        }));
        TICK_RULES.add(PlayerBehaviorRule.register(TickCondition.tick(0, 3), (player, level) -> {
            List<Wolf> wolves = level.getEntitiesOfClass(Wolf.class, player.getBoundingBox().inflate(16), z -> z.getOwner() == player);
            if (StateGetter.isInBiome(player, VWBiomeTags.IS_VERDANT_BIOMES) && !wolves.isEmpty()) {
                AdvancementManager.award(player, VWAdvancements.TALES_OF_THE_VERDANT_WIND);
            }
            if (player.getLastAttacker() instanceof Player other && PlayerAttachment.isTrusted(player, other)) {
                player.setLastHurtByPlayer(other, 0);
            }

            if (player.hasAttached(PlayerAttachment.EXPLOSION_RES) && !player.hasEffect(MobEffects.NAUSEA)) {
                player.removeAttached(PlayerAttachment.EXPLOSION_RES);
            }

            AttachmentType<Integer> BLOOM_STACKS = VWAttachment.VERDANT_BLOOM_STACK;
            if (player.hasAttached(BLOOM_STACKS)) {
                int remaining = player.getAttachedOrElse(BLOOM_STACKS, 0);
                boolean shouldRemoveBloomStack = remaining > 0 && !player.getInventory().contains(new ItemStack(Items.BONE_MEAL));
                if (shouldRemoveBloomStack) {

                    player.setAttached(BLOOM_STACKS, remaining - 2);
                    if (player.getAttachedOrElse(BLOOM_STACKS, 0) <= 0) {
                        player.removeAttached(BLOOM_STACKS);
                    }
                }
            }

            float HEALTH_THRESHOLD = PlayerPrefs.benedictionHealthThreshold(player) * 0.01f;
            if (player.getHealth() <= player.getMaxHealth() * HEALTH_THRESHOLD) {
                VerdantWindBlessing.triggerBenedictionFromTick(player);
            }
        }));
        TICK_RULES.add(PlayerBehaviorRule.register(TickCondition.tick(), (player, level) -> {
            updateFog(player, level);
            VWNetworking.syncPlayerArmor(player);

            if (!AdvancementManager.hasAdvancement(player, VWAdvancements.FRAGMENTED_ENCHANTMENTS)) {
                player.getInventory().forEach(itemStack -> {
                    if (itemStack.getEnchantments().entrySet().stream().anyMatch(entry -> entry.getKey().is(VWEnchantmentTags.WOLF_ENCHANTMENTS))) {
                        AdvancementManager.award(player, VWAdvancements.FRAGMENTED_ENCHANTMENTS);
                    }
                });
            }


            if (VWConfig.get().SERVER_SKILL_COOLDOWNS) {
                depleteCooldown(player,
                        PlayerAttachment.CD_BLESSING_OF_THE_VERDANT_WIND,
                        PlayerAttachment.CD_HAVOC,
                        PlayerAttachment.CD_ALLIANCE_REQUEST
                );
            } else {
                setPlayerConfiguration(player);
            }

            if (!VWConfig.get().SERVER_OTHER_COOLDOWNS) {
                setPlayerOtherConfiguration(player);
            }
            processCDNotify(player, PlayerSkills.VERDANT_BLESSING);
        }));
    }
    private static void updateFog(Player player, ServerLevel level) {
        float fogStrength = player.getAttachedOrElse(PlayerAttachment.WAKING_FOG_STRENGTH, 0.0f);
        WakingFog fog = level.getAttachedOrElse(VWAttachment.WAKING_FOG, WakingFog.DEFAULT);

        if (fog.duration() > 0 && fog.level() > 0 && isInBiome(player, VWBiomeTags.AFFECTED_BY_THE_WAKING_FOG)) {
            float limit = fog.level() == 1 ? 0.35f : 0.55f;
            limit = fog.level() >= 3 ? 0.8f : limit;

            if (fogStrength < limit) {
                updateFogStrength(player, 0.005f);
            } else {
                updateFogStrength(player, -0.001f);
            }
            boolean hasBenediction = VWEnchantments.getBenediction(player)
                    || player.hasEffect(VWEffects.WIND_VEIL)
                    || player.hasEffect(VWEffects.BLESSING_OF_THE_VERDANT_WIND);

            if (hasBenediction) {
                EffectManager.sendParticles(VWParticles.VERIXIUM_POWDER_RAIN, level, player.blockPosition(), 3, 0.75);
                updateFogStrength(player, - 0.02f);
            }
        } else updateFogStrength(player, -0.005f);
    }

    public static void runWolfBlessing(LivingEntity player, Wolf wolf, ServerLevel level) {
        float triggerHeal;
        if (player instanceof Player aPlayer && (!aPlayer.isCreative() || !aPlayer.isSpectator())) {
            triggerHeal = VerdantWindBlessing.triggerHeal(player, wolf);
        } else {
            triggerHeal = 999.0f;
        }
        wolf.heal(triggerHeal);
        VerdantWindBlessing.applyBenedictionEffects(wolf,  false);
        MessageSender.sendToChat(player, VWColors.VERDANT_WIND, true, "You have granted §nVerdant Wind's Blessing§r to " + wolf.getPlainTextName());

        EffectManager.sendParticles(VWParticles.BENEDICTION_TRIGGER, level, wolf.blockPosition(), 6, 0.5);
        VerdantWindBlessing.verdantBlessingAfterEffects(level, player);
    }
    private static void runEnchantmentsOnDamage(Player player, ServerLevel level) {
        var victim = CURRENT_VICTIM.get();
        if (victim == null) return;

        boolean BENEDICTION_ACTIVE = VWEnchantments.getBenediction(player);
        int FIRE_PROTECTION = VWEnchantments.entityEnchantmentLVL(player, Enchantments.FIRE_PROTECTION);

        boolean inVerdantBiomes = isInBiome(player, VWBiomeTags.IS_VERDANT_BIOMES);
        boolean inNether = isInBiome(player, BiomeTags.IS_NETHER);

        if (BENEDICTION_ACTIVE && inVerdantBiomes) {
            victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 3, 0));
        }

        if (FIRE_PROTECTION > 2 && inNether && !victim.fireImmune()) {
            victim.hurtServer(level, level.damageSources().onFire(), 1.0f + FIRE_PROTECTION);
        }
    }

    static final ThreadLocal<LivingEntity> CURRENT_VICTIM = new ThreadLocal<>();
    private static void getPlayerVictimThread(LivingEntity victim, DamageSource damageSource) {
        Entity directEntity = damageSource.getEntity();
        if (!(directEntity instanceof Player player)) return;
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        CURRENT_VICTIM.set(victim);
        try {
            for (PlayerBehaviorRule rule : ON_DAMAGE_RULES) {
                rule.evaluate(player, serverLevel);
            }
        } finally {
            CURRENT_VICTIM.remove();
        }
    }
    private static void onDamageEvent() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register(
                (victim, damageSource, _, _, _) ->
                        getPlayerVictimThread(victim, damageSource)
        );
        ServerLivingEntityEvents.AFTER_DEATH.register(
                PlayerBehaviors::getPlayerVictimThread
        );
    }
    
    private static void onTickEvent() {
        if (TICK_RULES.isEmpty()) return;

        ServerTickEvents.END_SERVER_TICK.register((MinecraftServer server) -> {
            for (var serverLevel : server.getAllLevels()) {
                serverLevel.getEntities(EntityTypes.PLAYER, _ -> true).forEach(player -> {
                    for (PlayerBehaviorRule rule : TICK_RULES) {
                        rule.evaluate(player, serverLevel);
                    }
                });
            }
        });
    }
}
