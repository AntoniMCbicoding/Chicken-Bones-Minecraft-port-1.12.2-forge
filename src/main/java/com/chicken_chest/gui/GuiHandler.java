package com.chicken_chest.gui;
 
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

 
import com.chicken_chest.block.ChickenChestTileEntity;
 
public class GuiHandler implements IGuiHandler {
 
    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (te instanceof ChickenChestTileEntity) {
            return new ChickenChestContainer(player.inventory, (ChickenChestTileEntity) te);
        }
        return null;
    }
 
    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (te instanceof ChickenChestTileEntity) {
            return new ChickenChestGui(player.inventory, (ChickenChestTileEntity) te);
        }
        return null;
    }
}
