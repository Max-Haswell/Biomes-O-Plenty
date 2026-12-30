package biomesoplenty.common.command;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;
import biomesoplenty.common.eventhandler.world.EndAmethystOreEventHandler;

/**
 * Repair command for worlds whose End was generated before Ender Amethyst ore actually spawned.
 *
 * The ore is meant to be generated while the End chunk is populated, which means it only ever
 * appears in chunks generated after the fix. The 1.7.10 End is a single small island, so a world
 * that has been explored already contains no "new" chunks at all - this command re-runs the very
 * same vein placement for the End chunks around the player.
 */
public class CommandEndAmethyst extends CommandBase
{
    private static final int END_DIMENSION = 1;
    private static final int DEFAULT_RADIUS = 4;
    private static final int MAX_RADIUS = 16;

    @Override
    public String getCommandName()
    {
        return "bopendamethyst";
    }

    @Override
    public String getCommandUsage(ICommandSender sender)
    {
        return "/bopendamethyst [radius] - places Ender Amethyst veins in the End chunks around you (radius in chunks 0-" + MAX_RADIUS + ", default " + DEFAULT_RADIUS + ")";
    }

    @Override
    public List getCommandAliases()
    {
        return Arrays.asList("bopamethyst");
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args)
    {
        World world = sender.getEntityWorld();

        if (world == null || world.provider.dimensionId != END_DIMENSION)
        {
            sender.addChatMessage(new ChatComponentText("[Biomes O' Plenty] This command only works in the End."));
            return;
        }

        int radius = args.length > 0 ? parseIntBounded(sender, args[0], 0, MAX_RADIUS) : DEFAULT_RADIUS;

        int centerX = sender.getPlayerCoordinates().posX >> 4;
        int centerZ = sender.getPlayerCoordinates().posZ >> 4;

        // Same deterministic seed per chunk as a fresh world generation would use, so running the
        // command twice does not pile up veins in the same columns.
        long worldSeed = world.getWorldInfo().getSeed();

        int chunks = 0;
        int veins = 0;

        for (int dx = -radius; dx <= radius; ++dx)
        {
            for (int dz = -radius; dz <= radius; ++dz)
            {
                int chunkX = centerX + dx;
                int chunkZ = centerZ + dz;

                // Load (or generate) the chunk before touching it: writing into a chunk that is not
                // loaded would be a world-generation re-entrancy bug.
                world.getChunkFromChunkCoords(chunkX, chunkZ);

                Random random = new Random(worldSeed ^ ((long)chunkX * 341873128712L + (long)chunkZ * 132897987541L));

                veins += EndAmethystOreEventHandler.generate(world, random, chunkX, chunkZ);
                ++chunks;
            }
        }

        sender.addChatMessage(new ChatComponentText("[Biomes O' Plenty] Placed " + veins + " Ender Amethyst veins in " + chunks + " End chunks around you."));
    }
}
