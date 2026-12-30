package biomesoplenty.common.world;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeManager.BiomeEntry;
import biomesoplenty.api.biome.BOPInheritedBiome;
import biomesoplenty.common.configuration.BOPConfigurationBiomeGen;
import biomesoplenty.common.configuration.BOPConfigurationBiomeWeights;
import biomesoplenty.common.configuration.BOPConfigurationIDs;
import biomesoplenty.common.utils.BOPLogger;

public class BOPBiomeManager 
{
	private static int nextBiomeId = 40;
	
	public static List<BiomeEntry>[] overworldBiomes = new ArrayList[4];
	public static List<BiomeEntry>[] overworldSubBiomes = new ArrayList[BiomeGenBase.getBiomeGenArray().length];
	public static List<Integer> overworldOceanBiomes = new ArrayList<Integer>();
	public static BiomeGenBase[] overworldRiverBiomes = new BiomeGenBase[BiomeGenBase.getBiomeGenArray().length];
	public static List<BiomeEntry> netherBiomes = new ArrayList<BiomeEntry>();
	public static List<BiomeEntry> endBiomes = new ArrayList<BiomeEntry>();
	
	public static BiomeGenBase createAndRegisterBiome(Class<? extends BiomeGenBase> biomeClass, String biomeType, String biomeName, List<BiomeEntry> biomeList, int weight)
	{
		BiomeGenBase biome = createBiome(biomeClass, biomeName);
		
		if (biome != null)
		{
			BiomeEntry entry = new BiomeEntry(biome, getConfiguredWeight(biome, biomeType, weight));

			if (BOPConfigurationBiomeGen.config.get(biomeType + " Biomes To Generate", biome.biomeName, true).getBoolean(true))
			{
				if (biomeList != null) biomeList.add(entry);
			}

			return biome;
		}
		
		return null;
	}
	
	public static BiomeGenBase createBiome(Class<? extends BiomeGenBase> biomeClass, String biomeName, int biomeId)
	{
		if (biomeId == -1) biomeId = BOPConfigurationIDs.config.get("Biome IDs", biomeName + " ID", getNextFreeBiomeId()).getInt();

		// The id usually comes from a config file a player edited by hand: 1.7.10 only has the
		// slots 0-255, and any other value would index out of the biome array during registration.
		if (biomeId < 0 || biomeId > 255)
		{
			int fallbackId = getNextFreeBiomeId();

			BOPLogger.severe("Configured biome id " + biomeId + " for " + biomeName + " is outside the valid range 0-255; using the next free id " + fallbackId + " instead");

			biomeId = fallbackId;
		}

		// A configured id may also collide with an existing biome: BOP then quietly replaces that
		// biome (vanilla or another mod). BOP's own inherited/overridden biomes do this on purpose,
		// everything else is a config error worth reporting.
		if (biomeId >= 0 && biomeId < BiomeGenBase.getBiomeGenArray().length)
		{
			BiomeGenBase occupant = BiomeGenBase.getBiomeGenArray()[biomeId];

			if (occupant != null && !(occupant instanceof biomesoplenty.api.biome.BOPBiome) && occupant.getClass() != biomeClass)
			{
				// BOP's own "overridden" biomes (Birch Forest, Desert, Plains, ...) take over vanilla
				// ids on purpose and are always registered on top of the vanilla biome they replace,
				// so warning about them only buried real config errors under ~30 lines per launch.
				if (biomesoplenty.api.biome.BOPOverriddenBiome.class.isAssignableFrom(biomeClass))
				{
					BOPLogger.debug("Biome id " + biomeId + " (" + occupant.biomeName + ") is being replaced by the BOP variant " + biomeName);
				}
				else
				{
					BOPLogger.warning("Biome id " + biomeId + " configured for " + biomeName + " is already used by " + occupant.biomeName + "; that biome will be replaced");
				}
			}
		}

		if (biomeId != -1)
		{ 
			try
			{
				BiomeGenBase biome;
				
				if (BOPInheritedBiome.class.isAssignableFrom(biomeClass))
				{
					biome = biomeClass.getConstructor(int.class, BiomeGenBase.class).newInstance(biomeId, BiomeGenBase.getBiome(biomeId)).setBiomeName(biomeName);
				}
				else
				{
					 biome = biomeClass.getConstructor(int.class).newInstance(biomeId).setBiomeName(biomeName);
				}
				
				return biome;
			}
			catch (Exception e)
			{
				BOPLogger.severe("Unable to create biome " + biomeName + " (class " + biomeClass.getName() + ", id " + biomeId + ")", e);
			}
		}

		return null;
	}
	
	public static BiomeGenBase createBiome(Class<? extends BiomeGenBase> biomeClass, String biomeName)
	{
		return createBiome(biomeClass, biomeName, -1);
	}
	
	public static int getNextFreeBiomeId()
	{
		// Biome ids are limited to 0..255 in 1.7.10. Never fail with a bare message: other mods
		// (and Biomes O' Plenty itself) eat up the range, so report what is actually occupied.
		for (int i = nextBiomeId; i < 256; i++)
		{
			if (BiomeGenBase.getBiomeGenArray()[i] == null)
			{
				nextBiomeId = i + 1;
				return i;
			}
		}

		// Fail fast: returning null here used to hide the problem until something blew up with a
		// NullPointerException during chunk generation.
		throw new IllegalStateException("There are no more biome ids available in 1.7.10 (0-255 are all taken). "
				+ "Registered biomes: " + describeRegisteredBiomes());
	}

	private static String describeRegisteredBiomes()
	{
		StringBuilder builder = new StringBuilder();

		for (int i = 0; i < BiomeGenBase.getBiomeGenArray().length; i++)
		{
			BiomeGenBase biome = BiomeGenBase.getBiomeGenArray()[i];

			if (biome != null)
			{
				builder.append(i).append('=').append(biome.biomeName).append(' ');
			}
		}

		return builder.toString();
	}
	
	public static boolean isBiomeOceanic(int biomeId)
	{
		return overworldOceanBiomes.contains(biomeId);
	}
	
	private static int getConfiguredWeight(BiomeGenBase biome, String biomeType, int weight)
	{
		return BOPConfigurationBiomeWeights.config.get(biomeType + " Biome Weights", biome.biomeName, weight).getInt(weight);
	}
	
	public class TemperatureType
	{
		public static final int HOT = 0;
		public static final int WARM = 1;
		public static final int COOL = 2;
		public static final int ICY = 3;
	}
}
