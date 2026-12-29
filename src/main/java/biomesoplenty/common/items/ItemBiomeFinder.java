package biomesoplenty.common.items;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import biomesoplenty.BiomesOPlenty;
import biomesoplenty.common.utils.BOPLogger;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemBiomeFinder extends Item
{
    /** How far (in blocks) the finder searches around the player. */
    private static final int SEARCH_RADIUS = 1024;
    /** Sampling step of the biome scan, in blocks. */
    private static final int SEARCH_STEP = 64;

    private static final String TAG_BIOME_ID = "biomeIDToFind";
    private static final String TAG_FOUND_BIOME = "foundBiome";

	public IIcon[] biomeRadarIcons = new IIcon[32];
	
    private double[] currentAngles = new double[BiomeGenBase.getBiomeGenArray().length];
    private double[] angleDeltas = new double[BiomeGenBase.getBiomeGenArray().length];
    
    public ItemBiomeFinder()
    {
    	this.setMaxStackSize(1);
    	
        this.setCreativeTab(BiomesOPlenty.tabBiomesOPlenty);
    }
    
    @Override
    public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer player)
    {
        if (!itemStack.hasTagCompound()) itemStack.setTagCompound(new NBTTagCompound());

        NBTTagCompound compound = itemStack.getTagCompound();
        int biomeIDToFind = compound.getInteger(TAG_BIOME_ID);

        if (world.isRemote || compound.getBoolean(TAG_FOUND_BIOME)) return itemStack;

        // A corrupt or hand-crafted NBT tag used to index straight into the biome array.
        if (!isValidBiomeId(biomeIDToFind))
        {
            BOPLogger.warning("Biome finder has an invalid target biome id " + biomeIDToFind + ", ignoring the scan");
            return itemStack;
        }

        BiomeGenBase biomeToFind = BiomeGenBase.getBiomeGenArray()[biomeIDToFind];

        if (biomeToFind == null) return itemStack;

        int playerX = MathHelper.floor_double(player.posX);
        int playerZ = MathHelper.floor_double(player.posZ);

        // The old implementation called WorldChunkManager.findBiomePosition 882 times per click
        // (with the spawn search radius, 1024 blocks) which froze the server for tens of seconds.
        // Sample the biome map directly instead: the cost is bounded and the result is the nearest
        // occurrence rather than whichever corner the loops happened to reach first.
        int[] biomePosition = findNearestBiome(world, biomeToFind, playerX, playerZ);

        if (biomePosition != null)
        {
            NBTTagCompound biomeCompound = new NBTTagCompound();
            biomeCompound.setInteger("x", biomePosition[0]);
            biomeCompound.setInteger("z", biomePosition[1]);

            compound.setTag("biomePosition", biomeCompound);
            compound.setBoolean(TAG_FOUND_BIOME, true);
        }

        return itemStack;
    }

    /**
     * Scans the biome map around the player in rings of increasing distance and returns the closest
     * sample that belongs to the wanted biome as {@code {x, z}}, or {@code null} if there is none
     * within the radius.
     */
    private int[] findNearestBiome(World world, BiomeGenBase biomeToFind, int playerX, int playerZ)
    {
        int rings = SEARCH_RADIUS / SEARCH_STEP;

        for (int ring = 0; ring <= rings; ring++)
        {
            for (int offsetX = -ring; offsetX <= ring; offsetX++)
            {
                for (int offsetZ = -ring; offsetZ <= ring; offsetZ++)
                {
                    // Only walk the border of the current ring, inner samples were already checked.
                    if (Math.max(Math.abs(offsetX), Math.abs(offsetZ)) != ring) continue;

                    int x = playerX + offsetX * SEARCH_STEP;
                    int z = playerZ + offsetZ * SEARCH_STEP;

                    if (world.getBiomeGenForCoords(x, z) == biomeToFind)
                    {
                        return new int[] {x, z};
                    }
                }
            }
        }

        return null;
    }

    private static boolean isValidBiomeId(int biomeID)
    {
        return biomeID >= 0 && biomeID < BiomeGenBase.getBiomeGenArray().length;
    }

    @Override
    public void registerIcons(IIconRegister iconRegister)
    {
    	for (int i = 0; i < 32; i++)
    	{
    		this.biomeRadarIcons[i] = iconRegister.registerIcon("biomesoplenty:biomeradar/" + i);
    	}
    	
        itemIcon = iconRegister.registerIcon("biomesoplenty:biomefinder");
    }
    
    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses()
    {
        // getIcon(ItemStack, int) ignores the pass index: one pass is enough (two passes drew the
        // finder twice per frame).
        return false;
    }
    
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack itemStack, int renderPass)
    {
    	Minecraft minecraft = Minecraft.getMinecraft();
    	World world = minecraft.theWorld;
    	EntityPlayer player = minecraft.thePlayer;
    	
        NBTTagCompound stackCompound = itemStack != null ? itemStack.getTagCompound() : null;
        
        if (world != null && player != null && stackCompound != null && stackCompound.hasKey(TAG_BIOME_ID) && stackCompound.hasKey(TAG_FOUND_BIOME))
        {
            int biomeID = stackCompound.getInteger(TAG_BIOME_ID);
            boolean foundBiome = stackCompound.getBoolean(TAG_FOUND_BIOME);

            if (!isValidBiomeId(biomeID)) return itemIcon;
            NBTTagCompound biomePositionCompound = stackCompound.getCompoundTag("biomePosition");
            
            if (foundBiome) return this.biomeRadarIcons[getIconIndexFacingBiome(world, player, biomePositionCompound.getInteger("x"), biomePositionCompound.getInteger("z"), biomeID)];
        }
        
        return itemIcon;
    }
    
    @Override
    public void addInformation(ItemStack itemStack, EntityPlayer player, List infoList, boolean advancedItemTooltips)
    {
        if (itemStack.hasTagCompound())
        {
            if (itemStack.getTagCompound().hasKey(TAG_BIOME_ID)) 
            {
                int biomeID = itemStack.getTagCompound().getInteger(TAG_BIOME_ID);

                if (!isValidBiomeId(biomeID)) return;

                BiomeGenBase biome = BiomeGenBase.getBiomeGenArray()[biomeID];

                if (biome != null)
                {
                    infoList.add("" + EnumChatFormatting.BOLD + StatCollector.translateToLocal("biomeRadar.target") + " " + EnumChatFormatting.RESET + biome.biomeName);
                    
                    if (itemStack.getTagCompound().hasKey(TAG_FOUND_BIOME))
                    {
                    	NBTTagCompound stackCompound = itemStack != null ? itemStack.getTagCompound() : null;
                    	NBTTagCompound biomePositionCompound = stackCompound.getCompoundTag("biomePosition");
                        boolean foundBiome = itemStack.getTagCompound().getBoolean(TAG_FOUND_BIOME);
                        
                        if (foundBiome){
                        	infoList.add("" + EnumChatFormatting.DARK_GREEN + EnumChatFormatting.ITALIC + StatCollector.translateToLocal("biomeRadar.foundBiome"));
                        	infoList.add("" + EnumChatFormatting.GRAY + "X: " + EnumChatFormatting.GREEN + biomePositionCompound.getInteger("x") + EnumChatFormatting.GRAY + "  Z: " + EnumChatFormatting.GREEN + biomePositionCompound.getInteger("z"));
                        }
                        else infoList.add("" + EnumChatFormatting.DARK_GRAY + EnumChatFormatting.ITALIC + StatCollector.translateToLocal("biomeRadar.scanBiome"));
                    }
                }
            }
        }
    }
    
    public int getIconIndexFacingBiome(World world, EntityPlayer player, int biomePosX, int biomePosZ, int biomeID)
    {
    	double d3 = 0.0D;

    	if (world != null)
    	{
    		double d4 = (double)biomePosX - player.posX;
    		double d5 = (double)biomePosZ - player.posZ;
    		player.rotationYaw %= 360.0D;
    		d3 = -((player.rotationYaw - 90.0D) * Math.PI / 180.0D - Math.atan2(d5, d4));
    	}

    	double d6;

    	for (d6 = d3 - this.currentAngles[biomeID]; d6 < -Math.PI; d6 += (Math.PI * 2D))
    	{
    		;
    	}

    	while (d6 >= Math.PI)
    	{
    		d6 -= (Math.PI * 2D);
    	}

    	if (d6 < -1.0D)
    	{
    		d6 = -1.0D;
    	}

    	if (d6 > 1.0D)
    	{
    		d6 = 1.0D;
    	}

    	this.angleDeltas[biomeID] += d6 * 0.1D;
    	this.angleDeltas[biomeID] *= 0.8D;
    	this.currentAngles[biomeID] += this.angleDeltas[biomeID];

    	int i;

    	for (i = (int)((this.currentAngles[biomeID] / (Math.PI * 2D) + 1.0D) * (double)32) % 32; i < 0; i = (i + 32) % 32)
    	{
    		;
    	}

    	return i;
    }
}
