package biomesoplenty.common.blocks;

import java.util.ArrayList;

import net.minecraft.block.BlockCrops;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import biomesoplenty.api.content.BOPCItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockTurnip extends BlockCrops
{
    @SideOnly(Side.CLIENT)
    private IIcon[] iconArray;
    
    public BlockTurnip()
    {
    	this.setBlockTextureName("turnip");
    }

    @Override
	public IIcon getIcon(int side, int meta)
	{
        if (meta < 7)
        {
            if (meta == 6)
            {
                meta = 5;
            }

            return this.iconArray[meta >> 1];
        }
        else
        {
            return this.iconArray[3];
        }
    }

    @Override
    protected Item func_149866_i()
    {
        return BOPCItems.turnipSeeds;
    }

    @Override
    protected Item func_149865_P()
    {
        return BOPCItems.food;
    }
    
	@Override
	public int damageDropped(int meta)
	{
		return meta == 7 ? 11 : 0;
	}

	/**
	 * BlockCrops#getDrops adds the crop item with a hardcoded damage of 0, which for this block is
	 * "berries": a mature turnip dropped extra berries on top of the real turnip. Drop the turnip
	 * (food meta 11) instead and keep the rest of the vanilla behaviour.
	 */
	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune)
	{
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();

		if (metadata >= 7)
		{
			for (int i = 0; i < 3 + fortune; ++i)
			{
				if (world.rand.nextInt(15) <= metadata)
				{
					drops.add(new ItemStack(BOPCItems.food, 1, 11));
				}
			}
		}

		Item item = this.getItemDropped(metadata, world.rand, fortune);

		if (item != null)
		{
			drops.add(new ItemStack(item, 1, this.damageDropped(metadata)));
		}

		return drops;
	}

    @Override
	public void registerBlockIcons(IIconRegister iconRegister)
	{
        this.iconArray = new IIcon[4];

        for (int i = 0; i < this.iconArray.length; ++i)
        {
            this.iconArray[i] = iconRegister.registerIcon("biomesoplenty:" + this.getTextureName() + "_stage_" + i);
        }
    }
}
