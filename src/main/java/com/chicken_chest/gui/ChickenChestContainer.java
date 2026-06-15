package com.chicken_chest.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.chicken_chest.block.ChickenChestTileEntity;

public class ChickenChestContainer extends Container {

    private final ChickenChestTileEntity tileEntity;

    public ChickenChestContainer(InventoryPlayer playerInventory, ChickenChestTileEntity tileEntity) {
        this.tileEntity = tileEntity;

        tileEntity.openInventory(playerInventory.player);

        IInventory chestInv = new IInventory() {
            @Override public int getSizeInventory() { return tileEntity.getSizeInventory(); }
            @Override public boolean isEmpty() { return false; }
            @Override public ItemStack getStackInSlot(int index) { return tileEntity.getStackInSlot(index); }
            @Override public ItemStack decrStackSize(int index, int count) { return tileEntity.decrStackSize(index, count); }
            @Override public ItemStack removeStackFromSlot(int index) {
                ItemStack stack = tileEntity.getStackInSlot(index);
                tileEntity.setInventorySlotContents(index, ItemStack.EMPTY);
                return stack;
            }
            @Override public void setInventorySlotContents(int index, ItemStack stack) { tileEntity.setInventorySlotContents(index, stack); }
            @Override public int getInventoryStackLimit() { return 64; }
            @Override public void markDirty() { tileEntity.markDirty(); }
            @Override public boolean isUsableByPlayer(EntityPlayer player) { return tileEntity.isUsableByPlayer(player); }
            @Override public void openInventory(EntityPlayer player) {}
            @Override public void closeInventory(EntityPlayer player) {}
            @Override public boolean isItemValidForSlot(int index, ItemStack stack) { return true; }
            @Override public int getField(int id) { return 0; }
            @Override public void setField(int id, int value) {}
            @Override public int getFieldCount() { return 0; }
            @Override public void clear() {}
            @Override public String getName() { return "chicken_chest"; }
            @Override public boolean hasCustomName() { return false; }
            @Override public net.minecraft.util.text.ITextComponent getDisplayName() {
                return new net.minecraft.util.text.TextComponentString("Chicken Chest");
            }
        };

        // = Slots del cofre: 3 filas x 10 columnas = 30 slots
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 10; col++) {
                this.addSlotToContainer(new Slot(chestInv,
                    row * 10 + col,
                    8 + col * 18,  // 
                    18 + row * 18  // 
                ));
            }
        }

        // = Inventario jugador 3x9
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(playerInventory,
                    col + row * 9 + 9,
                    8 + col * 18,  // 
                    84 + row * 18
                ));
            }
        }

        // = Hotbar 1x9
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(playerInventory,
                col,
                8 + col * 18,  // = x=8
                142
            ));
        }
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        tileEntity.closeInventory(player);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tileEntity.isUsableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);

        if (slot != null && slot.getHasStack()) {
            ItemStack slotStack = slot.getStack();
            itemstack = slotStack.copy();

            if (index < 30) {
                if (!this.mergeItemStack(slotStack, 30, this.inventorySlots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.mergeItemStack(slotStack, 0, 30, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (slotStack.isEmpty()) {
                slot.putStack(ItemStack.EMPTY);
            } else {
                slot.onSlotChanged();
            }
        }

        return itemstack;
    }
}