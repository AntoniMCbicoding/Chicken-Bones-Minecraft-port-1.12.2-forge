package com.chicken_chest.block;

import com.chicken_chest.item.ChickenChestItemRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.lang.reflect.Field;

public class ChickenChestItemBlock extends ItemBlock {

    public ChickenChestItemBlock(ChickenChestBlock block) {
        super(block);
        setRegistryName(block.getRegistryName());
        setCustomRenderer();
    }

    @SideOnly(Side.CLIENT)
    private void setCustomRenderer() {
        try {
            // El campo en Item que guarda el TESR
            Field field = Item.class.getDeclaredField("tileEntityItemStackRenderer");
            field.setAccessible(true);
            field.set(this, new ChickenChestItemRenderer());
        } catch (Exception e) {
            // Si falla con el nombre desofuscado, intenta con el nombre SRG
            try {
                Field field = Item.class.getDeclaredField("field_185070_bk");
                field.setAccessible(true);
                field.set(this, new ChickenChestItemRenderer());
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
    }
}