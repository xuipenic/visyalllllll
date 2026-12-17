package ru.xuipenic.minevisuals;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class VisualsScreen extends Screen {
 private static final int GREEN=0xFF55F2A0,WHITE=0xFFF4F7F5,MUTED=0xFFB1BDB7;
 private static final String[] TABS={"HUD","PLAYER","WORLD","ITEMS"};
 private TextFieldWidget search; private String selectedTab="HUD"; private int panelX,panelY,panelWidth,panelHeight,scroll;
 public VisualsScreen(){super(Text.literal("MINE VISUALS 100"));}
 @Override protected void init(){panelWidth=Math.min(1000,width-32);panelHeight=Math.min(650,height-24);panelX=(width-panelWidth)/2;panelY=(height-panelHeight)/2;scroll=0;
  search=new TextFieldWidget(textRenderer,panelX+panelWidth-250,panelY+82,218,26,Text.literal("Search"));search.setPlaceholder(Text.literal("Search modules..."));search.setMaxLength(48);addDrawableChild(search);}
 private List<VisualFeatures.Feature> visible(){String q=search==null?"":search.getText().toLowerCase(Locale.ROOT);return VisualFeatures.all().stream().filter(f->f.category().equals(selectedTab)).filter(f->f.name().toLowerCase(Locale.ROOT).contains(q)||f.id().contains(q)).collect(Collectors.toList());}
 private boolean defaultEnabled(String id){return switch(id){case "fps","clock","coords","health","armor","hunger","level","facing","biome","weather"->true;default->false;};}
 private int activeCount(){int n=0;for(var f:VisualFeatures.all())if(VisualSettings.isEnabled(f.id(),defaultEnabled(f.id())))n++;return n;}
 @Override public void render(DrawContext ctx,int mx,int my,float delta){
  ctx.fill(0,0,width,height,0x78000000);ctx.fill(panelX-3,panelY-3,panelX+panelWidth+3,panelY+panelHeight+3,0xFF101713);ctx.fill(panelX,panelY,panelX+panelWidth,panelY+panelHeight,0xF51A2421);ctx.fill(panelX,panelY,panelX+panelWidth,panelY+5,GREEN);
  ctx.drawTextWithShadow(textRenderer,"MINE VISUALS 100",panelX+28,panelY+22,GREEN);ctx.drawText(textRenderer,"EMERALD CLIENT  /  FABRIC 1.21.1  /  100 LIVE MODULES",panelX+28,panelY+43,MUTED,false);
  for(int i=0;i<TABS.length;i++){int x=panelX+28+i*112;boolean sel=selectedTab.equals(TABS[i]);if(sel){ctx.fill(x-8,panelY+78,x+88,panelY+110,0xFF254C39);ctx.fill(x-8,panelY+107,x+88,panelY+110,GREEN);}ctx.drawTextWithShadow(textRenderer,TABS[i],x+8,panelY+90,sel?GREEN:WHITE);}
  ctx.drawText(textRenderer,"SEARCH",panelX+panelWidth-250,panelY+65,MUTED,false);ctx.fill(panelX+28,panelY+119,panelX+panelWidth-28,panelY+120,0xFF45534B);
  List<VisualFeatures.Feature> list=visible();int cx=panelX+28,cy=panelY+140,cw=(panelWidth-82)/2,ch=48,gap=9;int rows=Math.max(1,(panelHeight-220)/(ch+gap)),max=Math.max(0,(list.size()+1)/2-rows);scroll=Math.max(0,Math.min(scroll,max));
  for(int i=0;i<list.size();i++){int row=i/2;if(row<scroll||row>=scroll+rows)continue;var f=list.get(i);int col=i%2,x=cx+col*(cw+18),y=cy+(row-scroll)*(ch+gap);boolean on=VisualSettings.isEnabled(f.id(),defaultEnabled(f.id()));boolean hover=mx>=x&&mx<=x+cw&&my>=y&&my<=y+ch;
   ctx.fill(x,y,x+cw,y+ch,hover?0xFF33443B:0xFF26312D);ctx.fill(x,y,x+4,y+ch,on?GREEN:0xFF59645E);ctx.drawTextWithShadow(textRenderer,f.name(),x+14,y+18,WHITE);ctx.drawText(textRenderer,f.id(),x+14,y+32,0xFF91A198,false);
   int tx=x+cw-52;ctx.fill(tx,y+14,tx+38,y+34,on?0xFF277A55:0xFF46514B);ctx.fill(tx+(on?21:3),y+17,tx+(on?34:16),y+31,0xFFFFFFFF);
  }
  int fy=panelY+panelHeight-44;ctx.fill(panelX+28,fy,panelX+panelWidth-28,fy+1,0xFF45534B);ctx.drawTextWithShadow(textRenderer,"ACTIVE  "+activeCount()+" / "+VisualFeatures.all().size(),panelX+30,fy+15,GREEN);ctx.drawText(textRenderer,"SCROLL TO VIEW  •  RIGHT SHIFT TO CLOSE",panelX+panelWidth-285,fy+15,MUTED,false);super.render(ctx,mx,my,delta);
 }
 @Override public boolean mouseClicked(double mx,double my,int button){if(button==0){for(int i=0;i<TABS.length;i++){int x=panelX+28+i*112;if(mx>=x-8&&mx<=x+88&&my>=panelY+78&&my<=panelY+110){selectedTab=TABS[i];scroll=0;if(search!=null)search.setText("");return true;}}
  List<VisualFeatures.Feature> list=visible();int cx=panelX+28,cy=panelY+140,cw=(panelWidth-82)/2,ch=48,gap=9,rows=Math.max(1,(panelHeight-220)/(ch+gap));
  for(int i=0;i<list.size();i++){int row=i/2;if(row<scroll||row>=scroll+rows)continue;int col=i%2,x=cx+col*(cw+18),y=cy+(row-scroll)*(ch+gap);if(mx>=x&&mx<=x+cw&&my>=y&&my<=y+ch){var f=list.get(i);VisualSettings.setEnabled(f.id(),!VisualSettings.isEnabled(f.id(),defaultEnabled(f.id())));return true;}}}return super.mouseClicked(mx,my,button);}
 @Override public boolean mouseScrolled(double mx,double my,double h,double v){scroll=Math.max(0,scroll-(int)Math.signum(v));return true;}
 @Override public boolean shouldPause(){return false;}
}