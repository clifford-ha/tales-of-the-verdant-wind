package cliffordha.totvw.attachment.record;

import cliffordha.totvw.attachment.VWAttachment;
import cliffordha.totvw.datagen.VWAdvancements;
import cliffordha.totvw.util.AdvancementManager;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public record IntegerRecord(String title, Integer value) implements MobRecord {
    private static final int LIMIT = 100000;
    public static final IntegerRecord EMPTY = new IntegerRecord("", 0);
    public static final Codec<IntegerRecord> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.STRING.fieldOf("title").forGetter(IntegerRecord::title),
                    Codec.INT.fieldOf("value").forGetter(IntegerRecord::value)
            ).apply(instance, IntegerRecord::new)
    );
    public IntegerRecord(String title, Integer value) {
        this.title = title;
        this.value = Math.clamp(value, 0, LIMIT);
    }

    public IntegerRecord create(String title, int value) {
        return new IntegerRecord(title, value);
    }
    public static IntegerRecord create(String title) {
        return new IntegerRecord(title, 0);
    }

    public IntegerRecord setTitle(String title) {
        return create(title, value);
    }
    public IntegerRecord setValue(int value) {
        return create(title, Math.clamp(value, 0, LIMIT));
    }

    public IntegerRecord add(int value) {
        return create(title, value + this.value());
    }
    public IntegerRecord increment() {
        return add(1);
    }
    public IntegerRecord decrement() {
        return add(-1);
    }

    public static void updateRecord(LivingEntity entity, String title, int value) {
        List<IntegerRecord> updated = new ArrayList<>();
        boolean found = false;

        for (IntegerRecord oldRecord : of(entity)) {
            if (oldRecord.title().equals(title)) {
                IntegerRecord changed = new IntegerRecord(title, oldRecord.value() + value);
                updated.add(changed);
                found = true;
            } else {
                updated.add(oldRecord);
            }
        }
        if (!found) {
            IntegerRecord created = new IntegerRecord(title, value);
            updated.add(created);
        }

        entity.setAttached(VWAttachment.MOB_RECORD, updated);
        checkForAdvancement(entity);
    }
    public static void updateRecords(LivingEntity entity, IntegerRecord... records) {
        for (IntegerRecord record : records) {
            updateRecord(entity, record.title(), record.value());
        }
    }

    public static List<IntegerRecord> of(LivingEntity entity) {
        return entity.getAttachedOrElse(VWAttachment.MOB_RECORD, List.of());
    }
    public static IntegerRecord get(LivingEntity entity, String title, int optional) {
        List<IntegerRecord> records = of(entity);
        for (IntegerRecord record : records) {
            if (record.title().equals(title)) {
                return record;
            }
        }
        return new IntegerRecord(title, optional);
    }

    // WOLF
    public static final String TETHER_KILL_COUNT = "Tether Kill Count";
    public static final String WITHERWOLF_SUMMONS = "Witherwolf Summons";

    // PLAYER
    public static final String VOID_SENT = "Entities Sent to the Void";
    public static final String FRAGMENTED_WORLD_VISITS = "Visits to the Fragmented World";

    private static void checkForAdvancement(LivingEntity entity) {
        if (entity instanceof Wolf wolf) {
            if (!(wolf.getOwner() instanceof Player player)) return;
            IntegerRecord tetherKillCount = IntegerRecord.get(wolf, TETHER_KILL_COUNT, 0);
            IntegerRecord witherwolfSummons = IntegerRecord.get(wolf, WITHERWOLF_SUMMONS, 0);
            if (tetherKillCount.value() >= 1000) {
                AdvancementManager.award(player, VWAdvancements.SPIRITUAL_VANGUARD);
            }
            if (witherwolfSummons.value() > 20) {
                AdvancementManager.award(player, VWAdvancements.VOLATILE_NECROMANCY);
            }
        }
    }
}
