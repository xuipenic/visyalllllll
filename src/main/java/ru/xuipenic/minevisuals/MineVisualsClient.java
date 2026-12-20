package ru.xuipenic.minevisuals;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class MineVisualsClient implements ClientModInitializer {
 private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("minevisuals", "main"));
 private static KeyBinding openMenuKey;
 private static KeyBinding addMarkerKey;
 private static KeyBinding saveProfileKey;
 private static KeyBinding loadProfileKey;
 private static KeyBinding hudEditorKey;
 private static KeyBinding hudScaleKey;
 private static KeyBinding toggleHudKey;
 private static KeyBinding toggleBetterNearKey;
 private static KeyBinding toggleMusicPlayerKey;
 private static KeyBinding toggleMusicKey;
 private static KeyBinding zoomKey;
 private static KeyBinding sprintLockKey;
 private static boolean zoomActive=false;
 private static int originalFov=70;
 private static boolean originalBobView=true;
 private static boolean originalAutoJump=true;
 private static double originalGamma=1.0;
 private static boolean originalsCaptured=false;
 private static boolean musicPlayerVisible = true;
 @Override public void onInitializeClient(){
  VisualSettings.load();
  MusicPlayer.init();
  ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
   dispatcher.register(literal("mvwaypoint")
    .then(argument("x", IntegerArgumentType.integer())
     .then(argument("z", IntegerArgumentType.integer())
      .executes(context -> {
       int x = IntegerArgumentType.getInteger(context, "x");
       int z = IntegerArgumentType.getInteger(context, "z");
       VisualSettings.setWaypoint(x, z);
       MinecraftClient client = MinecraftClient.getInstance();
       if (client.player != null) client.player.sendMessage(Text.literal("§a[MINE VISUALS] Метка установлена: §fX " + x + " / Z " + z), false);
       return 1;
      })))
    .then(literal("clear").executes(context -> {
     VisualSettings.clearWaypoint();
     MinecraftClient client = MinecraftClient.getInstance();
     if (client.player != null) client.player.sendMessage(Text.literal("§7[MINE VISUALS] Метка удалена."), false);
     return 1;
    })));
  });
  openMenuKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.open_menu",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_RIGHT_SHIFT,CATEGORY));
  addMarkerKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.add_marker",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_F6,CATEGORY));
  saveProfileKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.save_profile",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_F7,CATEGORY));
  loadProfileKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.load_profile",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_F8,CATEGORY));
  hudEditorKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.hud_editor",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_F9,CATEGORY));
  hudScaleKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.hud_scale",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_F10,CATEGORY));
  toggleHudKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.toggle_hud",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_M,CATEGORY));
  toggleBetterNearKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.toggle_better_near",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_V,CATEGORY));
  toggleMusicPlayerKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.toggle_music_player",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_J,CATEGORY));
  toggleMusicKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.toggle_music",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_N,CATEGORY));
  zoomKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.zoom",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_C,CATEGORY));
  sprintLockKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.minevisuals.sprint_lock",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_G,CATEGORY));
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   if(!originalsCaptured && client.options!=null){
    originalFov=client.options.getFov().getValue();
    originalBobView=client.options.getBobView().getValue();
    originalAutoJump=client.options.getAutoJump().getValue();
    originalGamma=client.options.getGamma().getValue();
    originalsCaptured=true;
   }
   while(openMenuKey.wasPressed())client.setScreen(client.currentScreen instanceof VisualsScreen?null:new VisualsScreen());
   while(addMarkerKey.wasPressed()){
    if(client.player!=null){VisualSettings.saveMarker(client.player.getBlockX(),client.player.getBlockY(),client.player.getBlockZ());client.player.sendMessage(Text.literal("§a[MINE VISUALS] Метка сохранена: §f"+VisualSettings.lastMarker),false);}
   }
   while(saveProfileKey.wasPressed()){VisualSettings.saveProfile();if(client.player!=null)client.player.sendMessage(Text.literal("§a[MINE VISUALS] Профиль сохранён."),false);}
   while(loadProfileKey.wasPressed()){VisualSettings.loadProfile();if(client.player!=null)client.player.sendMessage(Text.literal("§a[MINE VISUALS] Профиль загружен."),false);}
   while(hudEditorKey.wasPressed()){VisualSettings.hudEditor=!VisualSettings.hudEditor;if(!VisualSettings.hudEditor)VisualSettings.save();if(client.player!=null)client.player.sendMessage(Text.literal(VisualSettings.hudEditor?"§a[MINE VISUALS] HUD Editor включён: зажми ЛКМ и перетащи HUD.":"§7[MINE VISUALS] HUD Editor выключен. Позиция сохранена."),false);}
   while(hudScaleKey.wasPressed()){VisualSettings.hudScale=VisualSettings.hudScale>=1.8f?0.6f:VisualSettings.hudScale+0.2f;VisualSettings.save();if(client.player!=null)client.player.sendMessage(Text.literal("§a[MINE VISUALS] Масштаб HUD: "+String.format(java.util.Locale.ROOT,"%.1f",VisualSettings.hudScale)+"x"),false);}
   while(toggleHudKey.wasPressed()){VisualSettings.hudVisible=!VisualSettings.hudVisible;VisualSettings.save();if(client.player!=null)client.player.sendMessage(Text.literal(VisualSettings.hudVisible?"§a[MINE VISUALS] HUD включён":"§7[MINE VISUALS] HUD выключен"),false);}
   while(toggleBetterNearKey.wasPressed()){boolean enabled=!VisualSettings.isEnabled("better_near",false);VisualSettings.setEnabled("better_near",enabled);if(client.player!=null)client.player.sendMessage(Text.literal(enabled?"§a[MINE VISUALS] Better Near включён":"§7[MINE VISUALS] Better Near выключен"),false);}
   while(toggleMusicPlayerKey.wasPressed()){musicPlayerVisible=!musicPlayerVisible;}
   while(toggleMusicKey.wasPressed()){MusicPlayer.toggle();}
   while(sprintLockKey.wasPressed()){boolean enabled=!VisualSettings.isEnabled("sprint_lock",false);VisualSettings.setEnabled("sprint_lock",enabled);if(client.player!=null)client.player.sendMessage(Text.literal(enabled?"§a[MINE VISUALS] Фиксация бега включена":"§7[MINE VISUALS] Фиксация бега выключена"),true);}
   if(VisualSettings.isEnabled("zoom_hold",false) && zoomKey.isPressed() && !zoomActive){zoomActive=true;client.options.getFov().setValue(30);}
   else if((!VisualSettings.isEnabled("zoom_hold",false) || !zoomKey.isPressed()) && zoomActive){zoomActive=false;client.options.getFov().setValue(originalFov);}
   if(client.player!=null){
    boolean forward=client.options.forwardKey.isPressed() && !client.player.isSneaking() && !client.player.isUsingItem();
    if((VisualSettings.isEnabled("auto_sprint",false) || VisualSettings.isEnabled("sprint_lock",false)) && forward && !client.player.horizontalCollision && client.player.isOnGround())client.player.setSprinting(true);
    if(VisualSettings.isEnabled("no_view_bobbing",false))client.options.getBobView().setValue(false);else client.options.getBobView().setValue(originalBobView);
    if(VisualSettings.isEnabled("auto_jump",false))client.options.getAutoJump().setValue(true);else client.options.getAutoJump().setValue(originalAutoJump);
    if(VisualSettings.isEnabled("fullbright",false))client.options.getGamma().setValue(16.0);else client.options.getGamma().setValue(originalGamma);
   }
   if(VisualSettings.hudEditor && client.player!=null && org.lwjgl.glfw.GLFW.glfwGetMouseButton(client.getWindow().getHandle(),GLFW.GLFW_MOUSE_BUTTON_LEFT)==GLFW.GLFW_PRESS){int sw=client.getWindow().getScaledWidth(),sh=client.getWindow().getScaledHeight();VisualSettings.hudX=(int)(client.mouse.getX()*sw/client.getWindow().getWidth());VisualSettings.hudY=(int)(client.mouse.getY()*sh/client.getWindow().getHeight());}
   AutoClicker.tick(client);
   KillEffects.tick(client);
   VisualOverhaul.tick(client);
  });
  HudRenderCallback.EVENT.register((ctx,tickDelta)->{MinecraftClient client=MinecraftClient.getInstance();renderHud(client,ctx);renderWaypoint(client,ctx);renderBetterNear(client,ctx);renderMusicPlayer(client,ctx);VisualOverhaul.renderHud(client,ctx);});
 }
 private static boolean defaultEnabled(String id){return switch(id){case "fps","clock","coords","health","armor","hunger","level","facing","biome","weather"->true;default->false;};}
 private static String translateLine(String line) {
  String[][] words = {
   {"FPS  ","КАДРЫ  "},{"CLOCK  ","ВРЕМЯ  "},{"XYZ  ","КООРДИНАТЫ  "},{"FACING  ","НАПРАВЛЕНИЕ  "},
   {"HEALTH  ","ЗДОРОВЬЕ  "},{"ABSORPTION  ","ПОГЛОЩЕНИЕ  "},{"ARMOR  ","БРОНЯ  "},{"HUNGER  ","ГОЛОД  "},
   {"SATURATION  ","НАСЫЩЕНИЕ  "},{"LEVEL  ","УРОВЕНЬ  "},{"EFFECTS  ","ЭФФЕКТЫ  "},{"AIR  ","ВОЗДУХ  "},
   {"SPRINTING  ","БЕГ  "},{"SNEAKING  ","ПРИСЕДАНИЕ  "},{"ON GROUND  ","НА ЗЕМЛЕ  "},{"SWIMMING  ","ПЛАВАНИЕ  "},
   {"CLIMBING  ","ЛАЗАНИЕ  "},{"SPEED  ","СКОРОСТЬ  "},{"DIMENSION  ","ИЗМЕРЕНИЕ  "},{"BIOME  ","БИОМ  "},
   {"WEATHER  ","ПОГОДА  "},{"RAINING  ","ДОЖДЬ  "},{"THUNDER  ","ГРОЗА  "},{"WORLD TIME  ","ВРЕМЯ МИРА  "},
   {"HAND  ","В РУКЕ  "},{"DURABILITY  ","ПРОЧНОСТЬ  "},{"OFFHAND  ","ВТОРАЯ РУКА  "},{"HOTBAR SLOT  ","СЛОТ ПАНЕЛИ  "},
   {"EMPTY SLOTS  ","ПУСТЫЕ СЛОТЫ  "},{"USED SLOTS  ","ЗАНЯТЫЕ СЛОТЫ  "},{"ITEM COUNT  ","ПРЕДМЕТОВ  "},
   {"STACKS  ","СТАКОВ  "},{"INVENTORY  ","ИНВЕНТАРЬ  "},{"HOTBAR  ","ПАНЕЛЬ  "},{"CHUNK X  ","ЧАНК X  "},
   {"CHUNK Z  ","ЧАНК Z  "},{"LOCAL X  ","ЛОКАЛЬНО X  "},{"LOCAL Z  ","ЛОКАЛЬНО Z  "},{"YAW  ","ПОВОРОТ  "},
   {"PITCH  ","НАКЛОН  "},{"POS  ","ПОЗИЦИЯ  "},{"BLOCK  ","БЛОК  "},{"REGION  ","РЕГИОН  "},
   {"XP  ","ОПЫТ  "},{"MOTION X  ","ДВИЖЕНИЕ X  "},{"MOTION Y  ","ДВИЖЕНИЕ Y  "},{"MOTION Z  ","ДВИЖЕНИЕ Z  "},
   {"HAND COUNT  ","КОЛИЧЕСТВО В РУКЕ  "},{"DAMAGE  ","ИЗНОС  "},{"DURABILITY LEFT  ","ОСТАТОК ПРОЧНОСТИ  "},
   {"EMPTY HOTBAR  ","ПУСТЫЕ СЛОТЫ ПАНЕЛИ  "},{"UNIQUE TYPES  ","РАЗНЫХ ПРЕДМЕТОВ  "},{"FULL STACKS  ","ПОЛНЫЕ СТАКИ  "},
   {"ITEM ID  ","ID ПРЕДМЕТА  "},{"DAY  ","ДЕНЬ  "},{"DAY TICKS  ","ТИКИ ДНЯ  "},{"WORLD TICKS  ","ТИКИ МИРА  "}
  };
  for (String[] pair : words) if (line.startsWith(pair[0])) { line = pair[1] + line.substring(pair[0].length()); break; }
  return line.replace("YES","ДА").replace("NO","НЕТ").replace("CLEAR","ЯСНО").replace("THUNDER","ГРОЗА").replace("RAIN","ДОЖДЬ").replace("EMPTY","ПУСТО");
 }
 private static void renderWaypoint(MinecraftClient c, net.minecraft.client.gui.DrawContext ctx) {
  if (c.player == null || c.world == null || !VisualSettings.waypointSet) return;
  double dx = VisualSettings.waypointX + 0.5 - c.player.getX();
  double dz = VisualSettings.waypointZ + 0.5 - c.player.getZ();
  double distance = Math.sqrt(dx * dx + dz * dz);
  double bearing = Math.toDegrees(Math.atan2(-dx, dz));
  double relative = net.minecraft.util.math.MathHelper.wrapDegrees((float)(bearing - c.player.getYaw()));
  String[] arrows = {"↑","↗","→","↘","↓","↙","←","↖"};
  int index = Math.floorMod((int)Math.round(relative / 45.0), 8);
  String label = arrows[index] + " МЕТКА  " + VisualSettings.waypointX + " / " + VisualSettings.waypointZ
      + "   " + Math.round(distance) + " м";
  int x = (c.getWindow().getScaledWidth() - c.textRenderer.getWidth(label)) / 2;
  ctx.fill(x - 7, 8, x + c.textRenderer.getWidth(label) + 7, 25, 0xC9080E0B);
  ctx.drawTextWithShadow(c.textRenderer, Text.literal(label), x, 13, 0xFF8BFFB5);
 }
 private static void renderMusicPlayer(MinecraftClient c, net.minecraft.client.gui.DrawContext ctx) {
  if(c.player==null||c.world==null)return;
  int sw=c.getWindow().getScaledWidth(), sh=c.getWindow().getScaledHeight();
  if(musicPlayerVisible){
   int x=sw-222,y=18,w=206,h=91;
   rounded(ctx,x,y,w,h,10,0xE00A120E);
   rounded(ctx,x,y,w,3,2,0xFF63E6A5);
   ctx.drawTextWithShadow(c.textRenderer,Text.literal("MINE VISUALS PLAYER"),x+10,y+8,0xFF8BFFB5);
   ctx.drawText(c.textRenderer,Text.literal(MusicPlayer.trackName()),x+10,y+22,0xFFF0F5F2,false);
   ctx.drawText(c.textRenderer,Text.literal(MusicPlayer.status()),x+10,y+36,MusicPlayer.status().equals("ИГРАЕТ")?0xFF63E6A5:0xFFB5C8BC,false);
   ctx.fill(x+10,y+51,x+w-10,y+54,0xFF293A30);
   int progress=(w-20)*MusicPlayer.progressPercent()/100;
   if(progress>0)ctx.fill(x+10,y+51,x+10+progress,y+54,0xFF63E6A5);
   ctx.drawText(c.textRenderer,Text.literal(MusicPlayer.timeLabel()),x+10,y+59,0xFF91A49A,false);
   ctx.drawText(c.textRenderer,Text.literal("N — пуск/пауза   J — скрыть"),x+10,y+74,0xFF9BEFC0,false);
  }

 }
 private static void renderBetterNear(MinecraftClient c, net.minecraft.client.gui.DrawContext ctx) {
  if(c.player==null||c.world==null||!VisualSettings.isEnabled("better_near",false))return;
  var nearby=c.world.getPlayers().stream().filter(p->p!=c.player)
   .map(p->new java.util.AbstractMap.SimpleEntry<>(p,c.player.distanceTo(p)))
   .filter(e->e.getValue()<=64.0f).sorted(java.util.Map.Entry.comparingByValue()).limit(5).toList();
  if(nearby.isEmpty())return;
  int sw=c.getWindow().getScaledWidth(), sh=c.getWindow().getScaledHeight();
  int w=Math.min(340,sw-24), rowH=27, h=58+nearby.size()*rowH;
  int x=(sw-w)/2, y=(sh-h)/2;
  rounded(ctx,x,y,w,h,13,0xEA080F0C);
  rounded(ctx,x,y,w,4,2,0xFF63E6A5);
  ctx.drawTextWithShadow(c.textRenderer,Text.literal("BETTER NEAR"),x+18,y+13,0xFF8BFFB5);
  String subtitle="ИГРОКИ В РАДИУСЕ 64 БЛОКОВ  •  "+nearby.size();
  ctx.drawText(c.textRenderer,Text.literal(subtitle),x+18,y+31,0xFF91A49A,false);
  ctx.fill(x+14,y+49,x+w-14,y+50,0xFF293A30);
  for(int i=0;i<nearby.size();i++){
   var entry=nearby.get(i);
   int rowY=y+58+i*rowH;
   String name=entry.getKey().getName().getString();
   String distance=String.format(java.util.Locale.ROOT,"%.1f блоков",entry.getValue());
   int maxNameWidth=Math.max(30,w-150);
   while(!name.isEmpty()&&c.textRenderer.getWidth(name)>maxNameWidth)name=name.substring(0,name.length()-1);
   if(!name.equals(entry.getKey().getName().getString())&&name.length()>1)name=name.substring(0,name.length()-1)+"…";
   ctx.drawTextWithShadow(c.textRenderer,Text.literal((i+1)+". "+name),x+18,rowY,0xFFF0F5F2);
   ctx.drawText(c.textRenderer,Text.literal(distance),x+w-18-c.textRenderer.getWidth(distance),rowY,0xFF8BFFB5,false);
   if(i<nearby.size()-1)ctx.fill(x+18,rowY+18,x+w-18,rowY+19,0x553A5144);
  }
 }
 private static void rounded(net.minecraft.client.gui.DrawContext ctx,int x,int y,int w,int h,int r,int color){
  int radius=Math.max(1,Math.min(r,Math.min(w/2,h/2)));
  for(int row=0;row<h;row++){
   int edge=row<radius?radius-(int)Math.sqrt(radius*radius-(radius-row)*(radius-row))
    :row>=h-radius?radius-(int)Math.sqrt(radius*radius-(row-(h-radius-1))*(row-(h-radius-1))):0;
   ctx.fill(x+edge,y+row,x+w-edge,y+row+1,color);
  }
 }
 private static void renderHud(MinecraftClient c,net.minecraft.client.gui.DrawContext ctx){
  if(c.player==null||c.world==null||!VisualSettings.hudVisible)return;
  ctx.getMatrices().pushMatrix();
  ctx.getMatrices().translate((float) VisualSettings.hudX, (float) VisualSettings.hudY);
  ctx.getMatrices().scale(VisualSettings.hudScale, VisualSettings.hudScale);
  int y=0;
  for(var f:VisualFeatures.all()){
   if(!VisualSettings.isEnabled(f.id(),defaultEnabled(f.id())))continue;
   String line=translateLine(VisualFeatures.value(f,c));int w=c.textRenderer.getWidth(line);
   if(VisualSettings.background)ctx.fill(5,y-2,13+w,y+10,0xC9080E0B);
   ctx.drawText(c.textRenderer,Text.literal(line),8,y,VisualSettings.emeraldAccent?0xFF55FF99:0xFFF2F5F4,VisualSettings.shadow);
   y+=VisualSettings.compactHud?10:13;if(y>c.getWindow().getScaledHeight()-12)break;
  }
  ctx.getMatrices().popMatrix();
  if(VisualSettings.hudEditor){ctx.fill(VisualSettings.hudX-2,VisualSettings.hudY-2,VisualSettings.hudX+94,VisualSettings.hudY+12,0xAA123D2A);ctx.drawText(c.textRenderer,Text.literal("HUD EDITOR"),VisualSettings.hudX,VisualSettings.hudY,0xFF8BFFB5,false);}
 }
}