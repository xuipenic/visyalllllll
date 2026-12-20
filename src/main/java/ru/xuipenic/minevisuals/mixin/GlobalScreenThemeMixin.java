package ru.xuipenic.minevisuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.xuipenic.minevisuals.VisualsScreen;

/**
 * Adds the MINE VISUALS Emerald ambience to vanilla screens.
 * Draws during the background pass, so buttons, slots and text remain interactive
 * and are rendered above the theme.
 */
@Mixin(Screen.class)
public abstract class GlobalScreenThemeMixin {
    @Inject(method = "renderBackground", at = @At("TAIL"))
    private void minevisuals$emeraldScreenTheme(DrawContext context, int mouseX, int mouseY,
                                                float delta, CallbackInfo ci) {
        if ((Object) this instanceof VisualsScreen) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getWindow() == null) return;

        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();

        // A restrained green-black tint unifies vanilla menus without hiding their contents.
        context.fill(0, 0, width, height, 0x18051A10);

        // Emerald frame accents, drawn behind the actual screen controls.
        context.fill(0, 0, width, 2, 0xCC35D98D);
        context.fill(0, 0, 3, height, 0x9935D98D);
        context.fill(width - 3, 0, width, height, 0x5535D98D);
        context.fill(0, height - 2, width, height, 0x5535D98D);

        // Small corner highlights create the same crystal/glass visual language as the menu.
        int corner = Math.min(24, Math.min(width / 5, height / 5));
        context.fill(12, 12, 12 + corner, 14, 0xAA63E6A5);
        context.fill(12, 12, 14, 12 + corner, 0xAA63E6A5);
        context.fill(width - 12 - corner, 12, width - 12, 14, 0xAA63E6A5);
        context.fill(width - 14, 12, width - 12, 12 + corner, 0xAA63E6A5);
    }
}