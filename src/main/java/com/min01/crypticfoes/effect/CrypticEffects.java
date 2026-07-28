package com.min01.crypticfoes.effect;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticEffects
{
	public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CrypticFoes.MODID);
	public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, CrypticFoes.MODID);

	public static final DeferredHolder<MobEffect, MobEffect> STUNNED = MOB_EFFECTS.register("stunned", () -> new StunnedEffect());

	public static void init()
	{

	}
}
