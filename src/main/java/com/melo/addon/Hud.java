package com.melo.addon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import java.io.*;
import java.util.*;

public class Hud {
 final Minecraft mc=Minecraft.getMinecraft();
 public int x=8,y=8, bg=0x99000000,text=0xFFFFFFFF,active=0xFF39D353,opacity=60,lmbLimit=15,rmbLimit=15;
 public boolean showW=true,showA=true,showS=true,showD=true,showTotal=true;
 public int[] codes={Keyboard.KEY_W,Keyboard.KEY_A,Keyboard.KEY_S,Keyboard.KEY_D};
 public final Deque<Long>[] keyHits=new Deque[]{new ArrayDeque<Long>(),new ArrayDeque<Long>() ,new ArrayDeque<Long>(),new ArrayDeque<Long>()};
 public final Deque<Long> left=new ArrayDeque<Long>(),right=new ArrayDeque<Long>();
 public long totalL=0,totalR=0; public int maxL=0,maxR=0; public double avgL=0,avgR=0; long start=System.currentTimeMillis();
 public void tick(){long now=System.currentTimeMillis(); for(int i=0;i<4;i++) if(Keyboard.isKeyDown(codes[i])){Deque<Long>d=keyHits[i]; if(d.isEmpty()||now-d.peekLast()>120)d.add(now);} trim(left,now);trim(right,now); for(Deque<Long>d:keyHits)trim(d,now); }
 public void click(boolean l){long n=System.currentTimeMillis();Deque<Long>d=l?left:right;d.add(n);trim(d,n);if(l)totalL++;else totalR++;maxL=Math.max(maxL,d.size());maxR=Math.max(maxR,d.size());long elapsed=Math.max(1,n-start);avgL=totalL*1000.0/elapsed;avgR=totalR*1000.0/elapsed;}
 static void trim(Deque<Long>d,long n){while(!d.isEmpty()&&n-d.peekFirst()>1000)d.removeFirst();}
 @SubscribeEvent public void mouse(net.minecraftforge.client.event.MouseEvent e){if(e.getButton()==0&&e.isButtonstate())click(true);if(e.getButton()==1&&e.isButtonstate())click(false);}
 public void render(){if(mc.player==null)return;FontRenderer f=mc.fontRenderer;int xx=x,yy=y;String[] names={"W","A","S","D"};boolean[] visible={showW,showA,showS,showD};for(int i=0;i<4;i++){if(!visible[i])continue;int color=Keyboard.isKeyDown(codes[i])?active:bg;Gui.drawRect(xx,yy,xx+24,yy+24,color);f.drawString(names[i]+" "+keyHits[i].size(),xx+3,yy+8,text);xx+=26;}int cy=yy+27;Gui.drawRect(x,cy,x+55,cy+22,left.size()>lmbLimit?0xFFFF3333:bg);f.drawString("LMB "+left.size(),x+3,cy+7,text);Gui.drawRect(x+57,cy,x+112,cy+22,right.size()>rmbLimit?0xFFFF3333:bg);f.drawString("RMB "+right.size(),x+60,cy+7,text);if(showTotal)f.drawString("Total "+(left.size()+right.size()),x,cy+24,text);}
 public void load(File f){try{if(!f.exists())return;Properties p=new Properties();p.load(new FileInputStream(f));x=Integer.parseInt(p.getProperty("x","8"));y=Integer.parseInt(p.getProperty("y","8"));bg=(int)Long.parseLong(p.getProperty("bg","99000000"),16);text=(int)Long.parseLong(p.getProperty("text","FFFFFFFF"),16);opacity=Integer.parseInt(p.getProperty("opacity","60"));lmbLimit=Integer.parseInt(p.getProperty("lmbLimit","15"));rmbLimit=Integer.parseInt(p.getProperty("rmbLimit","15"));}catch(Exception ignored){}}
 public void save(File f){try{f.getParentFile().mkdirs();Properties p=new Properties();p.setProperty("x",""+x);p.setProperty("y",""+y);p.setProperty("bg",String.format("%08X",bg));p.setProperty("text",String.format("%08X",text));p.setProperty("opacity",""+opacity);p.setProperty("lmbLimit",""+lmbLimit);p.setProperty("rmbLimit",""+rmbLimit);p.store(new FileOutputStream(f),"MeloAddon config");}catch(Exception ignored){}}
}
