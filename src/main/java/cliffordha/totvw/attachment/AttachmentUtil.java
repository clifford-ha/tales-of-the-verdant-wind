package cliffordha.totvw.attachment;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.attachment.record.IntegerRecord;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.*;

public class AttachmentUtil {
    private final String prefix;
    public AttachmentUtil(String prefix) {
        this.prefix = prefix;
    }
    public AttachmentUtil() {
        this.prefix = "";
    }
    public static final UUID EMPTY_UUID = new UUID(0L, 0L);

    public static void removeIf(Entity entity, AttachmentType<?> type) {
        if (entity.hasAttached(type)) {
            entity.removeAttached(type);
        }
    }
    public static void removeAllIf(Entity entity, List<AttachmentType<?>> list) {
        for (AttachmentType<?> type : list) {
            if (entity.hasAttached(type)) {
                entity.removeAttached(type);
            }
        }
    }

    public AttachmentType<HavocData> registerHavocData(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder.persistent(HavocData.CODEC)
                        .syncWith(ByteBufCodecs.fromCodecTrusted(HavocData.CODEC), AttachmentSyncPredicate.all())
                        .initializer(() -> HavocData.NONE)
        );
    }
    public AttachmentType<Runestone> registerRunestone(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder.persistent(Runestone.CODEC)
                        .syncWith(ByteBufCodecs.fromCodecTrusted(Runestone.CODEC), AttachmentSyncPredicate.all())
                        .initializer(() -> Runestone.EMPTY)
        );
    }
    public AttachmentType<List<NameHolder>> registerTrustData(String name) {
        return registerTrustData(name, false);
    }
    public AttachmentType<List<NameHolder>> registerTrustData(String name, boolean copyOnDeath) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> {
                    builder.persistent(NameHolder.CODEC.listOf())
                            .syncWith(ByteBufCodecs.fromCodecTrusted(NameHolder.CODEC.listOf()), AttachmentSyncPredicate.all())
                            .initializer(ArrayList::new);
                    if (copyOnDeath) builder.copyOnDeath();
                }
        );
    }
    public AttachmentType<List<CompoundTag>> registerCompoundList(String name, boolean copyOnDeath) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> {
                    builder.persistent(CompoundTag.CODEC.listOf())
                            .syncWith(ByteBufCodecs.fromCodecTrusted(CompoundTag.CODEC.listOf()), AttachmentSyncPredicate.all())
                            .initializer(ArrayList::new);
                    if (copyOnDeath) builder.copyOnDeath();
                }
        );
    }
    public AttachmentType<List<String>> registerStringList(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder.persistent(Codec.STRING.listOf())
                        .syncWith(ByteBufCodecs.fromCodecTrusted(Codec.STRING.listOf()), AttachmentSyncPredicate.all())
                        .initializer(ArrayList::new)
        );
    }
    public AttachmentType<UUID> registerUUID(String name) {
        return registerUUID(name, false);
    }
    private AttachmentType<UUID> registerUUID(String name, boolean copyOnDeath) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> {
                    builder.persistent(UUIDUtil.CODEC)
                            .syncWith(ByteBufCodecs.fromCodecTrusted(UUIDUtil.CODEC), AttachmentSyncPredicate.all())
                            .initializer(() -> EMPTY_UUID);
                    if (copyOnDeath) builder.copyOnDeath();
                }
        );
    }
    public AttachmentType<ReturnPointData> registerReturnPointData(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder.persistent(ReturnPointData.CODEC)
                        .syncWith(ByteBufCodecs.fromCodecTrusted(ReturnPointData.CODEC), AttachmentSyncPredicate.all())
                        .initializer(() -> ReturnPointData.DEFAULT)
        );
    }
    public AttachmentType<BlockPos> registerBlockPos(String name) {
        return registerBlockPos(name, false);
    }
    public AttachmentType<BlockPos> registerBlockPos(String name, boolean copyOnDeath) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> {
                    builder.persistent(BlockPos.CODEC)
                            .syncWith(BlockPos.STREAM_CODEC, AttachmentSyncPredicate.all())
                            .initializer(() -> BlockPos.ZERO);
                    if (copyOnDeath) builder.copyOnDeath();
                }
        );
    }
    private <E> Codec<Collection<E>> collectionOf(Codec<E> elementCodec) {
        return elementCodec.listOf().xmap(
                ArrayList::new,
                ArrayList::new
        );
    }
    public final Codec<Collection<MobEffectInstance>> EFFECT_COLLECTION_CODEC = collectionOf(MobEffectInstance.CODEC);
    public AttachmentType<Collection<MobEffectInstance>> registerEffectsCollection(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder
                        .initializer(ArrayList::new)
        );
    }
    public AttachmentType<List<ArmorData>> registerArmorList(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder.persistent(ArmorData.CODEC.listOf())
                        .syncWith(ByteBufCodecs.fromCodecTrusted(ArmorData.CODEC.listOf()), AttachmentSyncPredicate.all())
                        .initializer(ArrayList::new)
        );
    }
    public AttachmentType<ArmorData> registerArmorData(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder.persistent(ArmorData.CODEC)
                        .syncWith(ByteBufCodecs.fromCodecTrusted(ArmorData.CODEC), AttachmentSyncPredicate.all())
                        .initializer(() -> ArmorData.NONE)
        );
    }
    public AttachmentType<TetherData> registerTetherData(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder.persistent(TetherData.CODEC)
                        .syncWith(ByteBufCodecs.fromCodecTrusted(TetherData.CODEC), AttachmentSyncPredicate.all())
                        .initializer(() -> TetherData.EMPTY)
        );
    }
    public AttachmentType<List<DamageApplier>> registerDamageApplier(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder.persistent(DamageApplier.CODEC.listOf())
                        .copyOnDeath()
                        .initializer(ArrayList::new)
        );
    }
    public AttachmentType<List<IntegerRecord>> registerMobRecord(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder.persistent(IntegerRecord.CODEC.listOf())
                        .syncWith(ByteBufCodecs.fromCodecTrusted(IntegerRecord.CODEC.listOf()), AttachmentSyncPredicate.all())
                        .copyOnDeath()
                        .initializer(ArrayList::new)
        );
    }
    public AttachmentType<WakingFog> registerWakingFog(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder.persistent(WakingFog.CODEC)
                        .syncWith(ByteBufCodecs.fromCodecTrusted(WakingFog.CODEC), AttachmentSyncPredicate.all())
                        .initializer(() -> WakingFog.DEFAULT)
        );
    }
    public AttachmentType<WolfFragmentData> registerWitherwolf(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder.persistent(WolfFragmentData.CODEC)
                        .syncWith(ByteBufCodecs.fromCodecTrusted(WolfFragmentData.CODEC), AttachmentSyncPredicate.all())
                        .initializer(() -> WolfFragmentData.EMPTY)
        );
    }
    public AttachmentType<ColorFade> registerColorFade(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder
                        .syncWith(ByteBufCodecs.fromCodecTrusted(ColorFade.CODEC), AttachmentSyncPredicate.all())
                        .initializer(() -> ColorFade.FADE_IN)
        );
    }
    public AttachmentType<Integer> registerUnsyncedInt(String name) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> builder.initializer(() -> 0)
        );
    }
    public AttachmentType<Integer> registerInt(String name) {
        return registerInt(name, false);
    }
    public AttachmentType<Integer> registerInt(String name, boolean copyOnDeath) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> {
                    builder.persistent(Codec.INT)
                            .syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.all())
                            .initializer(() -> 0);
                    if (copyOnDeath) builder.copyOnDeath();
                }
        );
    }
    public AttachmentType<Boolean> registerBool(String name) {
        return registerBool(name, false);
    }
    public AttachmentType<Boolean> registerBool(String name, boolean copyOnDeath) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> {
                    builder.persistent(Codec.BOOL)
                            .syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all())
                            .initializer(() -> false);
                    if (copyOnDeath) builder.copyOnDeath();
                }
        );
    }
    public AttachmentType<Float> registerFloat(String name, boolean copyOnDeath) {
        return AttachmentRegistry.create(
                TOTVW.registerID(prefix + name),
                builder -> {
                    builder.persistent(Codec.FLOAT)
                            .syncWith(ByteBufCodecs.FLOAT, AttachmentSyncPredicate.all())
                            .initializer(() -> 0.0f);
                    if (copyOnDeath) builder.copyOnDeath();
                }
        );
    }
}
