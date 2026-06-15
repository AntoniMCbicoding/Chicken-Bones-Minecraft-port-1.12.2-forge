package com.chicken_chest;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ChickenChestTab extends CreativeTabs {

    public ChickenChestTab() {
        super("chicken_chest");
    }

    @Override
    public ItemStack getTabIconItem() {
        // El icono de la pestaña es el cofre
        return new ItemStack(Item.getItemFromBlock(ChickenChestMod.CHICKEN_CHEST_BLOCK));
    }
}