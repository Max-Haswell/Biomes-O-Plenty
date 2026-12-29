package biomesoplenty.common.items;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import biomesoplenty.BiomesOPlenty;

public class ItemEnderporter extends Item
{
	/** Y coordinate the player is dropped from (top of the 1.7.10 overworld). */
	private static final int MAX_TELEPORT_HEIGHT = 256;

	public ItemEnderporter()
	{
		this.maxStackSize = 1;
		this.setMaxDamage(9);
		
		this.setCreativeTab(BiomesOPlenty.tabBiomesOPlenty);
	}

	@Override
	public void registerIcons(IIconRegister iconRegister)
	{
		itemIcon = iconRegister.registerIcon("biomesoplenty:enderporter");
	}

	@Override
	public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer player)
	{
		if (player.ridingEntity != null) return itemStack;

		if (!world.provider.isSurfaceWorld())
		{
			if (!world.isRemote)
			{
				ChatComponentText chatComponent = new ChatComponentText("\u00a75" + StatCollector.translateToLocal("enderporter.prevent"));

				chatComponent.getChatStyle().setColor(EnumChatFormatting.DARK_PURPLE);
				player.addChatMessage(chatComponent);
			}

			return itemStack;
		}

		// Teleporting has to happen on the server only: moving the client first makes it rubber-band
		// back for a moment, and a client-side move also fires on the client of a player who is not
		// allowed to use the item at all.
		if (!world.isRemote)
		{
			ChunkCoordinates spawn = world.getSpawnPoint();

			int spawnX = spawn.posX;
			int spawnZ = spawn.posZ;

			// The drop from the sky is the point of the item, so keep it: the player lands at the
			// world spawn from build height. Effects are applied first, so the fall cannot hurt.
			int spawnY = MAX_TELEPORT_HEIGHT;
			player.addPotionEffect(new PotionEffect(Potion.blindness.id, 100, 999));
			player.addPotionEffect(new PotionEffect(Potion.resistance.id, 200, 999));
			player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 100, 999));
			player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 200, 3));

			player.setPositionAndUpdate(spawnX + 0.5D, spawnY, spawnZ + 0.5D);
			world.playSoundAtEntity(player, "random.levelup", 1.0F, 5.0F);

			if (!player.capabilities.isCreativeMode)
			{
				itemStack.damageItem(1, player);
			}
		}

		return itemStack;
	}
}
