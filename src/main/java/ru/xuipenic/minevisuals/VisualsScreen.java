package ru.xuipenic.minevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

public class VisualsScreen extends Screen {
    private static final int GREEN = 0xFF62FFAE;
    private static final int WHITE = 0xFFF5FFF9;
    private static final int MUTED = 0xFFB7C9BF;
    private static final String[] TABS = {"HUD", "PLAYER", "WORLD", "ITEMS"};

    private String selectedTab = "HUD";
    private int panelX, panelY, panelWidth, panelHeight, scroll;

    public VisualsScreen() {
        super(Text.literal("MINE VISUALS 100"));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(1120, width - 24);
        panelHeight = Math.min(720, height - 24);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        scroll = 0;
    }

    // Replace Minecraft's strong blurred background with a clean dim overlay.
    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x99030806);
    }

    private List<VisualFeatures.Feature> visible() {
        return VisualFeatures.all().stream()
                .filter(feature -> feature.category().equals(selectedTab))
                .toList();
    }

    private boolean defaultEnabled(String id) {
        return switch (id) {
            case "fps", "clock", "coords", "health", "armor",
                 "hunger", "level", "facing", "biome", "weather" -> true;
            default -> false;
        };
    }

    private int activeCount() {
        int count = 0;
        for (var feature : VisualFeatures.all()) {
            if (VisualSettings.isEnabled(feature.id(), defaultEnabled(feature.id()))) count++;
        }
        return count;
    }

    private int columnsWidth() {
        return (panelWidth - 82) / 2;
    }

    private int cardY() {
        return panelY + 142;
    }

    private int cardHeight() {
        return 56;
    }

    private int cardGap() {
        return 10;
    }

    private int visibleRows() {
        return Math.max(1, (panelHeight - 250) / (cardHeight() + cardGap()));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Main window: fully opaque so text and cards stay crisp.
        ctx.fill(panelX - 3, panelY - 3, panelX + panelWidth + 3, panelY + panelHeight + 3, 0xFF07120D);
        ctx.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xFF101C16);
        ctx.fill(panelX, panelY, panelX + panelWidth, panelY + 5, GREEN);
        ctx.fill(panelX, panelY + 5, panelX + 5, panelY + panelHeight, 0xFF24583D);

        ctx.drawTextWithShadow(textRenderer, "MINE VISUALS 100", panelX + 30, panelY + 24, GREEN);
        ctx.drawText(textRenderer, "EMERALD CLIENT  /  FABRIC 1.21.1  /  COSMETIC HUD", panelX + 30, panelY + 46, MUTED, false);

        // Category tabs.
        for (int i = 0; i < TABS.length; i++) {
            int x = panelX + 30 + i * 124;
            boolean selected = selectedTab.equals(TABS[i]);
            int bg = selected ? 0xFF24583D : 0xFF1A2B22;
            ctx.fill(x - 8, panelY + 78, x + 100, panelY + 116, bg);
            if (selected) ctx.fill(x - 8, panelY + 112, x + 100, panelY + 116, GREEN);
            ctx.drawTextWithShadow(textRenderer, TABS[i], x + 12, panelY + 93, selected ? GREEN : WHITE);
        }

        ctx.fill(panelX + 30, panelY + 128, panelX + panelWidth - 30, panelY + 130, 0xFF34483C);

        List<VisualFeatures.Feature> features = visible();
        int left = panelX + 30;
        int top = cardY();
        int cardWidth = columnsWidth();
        int rowHeight = cardHeight() + cardGap();
        int rows = visibleRows();
        int maxScroll = Math.max(0, (features.size() + 1) / 2 - rows);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        for (int i = 0; i < features.size(); i++) {
            int row = i / 2;
            if (row < scroll || row >= scroll + rows) continue;

            VisualFeatures.Feature feature = features.get(i);
            int column = i % 2;
            int x = left + column * (cardWidth + 18);
            int y = top + (row - scroll) * rowHeight;
            boolean enabled = VisualSettings.isEnabled(feature.id(), defaultEnabled(feature.id()));
            boolean hovered = mouseX >= x && mouseX <= x + cardWidth && mouseY >= y && mouseY <= y + cardHeight();

            ctx.fill(x, y, x + cardWidth, y + cardHeight(), hovered ? 0xFF30483A : 0xFF203128);
            ctx.fill(x, y, x + 5, y + cardHeight(), enabled ? GREEN : 0xFF64746A);
            ctx.drawTextWithShadow(textRenderer, feature.name(), x + 17, y + 17, WHITE);
            ctx.drawText(textRenderer, feature.id(), x + 17, y + 36, 0xFFB2C7BA, false);

            int toggleX = x + cardWidth - 58;
            ctx.fill(toggleX, y + 17, toggleX + 44, y + 39, enabled ? 0xFF237C51 : 0xFF46564C);
            int knobX = enabled ? toggleX + 25 : toggleX + 4;
            ctx.fill(knobX, y + 20, knobX + 15, y + 36, 0xFFFFFFFF);
        }

        // Footer.
        int footerY = panelY + panelHeight - 48;
        ctx.fill(panelX + 30, footerY, panelX + panelWidth - 30, footerY + 2, 0xFF34483C);
        ctx.drawTextWithShadow(textRenderer, "ACTIVE  " + activeCount() + " / " + VisualFeatures.all().size(), panelX + 32, footerY + 19, GREEN);
        ctx.drawText(textRenderer, "SCROLL TO VIEW  •  RIGHT SHIFT TO CLOSE", panelX + panelWidth - 300, footerY + 19, MUTED, false);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < TABS.length; i++) {
                int x = panelX + 30 + i * 124;
                if (mouseX >= x - 8 && mouseX <= x + 100
                        && mouseY >= panelY + 78 && mouseY <= panelY + 116) {
                    selectedTab = TABS[i];
                    scroll = 0;
                    return true;
                }
            }

            List<VisualFeatures.Feature> features = visible();
            int left = panelX + 30;
            int top = cardY();
            int cardWidth = columnsWidth();
            int rowHeight = cardHeight() + cardGap();
            int rows = visibleRows();

            for (int i = 0; i < features.size(); i++) {
                int row = i / 2;
                if (row < scroll || row >= scroll + rows) continue;

                int column = i % 2;
                int x = left + column * (cardWidth + 18);
                int y = top + (row - scroll) * rowHeight;

                if (mouseX >= x && mouseX <= x + cardWidth
                        && mouseY >= y && mouseY <= y + cardHeight()) {
                    VisualFeatures.Feature feature = features.get(i);
                    boolean current = VisualSettings.isEnabled(feature.id(), defaultEnabled(feature.id()));
                    VisualSettings.setEnabled(feature.id(), !current);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxScroll = Math.max(0, (visible().size() + 1) / 2 - visibleRows());
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.signum(verticalAmount)));
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}