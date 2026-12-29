package biomesoplenty.common.network;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import biomesoplenty.common.utils.BOPLogger;
import biomesoplenty.common.utils.BOPModInfo;

/**
 * Network channel of Biomes O' Plenty.
 *
 * There are no messages registered at the moment: the biome finder used to send
 * {@code MessageBiomePosition}, but the server updates the ItemStack itself and the vanilla
 * inventory sync already delivers the new NBT to the client, so that packet was dead weight (its
 * handler even listened on the wrong side and could not work). The channel is kept so that future
 * messages only need one registration line.
 */
public class BOPPacketHandler 
{
	public static final SimpleNetworkWrapper instance = NetworkRegistry.INSTANCE.newSimpleChannel(BOPModInfo.modID);

	private static int nextId = 0;

	public static void init()
	{
	}

	/**
	 * Registers a message handler, keeping the discriminator bookkeeping in one place.
	 */
	public static <REQ extends IMessage, REPLY extends IMessage> void registerMessage(Class<? extends IMessageHandler<REQ, REPLY>> handler, Class<REQ> messageType, Side side)
	{
		int discriminator = getNextId();

		if (discriminator < 0) return;

		instance.registerMessage(handler, messageType, discriminator, side);
	}

	private static int getNextId()
	{
		if (nextId > 255)
		{
			BOPLogger.severe("There are no more message discriminators available for the Biomes O' Plenty network channel");

			return -1;
		}

		return nextId++;
	}
}
