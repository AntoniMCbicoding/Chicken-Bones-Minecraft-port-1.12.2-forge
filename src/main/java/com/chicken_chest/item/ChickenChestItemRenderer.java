package com.chicken_chest.item;

import com.chicken_chest.block.ChickenChestTileEntity;
import com.chicken_chest.block.ChickenChestRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ChickenChestItemRenderer extends TileEntityItemStackRenderer {

    private final ChickenChestTileEntity fakeTe = new ChickenChestTileEntity();
    private final ChickenChestRenderer renderer = new ChickenChestRenderer();

    @Override
    public void renderByItem(ItemStack stack) {
        renderer.render(fakeTe, 0, 0, 0, 0, -1, 1.0f);
    }
}