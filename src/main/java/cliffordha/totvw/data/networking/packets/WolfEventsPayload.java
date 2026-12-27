package cliffordha.totvw.data.networking.packets;

import cliffordha.totvw.TOTVW;
import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

public record WolfEventsPayload(
        List<Integer> flags

) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<WolfEventsPayload> TYPE =
            new CustomPacketPayload.Type<>(TOTVW.registerID("wolf_events"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WolfEventsPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.fromCodecTrusted(Codec.INT.listOf()), WolfEventsPayload::flags,
                    WolfEventsPayload::new
            );

    private static WolfEventsPayload EMPTY = new WolfEventsPayload(List.of());

    public static WolfEventsPayload setOf(int amount) {
        if (amount == 0) return EMPTY;
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < amount; i++) {
            list.add(i);
        }
        return new WolfEventsPayload(list);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
