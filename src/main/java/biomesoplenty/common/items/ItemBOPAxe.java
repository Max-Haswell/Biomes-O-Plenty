package biomesoplenty.common.items;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import biomesoplenty.BiomesOPlenty;
import biomesoplenty.api.content.BOPCItems;

public class ItemBOPAxe extends ItemAxe
{
	public int textureID = 0;

	public ItemBOPAxe(ToolMaterial toolMaterial, int texture)
	{
		super(toolMaterial);
		
		this.textureID = texture;
		
		this.setHarvestLevel("axe", toolMaterial.getHarvestLevel());
		
		this.setCreativeTab(BiomesOPlenty.tabBiomesOPlenty);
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
		if (textureID==0){ itemIcon = iconRegister.registerIcon("biomesoplenty:mudaxe"); }
		else if (textureID==1){ itemIcon = iconRegister.registerIcon("biomesoplenty:amethystaxe"); }
		else { itemIcon = iconRegister.registerIcon("biomesoplenty:mudball"); }
	}
}
