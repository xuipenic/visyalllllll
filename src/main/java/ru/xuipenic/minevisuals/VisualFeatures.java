package ru.xuipenic.minevisuals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import java.util.*;
import java.util.function.Function;

public final class VisualFeatures {
 public record Feature(String id,String name,String category,Function<MinecraftClient,String> value){}
 private static final List<Feature> ALL=new ArrayList<>();
 static {
  add("fps","FPS Counter","HUD",c->"FPS  "+c.getCurrentFps());
  add("clock","Real Clock","HUD",c->"CLOCK  "+java.time.LocalTime.now().withNano(0));
  add("coords","Coordinates XYZ","HUD",c->"XYZ  "+c.player.getBlockX()+" / "+c.player.getBlockY()+" / "+c.player.getBlockZ());
  add("coord_x","X Coordinate","HUD",c->"X  "+c.player.getBlockX());
  add("coord_y","Y Coordinate","HUD",c->"Y  "+c.player.getBlockY());
  add("coord_z","Z Coordinate","HUD",c->"Z  "+c.player.getBlockZ());
  add("chunk_x","Chunk X","HUD",c->"CHUNK X  "+(c.player.getBlockX()>>4));
  add("chunk_z","Chunk Z","HUD",c->"CHUNK Z  "+(c.player.getBlockZ()>>4));
  add("local_x","Local Chunk X","HUD",c->"LOCAL X  "+Math.floorMod(c.player.getBlockX(),16));
  add("local_z","Local Chunk Z","HUD",c->"LOCAL Z  "+Math.floorMod(c.player.getBlockZ(),16));
  add("facing","Facing Direction","HUD",c->"FACING  "+c.player.getHorizontalFacing().asString());
  add("yaw","Yaw Angle","HUD",c->String.format(Locale.ROOT,"YAW  %.1f",c.player.getYaw()));
  add("pitch","Pitch Angle","HUD",c->String.format(Locale.ROOT,"PITCH  %.1f",c.player.getPitch()));
  add("precise_pos","Precise Position","HUD",c->String.format(Locale.ROOT,"POS  %.2f %.2f %.2f",c.player.getX(),c.player.getY(),c.player.getZ()));
  add("block_pos","Block Position","HUD",c->"BLOCK  "+c.player.getBlockPos().toShortString());
  add("region","Region Coordinates","HUD",c->"REGION  "+Math.floorDiv(c.player.getBlockX(),512)+" / "+Math.floorDiv(c.player.getBlockZ(),512));
  add("health","Health","PLAYER",c->String.format(Locale.ROOT,"HEALTH  %.1f / %.1f",c.player.getHealth(),c.player.getMaxHealth()));
  add("health_pct","Health Percent","PLAYER",c->String.format(Locale.ROOT,"HEALTH  %.0f%%",100*c.player.getHealth()/Math.max(1,c.player.getMaxHealth())));
  add("missing_health","Missing Health","PLAYER",c->String.format(Locale.ROOT,"MISSING HP  %.1f",c.player.getMaxHealth()-c.player.getHealth()));
  add("absorption","Absorption","PLAYER",c->String.format(Locale.ROOT,"ABSORPTION  %.1f",c.player.getAbsorptionAmount()));
  add("armor","Armor Points","PLAYER",c->"ARMOR  "+c.player.getArmor()+"/20");
  add("hunger","Hunger","PLAYER",c->"HUNGER  "+c.player.getHungerManager().getFoodLevel()+"/20");
  add("missing_food","Missing Hunger","PLAYER",c->"MISSING FOOD  "+(20-c.player.getHungerManager().getFoodLevel()));
  add("saturation","Saturation","PLAYER",c->String.format(Locale.ROOT,"SATURATION  %.1f",c.player.getHungerManager().getSaturationLevel()));
  add("level","Experience Level","PLAYER",c->"LEVEL  "+c.player.experienceLevel);
  add("xp_progress","XP Progress","PLAYER",c->String.format(Locale.ROOT,"XP  %.0f%%",c.player.experienceProgress*100));
  add("total_xp","Total XP","PLAYER",c->"TOTAL XP  "+c.player.totalExperience);
  add("effects","Active Effects Count","PLAYER",c->"EFFECTS  "+c.player.getStatusEffects().size());
  add("air","Air Supply","PLAYER",c->"AIR  "+c.player.getAir()+"/"+c.player.getMaxAir());
  add("air_pct","Air Percent","PLAYER",c->"AIR  "+(100*c.player.getAir()/Math.max(1,c.player.getMaxAir()))+"%");
  add("sprinting","Sprinting","PLAYER",c->"SPRINTING  "+yes(c.player.isSprinting()));
  add("sneaking","Sneaking","PLAYER",c->"SNEAKING  "+yes(c.player.isSneaking()));
  add("ground","On Ground","PLAYER",c->"ON GROUND  "+yes(c.player.isOnGround()));
  add("swimming","Swimming","PLAYER",c->"SWIMMING  "+yes(c.player.isSwimming()));
  add("climbing","Climbing","PLAYER",c->"CLIMBING  "+yes(c.player.isClimbing()));
  add("velocity_x","Velocity X","PLAYER",c->String.format(Locale.ROOT,"MOTION X  %.3f",c.player.getVelocity().x));
  add("velocity_y","Velocity Y","PLAYER",c->String.format(Locale.ROOT,"MOTION Y  %.3f",c.player.getVelocity().y));
  add("velocity_z","Velocity Z","PLAYER",c->String.format(Locale.ROOT,"MOTION Z  %.3f",c.player.getVelocity().z));
  add("speed","Horizontal Speed","PLAYER",c->String.format(Locale.ROOT,"SPEED  %.3f",Math.hypot(c.player.getVelocity().x,c.player.getVelocity().z)));
  add("dimension","Dimension","WORLD",c->"DIMENSION  "+c.world.getRegistryKey().getValue().getPath());
  add("biome","Biome Name","WORLD",c->"BIOME  "+c.world.getBiome(c.player.getBlockPos()).getKey().map(k->k.getValue().getPath()).orElse("unknown"));
  add("weather","Weather","WORLD",c->"WEATHER  "+(c.world.isThundering()?"THUNDER":c.world.isRaining()?"RAIN":"CLEAR"));
  add("raining","Rain Status","WORLD",c->"RAINING  "+yes(c.world.isRaining()));
  add("thunder","Thunder Status","WORLD",c->"THUNDER  "+yes(c.world.isThundering()));
  add("world_ticks","World Ticks","WORLD",c->"WORLD TICKS  "+c.world.getTime());
  add("day_ticks","Day Ticks","WORLD",c->"DAY TICKS  "+c.world.getTimeOfDay());
  add("world_day","World Day","WORLD",c->"DAY  "+(c.world.getTimeOfDay()/24000L+1));
  add("world_clock","World Clock","WORLD",c->"WORLD TIME  "+time(c.world.getTimeOfDay()));
  add("time_phase","Time Phase","WORLD",c->"PHASE  "+(c.world.isDay()?"DAY":"NIGHT"));
  add("dimension_key","Dimension Key","WORLD",c->"DIM KEY  "+c.world.getRegistryKey().getValue());
  add("biome_key","Biome Key","WORLD",c->"BIOME KEY  "+c.world.getBiome(c.player.getBlockPos()).getKey().map(Object::toString).orElse("unknown"));
  add("main_item","Main Hand Item","ITEMS",c->"HAND  "+item(c.player.getMainHandStack()));
  add("main_count","Main Hand Count","ITEMS",c->"HAND COUNT  "+count(c.player.getMainHandStack()));
  add("main_durability","Main Hand Durability","ITEMS",c->"DURABILITY  "+durability(c.player.getMainHandStack()));
  add("main_damage","Main Hand Damage","ITEMS",c->"DAMAGE  "+damage(c.player.getMainHandStack()));
  add("main_remaining","Durability Remaining","ITEMS",c->"DURABILITY LEFT  "+remaining(c.player.getMainHandStack()));
  add("main_max_stack","Main Hand Max Stack","ITEMS",c->"MAX STACK  "+maxCount(c.player.getMainHandStack()));
  add("off_item","Offhand Item","ITEMS",c->"OFFHAND  "+item(c.player.getOffHandStack()));
  add("off_count","Offhand Count","ITEMS",c->"OFFHAND COUNT  "+count(c.player.getOffHandStack()));
  add("off_durability","Offhand Durability","ITEMS",c->"OFFHAND DURABILITY  "+durability(c.player.getOffHandStack()));
  add("selected_slot","Selected Hotbar Slot","ITEMS",c->"HOTBAR SLOT  "+(c.player.getInventory().selectedSlot+1));
  add("empty_slots","Empty Inventory Slots","ITEMS",c->"EMPTY SLOTS  "+emptySlots(c));
  add("used_slots","Used Inventory Slots","ITEMS",c->"USED SLOTS  "+(36-emptySlots(c)));
  add("total_items","Total Inventory Items","ITEMS",c->"ITEM COUNT  "+totalItems(c));
  add("stack_count","Occupied Stacks","ITEMS",c->"STACKS  "+occupied(c));
  add("empty_hotbar","Empty Hotbar Slots","ITEMS",c->"EMPTY HOTBAR  "+emptyHotbar(c));
  add("unique_types","Unique Item Types","ITEMS",c->"UNIQUE TYPES  "+uniqueTypes(c));
  add("full_stacks","Full Stacks","ITEMS",c->"FULL STACKS  "+fullStacks(c));
  add("partial_stacks","Partial Stacks","ITEMS",c->"PARTIAL STACKS  "+partialStacks(c));
  add("main_empty","Main Hand Empty","ITEMS",c->"HAND EMPTY  "+yes(c.player.getMainHandStack().isEmpty()));
  add("off_empty","Offhand Empty","ITEMS",c->"OFFHAND EMPTY  "+yes(c.player.getOffHandStack().isEmpty()));
  add("main_item_id","Main Hand Item ID","ITEMS",c->"ITEM ID  "+(c.player.getMainHandStack().isEmpty()?"empty":c.player.getMainHandStack().getItem().toString()));
  add("inventory_fill","Inventory Fill","ITEMS",c->"INVENTORY  "+Math.round(100.0*occupied(c)/36)+"%");
  add("hotbar_fill","Hotbar Fill","ITEMS",c->"HOTBAR  "+Math.round(100.0*(9-emptyHotbar(c))/9)+"%");
  // Every inventory slot gets its own live inspector (36 separate modules).
  for(int slot=0;slot<36;slot++){final int i=slot;add("slot_"+i,"Inventory Slot "+(i+1),"ITEMS",c->{ItemStack s=c.player.getInventory().getStack(i);return "SLOT "+(i+1)+"  "+(s.isEmpty()?"EMPTY":s.getName().getString()+" x"+s.getCount());});}
 }
 private VisualFeatures(){}
 private static void add(String id,String name,String cat,Function<MinecraftClient,String> fn){ALL.add(new Feature(id,name,cat,fn));}
 public static List<Feature> all(){return ALL;}
 public static String value(Feature f,MinecraftClient c){try{return f.value().apply(c);}catch(Exception e){return f.name()+"  N/A";}}
 private static String yes(boolean b){return b?"YES":"NO";}
 private static String item(ItemStack s){return s.isEmpty()?"EMPTY":s.getName().getString();}
 private static int count(ItemStack s){return s.isEmpty()?0:s.getCount();}
 private static int maxCount(ItemStack s){return s.isEmpty()?0:s.getMaxCount();}
 private static int damage(ItemStack s){return s.isDamageable()?s.getDamage():0;}
 private static int remaining(ItemStack s){return s.isDamageable()?s.getMaxDamage()-s.getDamage():0;}
 private static String durability(ItemStack s){return s.isDamageable()?remaining(s)+"/"+s.getMaxDamage():"N/A";}
 private static String time(long t){t=Math.floorMod(t,24000L);return String.format(Locale.ROOT,"%02d:%02d",(t/1000+6)%24,(t%1000)*60/1000);}
 private static int emptySlots(MinecraftClient c){int n=0;for(int i=0;i<36;i++)if(c.player.getInventory().getStack(i).isEmpty())n++;return n;}
 private static int emptyHotbar(MinecraftClient c){int n=0;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isEmpty())n++;return n;}
 private static int totalItems(MinecraftClient c){int n=0;for(int i=0;i<36;i++)n+=c.player.getInventory().getStack(i).getCount();return n;}
 private static int occupied(MinecraftClient c){int n=0;for(int i=0;i<36;i++)if(!c.player.getInventory().getStack(i).isEmpty())n++;return n;}
 private static int uniqueTypes(MinecraftClient c){Set<String>s=new HashSet<>();for(int i=0;i<36;i++){ItemStack st=c.player.getInventory().getStack(i);if(!st.isEmpty())s.add(st.getItem().toString());}return s.size();}
 private static int fullStacks(MinecraftClient c){int n=0;for(int i=0;i<36;i++){ItemStack s=c.player.getInventory().getStack(i);if(!s.isEmpty()&&s.getCount()==s.getMaxCount())n++;}return n;}
 private static int partialStacks(MinecraftClient c){int n=0;for(int i=0;i<36;i++){ItemStack s=c.player.getInventory().getStack(i);if(!s.isEmpty()&&s.getCount()<s.getMaxCount())n++;}return n;}
}