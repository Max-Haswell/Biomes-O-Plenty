package biomesoplenty.common.recipes;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.oredict.RecipeSorter;
import biomesoplenty.api.content.BOPCItems;
import biomesoplenty.common.utils.BiomeUtils;

/**
 * Combines a Biome Finder with a Biome Essence to retarget the finder at the essence's biome.
 *
 * Everything is recomputed inside {@link #matches}: the crafting system (and NEI) call it
 * speculatively, so it must neither keep stale state nor depend on fields set by a previous call.
 */
public class BiomeEssenceRecipe implements IRecipe
{
	static {
		RecipeSorter.register("BiomesOPlenty:biomeessenceRecipe", BiomeEssenceRecipe.class, RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");
	}

    private ItemStack recipeOutput;

    @Override
    public boolean matches(InventoryCrafting inventoryCrafting, World world)
    {
        // Reset first: a failed match must not leave the previous result behind.
        recipeOutput = null;

        ItemStack biomeRadar = null;
        ItemStack biomeEssence = null;

        for (int i = 0; i < inventoryCrafting.getSizeInventory(); ++i)
        {
            ItemStack itemstack = inventoryCrafting.getStackInSlot(i);

            if (itemstack == null) continue;

            if (itemstack.getItem() == BOPCItems.biomeFinder)
            {
                // Two finders (or any other extra item) would be consumed by the vanilla crafting
                // system without being part of the result, so the recipe must not match.
                if (biomeRadar != null) return false;
                biomeRadar = itemstack.copy();
            }
            else if (itemstack.getItem() == BOPCItems.biomeEssence)
            {
                if (biomeEssence != null) return false;
                biomeEssence = itemstack.copy();
            }
            else
            {
                return false;
            }
        }

        if (biomeRadar == null || biomeEssence == null) return false;

        if (!biomeEssence.hasTagCompound() || !biomeEssence.getTagCompound().hasKey("biomeID")) return false;

        // An essence with a corrupt or out-of-range biome id must not turn into a broken finder.
        BiomeGenBase biome = BiomeUtils.getBiomeById(biomeEssence.getTagCompound().getInteger("biomeID"));

        if (biome == null) return false;

        if (!biomeRadar.hasTagCompound()) biomeRadar.setTagCompound(new NBTTagCompound());

        biomeRadar.getTagCompound().setInteger("biomeIDToFind", biome.biomeID);
        biomeRadar.getTagCompound().setBoolean("foundBiome", false);

        recipeOutput = biomeRadar;

        return true;
    }

    @Override
    public int getRecipeSize()
    {
        return 2;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting)
    {
        return matches(inventoryCrafting, null) ? recipeOutput.copy() : null;
    }

    @Override
    public ItemStack getRecipeOutput()
    {
        // Used for display (NEI, the crafting guide); never return null here.
        return recipeOutput != null ? recipeOutput : new ItemStack(BOPCItems.biomeFinder);
    }
}
