package cliffordha.totvw.client.screen;

import cliffordha.totvw.data.networking.WolfFlags;
import cliffordha.totvw.item.pages.FTextColor;
import cliffordha.totvw.data.networking.packets.WolfEventsPayload;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.attachment.ReturnPointData;
import cliffordha.totvw.attachment.Runestone;
import cliffordha.totvw.attachment.TetherData;
import cliffordha.totvw.attachment.entity.WolfAttachment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.wolf.Wolf;

import java.util.function.Supplier;

import static cliffordha.totvw.util.TextFormat.cText;

public class WolfPageScreen extends WolfTextScreen {
    private final String pageTitle;
    private boolean record;

    public WolfPageScreen(String pageTitle, Supplier<String> liveSupplier, Supplier<Wolf> wolfSupplier) {
        super(Component.literal(pageTitle).withColor(VWColors.WITHERING), liveSupplier, wolfSupplier);
        this.pageTitle = pageTitle;
        this.record = ReturnPointData.of(this.wolf).recordAfter();
    }

    @Override
    protected String titleText() {
        return this.pageTitle;
    }

    @Override
    protected void init() {
        super.init();

        Runestone type = Runestone.getType(wolf);
        boolean returnMethod = wolf.getAttachedOrElse(WolfAttachment.BENEDICTION, 0) > 0 && ReturnPointData.of(wolf).isValid();
        boolean runestone = !type.equals(Runestone.EMPTY);

        int btnY = this.topPos + 3;
        int btnX = closeButtonX() - 97;

        if (returnMethod) {
            this.addRenderableWidget(
                    Button.builder(Component.literal("BRP: " + (record ? "Record" : "SavedPos")), b -> {
                                if (Minecraft.getInstance().hasShiftDown()) {
                                    ClientPlayNetworking.send(new WolfEventsPayload(wolf.getId(), WolfFlags.REMOVE_RETURN_POINT));
                                    this.onClose();
                                } else {
                                    ClientPlayNetworking.send(new WolfEventsPayload(wolf.getId(), WolfFlags.CHANGE_BENEDICTION_RETURN_METHOD));
                                    record = !record;
                                    b.setMessage(Component.literal("BRP: " + (record ? "Record" : "SavedPos")));
                                }
                            })
                            .tooltip(Tooltip.create(text(
                                    "[Benediction Return Point] allows " + wolf.getPlainTextName() + " to teleport to a saved position or be recorded to save them from death.\n\nRead additional info in the Features Handbook. \n\n"
                                            + cText(FTextColor.GRAY, "Hold shift to remove saved position")
                            )))
                            .bounds(btnX, btnY, 95, XY_SIZE)
                            .build()
            );
        }

        if (runestone) {
            boolean isTether = type == Runestone.TETHER;
            String tether = "Click to open " + type.getName().replace("Runestone", "Manager screen");
            this.addRenderableWidget(
                    Button.builder(Component.literal("Runestone"), b -> {
                                if (Minecraft.getInstance().hasShiftDown()) {
                                    ClientPlayNetworking.send(new WolfEventsPayload(wolf.getId(), WolfFlags.DROP_RUNESTONE));
                                    this.onClose();
                                } else if (isTether) {
                                    Minecraft.getInstance().setScreenAndShow(new TetherScreen(wolf.getId(), TetherData.of(wolf), this));
                                }
                            })
                            .tooltip(Tooltip.create(
                                    text(cText(FTextColor.GRAY, (isTether ? tether + "\n\n" : "") + cText(FTextColor.GRAY, "Hold shift to drop " + type.getName())))
                            ))
                            .bounds(btnX - (returnMethod ? 97 : 0), btnY, 95, XY_SIZE)
                            .build()
            );
        }
    }
}