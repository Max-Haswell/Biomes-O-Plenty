package biomesoplenty.common.eventhandler.world;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate;
import biomesoplenty.api.biome.BOPBiome;
import biomesoplenty.common.biome.decoration.BOPOverworldBiomeDecorator;
import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class DecorationModificationEventHandler 
{
	@SubscribeEvent
	public void modifyDecor(Decorate event)
	{
		World world = event.world;

		int chunkX = event.chunkX;
		int chunkZ = event.chunkZ;

		Random random = event.rand;
		
		// chunkX/chunkZ are block coordinates of the chunk origin, so +8 is the centre of the
		// chunk being decorated. +16 sampled the neighbouring chunk and made the pumpkin/lake
		// rules depend on the wrong biome.
		BiomeGenBase biome = world.getBiomeGenForCoordsBody(chunkX + 8, chunkZ + 8);
		
		if (biome instanceof BOPBiome)
		{
			BOPBiome bopBiome = (BOPBiome)biome;
			
	        if (event.type == Decorate.EventType.LAKE)
	        {
	            event.setResult(Result.DENY);
	            return;
	        }
			
	        if (bopBiome.theBiomeDecorator instanceof BOPOverworldBiomeDecorator)
	        {
	        	if (event.type == Decorate.EventType.PUMPKIN)
	        	{
	        		if (!bopBiome.theBiomeDecorator.bopFeatures.getBooleanFeature("generatePumpkins"))
	        		{
	        			event.setResult(Result.DENY);
	        		}
	        	}
	        }
		}
	}
}
