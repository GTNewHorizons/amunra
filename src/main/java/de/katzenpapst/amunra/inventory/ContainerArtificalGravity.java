package de.katzenpapst.amunra.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;

import micdoodle8.mods.galacticraft.api.item.IItemElectric;
import micdoodle8.mods.galacticraft.core.inventory.SlotSpecific;

public class ContainerArtificalGravity extends ContainerWithPlayerInventory {

    public ContainerArtificalGravity(final InventoryPlayer playerInv, final IInventory tile) {
        super(tile);
        this.addSlotToContainer(new SlotSpecific(tile, 0, 152, 132, IItemElectric.class));
        this.initPlayerInventorySlots(playerInv, 35);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.tileEntity.isUseableByPlayer(player);
    }

}
