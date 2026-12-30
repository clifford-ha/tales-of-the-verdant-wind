package cliffordha.totvw.data.networking.packets;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.data.networking.WolfFlags;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record WolfEventsPayload(int wolfID, WolfFlags flag) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<WolfEventsPayload> TYPE =
            new CustomPacketPayload.Type<>(TOTVW.registerID("wolf_events"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WolfEventsPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, WolfEventsPayload::wolfID,
                    ByteBufCodecs.fromCodecTrusted(WolfFlags.CODEC), WolfEventsPayload::flag,
                    WolfEventsPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
