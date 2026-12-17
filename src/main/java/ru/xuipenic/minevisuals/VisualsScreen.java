package ru.xuipenic.minevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VisualsScreen extends Screen {
    private static final int GREEN = 0xFF55F2A0;
    private static final int WHITE = 0xFFF4F7F5;
    private static final int MUTED = 0xFFB1BDB7;
    private static final int PANEL = 0xF51A2421;
    private static final int CARD = 0xFF26312D;
    private static final int CARD_HOVER = 0xFF33443B;
    private static final String[] TABS = {"HUD", "PLAYER", "WORLD", "ITEMS"};

    private final List<Feature> features = new ArrayList<>();
    private String selectedTab = "HUD";
    private TextFieldWidget search;
    private int panelX, panelY, panelWidth, panelHeight, scroll;

    public VisualsScreen() {
        super(Text.literal("MINE VISUALS 100"));
        createFeatures();
    }

    private void createFeatures() {
        add("FPS Counter", "HUD", "fps");
        add("Coordinates XYZ", "HUD", "coords");
        add("X Coordinate", "HUD", "coord_x");
        add("Y Coordinate", "HUD", "coord_y");
        add("Z Coordinate", "HUD", "coord_z");
        add("Chunk Position", "HUD", "chunk");
        add("Real Clock", "HUD", "clock");

        add("Health", "PLAYER", "health");
        add("Absorption Hearts", "PLAYER", "absorption");
        add("Armor Points", "PLAYER", "armor");
        add("Hunger", "PLAYER", "hunger");
        add("Saturation", "PLAYER", "saturation");
        add("Experience Level", "PLAYER", "experience");
        add("Facing Direction", "PLAYER", "direction");
        add("Yaw Angle", "PLAYER", "yaw");
        add("Pitch Angle", "PLAYER", "pitch");
        add("Status Effects Count", "PLAYER", "effects");
        add("Air Supply", "PLAYER", "air");
        add("Sprinting Status", "PLAYER", "sprinting");
        add("Sneaking Status", "PLAYER", "sneaking");

        add("Biome Name", "WORLD", "biome");
        add("Dimension", "WORLD", "dimension");
        add("Weather", "WORLD", "weather");
        add("World Clock", "WORLD", "world_time");
        add("World Day", "WORLD", "day");

        add("Held Item Name", "ITEMS", "hand_item");
        add("Held Item Count", "ITEMS", "hand_count");
        add("Durability", "ITEMS", "hand_durability");
        add("Offhand Item", "ITEMS", "offhand");
        add("Selected Hotbar Slot", "ITEMS", "selected_slot");
    }

    private void add(String name, String category, String id) {
        features.add(new Feature(name, category, id));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(900, width - 32);
        panelHeight = Math.min(590, height - 32);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        scroll = 0;

        search = new TextFieldWidget(textRenderer,
                panelX + panelWidth - 250, panelY + 82,
                218, 26, Text.literal("Search modules"));
        search.setPlaceholder(Text.literal("Search modules..."));
        search.setMaxLength(40);
        search.setDrawsBackground(true);
        search.setEditableColor(0xFFFFFFFF);
        addDrawableChild(search);
    }

    private List<Feature> visible() {
        List<Feature> result = new ArrayList<>();
        String q = search == null ? "" : search.getText().toLowerCase(Locale.ROOT);
        for (Feature f : features) {
            if (f.category.equals(selectedTab) && f.name.toLowerCase(Locale.ROOT).contains(q)) {
                result.add(f);
            }
        }
        return result;
    }

    private int activeCount() {
        int n = 0;
        for (Feature f : features) if (VisualSettings.isEnabled(f.id, defaultEnabled(f.id))) n++;
        return n;
    }

    private boolean defaultEnabled(String id) {
        return switch (id) {
            case "fps", "coords", "health", "armor", "hunger", "experience",
                    "direction", "biome", "weather", "world_time" -> true;
            default -> false;
        };
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Keep the game visible behind the menu, but make the menu itself crisp and readable.
        ctx.fill(0, 0, width, height, 0x90000000);

        // Panel frame and solid surface.
        ctx.fill(panelX - 3, panelY - 3, panelX + panelWidth + 3, panelY + panelHeight + 3, 0xFF101713);
        ctx.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, PANEL);
        ctx.fill(panelX, panelY, panelX + panelWidth, panelY + 5, GREEN);
        ctx.fill(panelX, panelY + 5, panelX + panelWidth, panelY + 6, 0xFF426B55);

        ctx.drawTextWithShadow(textRenderer, "MINE VISUALS 100", panelX + 30, panelY + 24, GREEN);
        ctx.drawText(textRenderer, "EMERALD CLIENT  /  FABRIC 1.21.1",
                panelX + 30, panelY + 44, MUTED, false);
        ctx.drawText(textRenderer, "COSMETIC HUD MODULES",
                panelX + 30, panelY + 62, 0xFF82958B, false);

        // Tabs.
        for (int i = 0; i < TABS.length; i++) {
            int x = panelX + 30 + i * 112;
            boolean selected = selectedTab.equals(TABS[i]);
            if (selected) {
                ctx.fill(x - 9, panelY + 82, x + 83, panelY + 111, 0xFF254C39);
                ctx.fill(x - 9, panelY + 108, x + 83, panelY + 111, GREEN);
            }
            ctx.drawTextWithShadow(textRenderer, TABS[i], x + 8, panelY + 93,
                    selected ? GREEN : WHITE);
        }

        ctx.drawText(textRenderer, "SEARCH", panelX + panelWidth - 250,
                panelY + 68, MUTED, false);
        ctx.fill(panelX + 28, panelY + 119, panelX + panelWidth - 28,
                panelY + 120, 0xFF45534B);

        List<Feature> list = visible();
        int cardX = panelX + 30;
        int cardY = panelY + 140;
        int cardW = (panelWidth - 90) / 2;
        int cardH = 52;
        int gap = 12;
        int rowsVisible = Math.max(1, (panelHeight - 218) / (cardH + gap));
        int maxScroll = Math.max(0, (list.size() + 1) / 2 - rowsVisible);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        for (int i = 0; i < list.size(); i++) {
            int row = i / 2;
            if (row < scroll || row >= scroll + rowsVisible) continue;

            Feature f = list.get(i);
            int col = i % 2;
            int x = cardX + col * (cardW + 18);
            int y = cardY + (row - scroll) * (cardH + gap);
            boolean on = VisualSettings.isEnabled(f.id, defaultEnabled(f.id));
            boolean hover = mouseX >= x && mouseX <= x + cardW
                    && mouseY >= y && mouseY <= y + cardH;

            ctx.fill(x, y, x + cardW, y + cardH, hover ? CARD_HOVER : CARD);
            ctx.fill(x, y, x + 4, y + cardH, on ? GREEN : 0xFF59645E);
            ctx.drawTextWithShadow(textRenderer, f.name, x + 17, y + 21, WHITE);

            int tx = x + cardW - 55;
            int switchColor = on ? 0xFF277A55 : 0xFF46514B;
            ctx.fill(tx, y + 16, tx + 40, y + 36, switchColor);
            ctx.fill(tx + (on ? 22 : 4), y + 19,
                    tx + (on ? 36 : 18), y + 33,
                    on ? 0xFFFFFFFF : 0xFFB9C3BD);
        }

        if (list.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, "NO MODULES FOUND",
                    panelX + panelWidth / 2, panelY + 250, MUTED);
        }

        int footerY = panelY + panelHeight - 48;
        ctx.fill(panelX + 28, footerY, panelX + panelWidth - 28,
                footerY + 1, 0xFF45534B);
        ctx.drawTextWithShadow(textRenderer,
                "ACTIVE: " + activeCount() + " / " + features.size(),
                panelX + 30, footerY + 17, GREEN);
        ctx.drawText(textRenderer, "SCROLL TO VIEW  •  RIGHT SHIFT TO CLOSE",
                panelX + panelWidth - 280, footerY + 17, MUTED, false);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < TABS.length; i++) {
                int x = panelX + 30 + i * 112;
                if (mouseX >= x - 9 && mouseX <= x + 83
                        && mouseY >= panelY + 82 && mouseY <= panelY + 111) {
                    selectedTab = TABS[i];
                    scroll = 0;
                    if (search != null) search.setText("");
                    return true;
                }
            }

            List<Feature> list = visible();
            int cardX = panelX + 30;
            int cardY = panelY + 140;
            int cardW = (panelWidth - 90) / 2;
            int cardH = 52;
            int gap = 12;
            int rowsVisible = Math.max(1, (panelHeight - 218) / (cardH + gap));

            for (int i = 0; i < list.size(); i++) {
                int row = i / 2;
                if (row < scroll || row >= scroll + rowsVisible) continue;
                int col = i % 2;
                int x = cardX + col * (cardW + 18);
                int y = cardY + (row - scroll) * (cardH + gap);
                if (mouseX >= x && mouseX <= x + cardW
                        && mouseY >= y && mouseY <= y + cardH) {
                    Feature f = list.get(i);
                    VisualSettings.setEnabled(f.id,
                            !VisualSettings.isEnabled(f.id, defaultEnabled(f.id)));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY,
                                 double horizontal, double vertical) {
        scroll = Math.max(0, scroll - (int) Math.signum(vertical));
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private record Feature(String name, String category, String id) {}
}
