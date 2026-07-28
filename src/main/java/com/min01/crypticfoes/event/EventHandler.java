package com.min01.crypticfoes.event;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.effect.CrypticEffects;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.entity.living.BumpyEntity;
import com.min01.crypticfoes.entity.living.HowlerEntity;
import com.min01.crypticfoes.item.CrypticItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.Instruments;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation;

@EventBusSubscriber(modid = CrypticFoes.MODID)
public class EventHandler
{
	@SubscribeEvent
	public static void onFMLCommonSetup(FMLCommonSetupEvent event)
	{
		CrypticEffects.init();
	}
	
    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) 
    {
    	event.put(CrypticEntities.HOWLER.get(), HowlerEntity.createAttributes().build());
    	event.put(CrypticEntities.BUMPY.get(), BumpyEntity.createAttributes().build());
    }
    
    @SubscribeEvent
    public static void onSpawnPlacementRegister(RegisterSpawnPlacementsEvent event)
    {
    	event.register(CrypticEntities.HOWLER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, HowlerEntity::checkHowlerSpawnRules, Operation.AND);
    	event.register(CrypticEntities.BUMPY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BumpyEntity::checkBumpySpawnRules, Operation.AND);
    }
    
    @SubscribeEvent
    public static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) 
    {
    	ResourceKey<CreativeModeTab> tabKey = event.getTabKey();
    	if(tabKey == CreativeModeTabs.INGREDIENTS)
    	{
    		event.insertAfter(Items.STRING.getDefaultInstance(), CrypticItems.HOWLER_MEMBRANE.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    		event.insertAfter(Items.HONEYCOMB.getDefaultInstance(), CrypticItems.SILENCING_BLEND.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.FOOD_AND_DRINKS)
    	{
    		event.insertAfter(Items.RABBIT_STEW.getDefaultInstance(), CrypticItems.CAVE_SALAD.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.TOOLS_AND_UTILITIES)
    	{
    		event.insertAfter(InstrumentItem.create(Items.GOAT_HORN, BuiltInRegistries.INSTRUMENT.getHolderOrThrow(Instruments.DREAM_GOAT_HORN)), CrypticItems.MONSTROUS_HORN.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.COMBAT)
    	{
    		event.insertAfter(Items.DIAMOND_HORSE_ARMOR.getDefaultInstance(), CrypticItems.MONSTROUS_HORN.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.FUNCTIONAL_BLOCKS)
    	{
    		event.insertBefore(Items.PIGLIN_HEAD.getDefaultInstance(), CrypticItems.HOWLER_HEAD.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.SPAWN_EGGS)
    	{
    		event.insertAfter(Items.HORSE_SPAWN_EGG.getDefaultInstance(), CrypticItems.HOWLER_SPAWN_EGG.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.REDSTONE_BLOCKS)
    	{
    		event.insertAfter(Items.ARMOR_STAND.getDefaultInstance(), CrypticItems.SCREAMER.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    }
}
