
package ru.xuipenic.minevisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MineVisualsClient implements ClientModInitializer {
    private static KeyBinding openMenuKey;
    private static final DateTimeFormatter CLOCK =
            DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final int GREEN = 0xFF55FF99;
    private static final int WHITE = 0xFFF2F5F4;

    @Override
    public void onInitializeClient() {
        VisualSettings.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.minevisuals.open_menu",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_RIGHT_SHIFT,
                        "category.minevisuals"
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                client.setScreen(
                        client.currentScreen instanceof VisualsScreen
                                ? null
                                : new VisualsScreen()
                );
            }
        });

        HudRenderCallback.EVENT.register(
                (ctx, tickDelta) ->
                        renderHud(MinecraftClient.getInstance(), ctx)
        );
    }

    private static void renderHud(
            MinecraftClient c,
            net.minecraft.client.gui.DrawContext ctx
    ) {
        if (c.player == null || c.world == null) return;

        List<String> lines = buildLines(c);
        int y = 8;

        for (String line : lines) {
            if (VisualSettings.background) {
                ctx.fill(
                        5, y - 2,
                        9 + c.textRenderer.getWidth(line),
                        y + 10,
                        0x99080E0B
                );
            }

            ctx.drawText(
                    c.textRenderer,
                    Text.literal(line),
                    8,
                    y,
                    VisualSettings.emeraldAccent ? GREEN : WHITE,
                    VisualSettings.shadow
            );

            y += VisualSettings.compactHud ? 10 : 13;
        }
    }

    private static List<String> buildLines(MinecraftClient c) {
        var p = c.player;
        var w = c.world;
        var pos = p.getBlockPos();

        ItemStack hand = p.getMainHandStack();
        ItemStack off = p.getOffHandStack();

        List<String> out = new ArrayList<>();

        add(out, "fps", "FPS  " + c.getCurrentFps());
        add(out, "coords",
                String.format(Locale.ROOT, "XYZ  %d  %d  %d",
                        p.getBlockX(), p.getBlockY(), p.getBlockZ()));
        add(out, "coord_x", "X  " + p.getBlockX());
        add(out, "coord_y", "Y  " + p.getBlockY());
        add(out, "coord_z", "Z  " + p.getBlockZ());
        add(out, "chunk",
                "CHUNK  " + (p.getBlockX() >> 4)
                        + " / " + (p.getBlockZ() >> 4));
        add(out, "clock",
                "CLOCK  " + LocalTime.now().format(CLOCK));

        add(out, "health",
                String.format(Locale.ROOT, "HEALTH  %.1f / %.1f",
                        p.getHealth(), p.getMaxHealth()));
        add(out, "absorption",
                String.format(Locale.ROOT, "ABSORPTION  %.1f",
                        p.getAbsorptionAmount()));
        add(out, "armor", "ARMOR  " + p.getArmor());
        add(out, "hunger",
                "HUNGER  " + p.getHungerManager().getFoodLevel() + " / 20");
        add(out, "saturation",
                String.format(Locale.ROOT, "SATURATION  %.1f",
                        p.getHungerManager().getSaturationLevel()));
        add(out, "experience",
                String.format(Locale.ROOT, "LEVEL  %d  (%.0f%%)",
                        p.experienceLevel, p.experienceProgress * 100));

        add(out, "direction",
                "FACING  " + p.getHorizontalFacing()
                        .asString().toUpperCase(Locale.ROOT));
        add(out, "yaw", String.format(Locale.ROOT, "YAW  %.1f", p.getYaw()));
        add(out, "pitch",
                String.format(Locale.ROOT, "PITCH  %.1f", p.getPitch()));

        add(out, "biome",
                "BIOME  " + w.getBiome(pos).getKey()
                        .map(k -> k.getValue().getPath())
                        .orElse("unknown"));
        add(out, "dimension",
                "DIMENSION  " + w.getRegistryKey().getValue()
                        .getPath().toUpperCase(Locale.ROOT));
        add(out, "weather",
                "WEATHER  " + (w.isThundering()
                        ? "THUNDER"
                        : w.isRaining() ? "RAIN" : "CLEAR"));
        add(out, "world_time",
                "WORLD TIME  " + formatWorldTime(w.getTimeOfDay()));
        add(out, "day", "DAY  " + (w.getTimeOfDay() / 24000L + 1));

        add(out, "hand_item", "HAND  " + itemName(hand));
        add(out, "hand_count",
                "ITEM COUNT  " + (hand.isEmpty() ? 0 : hand.getCount()));
        add(out, "hand_durability", "DURABILITY  " + durability(hand));
        add(out, "offhand", "OFFHAND  " + itemName(off));
        add(out, "selected_slot",
                "HOTBAR SLOT  " + (p.getInventory().getSelectedSlot() + 1));

        add(out, "effects",
                "STATUS EFFECTS  " + p.getStatusEffects().size());
        add(out, "air", "AIR  " + p.getAir() + " / " + p.getMaxAir());
        add(out, "sprinting", "SPRINTING  " + (p.isSprinting() ? "YES" : "NO"));
        add(out, "sneaking", "SNEAKING  " + (p.isSneaking() ? "YES" : "NO"));

        return out;
    }

    private static void add(List<String> out, String id, String line) {
        if (VisualSettings.isEnabled(id, defaultEnabled(id))) {
            out.add(line);
        }
    }

    private static boolean defaultEnabled(String id) {
        return switch (id) {
            case "fps", "coords", "health", "armor", "hunger",
                    "experience", "direction", "biome", "weather",
                    "world_time" -> true;
            default -> false;
        };
    }

    private static String itemName(ItemStack stack) {
        return stack.isEmpty() ? "EMPTY" : stack.getName().getString();
    }

    private static String durability(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageable()) return "—";

        return (stack.getMaxDamage() - stack.getDamage())
                + " / " + stack.getMaxDamage();
    }

    private static String formatWorldTime(long ticks) {
        long t = Math.floorMod(ticks, 24000L);

        return String.format(
                Locale.ROOT,
                "%02d:%02d",
                (t / 1000 + 6) % 24,
                (t % 1000) * 60 / 1000
        );
    }
}
