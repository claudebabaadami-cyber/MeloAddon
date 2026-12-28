package com.melo.superheroes.registry;
import com.melo.superheroes.MeloSuperheroes;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
@Mod.EventBusSubscriber(modid = MeloSuperheroes.MODID)
public final class InfinityArtifacts {
 public static final Item[] ITEMS=new Item[7]; private InfinityArtifacts(){}
 @SubscribeEvent public static void register(RegistryEvent.Register<Item> event){if(!MeloSuperheroes.ENABLED)return;for(int i=0;i<ITEMS.length;i++){ITEMS[i]=new InfinityArtifactItem(i).setRegistryName(MeloSuperheroes.MODID,"infinity_"+i).setUnlocalizedName(MeloSuperheroes.MODID+".infinity_"+i).setCreativeTab(CreativeTabs.MISC);event.getRegistry().register(ITEMS[i]);}}
 public static final class InfinityArtifactItem extends Item{
  private final int kind;InfinityArtifactItem(int kind){this.kind=kind;setMaxStackSize(1);}
  @Override public ActionResult<ItemStack> onItemRightClick(World world,EntityPlayer player,EnumHand hand){ItemStack stack=player.getHeldItem(hand);if(!world.isRemote){
   if(kind==0||kind==6)player.addPotionEffect(new PotionEffect(MobEffects.SPEED,300,2));
   if(kind==1||kind==6)player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION,300,0));
   if(kind==2||kind==6)player.addPotionEffect(new PotionEffect(MobEffects.INVISIBILITY,160,0));
   if(kind==3||kind==6)player.addPotionEffect(new PotionEffect(MobEffects.STRENGTH,300,2));
   if(kind==4||kind==6)player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION,300,2));
   if(kind==5||kind==6)player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,300,2));
   if(kind==6)player.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION,300,3));
  }return new ActionResult<ItemStack>(EnumActionResult.SUCCESS,stack);}
 }
}