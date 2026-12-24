package de.katzenpapst.amunra.client.gui;

import java.util.List;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import de.katzenpapst.amunra.AmunRa;
import de.katzenpapst.amunra.client.gui.tabs.AbstractTab;
import de.katzenpapst.amunra.client.gui.tabs.TabMothershipCustom;
import de.katzenpapst.amunra.client.gui.tabs.TabMothershipLanding;
import de.katzenpapst.amunra.inventory.ContainerMothershipSettings;
import de.katzenpapst.amunra.tile.TileEntityMothershipSettings;

public class GuiMothershipSettings extends GuiContainerTabbed {

    public interface IMothershipSettingsTab {

        void mothershipResponsePacketRecieved();

        void mothershipOperationFailed(String message);
    }

    private static final ResourceLocation GUI_TEXTURE = new ResourceLocation(
            AmunRa.ASSETPREFIX,
            "textures/gui/ms_settings.png");

    private final TileEntityMothershipSettings tile;

    protected List<ResourceLocation> mothershipTextures;

    public GuiMothershipSettings(final InventoryPlayer par1InventoryPlayer, final TileEntityMothershipSettings tile) {
        super(new ContainerMothershipSettings(par1InventoryPlayer, tile));
        this.ySize = 201;
        this.xSize = 176;
        this.tile = tile;
        this.mothershipTextures = AmunRa.instance.getPossibleMothershipTextures();
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glPushMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.renderEngine.bindTexture(GUI_TEXTURE);
        final int xOffset = (this.width - this.xSize) / 2;
        final int yOffset = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(xOffset, yOffset, 0, 0, this.xSize, this.ySize);

        GL11.glPopMatrix();
    }

    public void mothershipOperationFailed(final String message) {
        final AbstractTab curTab = this.getActiveTab();
        if (curTab instanceof IMothershipSettingsTab) {
            ((IMothershipSettingsTab) curTab).mothershipOperationFailed(message);
        }
    }

    public void mothershipResponsePacketRecieved() {
        final AbstractTab curTab = this.getActiveTab();
        if (curTab instanceof IMothershipSettingsTab) {
            ((IMothershipSettingsTab) curTab).mothershipResponsePacketRecieved();
        }
    }

    @Override
    public void initGui() {
        super.initGui();

        this.addTab(new TabMothershipCustom(this.tile, this, this.mc, this.width, this.height, this.xSize, this.ySize));
        this.addTab(
                new TabMothershipLanding(this.tile, this, this.mc, this.width, this.height, this.xSize, this.ySize));

    }

}
