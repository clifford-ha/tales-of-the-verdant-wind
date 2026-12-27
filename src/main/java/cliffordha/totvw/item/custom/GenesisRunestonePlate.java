package cliffordha.totvw.item.custom;

import cliffordha.totvw.data.networking.PlayerFlags;
import cliffordha.totvw.data.networking.VWNetworking;
import cliffordha.totvw.data.networking.packets.PlayerEventsPayload;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.registry.VWParticles;
import cliffordha.totvw.attachment.VWAttachment;
import cliffordha.totvw.tag.VWBiomeTags;
import cliffordha.totvw.util.CooldownManager;
import cliffordha.totvw.util.EffectManager;
import cliffordha.totvw.util.MessageSender;
import cliffordha.totvw.worldgen.dimension.VWDimensions;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Set;

import static cliffordha.totvw.util.StateGetter.*;

public class GenesisRunestonePlate extends Item {
    public GenesisRunestonePlate(Properties properties) {
        super(properties);
    }

    private static boolean ACTIVE = false;
    static boolean pass = false;

    @Override
    public Component getName(ItemStack itemStack) {
        return ACTIVE ? super.getName(itemStack).copy().withStyle(ChatFormatting.BOLD).withColor(VWColors.RUNESTONE_GENESIS) : super.getName(itemStack);
    }

    @Override
    public void inventoryTick(ItemStack itemStack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        ACTIVE = owner instanceof Player player && (isInBiome(player, VWBiomeTags.IS_VERDANT_BIOMES) || isDimension(player, VWDimensions.NOLAYAN_LEVEL_KEY));
        super.inventoryTick(itemStack, level, owner, slot);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && !CooldownManager.INSTANCE.hasCooldown(player, this)) {
            player.getCooldowns().addCooldown(new ItemStack(this), 100);
            if (!isDimension(player, VWDimensions.NOLAYAN_LEVEL_KEY) && !isDimension(player, VWDimensions.OVERWORLD)) {
                MessageSender.sendToChat(player, false, "You must be in the Overworld to establish connection");
                return InteractionResult.FAIL;
            }
            player.teleport(getPortalDestination((player)));
        }
        return super.use(level, player, hand);
    }

    private TeleportTransition getPortalDestination(Entity entity) {
        if (!(entity instanceof ServerPlayer player)) return null;
        ServerLevel currentLevel = player.level();

        EffectManager.sendParticles(VWParticles.BENEDICTION_TRIGGER, currentLevel, player.blockPosition(), 32, 1.5);
        ResourceKey<Level> currentDimension = currentLevel.dimension();
        boolean isLeavingCustomDim = currentDimension == VWDimensions.NOLAYAN_LEVEL_KEY;

        LevelData.RespawnData respawnData = currentLevel.getRespawnData();
        ResourceKey<Level> targetDimensionKey = isLeavingCustomDim ? respawnData.dimension() : VWDimensions.NOLAYAN_LEVEL_KEY;

        ServerLevel targetLevel = currentLevel.getServer().getLevel(targetDimensionKey);
        if (targetLevel == null) {
            return null;
        }

        BlockPos nolayanPos = player.getAttachedOrElse(VWAttachment.LAST_NOLAYAN_POS, ServerLevel.END_SPAWN_POINT.above(14));
        BlockPos overworldPos = player.getAttachedOrElse(VWAttachment.LAST_OVERWORLD_POS, respawnData.pos());

        BlockPos baseSpawnPos = isLeavingCustomDim ? overworldPos : nolayanPos;

        Vec3 exactSpawnPos = Vec3.atBottomCenterOf(baseSpawnPos);
        float yRot, xRot;
        Set<Relative> relatives;

        if (isLeavingCustomDim) {
            // Save current Nolayan pos before leaving
            player.setAttached(VWAttachment.LAST_NOLAYAN_POS, player.blockPosition().above());

            //exactSpawnPos = Vec3.atBottomCenterOf(entity.adjustSpawnLocation(targetLevel, baseSpawnPos));
            exactSpawnPos = Vec3.atBottomCenterOf(baseSpawnPos);
            yRot = respawnData.yaw();
            xRot = respawnData.pitch();
            relatives = Relative.union(Relative.DELTA, Relative.ROTATION);
        } else {
            yRot = Direction.NORTH.toYRot();
            xRot = 0f;
            relatives = Relative.union(Relative.DELTA, Set.of(Relative.X_ROT));

            BlockPos platformCenter = BlockPos.containing(exactSpawnPos).below();
            BlockPos portalPos = platformCenter.north();

            boolean createPlatform = !targetLevel.getBlockState(portalPos.above()).is(Blocks.AIR)
                    && !targetLevel.getBlockState(portalPos).is(Blocks.AIR);

            boolean firstEntrance = !entity.getAttachedOrElse(VWAttachment.HAS_ENTERED_NOLAYAN, false);

            if (firstEntrance && createPlatform) {
                targetLevel.setBlockAndUpdate(portalPos, Blocks.AIR.defaultBlockState());
                targetLevel.setBlockAndUpdate(portalPos.above(), Blocks.AIR.defaultBlockState());
                targetLevel.setBlockAndUpdate(portalPos.below(), Blocks.GRASS_BLOCK.defaultBlockState());
            }

            exactSpawnPos = exactSpawnPos.subtract(0, 1, 0);

            // Save current overworld pos before leaving
            player.setAttached(VWAttachment.LAST_OVERWORLD_POS, player.blockPosition());
        }

        VWNetworking.sendToPlayer(player, new PlayerEventsPayload(PlayerFlags.SCREEN_FADE_OUT));

        return new TeleportTransition(
                targetLevel,
                exactSpawnPos,
                Vec3.ZERO,
                yRot,
                xRot,
                relatives,
                TeleportTransition.PLAY_PORTAL_SOUND
                        .then(TeleportTransition.PLACE_PORTAL_TICKET)
        );
    }
}
