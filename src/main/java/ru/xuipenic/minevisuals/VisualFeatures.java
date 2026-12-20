package ru.xuipenic.minevisuals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.component.DataComponentTypes;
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
  add("last_marker","Last Saved Marker","HUD",c->"МЕТКА  "+(VisualSettings.lastMarker.isBlank()?"НЕ СОХРАНЕНА":VisualSettings.lastMarker));
  add("health","Health","PLAYER",c->String.format(Locale.ROOT,"HEALTH  %.1f / %.1f",c.player.getHealth(),c.player.getMaxHealth()));
  add("better_near","Better Near","PLAYER",VisualFeatures::nearPlayers);
  add("health_pct","Health Percent","PLAYER",c->String.format(Locale.ROOT,"HEALTH  %.0f%%",100*c.player.getHealth()/Math.max(1,c.player.getMaxHealth())));
  add("missing_health","Missing Health","PLAYER",c->String.format(Locale.ROOT,"MISSING HP  %.1f",c.player.getMaxHealth()-c.player.getHealth()));
  add("absorption","Absorption","PLAYER",c->String.format(Locale.ROOT,"ABSORPTION  %.1f",c.player.getAbsorptionAmount()));
  add("armor","Armor Points","PLAYER",c->"ARMOR  "+c.player.getArmor()+"/20");
  add("hunger","Hunger","PLAYER",c->"HUNGER  "+c.player.getHungerManager().getFoodLevel()+"/20");
  add("saturation","Saturation","PLAYER",c->String.format(Locale.ROOT,"SATURATION  %.1f",c.player.getHungerManager().getSaturationLevel()));
  add("level","Experience Level","PLAYER",c->"LEVEL  "+c.player.experienceLevel);
  add("xp_progress","XP Progress","PLAYER",c->String.format(Locale.ROOT,"XP  %.0f%%",c.player.experienceProgress*100));
  add("effects","Active Effects Count","PLAYER",c->"EFFECTS  "+c.player.getStatusEffects().size());
  add("air","Air Supply","PLAYER",c->"AIR  "+c.player.getAir()+"/"+c.player.getMaxAir());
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
  add("main_item","Main Hand Item","ITEMS",c->"HAND  "+item(c.player.getMainHandStack()));
  add("main_count","Main Hand Count","ITEMS",c->"HAND COUNT  "+count(c.player.getMainHandStack()));
  add("main_durability","Main Hand Durability","ITEMS",c->"DURABILITY  "+durability(c.player.getMainHandStack()));
  add("main_damage","Main Hand Damage","ITEMS",c->"DAMAGE  "+damage(c.player.getMainHandStack()));
  add("main_remaining","Durability Remaining","ITEMS",c->"DURABILITY LEFT  "+remaining(c.player.getMainHandStack()));
  add("off_item","Offhand Item","ITEMS",c->"OFFHAND  "+item(c.player.getOffHandStack()));
  add("off_durability","Offhand Durability","ITEMS",c->"OFFHAND DURABILITY  "+durability(c.player.getOffHandStack()));
  add("selected_slot","Selected Hotbar Slot","ITEMS",c->"HOTBAR SLOT  "+(c.player.getInventory().getSelectedSlot()+1));
  add("empty_slots","Empty Inventory Slots","ITEMS",c->"EMPTY SLOTS  "+emptySlots(c));
  add("used_slots","Used Inventory Slots","ITEMS",c->"USED SLOTS  "+(36-emptySlots(c)));
  add("total_items","Total Inventory Items","ITEMS",c->"ITEM COUNT  "+totalItems(c));
  add("stack_count","Occupied Stacks","ITEMS",c->"STACKS  "+occupied(c));
  add("empty_hotbar","Empty Hotbar Slots","ITEMS",c->"EMPTY HOTBAR  "+emptyHotbar(c));
  add("unique_types","Unique Item Types","ITEMS",c->"UNIQUE TYPES  "+uniqueTypes(c));
  add("full_stacks","Full Stacks","ITEMS",c->"FULL STACKS  "+fullStacks(c));
  add("main_item_id","Main Hand Item ID","ITEMS",c->"ITEM ID  "+(c.player.getMainHandStack().isEmpty()?"empty":c.player.getMainHandStack().getItem().toString()));
  add("inventory_fill","Inventory Fill","ITEMS",c->"INVENTORY  "+Math.round(100.0*occupied(c)/36)+"%");
  add("hotbar_fill","Hotbar Fill","ITEMS",c->"HOTBAR  "+Math.round(100.0*(9-emptyHotbar(c))/9)+"%");
  add("kill_emerald","Emerald Burst","KILL",c->"Зелёный всплеск частиц при убийстве");
  add("kill_lightning","Lightning Kill","KILL",c->"Электрические искры при убийстве");
  add("kill_soul","Soul Explosion","KILL",c->"Голубые духовные частицы");
  add("kill_star","Star Kill","KILL",c->"Золотистые звёздные искры");
  add("kill_fire","Fire Ring","KILL",c->"Огненное кольцо частиц");
  add("ambient_aura","Ambient Aura","EFFECTS",c->"Частицы вокруг персонажа");
  add("footstep_trail","Footstep Trail","EFFECTS",c->"Косметический след при ходьбе");
  add("damage_flash","Damage Flash","EFFECTS",c->"Мягкая вспышка при получении урона");
  add("custom_health_bar","Custom Health Bar","VISUALS",c->"Изумрудная полоска здоровья");
  add("armor_indicator","Armor Indicator","VISUALS",c->"Компактный индикатор брони");
  add("hotbar_highlight","Hotbar Highlight","VISUALS",c->"Подсветка выбранного слота");
  add("pickup_sparkles","Pickup Sparkles","EFFECTS",c->"Искры при изменении инвентаря");
  add("aura_crystal","Кристальная аура","EFFECTS",c->"Бирюзовые кристальные частицы вокруг игрока");
  add("aura_soul","Духовная аура","EFFECTS",c->"Голубые частицы душ вокруг игрока");
  add("aura_flame","Огненная аура","EFFECTS",c->"Мягкие огненные частицы вокруг игрока");
  add("aura_hearts","Сердечная аура","EFFECTS",c->"Сердечки вокруг персонажа");
  add("aura_enchant","Магическая аура","EFFECTS",c->"Частицы зачарования вокруг игрока");
  add("trail_crystal","Кристальный след","EFFECTS",c->"Кристальные искры за игроком");
  add("trail_soul","Духовный след","EFFECTS",c->"Духовные частицы за игроком");
  add("trail_flame","Огненный след","EFFECTS",c->"Огненные частицы при беге");
  add("trail_enchant","Магический след","EFFECTS",c->"Частицы зачарования при движении");
  add("jump_effect","Эффект прыжка","EFFECTS",c->"Всплеск частиц при прыжке");
  add("landing_effect","Эффект приземления","EFFECTS",c->"Кольцо частиц при приземлении");
  add("water_bubbles","Пузырьки в воде","EFFECTS",c->"Декоративные пузырьки во время плавания");
  add("sprint_sparks","Искры бега","EFFECTS",c->"Искры при быстром беге");
  add("low_health_pulse","Пульс низкого здоровья","VISUALS",c->"Красная пульсация экрана при низком здоровье");
  add("custom_crosshair","Изумрудный прицел","VISUALS",c->"Тонкий динамический изумрудный прицел");
  add("center_dot","Точка прицела","VISUALS",c->"Маленькая точка в центре экрана");
  add("world_time_panel","Панель времени мира","VISUALS",c->"Компактная панель игрового времени");
  add("biome_panel","Панель биома","VISUALS",c->"Название текущего биома в отдельной панели");
  add("speedometer","Спидометр","VISUALS",c->"Индикатор скорости движения");
  add("totem_pop_particles","Частицы тотема","EFFECTS",c->"Дополнительные искры при срабатывании тотема");

  // 50 дополнительных безопасных информационных и визуальных HUD-модулей.
  add("system_date","Дата компьютера","HUD",c->"ДАТА  "+java.time.LocalDate.now());
  add("system_time_seconds","Точное время","HUD",c->"ВРЕМЯ  "+java.time.LocalTime.now().withNano(0));
  add("player_name","Имя персонажа","PLAYER",c->"ИГРОК  "+c.player.getName().getString());
  add("player_uuid_short","Короткий UUID","PLAYER",c->"UUID  "+c.player.getUuid().toString().substring(0,8));
  add("health_hearts","Здоровье в сердцах","PLAYER",c->String.format(Locale.ROOT,"СЕРДЦА  %.1f",c.player.getHealth()/2.0f));
  add("health_max_hearts","Максимум сердец","PLAYER",c->"МАКС. СЕРДЦА  "+(int)(c.player.getMaxHealth()/2.0f));
  add("food_percent","Заполнение голода","PLAYER",c->"ГОЛОД  "+(c.player.getHungerManager().getFoodLevel()*5)+"%");
  add("armor_percent","Защита брони","PLAYER",c->"ЗАЩИТА  "+(c.player.getArmor()*5)+"%");
  add("air_percent","Запас воздуха в процентах","PLAYER",c->"ВОЗДУХ  "+Math.round(100.0*c.player.getAir()/Math.max(1,c.player.getMaxAir()))+"%");
  add("attack_cooldown","Перезарядка атаки","PLAYER",c->"ПЕРЕЗАРЯДКА  "+Math.round(c.player.getAttackCooldownProgress(0.0F)*100)+"%");
  add("on_fire","Статус горения","PLAYER",c->"ГОРИТ  "+yes(c.player.isOnFire()));
  add("wet_status","Статус намокания","PLAYER",c->"МОКРЫЙ  "+yes(c.player.isTouchingWater()));
  add("water_status","Контакт с водой","PLAYER",c->"В ВОДЕ  "+yes(c.player.isTouchingWater()));
  add("lava_status","Контакт с лавой","PLAYER",c->"В ЛАВЕ  "+yes(c.player.isInLava()));
  add("elytra_status","Полёт на элитрах","PLAYER",c->"ЭЛИТРЫ  "+yes(c.player.isGliding()));
  add("using_item_status","Использование предмета","PLAYER",c->"ИСПОЛЬЗУЕТ ПРЕДМЕТ  "+yes(c.player.isUsingItem()));
  add("blocking_status","Блокирование щитом","PLAYER",c->"БЛОКИРУЕТ  "+yes(c.player.isBlocking()));
  add("alive_status","Статус персонажа","PLAYER",c->"ЖИВ  "+yes(c.player.isAlive()));
  add("total_motion","Полная скорость движения","PLAYER",c->String.format(Locale.ROOT,"ВЕКТОР СКОРОСТИ  %.3f",Math.sqrt(c.player.getVelocity().x*c.player.getVelocity().x+c.player.getVelocity().y*c.player.getVelocity().y+c.player.getVelocity().z*c.player.getVelocity().z)));
  add("horizontal_motion","Горизонтальная скорость","PLAYER",c->String.format(Locale.ROOT,"ГОРИЗОНТАЛЬНАЯ СКОРОСТЬ  %.3f",Math.hypot(c.player.getVelocity().x,c.player.getVelocity().z)));
  add("vertical_motion_state","Направление движения по Y","PLAYER",c->"ДВИЖЕНИЕ ПО Y  "+(c.player.getVelocity().y>0.01?"ВВЕРХ":c.player.getVelocity().y< -0.01?"ВНИЗ":"НЕТ"));
  add("position_height","Высота персонажа","PLAYER",c->"ВЫСОТА  "+String.format(Locale.ROOT,"%.2f",c.player.getY()));
  add("distance_origin","Удаление от центра мира","PLAYER",c->String.format(Locale.ROOT,"ОТ ЦЕНТРА  %.1f",Math.hypot(c.player.getX(),c.player.getZ())));
  add("block_light","Уровень освещённости","WORLD",c->"ОСВЕЩЁННОСТЬ  "+c.world.getLightLevel(c.player.getBlockPos())+"/15");
  add("current_block","Блок в позиции игрока","WORLD",c->"ТЕКУЩИЙ БЛОК  "+c.world.getBlockState(c.player.getBlockPos()).getBlock().getTranslationKey());
  add("block_below","Блок под ногами","WORLD",c->"ПОД НОГАМИ  "+c.world.getBlockState(c.player.getBlockPos().down()).getBlock().getTranslationKey());
  add("block_above","Блок над головой","WORLD",c->"НАД ГОЛОВОЙ  "+c.world.getBlockState(c.player.getBlockPos().up()).getBlock().getTranslationKey());
  add("world_difficulty","Сложность мира","WORLD",c->"СЛОЖНОСТЬ  "+c.world.getDifficulty().toString());
  add("world_spawn","Точка появления мира","WORLD",c->"СПАВН  "+c.world.getSpawnPoint().getPos().toShortString());
  add("day_phase","Фаза игрового дня","WORLD",c->{long t=Math.floorMod(c.world.getTimeOfDay(),24000L);return "ФАЗА ДНЯ  "+(t<6000?"УТРО":t<12000?"ДЕНЬ":t<18000?"ВЕЧЕР":"НОЧЬ");});
  add("server_players","Игроки на сервере","WORLD",c->"ИГРОКОВ ОНЛАЙН  "+(c.getNetworkHandler()==null?0:c.getNetworkHandler().getPlayerList().size()));
  add("server_ping","Задержка соединения","WORLD",c->{var n=c.getNetworkHandler();var e=n==null?null:n.getPlayerListEntry(c.player.getUuid());return "PING  "+(e==null?"—":e.getLatency()+" ms");});
  add("biome_temperature","Температура биома","WORLD",c->String.format(Locale.ROOT,"ТЕМПЕРАТУРА БИОМА  %.2f",c.world.getBiome(c.player.getBlockPos()).value().getTemperature()));
  add("main_stack_percent","Заполнение стака в руке","ITEMS",c->{ItemStack s=c.player.getMainHandStack();return "СТАК В РУКЕ  "+(s.isEmpty()?0:Math.round(100.0*s.getCount()/s.getMaxCount()))+"%";});
  add("main_stack_max","Максимум стака в руке","ITEMS",c->"МАКС. СТАК  "+c.player.getMainHandStack().getMaxCount());
  add("main_enchanted","Зачарование предмета в руке","ITEMS",c->"ЗАЧАРОВАН  "+yes(c.player.getMainHandStack().hasEnchantments()));
  add("main_damage_percent","Износ предмета в процентах","ITEMS",c->{ItemStack s=c.player.getMainHandStack();return "ИЗНОС  "+(s.isDamageable()?Math.round(100.0*s.getDamage()/s.getMaxDamage())+"%":"НЕТ");});
  add("main_max_durability","Максимальная прочность предмета","ITEMS",c->{ItemStack s=c.player.getMainHandStack();return "МАКС. ПРОЧНОСТЬ  "+(s.isDamageable()?s.getMaxDamage():"—");});
  add("offhand_count","Количество во второй руке","ITEMS",c->"ВТОРАЯ РУКА  "+count(c.player.getOffHandStack()));
  add("offhand_stack_percent","Заполнение стака второй руки","ITEMS",c->{ItemStack s=c.player.getOffHandStack();return "СТАК ВТОРОЙ РУКИ  "+(s.isEmpty()?0:Math.round(100.0*s.getCount()/s.getMaxCount()))+"%";});
  add("offhand_enchanted","Зачарование предмета второй руки","ITEMS",c->"ВТОРАЯ РУКА ЗАЧАРОВАНА  "+yes(c.player.getOffHandStack().hasEnchantments()));
  add("offhand_max_durability","Прочность второй руки","ITEMS",c->{ItemStack s=c.player.getOffHandStack();return "ПРОЧНОСТЬ ВТОРОЙ РУКИ  "+(s.isDamageable()?s.getMaxDamage():"—");});
  add("main_hand_empty","Пустая основная рука","ITEMS",c->"ОСНОВНАЯ РУКА ПУСТА  "+yes(c.player.getMainHandStack().isEmpty()));
  add("offhand_empty","Пустая вторая рука","ITEMS",c->"ВТОРАЯ РУКА ПУСТА  "+yes(c.player.getOffHandStack().isEmpty()));
  add("hotbar_item_count","Количество предметов на панели","ITEMS",c->{int n=0;for(int i=0;i<9;i++)n+=c.player.getInventory().getStack(i).getCount();return "ПРЕДМЕТОВ НА ПАНЕЛИ  "+n;});
  add("hotbar_unique_count","Разные предметы на панели","ITEMS",c->{Set<String>s=new HashSet<>();for(int i=0;i<9;i++){ItemStack st=c.player.getInventory().getStack(i);if(!st.isEmpty())s.add(st.getItem().toString());}return "РАЗНЫХ НА ПАНЕЛИ  "+s.size();});
  add("inventory_damaged_items","Повреждённые предметы","ITEMS",c->{int n=0;for(int i=0;i<36;i++){ItemStack s=c.player.getInventory().getStack(i);if(s.isDamageable()&&s.getDamage()>0)n++;}return "ПОВРЕЖДЁННЫХ ПРЕДМЕТОВ  "+n;});
  add("inventory_enchanted_items","Зачарованные предметы","ITEMS",c->{int n=0;for(int i=0;i<36;i++)if(c.player.getInventory().getStack(i).hasEnchantments())n++;return "ЗАЧАРОВАННЫХ ПРЕДМЕТОВ  "+n;});
  add("inventory_durable_items","Предметы с прочностью","ITEMS",c->{int n=0;for(int i=0;i<36;i++)if(c.player.getInventory().getStack(i).isDamageable())n++;return "ПРЕДМЕТОВ С ПРОЧНОСТЬЮ  "+n;});
  add("inventory_food_stacks","Стаки еды в инвентаре","ITEMS",c->{int n=0;for(int i=0;i<36;i++)if(c.player.getInventory().getStack(i).get(DataComponentTypes.FOOD)!=null)n++;return "СТАКОВ ЕДЫ  "+n;});
  add("inventory_armor_items","Предметы брони в инвентаре","ITEMS",c->{int n=0;for(int i=0;i<36;i++){ItemStack s=c.player.getInventory().getStack(i);if(!s.isEmpty()&&s.get(DataComponentTypes.EQUIPPABLE) != null)n++;}return "ПРЕДМЕТОВ БРОНИ  "+n;});
  add("inventory_max_stack","Самый большой стак","ITEMS",c->{int n=0;for(int i=0;i<36;i++)n=Math.max(n,c.player.getInventory().getStack(i).getCount());return "МАКСИМАЛЬНЫЙ СТАК  "+n;});
  add("inventory_small_stacks","Неполные стаки в инвентаре","ITEMS",c->{int n=0;for(int i=0;i<36;i++){ItemStack s=c.player.getInventory().getStack(i);if(!s.isEmpty()&&s.getCount()<s.getMaxCount())n++;}return "НЕПОЛНЫХ СТАКОВ  "+n;});


  add("ping_panel","Пинг на экране","VISUALS",c->{var n=c.getNetworkHandler();var e=n==null?null:n.getPlayerListEntry(c.player.getUuid());return "ПИНГ  "+(e==null?"—":e.getLatency()+" мс");});
  add("direction_compass","Компас направлений","VISUALS",c->"НАПРАВЛЕНИЕ  "+c.player.getHorizontalFacing().asString().toUpperCase(Locale.ROOT));
  add("coords_panel","Панель координат","VISUALS",c->"XYZ  "+c.player.getBlockX()+" / "+c.player.getBlockY()+" / "+c.player.getBlockZ());
  add("health_text_panel","Здоровье на экране","VISUALS",c->String.format(Locale.ROOT,"ЗДОРОВЬЕ  %.1f / %.1f",c.player.getHealth(),c.player.getMaxHealth()));
  add("hunger_text_panel","Голод на экране","VISUALS",c->"ГОЛОД  "+c.player.getHungerManager().getFoodLevel()+" / 20");
  add("xp_text_panel","Опыт на экране","VISUALS",c->"УРОВЕНЬ  "+c.player.experienceLevel+"  •  "+Math.round(c.player.experienceProgress*100)+"%");
  add("armor_text_panel","Броня на экране","VISUALS",c->"БРОНЯ  "+c.player.getArmor()+" / 20");
  add("main_hand_panel","Предмет в руке","VISUALS",c->"РУКА  "+(c.player.getMainHandStack().isEmpty()?"ПУСТО":c.player.getMainHandStack().getName().getString()+" ×"+c.player.getMainHandStack().getCount()));
  add("offhand_panel","Предмет во второй руке","VISUALS",c->"ВТОРАЯ РУКА  "+(c.player.getOffHandStack().isEmpty()?"ПУСТО":c.player.getOffHandStack().getName().getString()+" ×"+c.player.getOffHandStack().getCount()));
  add("fps_panel","FPS на экране","VISUALS",c->"FPS  "+c.getCurrentFps());
  add("day_phase_panel","Фаза дня на экране","VISUALS",c->{long t=Math.floorMod(c.world.getTimeOfDay(),24000L);return "ВРЕМЯ  "+(t<6000?"УТРО":t<12000?"ДЕНЬ":t<18000?"ВЕЧЕР":"НОЧЬ");});
  add("light_level_panel","Освещённость на экране","VISUALS",c->"СВЕТ  "+c.world.getLightLevel(c.player.getBlockPos())+" / 15");


  add("elytra_trail","След элитр","EFFECTS",c->"Светящиеся частицы позади игрока во время полёта");
  add("water_entry_splash","Всплеск при входе в воду","EFFECTS",c->"Кольцо брызг при входе в воду");
  add("water_exit_splash","Брызги при выходе из воды","EFFECTS",c->"Брызги при выходе из воды");
  add("night_fireflies","Ночные светлячки","EFFECTS",c->"Редкие светящиеся частицы ночью");
  add("potion_aura","Магия зелий","EFFECTS",c->"Фиолетовые частицы при активных эффектах зелий");
  add("rain_mist","Дождевые капли","EFFECTS",c->"Лёгкие капли вокруг игрока во время дождя");
  add("lava_sparks","Искры лавы","EFFECTS",c->"Декоративные искры рядом с лавой");
  add("damage_stars","Звёзды при получении урона","EFFECTS",c->"Короткий всплеск частиц при получении урона");
  add("walking_sparkles","Искры при ходьбе","EFFECTS",c->"Мягкие частицы во время движения по земле");
  add("world_info_panel","Панель мира","VISUALS",c->"Измерение и текущий биом");
  add("position_panel","Панель позиции","VISUALS",c->"Точные координаты персонажа");
  add("inventory_summary_panel","Сводка инвентаря","VISUALS",c->"Количество занятых и свободных слотов");


  add("food_bar_custom","Шкала голода","VISUALS",c->"Полоска заполнения голода");
  add("xp_percent_bar","Шкала опыта","VISUALS",c->"Компактная полоса прогресса опыта");
  add("durability_panel","Прочность в руке","VISUALS",c->"Прочность выбранного предмета");
  add("potion_effects_panel","Эффекты зелий","VISUALS",c->"Список активных эффектов и времени");
  add("biome_temperature_panel","Температура биома","VISUALS",c->"Температура текущего биома");
  add("day_progress_panel","Прогресс дня","VISUALS",c->"Полоса прогресса игрового дня");
  add("session_timer_panel","Таймер сессии","VISUALS",c->"Время с начала текущей сессии");
  add("movement_state_panel","Состояние движения","VISUALS",c->"Текущий режим движения персонажа");

  add("world_age_panel","Возраст мира","VISUALS",c->"ВОЗРАСТ МИРА  "+(c.world.getTimeOfDay()/24000L+1));
  add("day_clock_panel","Часы мира","VISUALS",c->"ЧАСЫ МИРА  "+time(c.world.getTimeOfDay()));
  add("weather_status_panel","Погода мира","VISUALS",c->"ПОГОДА  "+(c.world.isThundering()?"ГРОЗА":c.world.isRaining()?"ДОЖДЬ":"ЯСНО"));
  add("dimension_panel","Измерение на экране","VISUALS",c->"ИЗМЕРЕНИЕ  "+c.world.getRegistryKey().getValue().getPath());
  add("chunk_panel","Текущий чанк","VISUALS",c->"ЧАНК  "+(c.player.getBlockX()>>4)+" / "+(c.player.getBlockZ()>>4));
  add("facing_panel","Сторона света","VISUALS",c->"СТОРОНА  "+c.player.getHorizontalFacing().asString().toUpperCase(Locale.ROOT));
  add("yaw_pitch_panel","Углы камеры","VISUALS",c->String.format(Locale.ROOT,"КАМЕРА  %.1f / %.1f",c.player.getYaw(),c.player.getPitch()));
  add("health_percent_panel","Здоровье в процентах","VISUALS",c->"ЗДОРОВЬЕ  "+Math.round(100*c.player.getHealth()/Math.max(1,c.player.getMaxHealth()))+"%");
  add("absorption_panel","Дополнительные сердца","VISUALS",c->String.format(Locale.ROOT,"ПОГЛОЩЕНИЕ  %.1f",c.player.getAbsorptionAmount()));
  add("air_supply_panel","Запас воздуха","VISUALS",c->"ВОЗДУХ  "+c.player.getAir()+" / "+c.player.getMaxAir());
  add("food_percent_panel","Голод в процентах","VISUALS",c->"ГОЛОД  "+(c.player.getHungerManager().getFoodLevel()*5)+"%");
  add("saturation_panel","Насыщение голода","VISUALS",c->String.format(Locale.ROOT,"НАСЫЩЕНИЕ  %.1f",c.player.getHungerManager().getSaturationLevel()));
  add("armor_durability_panel","Прочность брони","VISUALS",c->"ПРОЧНОСТЬ БРОНИ  "+armorRemaining(c));
  add("offhand_durability_panel","Прочность второй руки","VISUALS",c->"ВТОРАЯ РУКА  "+durability(c.player.getOffHandStack()));
  add("selected_slot_panel","Выбранная ячейка","VISUALS",c->"СЛОТ  "+(c.player.getInventory().getSelectedSlot()+1)+" / 9");
  add("hotbar_items_panel","Предметы хотбара","VISUALS",c->"ПРЕДМЕТОВ ХОТБАРА  "+hotbarItems(c));
  add("effects_count_panel","Количество эффектов","VISUALS",c->"ЭФФЕКТЫ  "+c.player.getStatusEffects().size());
  add("fire_status_panel","Статус огня","VISUALS",c->"ГОРЕНИЕ  "+yes(c.player.isOnFire()));
  add("water_status_panel","Статус воды","VISUALS",c->"В ВОДЕ  "+yes(c.player.isTouchingWater()));
  add("target_position_panel","Позиция блока под ногами","VISUALS",c->"ПОД НОГАМИ  "+c.player.getBlockPos().down().toShortString());
  add("biome_name_panel","Название биома","VISUALS",c->"БИОМ  "+c.world.getBiome(c.player.getBlockPos()).getKey().map(k->k.getValue().getPath()).orElse("unknown"));
  add("block_underfoot_panel","Блок под ногами","VISUALS",c->"БЛОК  "+c.world.getBlockState(c.player.getBlockPos().down()).getBlock().getName().getString());
  add("horizontal_speed_panel","Скорость по горизонтали","VISUALS",c->String.format(Locale.ROOT,"СКОРОСТЬ  %.2f",Math.hypot(c.player.getVelocity().x,c.player.getVelocity().z)*20));
  add("vertical_speed_panel","Скорость по вертикали","VISUALS",c->String.format(Locale.ROOT,"ВЕРТИКАЛЬНО  %.2f",c.player.getVelocity().y*20));
  add("movement_state_panel","Состояние движения","VISUALS",c->"ДВИЖЕНИЕ  "+(c.player.isGliding()?"ЭЛИТРЫ":c.player.isSwimming()?"ПЛАВАНИЕ":c.player.isSprinting()?"БЕГ":c.player.isSneaking()?"КРАДУСЬ":c.player.isOnGround()?"СТОЮ":"В ПОЛЁТЕ"));
  add("sprint_state_panel","Статус бега","VISUALS",c->"БЕГ  "+yes(c.player.isSprinting()));
  add("sneak_state_panel","Статус приседания","VISUALS",c->"ПРИСЕДАНИЕ  "+yes(c.player.isSneaking()));
  add("swimming_state_panel","Статус плавания","VISUALS",c->"ПЛАВАНИЕ  "+yes(c.player.isSwimming()));
  add("flying_state_panel","Статус полёта","VISUALS",c->"ЭЛИТРЫ  "+yes(c.player.isGliding()));
  add("session_timer_panel","Таймер сессии","VISUALS",c->"СЕССИЯ  "+sessionTime());
  add("music_toggle","Переключатель музыки","MUSIC",c->MusicPlayer.isPlaying()?"МУЗЫКА  ИГРАЕТ":"МУЗЫКА  ПАУЗА");
  add("auto_sprint","Автобег","GAMEPLAY",c->"Автоматически бежит при движении вперёд");
  add("no_view_bobbing","Без покачивания камеры","GAMEPLAY",c->"Убирает покачивание камеры при ходьбе");
  add("auto_jump","Автопрыжок","GAMEPLAY",c->"Включает стандартный автопрыжок Minecraft");
  add("fullbright","Повышенная яркость","GAMEPLAY",c->"Поднимает гамму клиента до максимума");
  add("sprint_lock","Фиксация бега","GAMEPLAY",c->"G — переключить фиксацию бега");
  add("zoom_hold","Приближение камеры","GAMEPLAY",c->"Удерживай C для приближения");
  add("auto_clicker_left","Автокликер ЛКМ","GAMEPLAY",c->"Автоповтор левой кнопки — удерживай ЛКМ");
  add("auto_clicker_right","Автокликер ПКМ","GAMEPLAY",c->"Автоповтор правой кнопки — удерживай ПКМ");

  add("batch40_world_seed","Сид мира","WORLD",c->"СИД МИРА  НЕДОСТУПЕН В КЛИЕНТЕ");
  add("batch40_spawn_distance","Расстояние до спавна","WORLD",c->"ДО СПАВНА  "+String.format(Locale.ROOT,"%.1f",Math.sqrt(Math.pow(c.player.getX()-c.world.getSpawnPoint().getPos().getX()-0.5,2)+Math.pow(c.player.getZ()-c.world.getSpawnPoint().getPos().getZ()-0.5,2))));
  add("batch40_height_limit","Высота мира","WORLD",c->"ВЫСОТА МИРА  "+c.world.getBottomY()+"…"+c.world.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, c.player.getBlockX(), c.player.getBlockZ()));
  add("batch40_local_light","Свет от блоков","WORLD",c->"БЛОЧНЫЙ СВЕТ  "+c.world.getLightLevel(net.minecraft.world.LightType.BLOCK,c.player.getBlockPos()));
  add("batch40_sky_light","Свет неба","WORLD",c->"СВЕТ НЕБА  "+c.world.getLightLevel(net.minecraft.world.LightType.SKY,c.player.getBlockPos()));
  add("batch40_chunk_loaded","Загружен чанк","WORLD",c->"ЧАНК ЗАГРУЖЕН  "+yes(c.world.isChunkLoaded(c.player.getBlockX()>>4,c.player.getBlockZ()>>4)));
  add("batch40_submerged","Погружение","PLAYER",c->"ПОГРУЖЕНИЕ  "+yes(c.player.isSubmergedInWater()));
  add("batch40_crouch_height","Приседает","PLAYER",c->"ПОЗА  "+(c.player.isInSneakingPose()?"НИЗКАЯ":"ОБЫЧНАЯ"));
  add("batch40_fall_distance","Дистанция падения","PLAYER",c->String.format(Locale.ROOT,"ПАДЕНИЕ  %.1f БЛ.",c.player.fallDistance));
  add("batch40_step_height","На земле / в воздухе","PLAYER",c->"ПОВЕРХНОСТЬ  "+(c.player.isOnGround()?"ЗЕМЛЯ":"ВОЗДУХ"));
  add("batch40_xp_level_progress","Опыт до уровня","PLAYER",c->"ПРОГРЕСС УРОВНЯ  "+Math.round(c.player.experienceProgress*100)+"%");
  add("batch40_absorption_hearts","Сердца поглощения","PLAYER",c->String.format(Locale.ROOT,"ЗОЛОТЫЕ СЕРДЦА  %.1f",c.player.getAbsorptionAmount()/2.0f));
  add("batch40_attack_strength","Сила удара","PLAYER",c->"СИЛА УДАРА  "+Math.round(c.player.getAttackCooldownProgress(0.0F)*100)+"%");
  add("batch40_walk_speed","Скорость ходьбы","PLAYER",c->String.format(Locale.ROOT,"ХОДЬБА  %.2f",Math.hypot(c.player.getVelocity().x,c.player.getVelocity().z)*20));
  add("batch40_jump_state","Состояние прыжка","PLAYER",c->"ПРЫЖОК  "+(c.player.getVelocity().y>0.08?"ДА":"НЕТ"));
  add("batch40_fall_flying","Элитры активны","PLAYER",c->"ЭЛИТРЫ  "+yes(c.player.isGliding()));
  add("batch40_hand_item_count","Предметов в руке","ITEMS",c->"В РУКЕ  "+count(c.player.getMainHandStack()));
  add("batch40_offhand_item_name","Предмет второй руки","ITEMS",c->"ВТОРАЯ РУКА  "+item(c.player.getOffHandStack()));
  add("batch40_armor_slots","Надето брони","ITEMS",c->{int n=0;for(ItemStack s:armorStacks(c))if(!s.isEmpty())n++;return "ЧАСТЕЙ БРОНИ  "+n+"/4";});
  add("batch40_armor_names","Комплект брони","ITEMS",c->{StringJoiner j=new StringJoiner(", ");for(ItemStack s:armorStacks(c))if(!s.isEmpty())j.add(s.getName().getString());return "БРОНЯ  "+(j.length()==0?"НЕТ":j.toString());});
  add("batch40_hotbar_selected_name","Выбранный предмет","ITEMS",c->"ВЫБРАНО  "+item(c.player.getMainHandStack()));
  add("batch40_hotbar_selected_count","Количество выбранного","ITEMS",c->"ВЫБРАНО ПРЕДМЕТОВ  "+count(c.player.getMainHandStack()));
  add("batch40_inventory_free","Свободные места","ITEMS",c->"СВОБОДНО МЕСТ  "+emptySlots(c)+"/36");
  add("batch40_inventory_types","Разнообразие инвентаря","ITEMS",c->"ВИДОВ ПРЕДМЕТОВ  "+uniqueTypes(c));
  add("batch40_world_rain","Идёт дождь","WORLD",c->"ДОЖДЬ  "+yes(c.world.isRaining()));
  add("batch40_world_thunder","Гроза","WORLD",c->"ГРОЗА  "+yes(c.world.isThundering()));
  add("batch40_day_number","Номер дня","WORLD",c->"ДЕНЬ №  "+(c.world.getTimeOfDay()/24000L+1));
  add("batch40_time_until_dawn","Время до рассвета","WORLD",c->{long t=Math.floorMod(c.world.getTimeOfDay(),24000L);long d=Math.floorMod(24000L-t,24000L);return "ДО РАССВЕТА  "+(d/1000)+" т."; });
  add("batch40_biome_id","ID биома","WORLD",c->"ID БИОМА  "+c.world.getBiome(c.player.getBlockPos()).getKey().map(k->k.getValue().toString()).orElse("unknown"));
  add("batch40_block_hardness_name","Блок под ногами (название)","WORLD",c->"ПОВЕРХНОСТЬ  "+c.world.getBlockState(c.player.getBlockPos().down()).getBlock().getName().getString());
  add("batch40_target_fluid","Жидкость рядом","WORLD",c->"ЖИДКОСТЬ  "+c.world.getFluidState(c.player.getBlockPos()).getFluid().toString());
  add("batch40_network_online","Соединение","WORLD",c->"СОЕДИНЕНИЕ  "+(c.getNetworkHandler()==null?"НЕТ":"АКТИВНО"));
  add("batch40_player_list","Игроков в списке","WORLD",c->"СПИСОК ИГРОКОВ  "+(c.getNetworkHandler()==null?0:c.getNetworkHandler().getPlayerList().size()));
  add("batch40_camera_mode","Режим камеры","HUD",c->"КАМЕРА  "+c.options.getPerspective().name());
  add("batch40_game_fps","Частота кадров","HUD",c->"ЧАСТОТА КАДРОВ  "+c.getCurrentFps()+" FPS");
  add("batch40_system_clock","Системные часы","HUD",c->"СИСТЕМНОЕ ВРЕМЯ  "+java.time.LocalTime.now().withNano(0));
  add("batch40_session_uptime","Время игры","HUD",c->"ВРЕМЯ СЕССИИ  "+sessionTime());
  add("batch40_player_dimension","Мир игрока","HUD",c->"ТЕКУЩЕЕ ИЗМЕРЕНИЕ  "+c.world.getRegistryKey().getValue().getPath());
  add("batch40_coords_compact","Координаты кратко","HUD",c->"X"+c.player.getBlockX()+" Y"+c.player.getBlockY()+" Z"+c.player.getBlockZ());
  add("batch40_direction_short","Курс","HUD",c->"КУРС  "+c.player.getHorizontalFacing().asString().toUpperCase(Locale.ROOT));
  add("batch40_position_decimal","Позиция точная","HUD",c->String.format(Locale.ROOT,"ПОЗИЦИЯ  %.1f, %.1f, %.1f",c.player.getX(),c.player.getY(),c.player.getZ()));

  for(int slot=0;slot<36;slot++){final int i=slot;add("slot_"+i,"Inventory Slot "+(i+1),"ITEMS",c->{ItemStack s=c.player.getInventory().getStack(i);return "SLOT "+(i+1)+"  "+(s.isEmpty()?"EMPTY":s.getName().getString()+" x"+s.getCount());});}
 }
 private static final long SESSION_START=System.currentTimeMillis();
 private static String sessionTime(){long s=Math.max(0,(System.currentTimeMillis()-SESSION_START)/1000);return String.format(Locale.ROOT,"%02d:%02d:%02d",s/3600,(s/60)%60,s%60);}
 private VisualFeatures(){}
 private static void add(String id,String name,String cat,Function<MinecraftClient,String> fn){ALL.add(new Feature(id,name,cat,fn));}
 public static List<Feature> all(){return ALL;}
 public static String value(Feature f,MinecraftClient c){try{return f.value().apply(c);}catch(Exception e){return f.name()+"  N/A";}}
 private static String yes(boolean b){return b?"YES":"NO";}
 private static String nearPlayers(MinecraftClient c) {
  if (c.player == null || c.world == null) return "BETTER NEAR  —";
  return c.world.getPlayers().stream()
   .filter(p -> p != c.player)
   .map(p -> new AbstractMap.SimpleEntry<>(p.getName().getString(), c.player.distanceTo(p)))
   .filter(e -> e.getValue() <= 64.0)
   .sorted(Map.Entry.comparingByValue())
   .limit(3)
   .map(e -> e.getKey() + "  " + String.format(Locale.ROOT, "%.0fм", e.getValue()))
   .reduce((a,b) -> a + "  •  " + b)
   .map(s -> "BETTER NEAR  " + s)
   .orElse("BETTER NEAR  НЕТ ИГРОКОВ В 64 БЛОКАХ");
 }
 private static String item(ItemStack s){return s.isEmpty()?"EMPTY":s.getName().getString();}
 private static int count(ItemStack s){return s.isEmpty()?0:s.getCount();}
 private static int damage(ItemStack s){return s.isDamageable()?s.getDamage():0;}
 private static int remaining(ItemStack s){return s.isDamageable()?s.getMaxDamage()-s.getDamage():0;}
 private static String durability(ItemStack s){return s.isDamageable()?remaining(s)+"/"+s.getMaxDamage():"N/A";}
 private static String time(long t){t=Math.floorMod(t,24000L);return String.format(Locale.ROOT,"%02d:%02d",(t/1000+6)%24,(t%1000)*60/1000);}
 private static int emptySlots(MinecraftClient c){int n=0;for(int i=0;i<36;i++)if(c.player.getInventory().getStack(i).isEmpty())n++;return n;}
 private static int emptyHotbar(MinecraftClient c){int n=0;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isEmpty())n++;return n;}
 private static int totalItems(MinecraftClient c){int n=0;for(int i=0;i<36;i++)n+=c.player.getInventory().getStack(i).getCount();return n;}
 private static int occupied(MinecraftClient c){int n=0;for(int i=0;i<36;i++)if(!c.player.getInventory().getStack(i).isEmpty())n++;return n;}
 private static int uniqueTypes(MinecraftClient c){Set<String>s=new HashSet<>();for(int i=0;i<36;i++){ItemStack st=c.player.getInventory().getStack(i);if(!st.isEmpty())s.add(st.getItem().toString());}return s.size();}
 private static java.util.List<ItemStack> armorStacks(MinecraftClient c){java.util.List<ItemStack> a=new ArrayList<>();for(int i=0;i<4;i++)a.add(c.player.getInventory().getStack(36+i));return a;}
 private static int armorRemaining(MinecraftClient c){int n=0;for(ItemStack s:armorStacks(c))if(s.isDamageable())n+=s.getMaxDamage()-s.getDamage();return n;}
 private static int hotbarItems(MinecraftClient c){int n=0;for(int i=0;i<9;i++)n+=c.player.getInventory().getStack(i).getCount();return n;}
 private static int fullStacks(MinecraftClient c){int n=0;for(int i=0;i<36;i++){ItemStack s=c.player.getInventory().getStack(i);if(!s.isEmpty()&&s.getCount()==s.getMaxCount())n++;}return n;}
}