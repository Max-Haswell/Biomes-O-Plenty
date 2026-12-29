package biomesoplenty.common.eventhandler.world;

import net.minecraft.world.gen.structure.MapGenVillage;
import biomesoplenty.common.configuration.structures.BOPConfigurationVillages;
import biomesoplenty.common.utils.BOPLogger;
import cpw.mods.fml.common.ObfuscationReflectionHelper;

public class BOPMapGenVillageEventHandler extends MapGenVillage
{
	public BOPMapGenVillageEventHandler()
	{
		super();

		// Changing the spacing of villages relies on private vanilla fields (SRG names). If Forge
		// changes them, the mod must still start: fall back to the vanilla spacing and log it.
		try
		{
			ObfuscationReflectionHelper.setPrivateValue(MapGenVillage.class, this, BOPConfigurationVillages.villageDistance, "field_82665_g");
			ObfuscationReflectionHelper.setPrivateValue(MapGenVillage.class, this, BOPConfigurationVillages.villageDistance / 4, "field_82666_h");
		}
		catch (Exception e)
		{
			BOPLogger.severe("Unable to apply the configured village spacing (" + BOPConfigurationVillages.villageDistance + "); using the vanilla value", e);
		}
	}
}
