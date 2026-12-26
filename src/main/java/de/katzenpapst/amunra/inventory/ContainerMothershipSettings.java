package de.katzenpapst.amunra.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;

import de.katzenpapst.amunra.mothership.Mothership;
import de.katzenpapst.amunra.tick.TickHandlerServer;
import de.katzenpapst.amunra.tile.TileEntityMothershipSettings;

public class ContainerMothershipSettings extends ContainerWithPlayerInventory {

    public ContainerMothershipSettings(final InventoryPlayer par1InventoryPlayer,
            final TileEntityMothershipSettings tile) {
        super(tile);

        this.initPlayerInventorySlots(par1InventoryPlayer);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return ((TileEntityMothershipSettings) this.tileEntity).isUseableByPlayer(player);
    }

    /**
     * The ship these settings belong to, or null if the player can't change them
     */
    public Mothership getEditableShip(final EntityPlayer player) {
        if (!this.canInteractWith(player)) {
            return null;
        }
        // Not the tile's own getMothership, in singleplayer that can be an outdated copy
        final int dimension = ((TileEntityMothershipSettings) this.tileEntity).getWorldObj().provider.dimensionId;
        final Mothership ship = TickHandlerServer.mothershipData.getByDimensionId(dimension);
        return ship != null && ship.isPlayerPermitted(player) ? ship : null;
    }

}
