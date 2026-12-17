package ru.xuipenic.minevisuals;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
public class MineVisualsClient implements ClientModInitializer {
 private static KeyBinding openMenuKey;
 @Override public void onInitializeClient(){VisualSettings.load();openMenuKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.open_menu",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_RIGHT_SHIFT,"category.minevisuals"));
  ClientTickEvents.END_CLIENT_TICK.register(client->{while(openMenuKey.wasPressed())client.setScreen(client.currentScreen instanceof VisualsScreen?null:new VisualsScreen());});
  HudRenderCallback.EVENT.register((ctx,tickDelta)->renderHud(MinecraftClient.getInstance(),ctx));}
 private static boolean defaultEnabled(String id){return switch(id){case "fps","clock","coords","health","armor","hunger","level","facing","biome","weather"->true;default->false;};}
 private static void renderHud(MinecraftClient c,net.minecraft.client.gui.DrawContext ctx){if(c.player==null||c.world==null)return;int y=8;
  for(var f:VisualFeatures.all()){if(!VisualSettings.isEnabled(f.id(),defaultEnabled(f.id())))continue;String line=VisualFeatures.value(f,c);int w=c.textRenderer.getWidth(line);
   if(VisualSettings.background)ctx.fill(5,y-2,13+w,y+10,0xC9080E0B);
   ctx.drawText(c.textRenderer,Text.literal(line),8,y,VisualSettings.emeraldAccent?0xFF55FF99:0xFFF2F5F4,VisualSettings.shadow);
   y+=VisualSettings.compactHud?10:13;if(y>c.getWindow().getScaledHeight()-12)break;
  }
 }
}