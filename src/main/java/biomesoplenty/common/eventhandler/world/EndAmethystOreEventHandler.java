package biomesoplenty.common.eventhandler.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import biomesoplenty.api.content.BOPCBlocks;
import biomesoplenty.api.utils.BiomeUtils;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Generates Ender Amethyst ore in the End.
 *
 * The ore block exists in 1.7.10 (BOPCBlocks.gemOre, metadata 0) but this version of the mod never
 * generated it anywhere, so Ender Amethyst - and with it the amethyst tools, the amethyst armour
 * and the biome finder - could not be obtained in survival. Later versions of Biomes O' Plenty
 * place the ore in the End, so the port does the same: veins of amethyst ore replace end stone.
 *
 * <p><b>Why PopulateChunkEvent and not DecorateBiomeEvent:</b> vanilla's {@code ChunkProviderEnd}
 * never posts {@code DecorateBiomeEvent.Pre/Post} - it only posts {@code PopulateChunkEvent.Pre/Post}
 * (see net.minecraft.world.gen.ChunkProviderEnd#populate in the Forge 1.7.10 patch). The first
 * version of this handler listened for the decoration event, so it never received a single event in
 * the End and the ore never generated at all, even with the config option enabled.
 * {@code PopulateChunkEvent} is posted on {@code MinecraftForge.EVENT_BUS} after the end island of
 * the chunk has been decorated, which is exactly the moment where the end stone can be replaced.
 */
public class EndAmethystOreEventHandler
{
    /** Dimension id of the End. */
    private static final int END_DIMENSION = 1;

    private static final int VEINS_PER_CHUNK = 4;
    private static final int VEIN_SIZE = 6;

    /**
     * The 1.7.10 end island is a thin slab: the main island of the dragon sits between roughly
     * y 40 and y 70, and the rim is only a few blocks thick. A fixed height range missed the
     * island most of the time, so every vein is placed relative to the end stone of its column.
     */
    private static final int SCAN_TOP = 80;
    private static final int SCAN_BOTTOM = 24;
    private static final int VEIN_DEPTH = 8;

    @SubscribeEvent
    public void onPopulateChunk(PopulateChunkEvent.Post event)
    {
        World world = event.world;

        if (world == null || world.isRemote) return;
        if (world.provider.dimensionId != END_DIMENSION) return;

        // Same switches as the overworld ores: "OreGeneration" plus the per-ore flag. Without this
        // the End ore ignored the config and kept generating after ore generation was turned off.
        if (!BiomeUtils.oreWithMetaEnabled(0)) return;

        // The chunk has just been populated, so the end stone of the chunk is already in place and
        // can be replaced. This event is only posted for chunks that are being generated, which
        // gives the ore the same "new chunks only" behaviour as every other feature.
        generate(world, event.rand, event.chunkX, event.chunkZ);
    }

    /**
     * Places the amethyst veins of one End chunk and returns how many veins were placed.
     *
     * Public so that {@code /bopendamethyst} can repair worlds whose End was generated before the
     * ore actually spawned (the event above only ever runs for newly generated chunks).
     */
    public static int generate(World world, Random random, int chunkX, int chunkZ)
    {
        Block ore = BOPCBlocks.gemOre;

        if (ore == null) return 0;

        int placed = 0;

        for (int i = 0; i < VEINS_PER_CHUNK; ++i)
        {
            int x = chunkX * 16 + random.nextInt(16);
            int z = chunkZ * 16 + random.nextInt(16);

            int surface = findEndStone(world, x, z);

            // Void column: nothing to replace.
            if (surface < 0) continue;

            int y = surface - 1 - random.nextInt(VEIN_DEPTH);

            new WorldGenMinable(ore, VEIN_SIZE, Blocks.end_stone).generate(world, random, x, Math.max(y, SCAN_BOTTOM), z);
            ++placed;
        }

        return placed;
    }

    /** Returns the y of the highest end stone block of the column, or -1 if the column is empty. */
    private static int findEndStone(World world, int x, int z)
    {
        for (int y = SCAN_TOP; y >= SCAN_BOTTOM; --y)
        {
            if (world.getBlock(x, y, z) == Blocks.end_stone) return y;
        }

        return -1;
    }
}
