package cliffordha.totvw.item.custom;

import cliffordha.totvw.registry.attachments.VWAttachment;
import cliffordha.totvw.util.MessageSender;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class AttachmentsRemover extends Item {
    public AttachmentsRemover(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        int count = 0;
        for (AttachmentType<?> attachment : VWAttachment.PLAYER_ATTACHMENTS) {
            if (player.hasAttached(attachment)) {
                player.removeAttached(attachment);
                count++;
            }
        }
        for (AttachmentType<?> attachment : VWAttachment.MISC_ATTACHMENTS) {
            if (player.hasAttached(attachment)) {
                player.removeAttached(attachment);
                count++;
            }
        }
        String empty = "No attachments were removed";
        String one = "1 attachment was removed";
        String many = count + " attachments were removed";
        MessageSender.sendToChat(player, true, count > 0 ? (count == 1 ? one: many) : empty);

        return super.use(level, player, hand);
    }
}
