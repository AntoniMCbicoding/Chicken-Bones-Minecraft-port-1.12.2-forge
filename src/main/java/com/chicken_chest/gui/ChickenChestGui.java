package com.chicken_chest.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import com.chicken_chest.block.ChickenChestTileEntity;

@SideOnly(Side.CLIENT)
public class ChickenChestGui extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "chicken_chest", "textures/chicken_chest_gui.png"
    );

    public ChickenChestGui(InventoryPlayer playerInventory, ChickenChestTileEntity tileEntity) {
        super(new ChickenChestContainer(playerInventory, tileEntity));
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(x, y, 0, 0, this.xSize, this.ySize);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString("Chicken Chest", 8, 6, 4210752);
        this.fontRenderer.drawString("Inventory", 8, this.ySize - 96 + 4, 4210752); // = 74
    }
}