package biomesoplenty.common.blocks;

import static biomesoplenty.api.utils.BiomeUtils.areBiomesEqual;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import biomesoplenty.BiomesOPlenty;
import biomesoplenty.api.content.BOPCBiomes;
import biomesoplenty.api.content.BOPCItems;

public class BlockBOPGeneric extends Block
{
	public enum BlockType
	{
		ASH_STONE, HARD_SAND, HARD_DIRT, HARD_ICE, DRIED_DIRT, CRAG_ROCK, MUD_BRICK, BIOME_BLOCK, CRYSTAL;
	}

	private IIcon texture;
	private BlockType type;

	public BlockBOPGeneric(Material material, BlockType type)
	{
		super(material);
		// These blocks have no subtypes: the old "metadata 7" entry never applied, so every generic
		// block could be harvested by hand. Vanilla stone registers level 0 (any pickaxe).
		this.setHarvestLevel("pickaxe", 0);
		this.type = type;
		
		this.setCreativeTab(BiomesOPlenty.tabBiomesOPlenty);

		switch (type)
		{
		case ASH_STONE:
			this.setHardness(1.0F);		
			this.setStepSound(Block.soundTypePiston);
			break;

		case CRAG_ROCK:
			this.setHardness(1.0F);
			this.setStepSound(Block.soundTypeStone);
			break;

		case DRIED_DIRT:
			this.setHardness(0.1F);		
			this.setHarvestLevel("pickaxe", 0);
			
			this.setStepSound(Block.soundTypePiston);
			break;

		case HARD_DIRT:
			this.setHardness(0.9F);
			this.setStepSound(Block.soundTypePiston);
			break;

		case HARD_ICE:
			this.setHardness(0.75F);		
			this.setStepSound(Block.soundTypePiston);
			break;

		case HARD_SAND:
			this.setHardness(0.7F);
			this.setHarvestLevel("shovel", 0);
			
			this.setStepSound(Block.soundTypeSand);
			break;

		case MUD_BRICK:
			this.setHardness(1.0F);
			this.setResistance(2.0F);	
			this.setStepSound(Block.soundTypePiston);
			break;

		case BIOME_BLOCK:
			this.setHardness(0.6F);
			this.setStepSound(soundTypeGlass);
			break;

		case CRYSTAL:
			this.setHardness(0.15F);
			this.setResistance(5.0F);
			this.setLightLevel(1.0F);
			this.setStepSound(Block.soundTypeGlass);
			break;

		default:
			break;
		}
	}

	@Override
	public void registerBlockIcons(IIconRegister iconRegister)
	{
		switch (type)
		{
		case ASH_STONE:
			texture = iconRegister.registerIcon("biomesoplenty:ashstone");
			break;

		case CRAG_ROCK:
			texture = iconRegister.registerIcon("biomesoplenty:cragrock");
			break;

		case DRIED_DIRT:
			texture = iconRegister.registerIcon("biomesoplenty:drieddirt");
			break;

		case HARD_DIRT:
			texture = iconRegister.registerIcon("biomesoplenty:harddirt");
			break;

		case HARD_ICE:
			texture = iconRegister.registerIcon("biomesoplenty:hardice");
			break;

		case HARD_SAND:
			texture = iconRegister.registerIcon("biomesoplenty:hardsand");
			break;

		case MUD_BRICK:
			texture = iconRegister.registerIcon("biomesoplenty:mudbrick");
			break;

		case BIOME_BLOCK:
			texture = iconRegister.registerIcon("biomesoplenty:biomeblock");
			break;

		case CRYSTAL:
			texture = iconRegister.registerIcon("biomesoplenty:crystal");
			break;

		default:
			break;
		}
	}

	@Override
	public Item getItemDropped(int metadata, Random random, int fortune)
	{
		switch (type)
		{
		case CRYSTAL:
			return BOPCItems.misc;

		default:
			return super.getItemDropped(metadata, random, fortune);
		}
	}
	
	@Override
	public void dropBlockAsItemWithChance(World world, int x, int y, int z, int metadata, float chance, int fortune)
	{
		switch (type)
		{
		case BIOME_BLOCK:
			// The old code walked every registered biome and rolled the 1/75 chance for each of them,
			// so the block nearly always dropped something and the essence usually belonged to a
			// random biome instead of the one the block was broken in.
			BiomeGenBase biome = world.getBiomeGenForCoords(x, z);

			if (biome != null && canDropBiomeEssence(biome) && world.rand.nextInt(75) == 0)
			{
				ItemStack biomeEssence = new ItemStack(BOPCItems.biomeEssence);

				biomeEssence.setTagCompound(new NBTTagCompound());

				biomeEssence.getTagCompound().setInteger("biomeID", biome.biomeID);

				this.dropBlockAsItem(world, x, y, z, biomeEssence);
			}
			break;
			
		default:
			super.dropBlockAsItemWithChance(world, x, y, z, metadata, chance, fortune);
			break;
		}
	}

	/**
	 * Biomes whose essence cannot be extracted: nether/end dimensions, rivers, beaches and oceans.
	 */
	private static boolean canDropBiomeEssence(BiomeGenBase biome)
	{
		return !areBiomesEqual(biome, BOPCBiomes.spectralGarden) && !areBiomesEqual(biome, BOPCBiomes.boneyard) && !areBiomesEqual(biome, BOPCBiomes.visceralHeap) && !areBiomesEqual(biome, BOPCBiomes.polarChasm) && !areBiomesEqual(biome, BOPCBiomes.undergarden) &&
				!areBiomesEqual(biome, BOPCBiomes.corruptedSands) && !areBiomesEqual(biome, BOPCBiomes.phantasmagoricInferno) && !areBiomesEqual(biome, BOPCBiomes.lushRiver) && !areBiomesEqual(biome, BOPCBiomes.dryRiver) &&
				!areBiomesEqual(biome, BiomeGenBase.beach) && !areBiomesEqual(biome, BiomeGenBase.coldBeach) && !areBiomesEqual(biome, BiomeGenBase.stoneBeach) && !areBiomesEqual(biome, BiomeGenBase.frozenOcean) &&
				!areBiomesEqual(biome, BiomeGenBase.frozenRiver) && !areBiomesEqual(biome, BiomeGenBase.hell) && !areBiomesEqual(biome, BiomeGenBase.river) && !areBiomesEqual(biome, BiomeGenBase.sky) &&
				!areBiomesEqual(biome, BiomeGenBase.ocean) && !areBiomesEqual(biome, BiomeGenBase.deepOcean);
	}

	@Override
	public int damageDropped(int meta)
	{
		switch (type)
		{
		case CRYSTAL:
			return 4;

		default:
			return meta;
		}
	}

	@Override
	public int quantityDropped(int meta, int fortune, Random random)
	{
		switch (type)
		{
		case CRYSTAL:
			return 4;

		default:
			return 1;
		}
	}

	@Override
	public IIcon getIcon(int side, int meta)
	{
		return texture;
	}
}
