package com.chicken_chest.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

public class ChickenChestTileEntity extends TileEntity implements ITickable {

    public static final int SIZE = 30;

    // Inventario actual (lo que ve el jugador mientras esta abierto)
    private ItemStack[] inventory = new ItemStack[SIZE];

    // Snapshot: la cantidad original guardada al cerrar
    private ItemStack[] snapshot = new ItemStack[SIZE];

    // Animacion de la tapa
    public float lidAngle;
    public float prevLidAngle;
    public int numPlayersUsing;

    public ChickenChestTileEntity() {
        for (int i = 0; i < SIZE; i++) {
            inventory[i] = ItemStack.EMPTY;
            snapshot[i] = ItemStack.EMPTY;
        }
    }

    // Llamado al cerrar: restaura slots que no fueron vaciados completamente
    public void restoreSnapshot() {
        for (int i = 0; i < SIZE; i++) {
            if (!snapshot[i].isEmpty()) {
                if (inventory[i].isEmpty()) {
                    // Slot vaciado completamente -> borrar snapshot tambien
                    snapshot[i] = ItemStack.EMPTY;
                } else {
                    // Slot tiene algo -> restaurar a la cantidad original del snapshot
                    inventory[i] = snapshot[i].copy();
                }
            } else {
                // No habia nada en snapshot -> si pusieron algo, guardarlo como nuevo snapshot
                if (!inventory[i].isEmpty()) {
                    snapshot[i] = inventory[i].copy();
                }
            }
        }
        markDirty();
    }

    // Llamado al abrir: actualizar snapshot con el estado actual
    public void updateSnapshot() {
        for (int i = 0; i < SIZE; i++) {
            snapshot[i] = inventory[i].isEmpty() ? ItemStack.EMPTY : inventory[i].copy();
        }
    }

    @Override
public void update() {
    prevLidAngle = lidAngle;
    float prev = lidAngle;

    if (numPlayersUsing > 0 && lidAngle == 0.0f) {
        playSound(true);
    }

    if (numPlayersUsing > 0) {
        lidAngle += 0.1f;
    } else {
        lidAngle -= 0.1f;
    }

    if (lidAngle > 1.0f) lidAngle = 1.0f;
    if (lidAngle < 0.0f) {
        lidAngle = 0.0f;
        if (prev > 0.0f) playSound(false);
    }

    // Partículas de almas — solo cliente, cada 4 ticks
    if (world != null && world.isRemote) {
        if (world.getTotalWorldTime() % 4 == 0) {
            java.util.Random rand = world.rand;
            for (int i = 0; i < 2; i++) {
                double px = pos.getX() + 0.2 + rand.nextDouble() * 0.6;
                double py = pos.getY() + 0.9 + rand.nextDouble() * 0.2;
                double pz = pos.getZ() + 0.2 + rand.nextDouble() * 0.6;
                double vx = (rand.nextDouble() - 0.5) * 0.05;
                double vy = rand.nextDouble() * 0.04 + 0.02;
                double vz = (rand.nextDouble() - 0.5) * 0.05;
                world.spawnParticle(
                    net.minecraft.util.EnumParticleTypes.ENCHANTMENT_TABLE,
                    px, py, pz,
                    vx, vy, vz
                );
            }
        }
    }
}

    private void playSound(boolean open) {
        if (world != null && !world.isRemote) {
            world.playSound(null, pos,
                new SoundEvent(new ResourceLocation("chicken_chest", open ? "cchest.open" : "cchest.close")),
                SoundCategory.BLOCKS, 0.5f, 1.0f
            );
        }
    }

    public void openInventory(EntityPlayer player) {
        if (!player.isSpectator()) {
            numPlayersUsing++;
            world.addBlockEvent(pos, this.getBlockType(), 1, numPlayersUsing);
            // Al abrir actualizar snapshot
            updateSnapshot();
        }
    }

    public void closeInventory(EntityPlayer player) {
        if (!player.isSpectator()) {
            numPlayersUsing--;
            world.addBlockEvent(pos, this.getBlockType(), 1, numPlayersUsing);
            // Al cerrar restaurar snapshot
            restoreSnapshot();
        }
    }

    @Override
    public boolean receiveClientEvent(int id, int type) {
        if (id == 1) {
            numPlayersUsing = type;
            return true;
        }
        return super.receiveClientEvent(id, type);
    }

    public int getSizeInventory() { return SIZE; }

    public ItemStack getStackInSlot(int slot) {
        if (slot < 0 || slot >= SIZE) return ItemStack.EMPTY;
        return inventory[slot];
    }

    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (slot < 0 || slot >= SIZE) return;
        inventory[slot] = stack == null ? ItemStack.EMPTY : stack;
        markDirty();
    }

    public ItemStack decrStackSize(int slot, int amount) {
        if (slot < 0 || slot >= SIZE) return ItemStack.EMPTY;
        ItemStack stack = inventory[slot];
        if (stack.isEmpty()) return ItemStack.EMPTY;
        if (stack.getCount() <= amount) {
            inventory[slot] = ItemStack.EMPTY;
            markDirty();
            return stack;
        }
        ItemStack split = stack.splitStack(amount);
        markDirty();
        return split;
    }

    public boolean isUsableByPlayer(EntityPlayer player) {
        if (this.world == null) return false;
        return this.world.getTileEntity(this.pos) == this &&
            player.getDistanceSq(
                this.pos.getX() + 0.5,
                this.pos.getY() + 0.5,
                this.pos.getZ() + 0.5) <= 64.0;
    }

    public void dropInventory(World world, BlockPos pos) {
        for (ItemStack stack : snapshot) {
            if (!stack.isEmpty()) {
                net.minecraft.entity.item.EntityItem entityItem =
                    new net.minecraft.entity.item.EntityItem(
                        world, pos.getX() + 0.5,
                        pos.getY() + 0.5, pos.getZ() + 0.5, stack);
                world.spawnEntity(entityItem);
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);

        // Leer inventario
        NBTTagList list = compound.getTagList("Items", Constants.NBT.TAG_COMPOUND);
        inventory = new ItemStack[SIZE];
        for (int i = 0; i < SIZE; i++) inventory[i] = ItemStack.EMPTY;
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound slot = list.getCompoundTagAt(i);
            int index = slot.getByte("Slot") & 255;
            if (index < SIZE) inventory[index] = new ItemStack(slot);
        }

        // Leer snapshot
        NBTTagList snapList = compound.getTagList("Snapshot", Constants.NBT.TAG_COMPOUND);
        snapshot = new ItemStack[SIZE];
        for (int i = 0; i < SIZE; i++) snapshot[i] = ItemStack.EMPTY;
        for (int i = 0; i < snapList.tagCount(); i++) {
            NBTTagCompound slot = snapList.getCompoundTagAt(i);
            int index = slot.getByte("Slot") & 255;
            if (index < SIZE) snapshot[index] = new ItemStack(slot);
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);

        // Guardar inventario
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < SIZE; i++) {
            if (!inventory[i].isEmpty()) {
                NBTTagCompound slot = new NBTTagCompound();
                slot.setByte("Slot", (byte) i);
                inventory[i].writeToNBT(slot);
                list.appendTag(slot);
            }
        }
        compound.setTag("Items", list);

        // Guardar snapshot
        NBTTagList snapList = new NBTTagList();
        for (int i = 0; i < SIZE; i++) {
            if (!snapshot[i].isEmpty()) {
                NBTTagCompound slot = new NBTTagCompound();
                slot.setByte("Slot", (byte) i);
                snapshot[i].writeToNBT(slot);
                snapList.appendTag(slot);
            }
        }
        compound.setTag("Snapshot", snapList);

        return compound;
        
    }
}