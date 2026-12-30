package cliffordha.totvw.attachment;

import cliffordha.totvw.attachment.entity.WolfAttachment;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;

import java.util.List;

public record TetherData(
        List<String> tetheredEntities,
        List<String> blacklistedEntities,
        boolean autoAttackTethered,
        boolean tetherChunkTicks
) {
    public static final TetherData EMPTY = new TetherData(List.of(), List.of(), false, false);
    public static final Codec<TetherData> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.STRING.listOf().fieldOf("tethered_entities").forGetter(TetherData::tetheredEntities),
                    Codec.STRING.listOf().fieldOf("blacklist_entities").forGetter(TetherData::blacklistedEntities),
                    Codec.BOOL.fieldOf("auto_attack_tethered").forGetter(TetherData::autoAttackTethered),
                    Codec.BOOL.fieldOf("tether_chunk_ticks").forGetter(TetherData::tetherChunkTicks)
            ).apply(instance, TetherData::new)
    );

    public static boolean isTethered(Wolf wolf, LivingEntity entity) {
        TetherData data = TetherData.of(wolf);
        if (data.tetheredEntities().isEmpty()) return false;
        for (String e : data.tetheredEntities()) {
            Identifier identifier = Identifier.tryParse(e);
            BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            if (identifier != null && identifier.equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))) {
                return true;
            }
        }
        return false;
    }
    private static TetherData create(List<String> tetheredEntities, List<String> blacklistedEntities, boolean autoAttack, boolean tetherChunkTicks) {
        return new TetherData(tetheredEntities, blacklistedEntities, autoAttack, tetherChunkTicks);
    }
    public static TetherData updateEntities(TetherData data, List<String> entities, List<String> blacklist) {
        return create(entities, blacklist, data.autoAttackTethered(), data.tetherChunkTicks());
    }
    public TetherData updateEntities(List<String> entities) {
        return create(entities, blacklistedEntities, autoAttackTethered, tetherChunkTicks);
    }
    public TetherData removeAllTethered() {
        return create(List.of(), blacklistedEntities, autoAttackTethered, tetherChunkTicks);
    }
    public TetherData updateBlacklisted(List<String> blacklist) {
        return create(tetheredEntities, blacklist, autoAttackTethered, tetherChunkTicks);
    }
    public static TetherData updateAutoAttack(TetherData data, boolean value) {
        return create(data.tetheredEntities(), data.blacklistedEntities(), value, data.tetherChunkTicks());
    }
    public static TetherData setLoadChunk(TetherData data, boolean value) {
        return create(data.tetheredEntities(), data.blacklistedEntities(), data.autoAttackTethered(), value);
    }
    public static TetherData of(Wolf wolf) {
        return wolf.getAttachedOrCreate(WolfAttachment.TETHER_DATA, () -> EMPTY);
    }

    public static boolean canLoadChunk(Wolf wolf) {
        if (!Runestone.hasTether(wolf)) return false;
        TetherData data = of(wolf);
        if (data.equals(TetherData.EMPTY)) return false;
        return data.tetherChunkTicks();
    }
    public static boolean isTetherBlacklisted(Wolf wolf, Entity entity) {
        List<String> blacklist = of(wolf).blacklistedEntities();
        if (blacklist.isEmpty()) return false;
        return blacklist.contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
    }
}
