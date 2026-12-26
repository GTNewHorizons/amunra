package de.katzenpapst.amunra.command;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.WorldServer;

import de.katzenpapst.amunra.AmunRa;
import de.katzenpapst.amunra.entity.spaceship.EntityShuttle;
import micdoodle8.mods.galacticraft.api.entity.IRocketType;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;

public class CommandShuttleTeleport extends CommandBase {

    // Players this command opened the screen for, they have no shuttle to wait in
    private static final Set<EntityPlayerMP> CHOOSING = Collections.newSetFromMap(new WeakHashMap<>());

    public static boolean isChoosing(EntityPlayerMP player) {
        return CHOOSING.contains(player);
    }

    public static void stopChoosing(EntityPlayerMP player) {
        CHOOSING.remove(player);
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 1;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/" + this.getCommandName() + " [<player>]";
    }

    @Override
    public String getCommandName() {
        return "shuttle_tp";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        EntityPlayerMP playerBase = null;

        if (args.length >= 2) {
            throw new WrongUsageException(
                    GCCoreUtil.translateWithFormat("commands.dimensiontp.tooMany", this.getCommandUsage(sender)));
        }
        try {
            if (args.length == 1) {
                playerBase = PlayerUtil.getPlayerBaseServerFromPlayerUsername(args[0], true);
            } else {
                playerBase = PlayerUtil.getPlayerBaseServerFromPlayerUsername(sender.getCommandSenderName(), true);
            }

            if (playerBase == null) {
                throw new Exception("Could not find player with name: " + args[0]);
            }
            final MinecraftServer server = MinecraftServer.getServer();
            final WorldServer worldserver = server.worldServerForDimension(server.worldServers[0].provider.dimensionId);
            final ChunkCoordinates chunkcoordinates = worldserver.getSpawnPoint();
            final GCPlayerStats stats = GCPlayerStats.get(playerBase);
            stats.rocketStacks = new ItemStack[2];
            stats.rocketType = IRocketType.EnumRocketType.DEFAULT.ordinal();
            stats.rocketItem = GCItems.rocketTier1;
            stats.fuelLevel = 1000;
            stats.coordsTeleportedFromX = chunkcoordinates.posX;
            stats.coordsTeleportedFromZ = chunkcoordinates.posZ;

            try {
                EntityShuttle.toCelestialSelection(playerBase, stats, Integer.MAX_VALUE, false);
                CHOOSING.add(playerBase);
                // WorldUtil.toCelestialSelection(playerBase, stats, Integer.MAX_VALUE);
            } catch (final Exception e) {
                AmunRa.LOGGER.error("Failed to open celestial selection", e);
                throw e;
            }
        } catch (final Exception e) {
            throw new CommandException(e.getMessage());
        }
    }

}
