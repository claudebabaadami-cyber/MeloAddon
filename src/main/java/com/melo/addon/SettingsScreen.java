package com.melo.addon;
import net.minecraft.client.gui.GuiScreen;import net.minecraft.client.gui.GuiButton;import java.io.File;import java.io.IOException;
public class SettingsScreen extends GuiScreen {
 int dragX,dragY;boolean dragging=false;
 public void initGui(){buttonList.clear();buttonList.add(new GuiButton(0,width/2-100,height/2-60,200,20,"Arka plan rengi: değiştir"));buttonList.add(new GuiButton(1,width/2-100,height/2-35,200,20,"Yazı rengi: değiştir"));buttonList.add(new GuiButton(2,width/2-100,height/2-10,200,20,"LMB limit: "+MeloAddon.HUD.lmbLimit));buttonList.add(new GuiButton(3,width/2-100,height/2+15,200,20,"RMB limit: "+MeloAddon.HUD.rmbLimit));buttonList.add(new GuiButton(4,width/2-100,height/2+40,200,20,"Kaydet ve kapat"));}
 protected void actionPerformed(GuiButton b)throws IOException{Hud h=MeloAddon.HUD;if(b.id==0)h.bg=h.bg==0x99000000?0x99202060:0x99000000;if(b.id==1)h.text=h.text==0xFFFFFFFF?0xFF55FFFF:0xFFFFFFFF;if(b.id==2)h.lmbLimit=h.lmbLimit==15?10:15;if(b.id==3)h.rmbLimit=h.rmbLimit==15?10:15;if(b.id==4){h.save(new File(mc.mcDataDir,"config/meloaddon.cfg"));mc.displayGuiScreen(null);return;}initGui();}
 public void drawScreen(int mx,int my,float partial){drawDefaultBackground();drawCenteredString(fontRenderer,"MeloAddon Ayarları — HUD'u sürükleyerek taşı",width/2,height/2-95,0xFFFFFF);super.drawScreen(mx,my,partial);}
 protected void mouseClicked(int mx,int my,int button)throws IOException{super.mouseClicked(mx,my,button);if(button==0&&mx>=MeloAddon.HUD.x&&mx<=MeloAddon.HUD.x+112&&my>=MeloAddon.HUD.y&&my<=MeloAddon.HUD.y+50){dragging=true;dragX=mx-MeloAddon.HUD.x;dragY=my-MeloAddon.HUD.y;}}
 protected void mouseClickMove(int mx,int my,int button,long time){if(dragging){MeloAddon.HUD.x=mx-dragX;MeloAddon.HUD.y=my-dragY;}}
 protected void mouseReleased(int mx,int my,int state){dragging=false;super.mouseReleased(mx,my,state);}
 public boolean doesGuiPauseGame(){return false;}
}
