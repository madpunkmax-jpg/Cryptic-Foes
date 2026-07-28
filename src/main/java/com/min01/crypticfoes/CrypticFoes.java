package com.min01.crypticfoes;

import com.min01.crypticfoes.advancements.CrypticCriteriaTriggers;
import com.min01.crypticfoes.block.CrypticBlocks;
import com.min01.crypticfoes.capabilties.CrypticCapabilities;
import com.min01.crypticfoes.effect.CrypticEffects;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.item.CrypticItems;
import com.min01.crypticfoes.misc.CrypticArmorMaterials;
import com.min01.crypticfoes.misc.CrypticCreativeTabs;
import com.min01.crypticfoes.misc.CrypticEntityDataSerializers;
import com.min01.crypticfoes.network.CrypticNetwork;
import com.min01.crypticfoes.particle.CrypticParticles;
import com.min01.crypticfoes.sound.CrypticSounds;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(CrypticFoes.MODID)
public class CrypticFoes
{
	public static final String MODID = "crypticfoes";

	public CrypticFoes(IEventBus bus)
	{
		CrypticEntities.ENTITY_TYPES.register(bus);
		CrypticItems.ITEMS.register(bus);
		CrypticEntityDataSerializers.SERIALIZERS.register(bus);
		CrypticEffects.MOB_EFFECTS.register(bus);
		CrypticEffects.POTIONS.register(bus);
		CrypticBlocks.BLOCKS.register(bus);
		CrypticBlocks.BLOCK_ENTITIES.register(bus);
		CrypticCreativeTabs.CREATIVE_MODE_TAB.register(bus);
		CrypticParticles.PARTICLES.register(bus);
		CrypticSounds.SOUNDS.register(bus);
		CrypticCapabilities.ATTACHMENT_TYPES.register(bus);
		CrypticCriteriaTriggers.TRIGGERS.register(bus);
		CrypticArmorMaterials.ARMOR_MATERIALS.register(bus);
		// CrypticEnchantments/CrypticPaintings no longer register through a DeferredRegister:
		// both are data-driven (data/crypticfoes/enchantment|painting_variant/*.json) since 1.21,
		// see CrypticEnchantments.java/CrypticPaintings.java

		bus.addListener(CrypticNetwork::registerMessages);
	}
}
