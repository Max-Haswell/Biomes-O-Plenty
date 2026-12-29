package biomesoplenty.api.biome;

import static net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.FLOWERS;
import static net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType.GRASS;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeDecorator;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.event.terraingen.TerrainGen;
import biomesoplenty.common.utils.BOPLogger;
import biomesoplenty.common.utils.RandomForcedPositiveOwned;
import biomesoplenty.common.world.generation.IBOPWorldGenerator;
import biomesoplenty.common.world.generation.WorldGenFieldAssociation;

public class BOPBiomeDecorator<T extends BiomeFeatures> extends BiomeDecorator
{
    public T bopFeatures;
    
    public BOPBiomeDecorator(Class<T> biomeFeaturesClass)
    {
    	super();
    	
		try 
		{
			this.bopFeatures = biomeFeaturesClass.newInstance();
		} 
		catch (Exception e) 
		{
			throw new RuntimeException("Unable to instantiate biome features class " + biomeFeaturesClass.getName(), e);
		} 
    }
    
    @Override
	public void decorateChunk(World world, Random random, BiomeGenBase biome, int chunkX, int chunkZ)
    {
        // Biome instances (and their decorators) are shared by every world in the JVM, while chunk
        // decoration must not be re-entered. Bail out instead of corrupting the shared state, but
        // make sure the decorator never stays "in use" if a feature throws.
        if (this.currentWorld != null)
        {
            BOPLogger.warning("Skipping decoration of chunk " + chunkX + ", " + chunkZ + " for biome " + biome.biomeName + ": decorator is already in use");
            return;
        }

        this.currentWorld = world;
        this.randomGenerator = new RandomForcedPositiveOwned(random);
        this.chunk_X = chunkX;
        this.chunk_Z = chunkZ;

        try
        {
            this.genDecorations(biome);
        }
        finally
        {
            this.currentWorld = null;
            this.randomGenerator = null;
        }
    }
    
    @Override
    protected void genDecorations(BiomeGenBase biome)
    {
    	super.genDecorations(biome);
    	
    	BOPBiome bopBiome = (BOPBiome)biome;
    	
    	for (String featureName : bopFeatures.getFeatureNames())
    	{
            if (featureName.equals("bopFlowersPerChunk"))
            {
                if (!TerrainGen.decorate(currentWorld, randomGenerator, chunk_X, chunk_Z, FLOWERS)) continue;
            }
            else if (featureName.equals("bopGrassPerChunk"))
            {
                if (!TerrainGen.decorate(currentWorld, randomGenerator, chunk_X, chunk_Z, GRASS)) continue;
            }

            WorldGenFieldAssociation.WorldFeature worldFeature = WorldGenFieldAssociation.getAssociatedFeature(featureName);

            if (worldFeature != null)
            {
                IBOPWorldGenerator worldGenerator = worldFeature.getBOPWorldGenerator();

                if (worldGenerator != null)
                {
                    worldGenerator.setupGeneration(currentWorld, randomGenerator, bopBiome, featureName, chunk_X, chunk_Z);
                }
            }
    	}
    }
    
    /**
     * Picks a generator using the weights of the given map.
     *
     * The {@link Random} passed in must be the chunk RNG: using {@code Math.random()} here made
     * world generation non-deterministic, so the same seed could produce different worlds.
     */
    public static <T extends WorldGenerator> T getRandomWeightedWorldGenerator(HashMap<T, ? extends Number> worldGeneratorMap, Random random)
    {
        if (worldGeneratorMap == null || worldGeneratorMap.isEmpty()) return null;

        double completeWeight = 0D;

        for (Number weight : worldGeneratorMap.values())
        {
            completeWeight += weight.doubleValue();
        }

        if (completeWeight <= 0D) return null;

        double selectedWeight = random.nextDouble() * completeWeight;
        double countWeight = 0D;

        for (Map.Entry<T, ? extends Number> entry : worldGeneratorMap.entrySet())
        {
            countWeight += entry.getValue().doubleValue();

            if (countWeight >= selectedWeight) return entry.getKey();
        }

        return null;
    }

    protected int nextInt(int i) 
    {
        if (i <= 1) return 0;
        return this.randomGenerator.nextInt(i);
	}
}
