package biomesoplenty.common.itemblocks;

import biomesoplenty.common.utils.BOPLogger;
import biomesoplenty.common.utils.ISubLocalization;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlockWithMetadata;
import net.minecraft.item.ItemStack;

public class ItemBlockBOPMetadata extends ItemBlockWithMetadata
{
	private Block block;
	
	public ItemBlockBOPMetadata(Block block) 
	{
		super(block, block);
		this.block = block;
	}

	@Override
	public String getUnlocalizedName(ItemStack itemStack)
	{
		if (block instanceof ISubLocalization)
		{
			try{
				return ((ISubLocalization)block).getUnlocalizedName(super.getUnlocalizedName(itemStack), itemStack);
			}
			catch(Exception e) {
				// Never hand a null name back to the game: a null unlocalised name shows up as
				// "null.name" and makes mods that parse item names throw.
				BOPLogger.debug("Could not resolve the sub-name of " + block.getUnlocalizedName() + " with metadata " + itemStack.getItemDamage() + ": " + e);
				return super.getUnlocalizedName(itemStack);
			}
		}
		else
		{
			return super.getUnlocalizedName(itemStack);
		}
	}
}
