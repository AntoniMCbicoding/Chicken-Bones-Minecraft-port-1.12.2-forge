package com.chicken_chest.item;
 
import com.chicken_chest.ChickenChestMod;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
 
public class ChickenBoneItem extends Item {
 
    public ChickenBoneItem() {
        setRegistryName("chicken_chest", "chicken_bone");
        setUnlocalizedName("chicken_bone");
        setMaxStackSize(64);
        setCreativeTab(ChickenChestMod.CREATIVE_TAB);
    }
}        