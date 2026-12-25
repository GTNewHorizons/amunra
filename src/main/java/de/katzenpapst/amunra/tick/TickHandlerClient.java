package de.katzenpapst.amunra.tick;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraftforge.event.world.WorldEvent;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import de.katzenpapst.amunra.mothership.MothershipWorldProvider;
import de.katzenpapst.amunra.mothership.SkyProviderMothership;
import de.katzenpapst.amunra.world.AmunraWorldProvider;
import de.katzenpapst.amunra.world.SkyProviderDynamic;
import de.katzenpapst.amunra.world.asteroidWorld.AmunRaAsteroidWorldProvider;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.client.CloudRenderer;
import micdoodle8.mods.galacticraft.core.client.SkyProviderOrbit;
import micdoodle8.mods.galacticraft.planets.asteroids.client.SkyProviderAsteroids;

public class TickHandlerClient {

    public static int playerGravityState = 0;

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onClientTick(final ClientTickEvent event) {
        final Minecraft minecraft = FMLClientHandler.instance().getClient();

        final WorldClient world = minecraft.theWorld;

        if (world != null) {
            if (world.provider instanceof AmunraWorldProvider) {
                if (world.provider.getSkyRenderer() == null) {
                    world.provider.setSkyRenderer(new SkyProviderDynamic((IGalacticraftWorldProvider) world.provider));
                }
                // ((AmunraWorldProvider)world.provider).hasBreathableAtmosphere()
                if (!((AmunraWorldProvider) world.provider).hasClouds() && world.provider.getCloudRenderer() == null) {
                    world.provider.setCloudRenderer(new CloudRenderer()); // dummy cloud renderer
                }
            } else if (world.provider instanceof MothershipWorldProvider) {
                if (world.provider.getSkyRenderer() == null
                        || world.provider.getSkyRenderer() instanceof SkyProviderOrbit) {
                    world.provider
                            .setSkyRenderer(new SkyProviderMothership((IGalacticraftWorldProvider) world.provider));
                    world.provider.setCloudRenderer(new CloudRenderer());
                }
                // ((AmunraWorldProvider)world.provider).hasBreathableAtmosphere()
                /*
                 * if(!((AmunraWorldProvider) world.provider).hasClouds()) { if (world.provider.getCloudRenderer() ==
                 * null) { world.provider.setCloudRenderer(new CloudRenderer()); // dummy cloud renderer } }
                 */
            } else if (world.provider instanceof AmunRaAsteroidWorldProvider && (world.provider.getSkyRenderer() == null
                    || world.provider.getSkyRenderer() instanceof SkyProviderAsteroids)) {
                        world.provider
                                .setSkyRenderer(new SkyProviderDynamic((IGalacticraftWorldProvider) world.provider));
                    }

            if (world.isRemote && TickHandlerServer.mothershipData != null) {
                TickHandlerServer.mothershipData.tickAllMothershipsClient();
            }
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onWorldUnload(final WorldEvent.Unload event) {
        if (event.world.isRemote && event.world.provider.getSkyRenderer() instanceof SkyProviderDynamic skyProvider) {
            skyProvider.deleteDisplayLists();
            event.world.provider.setSkyRenderer(null);
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onPlayerTick(final PlayerTickEvent event) {
        if (playerGravityState > 0 && event.phase == Phase.END) {
            playerGravityState--;
        }
        /*
         * if(event.phase == Phase.START) { playerWasOnGround = event.player.onGround; }
         */
    }
}
