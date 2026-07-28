package com.min01.crypticfoes.misc;

import java.util.List;
import java.util.Map;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.item.CrypticItems;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticArmorMaterials
{
	public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, CrypticFoes.MODID);

	public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ROLLING = ARMOR_MATERIALS.register("rolling", () -> new ArmorMaterial(
			Map.of(
					ArmorItem.Type.HELMET, 1,
					ArmorItem.Type.CHESTPLATE, 3,
					ArmorItem.Type.LEGGINGS, 5,
					ArmorItem.Type.BOOTS, 2
			),
			25,
			SoundEvents.ARMOR_EQUIP_GOLD,
			() -> Ingredient.of(CrypticItems.STURDY_SHELL.get()),
			List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CrypticFoes.MODID, "rolling"))),
			0.0F,
			0.0F
	));
}
