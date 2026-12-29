package biomesoplenty.api.biome;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;

import net.minecraft.world.gen.feature.WorldGenerator;
import biomesoplenty.api.exception.FeatureExistsException;
import biomesoplenty.api.exception.NoSuchFeatureException;

public class BiomeFeatures 
{
    public HashMap<WorldGenerator, Double> weightedGrassGen = new HashMap<WorldGenerator, Double>();
    public HashMap<WorldGenerator, Integer> weightedFlowerGen = new HashMap<WorldGenerator, Integer>();
	
	private ArrayList<String> features = new ArrayList<String>();
	
    @BiomeFeature public int bopFlowersPerChunk = 0;
    @BiomeFeature public int bopGrassPerChunk = 0;
	
    public BiomeFeatures()
    {
        // Walk the whole hierarchy so that feature fields declared by subclasses are picked up as
        // well, and report accidental re-declarations instead of silently ignoring them.
        HashMap<String, Class<?>> declaredIn = new HashMap<String, Class<?>>();

        for (Class<?> clazz = this.getClass(); clazz != null && clazz != Object.class; clazz = clazz.getSuperclass())
        {
            for (Field field : clazz.getDeclaredFields())
            {
                if (!field.isAnnotationPresent(BiomeFeature.class)) continue;

                if (declaredIn.containsKey(field.getName()))
                {
                    throw new FeatureExistsException(field.getName() + " (declared in both "
                            + declaredIn.get(field.getName()).getName() + " and " + clazz.getName() + ")");
                }

                declaredIn.put(field.getName(), clazz);
                this.features.add(field.getName());
            }
        }
    }
    
    /**
     * Returns the raw value of a feature. Prefer the typed accessors below: they fail with a clear
     * message instead of blowing up with a {@link ClassCastException} somewhere deep in world gen.
     */
    public Object getFeature(String featureName)
    {
    	try 
    	{
			return this.getClass().getField(featureName).get(this);
		} 
    	catch (Exception e) 
		{
			throw new NoSuchFeatureException(featureName);
		}
    }

    public int getIntFeature(String featureName)
    {
        Object value = getFeature(featureName);

        if (!(value instanceof Number))
        {
            throw new NoSuchFeatureException(featureName + " (expected a numeric feature, found "
                    + (value == null ? "null" : value.getClass().getName()) + ")");
        }

        return ((Number)value).intValue();
    }

    public boolean getBooleanFeature(String featureName)
    {
        Object value = getFeature(featureName);

        if (!(value instanceof Boolean))
        {
            throw new NoSuchFeatureException(featureName + " (expected a boolean feature, found "
                    + (value == null ? "null" : value.getClass().getName()) + ")");
        }

        return ((Boolean)value).booleanValue();
    }

    public boolean hasFeature(String featureName)
    {
        return this.features.contains(featureName);
    }
	
    public ArrayList<String> getFeatureNames()
    {
        // Returned by reference on purpose: this is called for every decorated chunk.
        return features;
    }
	
	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	protected @interface BiomeFeature
	{
		
	}
}
