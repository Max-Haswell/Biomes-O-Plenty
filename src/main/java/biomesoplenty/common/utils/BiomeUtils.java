package biomesoplenty.common.utils;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public class BiomeUtils 
{
	/**
	 * Bounds-checked biome lookup for ids that come from NBT or configuration files.
	 *
	 * {@code BiomeGenBase.getBiomeGenArray()} is a plain 256-element array, so indexing it with a
	 * value read from an item's tag (or from a config edited by hand) throws
	 * ArrayIndexOutOfBoundsException and takes the client or the server down.
	 *
	 * @return the biome, or {@code null} if the id is outside 0-255 or the slot is empty
	 */
	public static BiomeGenBase getBiomeById(int biomeID)
	{
		BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();

		if (biomes == null || biomeID < 0 || biomeID >= biomes.length) return null;

		return biomes[biomeID];
	}

	public static void setBiomeAt(World world, int x, int z, BiomeGenBase biome)
	{
		Chunk chunk = world.getChunkFromBlockCoords(x, z);
		byte array[] = chunk.getBiomeArray();
		array[(z & 0xf) << 4 | x & 0xf] = (byte)(biome.biomeID & 0xff);
		chunk.setBiomeArray(array);
	}
}
