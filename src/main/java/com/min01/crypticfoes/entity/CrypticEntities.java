package com.min01.crypticfoes.entity;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.entity.living.BumpyEntity;
import com.min01.crypticfoes.entity.living.HowlerEntity;
import com.min01.crypticfoes.entity.projectile.BallEntity;
import com.min01.crypticfoes.entity.projectile.HowlerScreamEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticEntities
{
	public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, CrypticFoes.MODID);

	public static final DeferredHolder<EntityType<?>, EntityType<HowlerEntity>> HOWLER = registerEntity("howler", createBuilder(HowlerEntity::new, MobCategory.MONSTER).sized(0.75F, 2.625F));
	public static final DeferredHolder<EntityType<?>, EntityType<BumpyEntity>> BUMPY = registerEntity("bumpy", createBuilder(BumpyEntity::new, MobCategory.CREATURE).sized(1.0F, 1.3125F));

	public static final DeferredHolder<EntityType<?>, EntityType<HowlerScreamEntity>> HOWLER_SCREAM = registerEntity("howler_scream", createBuilder(HowlerScreamEntity::new, MobCategory.MISC).sized(0.5F, 0.5F));
	public static final DeferredHolder<EntityType<?>, EntityType<BallEntity>> BALL = registerEntity("ball", createBuilder(BallEntity::new, MobCategory.MISC).sized(0.625F, 0.625F));

	public static final DeferredHolder<EntityType<?>, EntityType<CameraShakeEntity>> CAMERA_SHAKE = registerEntity("camera_shake", EntityType.Builder.<CameraShakeEntity>of(CameraShakeEntity::new, MobCategory.MISC).sized(0.0F, 0.0F));

	public static <T extends Entity> EntityType.Builder<T> createBuilder(EntityType.EntityFactory<T> factory, MobCategory category)
	{
		return EntityType.Builder.<T>of(factory, category);
	}

	public static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> registerEntity(String name, EntityType.Builder<T> builder)
	{
		return ENTITY_TYPES.register(name, () -> builder.build(ResourceLocation.fromNamespaceAndPath(CrypticFoes.MODID, name).toString()));
	}
}
