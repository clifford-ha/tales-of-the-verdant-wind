package cliffordha.totvw.attachment;

import cliffordha.totvw.util.TextPopup;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record DamageApplier(ResourceKey<DamageType> damageType, float amount, UUID entityID) {
    public static final Codec<DamageApplier> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ResourceKey.codec(Registries.DAMAGE_TYPE).fieldOf("damage_type").forGetter(DamageApplier::damageType),
                    Codec.FLOAT.fieldOf("amount").forGetter(DamageApplier::amount),
                    UUIDUtil.CODEC.fieldOf("entityID").forGetter(DamageApplier::entityID)
            ).apply(instance, DamageApplier::new)
    );

    public static void apply(ServerLevel level, LivingEntity entity) {
        if (!entity.hasAttached(VWAttachment.DAMAGE_APPLIER)) return;

        List<DamageApplier> damageAppliers = new ArrayList<>(of(entity));
        if (damageAppliers.isEmpty()) return;

        DamageApplier applier = damageAppliers.getFirst();

        Entity directSource = level.getEntity(applier.entityID());
        DamageSource damageSource = level.damageSources().source(applier.damageType(), directSource);
        if (damageSource.is(DamageTypes.ARROW)) return;

        float damage = entity.getDamageAfterArmorAbsorb(damageSource, applier.amount());
        damage = entity.getDamageAfterMagicAbsorb(damageSource, damage);

        TextPopup.showBold(entity, "" + damage, 3.0);

        // pseudo hurt animation
        entity.hurtServer(level, damageSource, 0);
        entity.setHealth(entity.getHealth() - damage);

        damageAppliers.remove(applier);

        if (damageAppliers.isEmpty()) {
            entity.removeAttached(VWAttachment.DAMAGE_APPLIER);
            return;
        }
        entity.setAttached(VWAttachment.DAMAGE_APPLIER, damageAppliers);
    }

    public static boolean queue(Entity entity, ResourceKey<DamageType> type, float amount, @Nullable UUID source) {
        if (amount <= 0 || entity == null) return false;
        if (entity.isPermanentlyInvulnerable()) {
            AttachmentUtil.removeIf(entity, VWAttachment.DAMAGE_APPLIER);
            return false;
        }

        List<DamageApplier> appliers = new ArrayList<>(of(entity));
        if (appliers.size() >= 20) return false;

        appliers.add(new DamageApplier(type, amount, source));

        appliers.stream().filter(x -> x.damageType() == type).findFirst().ifPresent(e -> {
            appliers.set(appliers.indexOf(e), new DamageApplier(type, amount + e.amount(), source));
        });

        entity.setAttached(VWAttachment.DAMAGE_APPLIER, appliers);
        return true;
    }
    public static List<DamageApplier> of(Entity entity) {
        return entity.getAttachedOrElse(VWAttachment.DAMAGE_APPLIER, List.of());
    }
}
