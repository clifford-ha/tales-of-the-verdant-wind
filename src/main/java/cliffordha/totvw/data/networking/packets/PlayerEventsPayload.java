package cliffordha.totvw.data.networking.packets;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.data.networking.ScreenFlags;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record PlayerEventsPayload(ScreenFlags screenFlags) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PlayerEventsPayload> TYPE = new Type<>(TOTVW.registerID("player_events"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerEventsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodecTrusted(ScreenFlags.CODEC), PlayerEventsPayload::screenFlags,
            PlayerEventsPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
