package cliffordha.totvw.entity;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.effect.HavocEffect;
import cliffordha.totvw.enchantment.WitheringEnchantment;
import cliffordha.totvw.entity.events.InteractionHandler;
import cliffordha.totvw.entity.player.PlayerBehaviors;
import cliffordha.totvw.entity.wolf.WolfBehaviors;
import cliffordha.totvw.entity.events.EntityDamageHandler;
import cliffordha.totvw.entity.events.EntityDeathHandler;
import cliffordha.totvw.data.networking.VWNetworking;
import cliffordha.totvw.attachment.entity.PlayerAttachment;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.entity.event.v1.effect.EffectEventContext;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public class GlobalEntityEvents {
    public static void register() {
        registerGlobalEvents();

        PlayerBehaviors.registerModPlayerBehaviors();
        WolfBehaviors.registerModWolfBehaviors();
        TOTVW.sendClassRegisterLog("Entity Events & Behaviors");
    }

    private static void registerGlobalEvents() {
        ServerLifecycleEvents.SERVER_STARTED.register(GlobalEntityEvents::onServerStarted);
        ServerLevelEvents.UNLOAD.register(GlobalEntityEvents::onLevelUnload);

        UseEntityCallback.EVENT.register(InteractionHandler::onEntityInteractEvent);
        UseItemCallback.EVENT.register(InteractionHandler::onUseItemEvent);

        ServerEntityEvents.EQUIPMENT_CHANGE.register(GlobalEntityEvents::onEquipmentChanged);
        ServerMobEffectEvents.AFTER_REMOVE.register(GlobalEntityEvents::onMobEffectsRemoved);

        ServerLivingEntityEvents.ALLOW_DAMAGE.register(EntityDamageHandler::allowDamageEvent);
        ServerLivingEntityEvents.AFTER_DAMAGE.register(EntityDamageHandler::afterDamageEvent);

        ServerLivingEntityEvents.ALLOW_DEATH.register(EntityDeathHandler::allowDeath);
        ServerLivingEntityEvents.AFTER_DEATH.register(EntityDeathHandler::afterDeathEvent);

        ServerPlayerEvents.AFTER_RESPAWN.register(GlobalEntityEvents::afterRespawnEvent);
    }

    private static void onLevelUnload(MinecraftServer server, ServerLevel level) {
        WitheringEnchantment.unloadPreviouslySummoned(level);
    }
    private static void onServerStarted(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            WitheringEnchantment.unloadPreviouslySummoned(level);
        }
    }
    private static void onEquipmentChanged(LivingEntity entity, EquipmentSlot equipmentSlot, ItemStack previous, ItemStack current) {
        if (entity instanceof Wolf wolf) {
            VWNetworking.syncWolfArmor(wolf);

        } else if (entity instanceof Player player) {
            VWNetworking.syncPlayerArmor(player);
        }
    }
    private static void afterRespawnEvent(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        if (alive) {
            WolfBenedictionHelper.loadWolfFilesIfPresent(newPlayer, newPlayer.level());
        }
    }
    private static void onMobEffectsRemoved(MobEffectInstance instance, LivingEntity entity, EffectEventContext ctx) {
        MobEffect value = instance.getEffect().value();
        switch (entity) {
            case Player player -> {
                if (value instanceof HavocEffect) {
                    HavocEffect.removeHavoc(player);

                } else if (instance.getEffect().is(Predicate.isEqual(MobEffects.NAUSEA))) {
                    player.removeAttached(PlayerAttachment.EXPLOSION_RES);
                }
            }
            case Wolf wolf -> {
                VWNetworking.syncWolfEffects(wolf);
            }
            default -> {}
        }
    }
}
