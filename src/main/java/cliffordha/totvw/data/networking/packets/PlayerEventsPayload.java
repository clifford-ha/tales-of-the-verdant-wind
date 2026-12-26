package cliffordha.totvw.data.networking.packets;

import cliffordha.totvw.TOTVW;
import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record PlayerEventsPayload(int flag) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PlayerEventsPayload> TYPE = new Type<>(TOTVW.registerID("player_events"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerEventsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodecTrusted(Codec.INT),
            PlayerEventsPayload::flag,
            PlayerEventsPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
