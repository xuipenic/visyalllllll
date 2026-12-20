package ru.xuipenic.minevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

public class VisualsScreen extends Screen {
    private static final int GREEN = 0xFF63E6A5;
    private static final int WHITE = 0xFFF0F5F2;
    private static final int MUTED = 0xFF91A49A;
    private static final String[] TABS = {"HUD", "PLAYER", "WORLD", "ITEMS", "KILL", "VISUALS", "EFFECTS", "MUSIC", "GAMEPLAY"};
    private static final String[] TAB_NAMES = {"Визуализация", "Игрок", "Мир", "Предметы", "Эффекты убийств", "Интерфейс", "Эффекты", "Музыка", "Геймплей"};
    private static final String[] TAB_HINTS = {"Информация на экране", "Параметры персонажа", "Данные окружения", "Инвентарь и вещи", "Частицы при убийствах", "Изменение HUD", "Частицы и анимации", "Плеер и управление", "Камера и управление"};

    private String selectedTab = "HUD";
    private int panelX, panelY, panelWidth, panelHeight, scroll;
    private int sidebarWidth = 184;
    private boolean compact;

    private int navRowHeight() { return compact ? 22 : 55; }
    private int navStart() { return panelY + (compact ? 76 : 108); }
    private int cardTop() { return panelY + (compact ? 112 : 154); }
    private int cardHeight() { return compact ? 48 : 62; }
    private int rowGap() { return compact ? 7 : 10; }
    private int rowsVisible() {
        int available = panelY + panelHeight - (compact ? 42 : 78) - cardTop();
        return Math.max(1, (available + rowGap()) / (cardHeight() + rowGap()));
    }
    private int cardWidth() {
        int columns = compact ? 1 : 2;
        return Math.max(90, (contentWidth() - (columns - 1) * 14) / columns);
    }
    private String fitText(String value, int maxWidth) {
        if (maxWidth <= 0) return "";
        String result = value;
        while (!result.isEmpty() && textRenderer.getWidth(result) > maxWidth)
            result = result.substring(0, result.length() - 1);
        if (!result.equals(value) && result.length() > 1)
            result = result.substring(0, result.length() - 1) + "…";
        return result;
    }

    public VisualsScreen() { super(Text.literal("MINE VISUALS — настройки")); }

    @Override protected void init() {
        compact = width < 760 || height < 520;
        panelWidth = Math.max(1, Math.min(1080, width - (compact ? 12 : 28)));
        panelHeight = Math.max(1, Math.min(650, height - (compact ? 12 : 24)));
        sidebarWidth = compact ? Math.min(154, Math.max(116, panelWidth / 3)) : 184;
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        scroll = 0;
    }

    @Override public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xB8000508);
    }

    private List<VisualFeatures.Feature> visible() {
        return VisualFeatures.all().stream().filter(f -> f.category().equals(selectedTab)).toList();
    }

    private boolean defaultEnabled(String id) {
        return switch (id) {
            case "fps", "clock", "coords", "health", "armor", "hunger", "level", "facing", "biome", "weather", "kill_emerald" -> true;
            default -> false;
        };
    }

    private int activeCount() {
        int n = 0;
        for (var f : VisualFeatures.all()) if (VisualSettings.isEnabled(f.id(), defaultEnabled(f.id()))) n++;
        return n;
    }

    private String categoryName() {
        for (int i = 0; i < TABS.length; i++) if (TABS[i].equals(selectedTab)) return TAB_NAMES[i];
        return "Модули";
    }

    private String russianName(VisualFeatures.Feature f) {
        String id = f.id();
        if (id.startsWith("slot_")) return "Ячейка инвентаря №" + (Integer.parseInt(id.substring(5)) + 1);
        return switch (id) {
            case "ambient_aura" -> "Аура частиц"; case "footstep_trail" -> "Следы при ходьбе";
            case "damage_flash" -> "Вспышка урона"; case "custom_health_bar" -> "Полоска здоровья";
            case "pickup_sparkles" -> "Искры подбора"; case "armor_indicator" -> "Индикатор брони"; case "hotbar_highlight" -> "Подсветка хотбара";
            case "kill_emerald" -> "Emerald Burst"; case "kill_lightning" -> "Lightning Kill";
            case "kill_soul" -> "Soul Explosion"; case "kill_star" -> "Star Kill"; case "kill_fire" -> "Fire Ring"; case "kill_black_hole" -> "Чёрная дыра";
            case "better_near" -> "Better Near — игроки рядом";
            case "music_toggle" -> "Музыка: вкл / пауза";
            case "auto_sprint" -> "Автобег";
            case "no_view_bobbing" -> "Без покачивания камеры";
            case "auto_jump" -> "Автопрыжок";
            case "fullbright" -> "Повышенная яркость";
            case "sprint_lock" -> "Фиксация бега";
            case "zoom_hold" -> "Приближение камеры";
            case "auto_clicker_left" -> "Автокликер ЛКМ";
            case "auto_clicker_right" -> "Автокликер ПКМ";
            case "aura_crystal" -> "Кристальная аура"; case "aura_soul" -> "Духовная аура";
            case "aura_flame" -> "Огненная аура"; case "aura_hearts" -> "Сердечная аура";
            case "aura_enchant" -> "Магическая аура"; case "trail_crystal" -> "Кристальный след";
            case "trail_soul" -> "Духовный след"; case "trail_flame" -> "Огненный след";
            case "trail_enchant" -> "Магический след"; case "jump_effect" -> "Эффект прыжка";
            case "landing_effect" -> "Эффект приземления"; case "water_bubbles" -> "Пузырьки в воде";
            case "sprint_sparks" -> "Искры бега"; case "low_health_pulse" -> "Пульс низкого здоровья";
            case "custom_crosshair" -> "Изумрудный прицел"; case "center_dot" -> "Точка прицела";
            case "world_time_panel" -> "Панель времени мира"; case "biome_panel" -> "Панель биома";
            case "speedometer" -> "Спидометр"; case "totem_pop_particles" -> "Частицы тотема";
            case "ping_panel" -> "Пинг на экране";
            case "direction_compass" -> "Компас направлений";
            case "coords_panel" -> "Панель координат";
            case "health_text_panel" -> "Здоровье на экране";
            case "hunger_text_panel" -> "Голод на экране";
            case "xp_text_panel" -> "Опыт на экране";
            case "armor_text_panel" -> "Броня на экране";
            case "main_hand_panel" -> "Предмет в руке";
            case "offhand_panel" -> "Предмет во второй руке";
            case "fps_panel" -> "FPS на экране";
            case "day_phase_panel" -> "Фаза дня на экране";
            case "light_level_panel" -> "Освещённость на экране";
            case "elytra_trail" -> "След элитр";
            case "water_entry_splash" -> "Всплеск при входе в воду";
            case "water_exit_splash" -> "Брызги при выходе из воды";
            case "night_fireflies" -> "Ночные светлячки";
            case "potion_aura" -> "Магия зелий";
            case "rain_mist" -> "Дождевые капли";
            case "lava_sparks" -> "Искры лавы";
            case "damage_stars" -> "Звёзды при получении урона";
            case "walking_sparkles" -> "Искры при ходьбе";
            case "world_info_panel" -> "Панель мира";
            case "position_panel" -> "Панель позиции";
            case "inventory_summary_panel" -> "Сводка инвентаря";
            case "world_age_panel" -> "Возраст мира";
            case "day_clock_panel" -> "Часы мира";
            case "weather_status_panel" -> "Погода мира";
            case "dimension_panel" -> "Измерение на экране";
            case "chunk_panel" -> "Текущий чанк";
            case "facing_panel" -> "Сторона света";
            case "yaw_pitch_panel" -> "Углы камеры";
            case "health_percent_panel" -> "Здоровье в процентах";
            case "absorption_panel" -> "Дополнительные сердца";
            case "air_supply_panel" -> "Запас воздуха";
            case "food_percent_panel" -> "Голод в процентах";
            case "saturation_panel" -> "Насыщение голода";
            case "armor_durability_panel" -> "Прочность брони";
            case "offhand_durability_panel" -> "Прочность второй руки";
            case "selected_slot_panel" -> "Выбранная ячейка";
            case "hotbar_items_panel" -> "Предметы хотбара";
            case "effects_count_panel" -> "Количество эффектов";
            case "fire_status_panel" -> "Статус огня";
            case "water_status_panel" -> "Статус воды";
            case "target_position_panel" -> "Позиция блока под ногами";
            case "biome_name_panel" -> "Название биома";
            case "block_underfoot_panel" -> "Блок под ногами";
            case "horizontal_speed_panel" -> "Скорость по горизонтали";
            case "vertical_speed_panel" -> "Скорость по вертикали";
            case "movement_state_panel" -> "Состояние движения";
            case "sprint_state_panel" -> "Статус бега";
            case "sneak_state_panel" -> "Статус приседания";
            case "swimming_state_panel" -> "Статус плавания";
            case "flying_state_panel" -> "Статус полёта";
            case "session_timer_panel" -> "Таймер сессии";
            case "crystal_footsteps" -> "Кристальные шаги";
            case "soul_footsteps" -> "Духовные шаги";
            case "heart_footsteps" -> "Сердечки при ходьбе";
            case "cloud_footsteps" -> "Облачные шаги";
            case "magic_footsteps" -> "Магические шаги";
            case "sprint_crit" -> "Критические искры бега";
            case "swim_bubbles" -> "Пузырьковый след";
            case "water_surface_sparkles" -> "Искры на воде";
            case "night_glow_ring" -> "Ночное свечение";
            case "landing_hearts" -> "Сердца при приземлении";
            case "fps" -> "Счётчик FPS"; case "clock" -> "Часы"; case "coords" -> "Координаты";
            case "coord_x" -> "Координата X"; case "coord_y" -> "Координата Y"; case "coord_z" -> "Координата Z";
            case "chunk_x" -> "Координата чанка X"; case "chunk_z" -> "Координата чанка Z";
            case "local_x" -> "Локальная координата X"; case "local_z" -> "Локальная координата Z";
            case "facing" -> "Направление взгляда"; case "yaw" -> "Поворот камеры"; case "pitch" -> "Наклон камеры";
            case "precise_pos" -> "Точные координаты"; case "block_pos" -> "Позиция блока"; case "region" -> "Координаты региона";
            case "health" -> "Здоровье"; case "health_pct" -> "Здоровье в процентах"; case "missing_health" -> "Недостающее здоровье";
            case "absorption" -> "Поглощение урона"; case "armor" -> "Броня"; case "hunger" -> "Голод";
            case "saturation" -> "Насыщение"; case "level" -> "Уровень опыта"; case "xp_progress" -> "Прогресс опыта";
            case "effects" -> "Активные эффекты"; case "air" -> "Запас воздуха"; case "sprinting" -> "Бег";
            case "sneaking" -> "Приседание"; case "ground" -> "На земле"; case "swimming" -> "Плавание";
            case "climbing" -> "Лазание"; case "velocity_x" -> "Скорость по X"; case "velocity_y" -> "Скорость по Y";
            case "velocity_z" -> "Скорость по Z"; case "speed" -> "Скорость движения";
            case "dimension" -> "Измерение"; case "biome" -> "Биом"; case "weather" -> "Погода";
            case "raining" -> "Дождь"; case "thunder" -> "Гроза"; case "world_ticks" -> "Время мира";
            case "day_ticks" -> "Время суток в тиках"; case "world_day" -> "День мира"; case "world_clock" -> "Игровое время";
            case "main_item" -> "Предмет в основной руке"; case "main_count" -> "Количество предметов в руке";
            case "main_durability" -> "Прочность предмета"; case "main_damage" -> "Износ предмета";
            case "main_remaining" -> "Остаток прочности"; case "off_item" -> "Предмет во второй руке";
            case "off_durability" -> "Прочность второй руки"; case "selected_slot" -> "Выбранный слот хотбара";
            case "empty_slots" -> "Пустые слоты инвентаря"; case "used_slots" -> "Занятые слоты";
            case "total_items" -> "Всего предметов"; case "stack_count" -> "Количество стаков";
            case "empty_hotbar" -> "Пустые слоты хотбара"; case "unique_types" -> "Разные виды предметов";
            case "full_stacks" -> "Полные стаки"; case "main_item_id" -> "ID предмета в руке";
            case "inventory_fill" -> "Заполненность инвентаря"; case "hotbar_fill" -> "Заполненность хотбара";
            case "batch40_world_seed" -> "Сид мира";
            case "batch40_spawn_distance" -> "Расстояние до спавна";
            case "batch40_height_limit" -> "Высота мира";
            case "batch40_local_light" -> "Свет от блоков";
            case "batch40_sky_light" -> "Свет неба";
            case "batch40_chunk_loaded" -> "Загружен чанк";
            case "batch40_submerged" -> "Погружение";
            case "batch40_crouch_height" -> "Приседает";
            case "batch40_fall_distance" -> "Дистанция падения";
            case "batch40_step_height" -> "На земле / в воздухе";
            case "batch40_xp_level_progress" -> "Опыт до уровня";
            case "batch40_absorption_hearts" -> "Сердца поглощения";
            case "batch40_attack_strength" -> "Сила удара";
            case "batch40_walk_speed" -> "Скорость ходьбы";
            case "batch40_jump_state" -> "Состояние прыжка";
            case "batch40_fall_flying" -> "Элитры активны";
            case "batch40_hand_item_count" -> "Предметов в руке";
            case "batch40_offhand_item_name" -> "Предмет второй руки";
            case "batch40_armor_slots" -> "Надето брони";
            case "batch40_armor_names" -> "Комплект брони";
            case "batch40_hotbar_selected_name" -> "Выбранный предмет";
            case "batch40_hotbar_selected_count" -> "Количество выбранного";
            case "batch40_inventory_free" -> "Свободные места";
            case "batch40_inventory_types" -> "Разнообразие инвентаря";
            case "batch40_world_rain" -> "Идёт дождь";
            case "batch40_world_thunder" -> "Гроза";
            case "batch40_day_number" -> "Номер дня";
            case "batch40_time_until_dawn" -> "Время до рассвета";
            case "batch40_biome_id" -> "ID биома";
            case "batch40_block_hardness_name" -> "Блок под ногами (название)";
            case "batch40_target_fluid" -> "Жидкость рядом";
            case "batch40_network_online" -> "Соединение";
            case "batch40_player_list" -> "Игроков в списке";
            case "batch40_camera_mode" -> "Режим камеры";
            case "batch40_game_fps" -> "Частота кадров";
            case "batch40_system_clock" -> "Системные часы";
            case "batch40_session_uptime" -> "Время игры";
            case "batch40_player_dimension" -> "Мир игрока";
            case "batch40_coords_compact" -> "Координаты кратко";
            case "batch40_direction_short" -> "Курс";
            case "batch40_position_decimal" -> "Позиция точная";
            default -> f.name();
        };
    }

    private int contentX() { return panelX + sidebarWidth + (compact ? 12 : 28); }
    private int contentWidth() { return Math.max(80, panelX + panelWidth - 18 - contentX()); }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        // Original emerald ClickGUI layout: sidebar, compact header, module cards and status footer.
        rounded(ctx, panelX - 2, panelY - 2, panelWidth + 4, panelHeight + 4, 12, 0xFF050A08);
        rounded(ctx, panelX, panelY, panelWidth, panelHeight, 11, 0xFF101713);
        ctx.fill(panelX, panelY, panelX + panelWidth, panelY + 3, GREEN);
        rounded(ctx, panelX + 4, panelY + 4, sidebarWidth + 2, panelHeight - 8, 9, 0xFF0B110E);
        ctx.fill(panelX + sidebarWidth, panelY + 12, panelX + sidebarWidth + 1, panelY + panelHeight - 12, 0xFF26372E);

        // Brand block
        if (compact) {
            rounded(ctx, panelX + 12, panelY + 12, 24, 24, 7, 0xFF1C4A34);
            ctx.drawTextWithShadow(textRenderer, "M", panelX + 20, panelY + 20, GREEN);
            ctx.drawTextWithShadow(textRenderer, "MINE VISUALS", panelX + 44, panelY + 13, WHITE);
            ctx.drawText(textRenderer, "EMERALD  •  1.21.11", panelX + 44, panelY + 27, MUTED, false);
            ctx.drawText(textRenderer, "КАТЕГОРИИ", panelX + 12, panelY + 48, 0xFF64786D, false);
        } else {
            rounded(ctx, panelX + 22, panelY + 22, 30, 30, 8, 0xFF1C4A34);
            ctx.drawTextWithShadow(textRenderer, "M", panelX + 32, panelY + 31, GREEN);
            ctx.drawTextWithShadow(textRenderer, "MINE VISUALS", panelX + 64, panelY + 25, WHITE);
            ctx.drawText(textRenderer, "EMERALD  •  1.21.11", panelX + 64, panelY + 42, MUTED, false);
            ctx.drawText(textRenderer, "КАТЕГОРИИ", panelX + 22, panelY + 88, 0xFF64786D, false);
        }
        for (int i = 0; i < TABS.length; i++) {
            int y = navStart() + i * navRowHeight();
            int itemHeight = compact ? 19 : 44;
            boolean selected = selectedTab.equals(TABS[i]);
            boolean hover = mx >= panelX + 7 && mx <= panelX + sidebarWidth - 7 && my >= y && my <= y + itemHeight;
            if (selected) {
                rounded(ctx, panelX + 7, y, sidebarWidth - 14, itemHeight, 6, 0xFF1B3829);
                ctx.fill(panelX + 7, y + 3, panelX + 10, y + itemHeight - 3, GREEN);
            } else if (hover) rounded(ctx, panelX + 7, y, sidebarWidth - 14, itemHeight, 6, 0xFF17221B);
            ctx.drawTextWithShadow(textRenderer, fitText(TAB_NAMES[i], sidebarWidth - (compact ? 27 : 36)),
                panelX + (compact ? 17 : 28), y + (compact ? 5 : 9), selected ? GREEN : WHITE);
            if (!compact)
                ctx.drawText(textRenderer, fitText(TAB_HINTS[i], sidebarWidth - 38), panelX + 28, y + 25, MUTED, false);
        }

        // Main header
        int cx = contentX();
        int badgeWidth = compact ? 96 : 136;
        int badgeX = panelX + panelWidth - badgeWidth - 12;
        ctx.drawTextWithShadow(textRenderer, fitText(categoryName(), Math.max(50, badgeX - cx - 12)), cx,
            panelY + (compact ? 15 : 25), WHITE);
        if (!compact)
            ctx.drawText(textRenderer, "Настрой визуальные модули под себя", cx, panelY + 44, MUTED, false);
        ctx.fill(cx, panelY + (compact ? 39 : 68), panelX + panelWidth - 14,
            panelY + (compact ? 40 : 69), 0xFF293A30);
        rounded(ctx, badgeX, panelY + (compact ? 10 : 24), badgeWidth, compact ? 22 : 27, 8, 0xFF1A3024);
        ctx.drawTextWithShadow(textRenderer, (compact ? "+ " : "●  ") + activeCount() + " ВКЛ.",
            badgeX + 8, panelY + (compact ? 17 : 33), GREEN);

        List<VisualFeatures.Feature> features = visible();
        int top = cardTop(), cw = cardWidth(), rowH = cardHeight() + rowGap(), rows = rowsVisible();
        int columns = compact ? 1 : 2;
        int maxScroll = Math.max(0, (features.size() + columns - 1) / columns - rows);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        for (int i = 0; i < features.size(); i++) {
            int row = i / columns;
            if (row < scroll || row >= scroll + rows) continue;
            var feature = features.get(i);
            int col = i % columns, x = cx + col * (cw + 14), y = top + (row - scroll) * rowH;
            boolean enabled = feature.id().equals("music_toggle") ? MusicPlayer.isPlaying() : VisualSettings.isEnabled(feature.id(), defaultEnabled(feature.id()));
            boolean hover = mx >= x && mx <= x + cw && my >= y && my <= y + cardHeight();
            rounded(ctx, x, y, cw, cardHeight(), 9, hover ? 0xFF24382C : 0xFF1A2921);
            ctx.fill(x, y, x + 3, y + cardHeight(), enabled ? GREEN : 0xFF3A4A40);
            int tx = x + cw - 47;
            int titleMax = Math.max(24, tx - (x + 15) - 9);
            ctx.drawTextWithShadow(textRenderer, fitText(russianName(feature), titleMax),
                x + 15, y + (compact ? 8 : 15), WHITE);
            String description = feature.id().equals("music_toggle")
                ? (enabled ? "Играет — нажми для паузы" : "Пауза — нажми для запуска")
                : (enabled ? "Модуль активен" : "Модуль выключен");
            ctx.drawText(textRenderer, fitText(description, Math.max(24, tx - x - 22)),
                x + 15, y + (compact ? 27 : 36), MUTED, false);
            rounded(ctx, tx, y + (compact ? 13 : 20), 36, compact ? 20 : 21, 10,
                enabled ? 0xFF287C55 : 0xFF3A4940);
            int knob = enabled ? tx + 20 : tx + 3;
            rounded(ctx, knob, y + (compact ? 16 : 23), 14, compact ? 14 : 15, 7, 0xFFEAF5EE);
        }

        int footerY = panelY + panelHeight - (compact ? 28 : 48);
        ctx.fill(cx, footerY, panelX + panelWidth - 14, footerY + 1, 0xFF293A30);
        if (compact) {
            ctx.drawText(textRenderer, "Колесо — прокрутка  •  Right Shift — выход",
                cx, footerY + 9, MUTED, false);
        } else {
            ctx.drawTextWithShadow(textRenderer, "MINE VISUALS  •  VISUAL CLIENT", cx, footerY + 17, GREEN);
            ctx.drawText(textRenderer, "Колёсико мыши — прокрутка     Right Shift — закрыть",
                panelX + panelWidth - 360, footerY + 17, MUTED, false);
        }
        super.render(ctx, mx, my, delta);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        int button = click.button();
        if (button == 0) {
            for (int i = 0; i < TABS.length; i++) {
                int y = navStart() + i * navRowHeight();
                int itemHeight = compact ? 19 : 44;
                if (mx >= panelX + 7 && mx <= panelX + sidebarWidth - 7 && my >= y && my <= y + itemHeight) {
                    selectedTab = TABS[i]; scroll = 0; return true;
                }
            }
            List<VisualFeatures.Feature> features = visible();
            int cx = contentX(), top = cardTop(), cw = cardWidth(), rowH = cardHeight() + rowGap(), rows = rowsVisible();
            int columns = compact ? 1 : 2;
            for (int i = 0; i < features.size(); i++) {
                int row = i / columns;
                if (row < scroll || row >= scroll + rows) continue;
                int col = i % columns, x = cx + col * (cw + 14), y = top + (row - scroll) * rowH;
                if (mx >= x && mx <= x + cw && my >= y && my <= y + cardHeight()) {
                    var f = features.get(i);
                    if (f.id().equals("music_toggle")) MusicPlayer.toggle();
                    else VisualSettings.setEnabled(f.id(), !VisualSettings.isEnabled(f.id(), defaultEnabled(f.id())));
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int columns = compact ? 1 : 2;
        int max = Math.max(0, (visible().size() + columns - 1) / columns - rowsVisible());
        scroll = Math.max(0, Math.min(max, scroll - (int)Math.signum(vertical)));
        return true;
    }

    private static void rounded(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        int radius = Math.max(1, Math.min(r, Math.min(w / 2, h / 2)));
        for (int row = 0; row < h; row++) {
            int edge = row < radius ? radius - (int)Math.sqrt(radius * radius - (radius - row) * (radius - row))
                : row >= h - radius ? radius - (int)Math.sqrt(radius * radius - (row - (h - radius - 1)) * (row - (h - radius - 1))) : 0;
            ctx.fill(x + edge, y + row, x + w - edge, y + row + 1, color);
        }
    }

    @Override public boolean shouldPause() { return false; }
}