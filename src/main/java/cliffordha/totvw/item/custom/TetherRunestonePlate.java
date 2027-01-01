package cliffordha.totvw.item.custom;

import cliffordha.totvw.datagen.VWAdvancements;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.registry.VWEffects;
import cliffordha.totvw.attachment.Runestone;
import cliffordha.totvw.util.AdvancementManager;
import cliffordha.totvw.util.CooldownManager;
import cliffordha.totvw.util.EffectManager;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static cliffordha.totvw.util.MessageSender.sendToChat;

public class TetherRunestonePlate extends Item {
    public TetherRunestonePlate(Properties properties) {
        super(properties);
    }

    private static boolean ACTIVE = false;

    @Override
    public Component getName(ItemStack itemStack) {
        return ACTIVE ? super.getName(itemStack).copy().withStyle(ChatFormatting.BOLD).withColor(VWColors.RUNESTONE_TETHER) : super.getName(itemStack);
    }

    @Override
    public void inventoryTick(ItemStack itemStack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        List<Wolf> wolves = level.getEntitiesOfClass(
                Wolf.class,
                owner.getBoundingBox().inflate(16),
                wolf -> wolf.getOwner() == owner && Runestone.hasTether(wolf)
        ).stream().limit(1).toList();
        ACTIVE = owner instanceof Player && !wolves.isEmpty();
        super.inventoryTick(itemStack, level, owner, slot);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        CooldownManager manager = CooldownManager.INSTANCE;
        if (manager.hasCooldown(player, this)) return InteractionResult.FAIL;
        if (level instanceof ServerLevel serverLevel && player.isCrouching()) {
            List<Wolf> recall = new ArrayList<>(serverLevel.getEntities(EntityTypes.WOLF,
                    t -> t.getOwner() == player
            ));

            List<Wolf> multiLevelRecall = new ArrayList<>();
            for (ServerLevel multiLevel : serverLevel.getServer().getAllLevels()) {
                multiLevelRecall.addAll(multiLevel.getEntities(
                        EntityTypes.WOLF,
                        t -> t.getOwner() == player && t.level().dimensionType() != player.level().dimensionType()
                ));
            }
            if (recall.isEmpty() && multiLevelRecall.isEmpty()) {
                sendToChat(player, true, "No tamed wolves to recall!");
                return InteractionResult.FAIL;
            } else {
                for (Wolf wolf : multiLevelRecall) {
                    if (wolf.canTeleport(wolf.level(), player.level())) {
                        wolf.unRide();
                        wolf.setOrderedToSit(false);
                        wolf.dropLeash();
                        EffectManager.addEffect(wolf, VWEffects.WIND_VEIL, 3, 0);

                        wolf.teleportToPortalDestination(serverLevel,
                                new TeleportTransition(
                                        (ServerLevel) player.level(),
                                        new Vec3(player.getX(), player.getY(), player.getZ()),
                                        Vec3.ZERO,
                                        player.level().getRespawnData().yaw(),
                                        player.level().getRespawnData().pitch(),
                                        TeleportTransition.PLACE_PORTAL_TICKET
                                )
                        );
                    }
                }
                for (Wolf wolf : recall) {
                    wolf.unRide();
                    wolf.setOrderedToSit(false);
                    wolf.dropLeash();

                    wolf.teleportTo(player.getX(), player.getY(), player.getZ());
                    EffectManager.addEffect(wolf, VWEffects.WIND_VEIL, 3, 0);
                }

                int countA = recall.size();
                int countB = multiLevelRecall.size();

                String main = countA == 1 ? recall.getFirst().getPlainTextName() : countA + " wolves";
                String other = countB == 1 ? multiLevelRecall.getFirst().getPlainTextName() : countB + " wolves";

                if (countA > 0 && countB == 0) {
                    sendToChat(player, false, "Recalled " + main);
                } else if (countA == 0) {
                    sendToChat(player, false, "Recalled " + other + " from other dimensions");
                } else {
                    sendToChat(player, false, "Recalled " + main + " and " + other + " from other dimensions");
                }
                manager.addCooldown(player, this, 10);
                if (countB > 0) {
                    AdvancementManager.award(player, VWAdvancements.TRANSCENDENT_WAYFARER);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.use(level, player, hand);
    }
}
