package biomesoplenty.common.eventhandler.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import biomesoplenty.api.content.BOPCItems;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class FlippersEventHandler 
{
	@SubscribeEvent
	public void onLivingUpdate(LivingUpdateEvent event)
	{
		// Players are handled by the branch below; without the else-if the boost was applied twice
		// (1.125 * 1.125 on every axis) as soon as flippers were worn.
		if (event.entity instanceof EntityPlayer)
		{
			EntityPlayer player = (EntityPlayer)event.entity;

			if (player.isInWater() && !player.capabilities.isFlying)
			{
				ItemStack boots = player.inventory.armorInventory[0];

				if (boots != null && boots.getItem() == BOPCItems.flippers)
				{
					player.motionX *= 1.125D;
					player.motionY *= 1.1D;
					player.motionZ *= 1.125D;
				}
			}
		}
		else if (event.entity instanceof EntityLiving)
		{
			EntityLiving entity = (EntityLiving)event.entity;

			if (entity.isInWater())
			{
				ItemStack boots = entity.getEquipmentInSlot(1);

				if (boots != null && boots.getItem() == BOPCItems.flippers)
				{
					entity.motionX *= 1.125D;
					entity.motionY *= 1.1D;
					entity.motionZ *= 1.125D;
				}
			}
		}
	}
}
