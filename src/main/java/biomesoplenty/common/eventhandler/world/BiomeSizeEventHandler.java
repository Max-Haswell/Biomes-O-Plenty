package biomesoplenty.common.eventhandler.world;

import net.minecraftforge.event.terraingen.WorldTypeEvent.BiomeSize;
import biomesoplenty.common.configuration.BOPConfigurationTerrainGen;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class BiomeSizeEventHandler 
{
	@SubscribeEvent
	public void onDetermineBiomeSize(BiomeSize event)
	{
		String worldTypeName = event.worldType.getWorldTypeName();

		// equals(), not ==: the world type name is not guaranteed to be an interned literal.
		if ("BIOMESOP".equals(worldTypeName) || "ATG".equals(worldTypeName))
		{
			event.newSize = (byte)BOPConfigurationTerrainGen.biomeSize;

			//if (BOPConfigurationTerrainGen.netherOverride)
			//{
				//DimensionManager.unregisterProviderType(-1);
				//DimensionManager.registerProviderType(-1, WorldProviderBOPhell.class, true);
			//}
		}
		else
		{
			//DimensionManager.unregisterProviderType(-1);
			//DimensionManager.registerProviderType(-1, WorldProviderHell.class, true);
		}
	}
}
