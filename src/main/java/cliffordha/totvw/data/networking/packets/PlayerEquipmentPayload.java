package cliffordha.totvw.data.networking.packets;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.attachment.ArmorData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public record PlayerEquipmentPayload(
        ArmorData armorData,
        List<ArmorData> equipments

) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PlayerEquipmentPayload> TYPE =
            new CustomPacketPayload.Type<>(TOTVW.registerID("player_equipment"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerEquipmentPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.fromCodecTrusted(ArmorData.CODEC), PlayerEquipmentPayload::armorData,
                    ByteBufCodecs.fromCodecTrusted(ArmorData.CODEC.listOf()), PlayerEquipmentPayload::equipments,
                    PlayerEquipmentPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
