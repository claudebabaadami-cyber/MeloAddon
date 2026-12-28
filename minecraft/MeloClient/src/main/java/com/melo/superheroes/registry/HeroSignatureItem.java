package com.melo.superheroes.registry;

import com.melo.superheroes.network.AbilityRequest;
import com.melo.superheroes.roster.HeroRoster;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

/** Right-clickable signature collectible; activates its owner's safe hero ability. */
public final class HeroSignatureItem extends Item {
    private final int heroId;

    public HeroSignatureItem(int heroId) {
        this.heroId = heroId;
        setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        int slot = player.isSprinting() ? 3 : (player.isSneaking() ? 2 : 1);
        int cooldown = slot == 3 ? 90 : (slot == 2 ? 45 : 30);
        if (!world.isRemote && !player.getCooldownTracker().hasCooldown(this)) {
            AbilityRequest.applyHeroAbility(player, heroId, slot);
            player.getCooldownTracker().setCooldown(this, cooldown);
            player.sendMessage(new TextComponentString("§b" + HeroRoster.getName(heroId)
                + " §7- §f" + (slot == 3 ? "Ultimate" : (slot == 2 ? "Secondary" : "Primary"))));
        }
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
    }
}
