package biomesoplenty.common.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.world.IBlockAccess;
import biomesoplenty.BiomesOPlenty;

public class BlockHoney extends Block
{
	public BlockHoney()
	{
		super(Material.glass);
		
		this.setHardness(0.5F);
		
		this.setStepSound(Block.soundTypePiston);

		// The block is rendered in the translucent pass (see getRenderBlockPass), but the default
		// light opacity of 255 made it block light like a solid cube, so honey walls left dark holes
		// behind. The honey fluid and the BOP leaves already use the same value.
		this.setLightOpacity(1);

		this.setCreativeTab(BiomesOPlenty.tabBiomesOPlenty);
	}

	@Override
	public void registerBlockIcons(IIconRegister iconRegister)
	{
		this.blockIcon = iconRegister.registerIcon("biomesoplenty:honeyblock");
	}
	
    @Override
	public int getRenderBlockPass()
    {
        return 1;
    }
    
    @Override
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side)
    {
        return super.shouldSideBeRendered(world, x, y, z, 1 - side);
    }

    @Override
	public boolean isOpaqueCube()
    {
        return false;
    }
}
