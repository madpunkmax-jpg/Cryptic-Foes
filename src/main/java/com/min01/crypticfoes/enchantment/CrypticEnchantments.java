package com.min01.crypticfoes.enchantment;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

/**
 * Enchantments became data-driven registry entries in 1.21 (JSON under
 * data/crypticfoes/enchantment/, see AccelerateEnchantment/MobilityEnchantment/PatienceEnchantment
 * replacements there). There's no compile-time Enchantment instance to register anymore, only
 * ResourceKeys to look the datapack-loaded Holder up by.
 */
public class CrypticEnchantments
{
	public static final ResourceKey<Enchantment> PATIENCE = key("patience");
	public static final ResourceKey<Enchantment> ACCELERATE = key("accelerate");
	public static final ResourceKey<Enchantment> MOBILITY = key("mobility");

	private static ResourceKey<Enchantment> key(String name)
	{
		return ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(CrypticFoes.MODID, name));
	}

	public static void addRollingChestplateEnchantsToCreativeTab(HolderLookup.Provider registries, CreativeModeTab.Output output)
	{
		HolderLookup.RegistryLookup<Enchantment> enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT);
		addEnchantedBook(enchantments, output, PATIENCE);
		addEnchantedBook(enchantments, output, ACCELERATE);
		addEnchantedBook(enchantments, output, MOBILITY);
	}

	private static void addEnchantedBook(HolderLookup.RegistryLookup<Enchantment> enchantments, CreativeModeTab.Output output, ResourceKey<Enchantment> key)
	{
		Holder<Enchantment> holder = enchantments.getOrThrow(key);
		output.accept(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(holder, holder.value().getMaxLevel())));
	}
}
