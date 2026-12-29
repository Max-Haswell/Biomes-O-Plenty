package biomesoplenty.common.eventhandler.entity;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import biomesoplenty.api.BOPItemHelper;
import biomesoplenty.api.content.BOPCItems;
import biomesoplenty.common.entities.ai.EntityAITemptArmor;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class TemptEventHandler 
{
	/**
	 * Entities that already received their temptation task. EntityJoinWorldEvent fires again for the
	 * same instance whenever it is re-added to a world (dimension travel), which used to append a
	 * second copy of the task every time. Weak keys keep the bookkeeping free of entity leaks.
	 */
	private static final Set<Entity> TEMPTING_ENTITIES = Collections.newSetFromMap(new WeakHashMap<Entity, Boolean>());

	@SubscribeEvent
	public void onEntitySpawn(EntityJoinWorldEvent event)
	{
		Entity entity = event.entity;

		// The event also fires on the client; adding AI tasks there duplicates work and the task
		// list grows every time the entity is re-added (chunk reload, dimension change).
		if (event.world.isRemote) return;

		if (!(entity instanceof EntityLiving))
			return;

		boolean temptable = entity instanceof EntityChicken || entity instanceof EntitySheep || entity instanceof EntityPig || entity instanceof EntityCow;

		// Register at most one task per entity instance; only tracking real targets keeps the set small.
		if (!temptable || !TEMPTING_ENTITIES.add(entity))
			return;

		EntityAITasks tasks = ((EntityLiving)entity).tasks;
		
		if (entity instanceof EntityChicken) 
		{
			
			tasks.addTask(3, new EntityAITemptArmor((EntityCreature)entity, 1F, BOPCItems.flowerBand, 0, false));
		}

		if (entity instanceof EntitySheep) 
		{
			tasks.addTask(3, new EntityAITemptArmor((EntityCreature)entity, 1F, BOPCItems.flowerBand, 1, false));
		}

		if (entity instanceof EntityPig) 
		{
			tasks.addTask(4, new EntityAITemptArmor((EntityCreature)entity, 1F, BOPCItems.flowerBand, 2, false));
		}

		if (entity instanceof EntityCow) 
		{
			tasks.addTask(3, new EntityAITemptArmor((EntityCreature)entity, 1F, BOPCItems.flowerBand, 3, false));
		}
	}
}
