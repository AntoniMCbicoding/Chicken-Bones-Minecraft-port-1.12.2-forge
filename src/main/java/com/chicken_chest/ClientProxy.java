package com.chicken_chest;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import com.chicken_chest.block.ChickenChestRenderer;
import com.chicken_chest.block.ChickenChestTileEntity;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {

    @Override
    public void registerModels() {
        // Item en inventario usa modelo JSON con PNGs
        ModelLoader.setCustomModelResourceLocation(
            Item.getItemFromBlock(ChickenChestMod.CHICKEN_CHEST_BLOCK),
            0,
            new ModelResourceLocation("chicken_chest:chicken_chest", "inventory")
        );

        ModelLoader.setCustomModelResourceLocation(
            ChickenChestMod.CHICKEN_BONE_ITEM,
            0,
            new ModelResourceLocation("chicken_chest:chicken_bone", "inventory")
        );
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        // Bloque en el mundo usa TESR con ichest.png
        ClientRegistry.bindTileEntitySpecialRenderer(
            ChickenChestTileEntity.class,
            new ChickenChestRenderer()
        );
    }
}