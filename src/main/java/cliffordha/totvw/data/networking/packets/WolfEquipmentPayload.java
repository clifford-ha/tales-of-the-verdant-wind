package cliffordha.totvw.data.networking.packets;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.attachment.ArmorData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record WolfEquipmentPayload(
        int wolfId,
        ArmorData armorData
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<WolfEquipmentPayload> TYPE =
            new CustomPacketPayload.Type<>(TOTVW.registerID("wolf_equipment"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WolfEquipmentPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, WolfEquipmentPayload::wolfId,
                    ByteBufCodecs.fromCodecTrusted(ArmorData.CODEC), WolfEquipmentPayload::armorData,
                    WolfEquipmentPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
