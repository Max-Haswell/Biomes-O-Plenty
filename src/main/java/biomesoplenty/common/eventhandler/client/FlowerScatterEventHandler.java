package biomesoplenty.common.eventhandler.client;

import biomesoplenty.BiomesOPlenty;
import biomesoplenty.common.utils.remote.TrailManager;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class FlowerScatterEventHandler 
{
	@SubscribeEvent(receiveCanceled = true)
	public void onEntityUpdate(PlayerTickEvent event)
	{
		if (event.phase != TickEvent.Phase.START) return;

		EntityPlayer player = (EntityPlayer)event.player;
		World world = player.worldObj;

		if (world == null) return;

		// Single lookup instead of containsKey + get: this runs for every player on every tick.
		String trailName = TrailManager.trailsMap.get(player.getUniqueID());

		if (trailName == null) return;

		if (player.posX == player.prevPosX && player.posZ == player.prevPosZ) return;

		double dx = player.posX + 0.3F - (0.6F * world.rand.nextFloat());
		double dy = player.posY - 2;
		double dz = player.posZ + 0.3F - (0.6F * world.rand.nextFloat());

		if (player != Minecraft.getMinecraft().thePlayer) dy += 1;

		int x = MathHelper.floor_double(dx);
		int y = MathHelper.floor_double(dy);
		int z = MathHelper.floor_double(dz);

		if (world.getBlock(x, y, z).isBlockSolid(world, x, y, z, 0))
		{
			BiomesOPlenty.proxy.spawnParticle("flowerscatter", dx, y + 1.01D, dz, trailName);
		}
	}
}
