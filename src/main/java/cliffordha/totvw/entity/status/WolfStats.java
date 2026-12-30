package cliffordha.totvw.entity.status;

import cliffordha.totvw.attachment.*;
import cliffordha.totvw.attachment.entity.WolfAttachment;
import cliffordha.totvw.attachment.record.IntegerRecord;
import cliffordha.totvw.enchantment.ArcticWindsEnchantment;
import net.minecraft.world.entity.animal.wolf.Wolf;

import java.util.List;

public record WolfStats(
        String name,
        String UUID,
        String soulID,
        String familyID,

        String owner,
        String ownerUUID,

        String isVerdant,
        String benedictionStack,
        String attackCycle,
        int trySavePoints,
        String respawnDimension,
        String returnPoint,
        Runestone runestoneType,
        boolean hasArcticAffliction,

        List<NameHolder> trustedPlayers,
        List<NameHolder> aggressors,

        List<IntegerRecord> integerRecords
) {
    public static WolfStats valueOf(Wolf wolf) {
        var hasSoulID = wolf.getAttachedOrElse(WolfAttachment.SOUL_ID, AttachmentUtil.EMPTY_UUID);
        String SOUL_ID = hasSoulID != AttachmentUtil.EMPTY_UUID ? String.valueOf(wolf.getAttached(WolfAttachment.SOUL_ID)) : "None";
        var hasFamilyID = wolf.getAttachedOrElse(WolfAttachment.FAMILY_ID, AttachmentUtil.EMPTY_UUID);
        String FAMILY_ID = hasFamilyID != AttachmentUtil.EMPTY_UUID ? String.valueOf(wolf.getAttached(WolfAttachment.FAMILY_ID)) : "None";
        String OWNER = wolf.getOwner() != null ? wolf.getOwner().getPlainTextName() : "None";
        String OWNER_UUID = wolf.getOwner() != null ? wolf.getOwner().getStringUUID() : "None";

        ReturnPointData returnPoint = ReturnPointData.of(wolf);

        return new WolfStats(
                wolf.getPlainTextName(),
                wolf.getStringUUID(),
                SOUL_ID,
                FAMILY_ID,

                OWNER,
                OWNER_UUID,

                WolfAttachment.isVerdant(wolf) ? "True" : "False",
                WolfAttachment.getBenedictionStack(wolf) + "",
                WolfAttachment.getAttackCycle(wolf) + "",
                wolf.getAttachedOrElse(WolfAttachment.TRY_SAVE_POINTS, 0),
                returnPoint.getString(),
                returnPoint.getStringPos(),
                Runestone.getType(wolf),
                ArcticWindsEnchantment.afflictionStack(wolf) > 0,

                WolfAttachment.getTrustedPlayers(wolf),
                WolfAttachment.getAggressors(wolf),

                IntegerRecord.of(wolf)
        );
    }
}
