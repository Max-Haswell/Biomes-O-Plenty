package biomesoplenty.common.world.features;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenPumpkin;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import net.minecraftforge.event.terraingen.TerrainGen;
import biomesoplenty.api.biome.BOPBiome;
import biomesoplenty.common.world.generation.WorldGeneratorBOP;

/**
 * Pumpkin patches for the "generatePumpkins" biome feature.
 *
 * The flag exists in {@code OverworldBiomeFeatures} (default true, and roughly twenty biomes turn
 * it off), but no generator was ever registered for it, so pumpkins never generated in BOP biomes
 * even though vanilla biomes do. This mirrors vanilla: one attempt per chunk with a 1/32 chance,
 * placed on the surface, so the per-biome switch finally has an effect.
 */
public class WorldGenBOPPumpkin extends WorldGeneratorBOP
{
    private static final int ONE_IN = 32;

    private final WorldGenPumpkin pumpkin = new WorldGenPumpkin();

    @Override
    public boolean generate(World world, Random random, int x, int y, int z)
    {
        return this.pumpkin.generate(world, random, x, y, z);
    }

    @Override
    public void setupGeneration(World world, Random random, BOPBiome biome, String featureName, int x, int z)
    {
        if (!"generatePumpkins".equals(featureName)) return;

        Object enabled = biome.theBiomeDecorator.bopFeatures.getFeature("generatePumpkins");

        if (!(enabled instanceof Boolean) || !((Boolean)enabled).booleanValue()) return;

        if (!TerrainGen.decorate(world, random, x, z, DecorateBiomeEvent.Decorate.EventType.PUMPKIN)) return;

        if (random.nextInt(ONE_IN) != 0) return;

        int randX = x + random.nextInt(16) + 8;
        int randZ = z + random.nextInt(16) + 8;
        int randY = world.getHeightValue(randX, randZ);

        this.pumpkin.generate(world, random, randX, randY, randZ);
    }
}
