package ru.xuipenic.minevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VisualsScreen extends Screen {
    private static final int GREEN = 0xFF43E59A, MUTED = 0xFF85899B, WHITE = 0xFFF0F1F7;
    private static final String[] TABS = {"HUD", "PLAYER", "WORLD", "ITEMS"};
    private final List<Feature> features = new ArrayList<>();
    private String selectedTab = "HUD";
    private TextFieldWidget search;
    private int panelX, panelY, panelWidth, panelHeight, scroll;

    public VisualsScreen() { super(Text.literal("MINE VISUALS 100")); createFeatures(); }
    private void createFeatures() {
        features.clear();
        add("FPS Counter", "HUD", "fps"); add("Coordinates XYZ", "HUD", "coords"); add("X Coordinate", "HUD", "coord_x");
        add("Y Coordinate", "HUD", "coord_y"); add("Z Coordinate", "HUD", "coord_z"); add("Chunk Position", "HUD", "chunk"); add("Real Clock", "HUD", "clock");
        add("Health", "PLAYER", "health"); add("Absorption Hearts", "PLAYER", "absorption"); add("Armor Points", "PLAYER", "armor");
        add("Hunger", "PLAYER", "hunger"); add("Saturation", "PLAYER", "saturation"); add("Experience Level", "PLAYER", "experience");
        add("Facing Direction", "PLAYER", "direction"); add("Yaw Angle", "PLAYER", "yaw"); add("Pitch Angle", "PLAYER", "pitch");
        add("Status Effects Count", "PLAYER", "effects"); add("Air Supply", "PLAYER", "air"); add("Sprinting Status", "PLAYER", "sprinting"); add("Sneaking Status", "PLAYER", "sneaking");
        add("Biome Name", "WORLD", "biome"); add("Dimension", "WORLD", "dimension"); add("Weather", "WORLD", "weather");
        add("World Clock", "WORLD", "world_time"); add("World Day", "WORLD", "day");
        add("Held Item Name", "ITEMS", "hand_item"); add("Held Item Count", "ITEMS", "hand_count"); add("Durability", "ITEMS", "hand_durability");
        add("Offhand Item", "ITEMS", "offhand"); add("Selected Hotbar Slot", "ITEMS", "selected_slot");
    }
    private void add(String name, String category, String id) { features.add(new Feature(name, category, id)); }
    @Override protected void init() {
        panelWidth = Math.min(760, width - 24); panelHeight = Math.min(510, height - 24);
        panelX = (width - panelWidth) / 2; panelY = (height - panelHeight) / 2; scroll = 0;
        search = new TextFieldWidget(textRenderer, panelX + panelWidth - 245, panelY + 67, 215, 24, Text.literal("Search"));
        search.setPlaceholder(Text.literal("Search modules...")); search.setMaxLength(40); addDrawableChild(search);
    }
    private List<Feature> visible() {
        List<Feature> result = new ArrayList<>(); String q = search == null ? "" : search.getText().toLowerCase(Locale.ROOT);
        for (Feature f : features) if (f.category.equals(selectedTab) && f.name.toLowerCase(Locale.ROOT).contains(q)) result.add(f);
        return result;
    }
    private int activeCount() { int n = 0; for (Feature f : features) if (VisualSettings.isEnabled(f.id, defaultEnabled(f.id))) n++; return n; }
    private boolean defaultEnabled(String id) { return switch (id) { case "fps", "coords", "health", "armor", "hunger", "experience", "direction", "biome", "weather", "world_time" -> true; default -> false; }; }
    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0xB8000000);
        ctx.fill(panelX - 2, panelY - 2, panelX + panelWidth + 2, panelY + panelHeight + 2, 0xFF242936);
        ctx.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xF00A0B10);
        ctx.fill(panelX, panelY, panelX + panelWidth, panelY + 3, GREEN);
        ctx.drawTextWithShadow(textRenderer, "MINE VISUALS 100", panelX + 27, panelY + 18, GREEN);
        ctx.drawTextWithShadow(textRenderer, "EMERALD CLIENT  •  FABRIC 1.21.1", panelX + 27, panelY + 37, MUTED);
        for (int i = 0; i < TABS.length; i++) {
            int x = panelX + 27 + i * 95; boolean selected = selectedTab.equals(TABS[i]);
            ctx.drawTextWithShadow(textRenderer, TABS[i], x, panelY + 83, selected ? GREEN : MUTED);
            if (selected) ctx.fill(x, panelY + 100, x + 55, panelY + 102, GREEN);
        }
        ctx.drawTextWithShadow(textRenderer, "SEARCH", panelX + panelWidth - 245, panelY + 50, MUTED);
        ctx.fill(panelX + 24, panelY + 108, panelX + panelWidth - 24, panelY + 109, 0xFF292D3A);
        List<Feature> list = visible();
        int cardX = panelX + 27, cardY = panelY + 124, cardW = (panelWidth - 82) / 2, cardH = 43, gap = 9;
        int rowsVisible = Math.max(1, (panelHeight - 185) / (cardH + gap));
        int maxScroll = Math.max(0, (list.size() + 1) / 2 - rowsVisible); scroll = Math.min(scroll, maxScroll);
        for (int i = 0; i < list.size(); i++) {
            int row = i / 2; if (row < scroll || row >= scroll + rowsVisible) continue;
            Feature f = list.get(i); int col = i % 2; int x = cardX + col * (cardW + 18); int y = cardY + (row - scroll) * (cardH + gap);
            boolean on = VisualSettings.isEnabled(f.id, defaultEnabled(f.id));
            boolean hover = mx >= x && mx <= x + cardW && my >= y && my <= y + cardH;
            ctx.fill(x, y, x + cardW, y + cardH, hover ? 0xFF202A2B : 0xFF171923);
            ctx.fill(x, y, x + 3, y + cardH, on ? GREEN : 0xFF444957);
            ctx.drawTextWithShadow(textRenderer, f.name, x + 13, y + 16, WHITE);
            int tx = x + cardW - 47; ctx.fill(tx, y + 12, tx + 34, y + 29, on ? 0xFF286C50 : 0xFF393D49);
            ctx.fill(tx + (on ? 19 : 2), y + 14, tx + (on ? 31 : 14), y + 27, on ? GREEN : 0xFF9BA0AD);
        }
        if (list.isEmpty()) ctx.drawCenteredTextWithShadow(textRenderer, "NO MODULES FOUND", panelX + panelWidth / 2, panelY + 235, MUTED);
        ctx.fill(panelX + 24, panelY + panelHeight - 40, panelX + panelWidth - 24, panelY + panelHeight - 39, 0xFF292D3A);
        ctx.drawTextWithShadow(textRenderer, "ACTIVE: " + activeCount() + " / " + features.size(), panelX + 27, panelY + panelHeight - 26, GREEN);
        ctx.drawTextWithShadow(textRenderer, "SCROLL TO VIEW  •  RIGHT SHIFT TO CLOSE", panelX + panelWidth - 260, panelY + panelHeight - 26, MUTED);
        super.render(ctx, mx, my, delta);
    }
    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            for (int i = 0; i < TABS.length; i++) { int x = panelX + 27 + i * 95; if (mx >= x && mx <= x + 75 && my >= panelY + 72 && my <= panelY + 105) { selectedTab = TABS[i]; scroll = 0; return true; } }
            List<Feature> list = visible(); int cardX = panelX + 27, cardY = panelY + 124, cardW = (panelWidth - 82) / 2, cardH = 43, gap = 9;
            int rowsVisible = Math.max(1, (panelHeight - 185) / (cardH + gap));
            for (int i = 0; i < list.size(); i++) { int row = i / 2; if (row < scroll || row >= scroll + rowsVisible) continue; int col = i % 2; int x = cardX + col * (cardW + 18), y = cardY + (row - scroll) * (cardH + gap); if (mx >= x && mx <= x + cardW && my >= y && my <= y + cardH) { Feature f = list.get(i); VisualSettings.setEnabled(f.id, !VisualSettings.isEnabled(f.id, defaultEnabled(f.id))); return true; } }
        }
        return super.mouseClicked(mx, my, button);
    }
    @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) { scroll = Math.max(0, scroll - (int)Math.signum(vertical)); return true; }
    @Override public boolean shouldPause() { return false; }
    private record Feature(String name, String category, String id) {}
}
