package cliffordha.totvw.attachment;

import cliffordha.totvw.registry.VWItems;
import cliffordha.totvw.attachment.entity.WolfAttachment;
import cliffordha.totvw.util.ItemManager;
import cliffordha.totvw.util.MessageSender;
import com.mojang.serialization.Codec;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public enum Runestone {
    EMPTY("EMPTY", "None"),

    GENESIS("Genesis Runestone", "None"),
    SOUL("Soul Runestone", "None"),
    TETHER("Tether Runestone", "Link"),
    HAVOC("Havoc Runestone", "Havoc"),
    EFFLORESCENCE("Efflorescence Runestone", "Verdant Bloom"),
    ;

    private final String name;
    private final String buff;
    public static final Codec<Runestone> CODEC = Codec.STRING.xmap(Runestone::valueOf, Runestone::name);

    Runestone(String name, String buff) {
        this.name = name;
        this.buff = buff;
    }

    public String getName() {
        return name;
    }
    private String getBuff() {
        return buff;
    }
    public static String getNameByStack(ItemStack stack) {
        if (stack.is(VWItems.GENESIS_RUNESTONE_PLATE)) {
            return GENESIS.name;
        } else if (stack.is(VWItems.SOUL_RUNESTONE_PLATE)) {
            return SOUL.name;
        } else if (stack.is(VWItems.TETHER_RUNESTONE_PLATE)) {
            return TETHER.name;
        } else if (stack.is(VWItems.HAVOC_RUNESTONE_PLATE)) {
            return HAVOC.name;
        } else if (stack.is(VWItems.EFFLORESCENCE_RUNESTONE_PLATE)) {
            return EFFLORESCENCE.name;
        }


        else {
            return "Invalid Runestone";
        }
    }
    private Item getRunestoneItem(Wolf wolf) {
        return getStack(wolf.getAttachedOrElse(WolfAttachment.RUNESTONE_TYPE, EMPTY)).getItem();
    }
    private static ItemStack getStack(Runestone type) {
        ItemStack stack;
        final ItemStack DEFAULT = new ItemStack(VWItems.GENESIS_RUNESTONE_PLATE);
        final ItemStack GENESIS = new ItemStack(VWItems.GENESIS_RUNESTONE_PLATE);
        final ItemStack SOUL = new ItemStack(VWItems.SOUL_RUNESTONE_PLATE);
        final ItemStack TETHER = new ItemStack(VWItems.TETHER_RUNESTONE_PLATE);
        final ItemStack HAVOC = new ItemStack(VWItems.HAVOC_RUNESTONE_PLATE);
        final ItemStack EFFLORESCENCE = new ItemStack(VWItems.EFFLORESCENCE_RUNESTONE_PLATE);
        switch (type) {
            case GENESIS -> stack = GENESIS;
            case SOUL -> stack = SOUL;
            case TETHER -> stack = TETHER;
            case HAVOC -> stack = HAVOC;
            case EFFLORESCENCE -> stack = EFFLORESCENCE;
            default -> stack = DEFAULT;
        }
        return stack;
    }

    public static boolean hasGenesis(Wolf wolf) {
        return hasRunestone(wolf, GENESIS);
    }
    public static boolean hasSoul(Wolf wolf) {
        return hasRunestone(wolf, SOUL);
    }
    public static boolean hasTether(Wolf wolf) {
        return hasRunestone(wolf, TETHER);
    }
    public static boolean hasHavoc(Wolf wolf) {
        return hasRunestone(wolf, HAVOC);
    }
    public static boolean hasEfflorescence(Wolf wolf) {
        return hasRunestone(wolf, EFFLORESCENCE);
    }

    private static boolean hasRunestone(LivingEntity entity, Runestone type) {
        return entity.getAttachedOrElse(WolfAttachment.RUNESTONE_TYPE, EMPTY) == type;
    }
    public static Runestone getType(Wolf wolf) {
        return wolf.getAttachedOrElse(WolfAttachment.RUNESTONE_TYPE, EMPTY);
    }
    public static void dropRunestone(Wolf wolf) {
        Runestone type = wolf.getAttachedOrElse(WolfAttachment.RUNESTONE_TYPE, EMPTY);
        if (type.equals(EMPTY)) return;
        wolf.drop(getStack(type), false, Prediction.SERVER_ONLY);
        wolf.removeAttached(WolfAttachment.RUNESTONE_TYPE);
    }
    public static void dropRunestone(Wolf wolf, Player receiver) {
        Runestone type = wolf.getAttachedOrElse(WolfAttachment.RUNESTONE_TYPE, EMPTY);
        if (type.equals(EMPTY)) return;
        ItemManager.addToInventory(receiver, type.getRunestoneItem(wolf));
        wolf.removeAttached(WolfAttachment.RUNESTONE_TYPE);
    }
    public static boolean hasRunestone(LivingEntity entity) {
        return !entity.getAttachedOrElse(WolfAttachment.RUNESTONE_TYPE, EMPTY).equals(EMPTY);
    }
    public static InteractionResult updateRunestone(Wolf wolf, Player player, Runestone type, ItemStack stack) {
        String name = wolf.getPlainTextName();
        Runestone current = wolf.getAttachedOrElse(WolfAttachment.RUNESTONE_TYPE, EMPTY);

        if (current == EMPTY) {
            wolf.setAttached(WolfAttachment.RUNESTONE_TYPE, type);
            ItemManager.consumeItem(player, stack);
            MessageSender.sendToChat(player, true, type.getName() + ": " + type.getBuff() +" buff is now activated for " + name + ".");
            return InteractionResult.SUCCESS;
        } else if (current == type) {
            MessageSender.sendToChat(player, true, name + " already uses this runestone type.");
            return InteractionResult.FAIL;
        } else {
            wolf.drop(getStack(current), false, Prediction.SERVER_ONLY);
            wolf.setAttached(WolfAttachment.RUNESTONE_TYPE, type);
            ItemManager.consumeItem(player, stack);
            MessageSender.sendToChat(player, true, name + "'s Runestone buff has been changed to " + type.getBuff() + ".");
            return InteractionResult.SUCCESS;
        }
    }
}
