package com.chicken_chest.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ChickenChestRenderer extends TileEntitySpecialRenderer<ChickenChestTileEntity> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "chicken_chest", "textures/entity/ichest.png"
    );

    private final ModelChest model = new ModelChest();

    @Override
    public void render(ChickenChestTileEntity te, double x, double y, double z,
                       float partialTicks, int destroyStage, float alpha) {

        GlStateManager.enableDepth();
        GlStateManager.depthFunc(515);
        GlStateManager.depthMask(true);

        EnumFacing facing = EnumFacing.NORTH;
        if (te != null && te.hasWorld()) {
            IBlockState state = te.getWorld().getBlockState(te.getPos());
            if (state.getBlock() instanceof ChickenChestBlock) {
                facing = state.getValue(ChickenChestBlock.FACING);
            }
        }

        float rotation = 0.0f;
        switch (facing) {
            case NORTH: rotation = 180.0f; break;
            case SOUTH: rotation = 0.0f;   break;
            case EAST:  rotation = 90.0f;  break;
            case WEST:  rotation = 270.0f; break;
            default:    rotation = 0.0f;   break;
        }

        float lidAngle = 0.0f;
        if (te != null) {
            lidAngle = te.prevLidAngle + (te.lidAngle - te.prevLidAngle) * partialTicks;
            lidAngle = 1.0f - lidAngle;
            lidAngle = 1.0f - lidAngle * lidAngle * lidAngle;
        }

        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);

        GlStateManager.translate((float) x + 0.5f, (float) y, (float) z + 0.5f);
        GlStateManager.scale(1.0f, -1.0f, -1.0f);
        GlStateManager.translate(0.0f, -1.0f, 0.0f);
        GlStateManager.rotate(rotation, 0.0f, 1.0f, 0.0f);
        GlStateManager.translate(-0.5f, 0.0f, -0.5f);

        if (destroyStage >= 0) {
            this.bindTexture(DESTROY_STAGES[destroyStage]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scale(4.0f, 4.0f, 1.0f);
            GlStateManager.translate(0.0625f, 0.0625f, 0.0625f);
            GlStateManager.matrixMode(5888);
        } else {
            this.bindTexture(TEXTURE);
        }

        // Lighting correcto para que no se vea opaco
        GlStateManager.enableLighting();
        RenderHelper.enableStandardItemLighting();

        model.chestLid.rotateAngleX = -(lidAngle * (float) Math.PI / 2.0f);
        model.chestBelow.rotateAngleX = 0.0f;
        model.chestKnob.rotateAngleX = model.chestLid.rotateAngleX;
        model.chestLid.render(0.0625f);
        model.chestBelow.render(0.0625f);
        model.chestKnob.render(0.0625f);

        RenderHelper.disableStandardItemLighting();

        if (destroyStage >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }
}