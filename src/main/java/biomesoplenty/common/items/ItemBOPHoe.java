package biomesoplenty.common.items;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import biomesoplenty.BiomesOPlenty;
import biomesoplenty.api.content.BOPCItems;

public class ItemBOPHoe extends ItemHoe
{
	public int textureID = 0;

	public ItemBOPHoe(ToolMaterial par2, int texture)
	{
		super(par2);
		
		this.textureID = texture;
		
		setCreativeTab(BiomesOPlenty.tabBiomesOPlenty);
	}

	@Override
	public boolean getIsRepairable(ItemStack itemToRepair, ItemStack itemToRepairWith)
	{
		// Mud gear is made of mud balls and amethyst gear of amethyst shards (gems meta 0);
		// the old check used empty honeycombs (misc meta 2) as the amethyst repair item.
		if (textureID == 0 && itemToRepairWith.getItem() == BOPCItems.mudball)
			return true;

		if (textureID == 1 && itemToRepairWith.getItem() == BOPCItems.gems && itemToRepairWith.getItemDamage() == 0)
			return true;

		return false;
	}

	@Override
	public void registerIcons(IIconRegister iconRegister)
	{
		if (textureID==0){ itemIcon = iconRegister.registerIcon("biomesoplenty:mudhoe"); }
		else if (textureID==1){ itemIcon = iconRegister.registerIcon("biomesoplenty:amethysthoe"); }
		else { itemIcon = iconRegister.registerIcon("biomesoplenty:mudball"); }
	}
}
