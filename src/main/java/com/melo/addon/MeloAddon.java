package com.melo.addon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import java.io.File;
import java.util.ArrayDeque;
import java.util.Deque;

@Mod(modid = MeloAddon.MODID, name = "MeloAddon", version = "1.0.0", clientSideOnly = true)
public class MeloAddon {
 public static final String MODID="meloaddon";
 public static final Minecraft MC=Minecraft.getMinecraft();
 public static final Hud HUD=new Hud();
 public static KeyBinding settingsKey;
 @Mod.EventHandler public void init(FMLInitializationEvent e){
  settingsKey=new KeyBinding("MeloAddon Settings", Keyboard.KEY_K, "MeloAddon"); ClientRegistry.registerKeyBinding(settingsKey);
  File f=new File(MC.mcDataDir,"config/meloaddon.cfg"); HUD.load(f);
  net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(this); net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(HUD);
 }
 @SubscribeEvent public void key(InputEvent.KeyInputEvent e){ if(settingsKey.isPressed() && MC.currentScreen==null) MC.displayGuiScreen(new SettingsScreen()); }
 @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){ if(e.phase==TickEvent.Phase.END){HUD.tick();} }
 @SubscribeEvent public void render(RenderGameOverlayEvent.Post e){ if(e.getType()==RenderGameOverlayEvent.ElementType.ALL) HUD.render(); }
}
