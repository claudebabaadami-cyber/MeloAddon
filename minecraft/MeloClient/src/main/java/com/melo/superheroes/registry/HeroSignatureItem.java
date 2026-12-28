package com.melo.superheroes.registry;

import com.melo.superheroes.network.AbilityRequest;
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
        if (!world.isRemote && !player.getCooldownTracker().hasCooldown(this)) {
            AbilityRequest.applyHeroAbility(player, heroId);
            player.getCooldownTracker().setCooldown(this, 100);
        }
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
    }
}
