package biomesoplenty.common.eventhandler.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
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
    public void onDecorate(DecorateBiomeEvent.Post event)
    {
        World world = event.world;

        if (world == null || world.isRemote) return;
        if (world.provider.dimensionId != END_DIMENSION) return;

        // Same switches as the overworld ores: "OreGeneration" plus the per-ore flag. Without this
        // the End ore ignored the config and kept generating after ore generation was turned off.
        if (!BiomeUtils.oreWithMetaEnabled(0)) return;

        Block ore = BOPCBlocks.gemOre;

        if (ore == null) return;

        Random random = event.rand;

        // Decoration of the chunk is finished here, so the end stone of the chunk is already in
        // place and can be replaced. The event is only posted for chunks that are being generated,
        // which gives the ore the same "new chunks only" behaviour as every other feature.
        for (int i = 0; i < VEINS_PER_CHUNK; ++i)
        {
            int x = event.chunkX + random.nextInt(16);
            int z = event.chunkZ + random.nextInt(16);

            int surface = findEndStone(world, x, z);

            // Void column: nothing to replace.
            if (surface < 0) continue;

            int y = surface - 1 - random.nextInt(VEIN_DEPTH);

            new WorldGenMinable(ore, VEIN_SIZE, Blocks.end_stone).generate(world, random, x, Math.max(y, SCAN_BOTTOM), z);
        }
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
