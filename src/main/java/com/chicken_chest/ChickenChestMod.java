package com.chicken_chest;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;

import com.chicken_chest.block.ChickenChestBlock;
import com.chicken_chest.block.ChickenChestItemBlock;
import com.chicken_chest.block.ChickenChestTileEntity;
import com.chicken_chest.item.ChickenBoneItem;
import com.chicken_chest.gui.GuiHandler;

@Mod(modid = ChickenChestMod.MODID, name = ChickenChestMod.NAME, version = ChickenChestMod.VERSION)
@EventBusSubscriber
public class ChickenChestMod {

    public static final String MODID = "chicken_chest";
    public static final String NAME = "Chicken Chest";
    public static final String VERSION = "1.0";

    @Mod.Instance
    public static ChickenChestMod instance;

    public static ChickenChestBlock CHICKEN_CHEST_BLOCK;
    public static ChickenBoneItem CHICKEN_BONE_ITEM;
    public static final ChickenChestTab CREATIVE_TAB = new ChickenChestTab();

    @SidedProxy(
        clientSide = "com.chicken_chest.ClientProxy",
        serverSide = "com.chicken_chest.CommonProxy"
    )
    public static CommonProxy proxy;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        CHICKEN_CHEST_BLOCK = new ChickenChestBlock();
        CHICKEN_BONE_ITEM = new ChickenBoneItem();
        GameRegistry.registerTileEntity(
            ChickenChestTileEntity.class,
            new ResourceLocation(MODID, "chicken_chest_te")
        );
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(CHICKEN_CHEST_BLOCK);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(CHICKEN_BONE_ITEM);
        event.getRegistry().register(
            new ChickenChestItemBlock(CHICKEN_CHEST_BLOCK)
        );
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        proxy.registerModels();
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof EntityChicken) {
            if (event.getEntity().world.rand.nextFloat() < 0.05f) {
                event.getDrops().add(
                    new EntityItem(
                        event.getEntity().world,
                        event.getEntity().posX,
                        event.getEntity().posY,
                        event.getEntity().posZ,
                        new ItemStack(CHICKEN_BONE_ITEM)
                    )
                );
            }
        }
    }
}
