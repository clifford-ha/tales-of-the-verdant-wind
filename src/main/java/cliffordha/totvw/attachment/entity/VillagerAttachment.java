package cliffordha.totvw.attachment.entity;

import cliffordha.totvw.attachment.AttachmentUtil;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import static cliffordha.totvw.attachment.AttachmentUtil.*;

public class VillagerAttachment {
    private static final AttachmentUtil registry = new AttachmentUtil("villager_");
    public static final AttachmentType<Boolean> IS_VERDANT_TYPE = registry.registerBool("is_verdant_type", true);

    public static final AttachmentType<Integer> CD_HEAL_OTHERS = registry.registerInt("cd_heal_others", false);
    public static final AttachmentType<Integer> CD_HEAL_WOLF = registry.registerInt("cd_heal_wolf", false);
    public static final AttachmentType<Integer> CD_HEAL_IRON_GOLEM = registry.registerInt("cd_heal_iron_golem", false);
    public static final AttachmentType<Integer> CD_DISCOUNT_REROLL = registry.registerInt("cd_discount_reroll", false);

    public static final AttachmentType<Float> DISCOUNT_MODIFIER = registry.registerFloat("discount_modifier", false);
}
