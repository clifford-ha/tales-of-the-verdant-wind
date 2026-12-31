package cliffordha.totvw.client.screen;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.client.Changelogs;
import cliffordha.totvw.item.pages.FTextStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static cliffordha.totvw.util.TextFormat.fText;

public class ChangelogScreen extends VWScreen {
    private record Entry(String label, Supplier<String> info) {}

    private static final int ROW_H = 20;
    private static final int COLOR_HOVER = 0x33FFFFFF;

    private final String title;
    private static List<Entry> entries;
    private final Screen parent;

    private int listLeft, listRight, listTop, listBottom;

    public ChangelogScreen(String pageTitle, Screen parent) {
        super(Component.literal(TOTVW.MOD_NAME_LONG));
        this.title = pageTitle;
        this.parent = parent;
        List<Entry> versionEntries = new ArrayList<>();
        for (Pair<String, String> ver : Changelogs.getChangelogs()) {
            versionEntries.add(new Entry(ver.getA(), ver::getB));
        }
        entries = versionEntries;
    }

    public static List<Entry> getEntries() {
        return entries;
    }

    @Override
    protected void init() {
        initPanel();

        listRight = Mth.ceil(this.width * 0.6f);
        listLeft = (int) ((((double) this.width / 2) - (double) listRight / 2) * 0.3);
        listTop = Mth.ceil(this.height * 0.17f);
        listBottom = this.height - Mth.ceil(this.height * 0.1f);

        setupTrack(listTop, listBottom, (listBottom - listTop) / ROW_H, entries.size());
    }

    @Override
    protected int scrollStep() {
        return 1;
    }

    private int rowAt(double mx, double my) {
        return ConfigScreen.getRowAt(mx, my, listLeft, listRight, listTop, listBottom, scroll, ROW_H, entries.size());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        drawBackdrop(graphics);

        graphics.text(this.font, fText(FTextStyle.BOLD, title), listLeft, Mth.ceil(this.height * 0.12), COLOR_TEXT, false);

        int hovered = rowAt(graphics.mouseX(), graphics.mouseY());
        int end = Math.min(entries.size(), scroll + visibleItems);
        int y = listTop;
        for (int i = scroll; i < end; i++) {
            if (i == hovered) graphics.fill(listLeft, y, listRight, y + ROW_H, COLOR_HOVER);
            graphics.text(this.font, entries.get(i).label(), listLeft + 8, y + (ROW_H - this.font.lineHeight) / 2, COLOR_TEXT, false);
            y += ROW_H;
        }

        drawScrollbar(graphics);
        super.extractRenderState(graphics);
    }

    @Override
    public void onClose() {
        if (parent != null) {
            Minecraft.getInstance().setScreenAndShow(parent);
            return;
        }
        super.onClose();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;

        int index = rowAt(event.x(), event.y());
        if (index < 0) return false;

        Entry e = entries.get(index);
        Minecraft.getInstance().setScreenAndShow(new PageScreen(this, e.label().toUpperCase(), e.info()));
        return true;
    }
}