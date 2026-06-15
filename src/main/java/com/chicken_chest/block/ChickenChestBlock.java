package com.chicken_chest.block;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.chicken_chest.ChickenChestMod;

public class ChickenChestBlock extends BlockContainer {

    public static final PropertyDirection FACING = BlockHorizontal.FACING;

    // Bounding box que ocupa el bloque completo //
    private static final AxisAlignedBB CHEST_AABB = new AxisAlignedBB(
        0.0625, 0.0, 0.0625,
        0.9375, 0.875, 0.9375
    );

    public ChickenChestBlock() {
    super(Material.WOOD);
    setRegistryName("chicken_chest", "chicken_chest");
    setUnlocalizedName("chicken_chest");
    setHardness(2.5f);
    setCreativeTab(ChickenChestMod.CREATIVE_TAB); 
    setDefaultState(this.blockState.getBaseState()
        .withProperty(FACING, EnumFacing.NORTH));
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new ChickenChestTileEntity();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand, EnumFacing facing,
            float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(ChickenChestMod.instance, 0, world,
                pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing,
            float hitX, float hitY, float hitZ, int meta,
            EntityLivingBase placer, EnumHand hand) {
        return this.getDefaultState().withProperty(FACING,
            placer.getHorizontalFacing().getOpposite());
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        EnumFacing facing = EnumFacing.getHorizontal(meta);
        return this.getDefaultState().withProperty(FACING, facing);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex();
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING);
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    // Corrige la transparencia del bloque debajo//
    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return CHEST_AABB;
    }

    //  Necesario para que Minecraft renderice las caras de bloques adyacentes
    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof ChickenChestTileEntity) {
            ((ChickenChestTileEntity) te).dropInventory(world, pos);
        }
        super.breakBlock(world, pos, state);
    }
}