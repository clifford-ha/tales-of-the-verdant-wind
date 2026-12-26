package cliffordha.totvw.data.networking;

import cliffordha.totvw.attachment.ColorFade;
import cliffordha.totvw.client.screen.AllianceConfirmationScreen;
import cliffordha.totvw.client.screen.TetherScreen;
import cliffordha.totvw.config.VWConfig;
import cliffordha.totvw.data.networking.packets.*;
import cliffordha.totvw.attachment.VWAttachment;
import cliffordha.totvw.attachment.entity.PlayerAttachment;
import cliffordha.totvw.attachment.entity.WolfAttachment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;

public class ClientboundPackets {
    public static void registerPackets() {
        ClientPlayNetworking.registerGlobalReceiver(OpenTetherManagerPayload.TYPE, (payload, context) ->
                context.client().setScreenAndShow(new TetherScreen(payload.entityId(), payload.tetherData(), null)));

        ClientPlayNetworking.registerGlobalReceiver(MobEffectInstancePayload.TYPE, (payload, context) -> {
            if (context.client().level != null && context.client().level.getEntity(payload.entityId()) instanceof Wolf wolf) {
                wolf.setAttached(VWAttachment.MOB_EFFECTS, new ArrayList<>(payload.instance()));
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(PlayerEventsPayload.TYPE, (payload, context) -> {
            Player player = context.client().player;
            if (player == null) return;

            int flag = payload.flag();
            switch (flag) {
                case PlayerFlags.SCREEN_FADE_IN -> player.setAttached(PlayerAttachment.COLOR_FADE, ColorFade.FADE_IN);
                case PlayerFlags.SCREEN_FADE_OUT ->  player.setAttached(PlayerAttachment.COLOR_FADE, ColorFade.FADE_OUT);
                case PlayerFlags.SCREEN_FADE_IN_FAST -> player.setAttached(PlayerAttachment.COLOR_FADE, ColorFade.FADE_IN_FAST);
                case PlayerFlags.SCREEN_FADE_OUT_FAST -> player.setAttached(PlayerAttachment.COLOR_FADE, ColorFade.FADE_OUT_FAST);
                case PlayerFlags.SCREEN_FADE_IN_SLOW -> player.setAttached(PlayerAttachment.COLOR_FADE, ColorFade.FADE_IN_SLOW);
                case PlayerFlags.SCREEN_FADE_OUT_SLOW -> player.setAttached(PlayerAttachment.COLOR_FADE, ColorFade.FADE_OUT_SLOW);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(ConfirmAlliance.TYPE, (payload, context) -> {
            if (context.client().level == null) return;
            Player other = context.client().level.getPlayerByUUID(payload.uuid());
            if (other != null) {
                context.client().setScreenAndShow(new AllianceConfirmationScreen(null, Component.literal(other.getPlainTextName()), other.getUUID(), false));
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(WolfEquipmentPayload.TYPE, (payload, context) -> {
            if (context.client().level != null && context.client().level.getEntity(payload.wolfId()) instanceof Wolf wolf) {
                if (payload.armorData().isEmpty()) wolf.removeAttached(WolfAttachment.ARMOR_DATA);
                else wolf.setAttached(WolfAttachment.ARMOR_DATA, payload.armorData());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(PlayerEquipmentPayload.TYPE, (payload, context) -> context.player().setAttached(PlayerAttachment.EQUIPMENTS, new ArrayList<>(payload.equipments())));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                sender.sendPacket(new ClientPrefsPayload(
                        VWConfig.get().SYNCED_SHOW_ATROCITY_COUNTER,
                        VWConfig.get().SYNCED_ENABLE_NOTIFIERS,
                        VWConfig.get().SYNCED_SHOW_WOLF_EFFECT_INDICATORS,

                        VWConfig.get().SYNCED_BENEDICTION_HEALTH_THRESHOLD,
                        VWConfig.get().SYNCED_WOLF_SHARES_BENEDICTION_STACK,
                        VWConfig.get().SYNCED_ALWAYS_TRIGGER_BLESSING,
                        VWConfig.get().SYNCED_TELEPORT_AFTER_SAVE,
                        VWConfig.get().SYNCED_WOLF_TP_METHOD,
                        VWConfig.get().SYNCED_PLAYER_TP_METHOD,
                        VWConfig.get().SYNCED_WOLF_TP_ALL
                ))
        );
    }
}
