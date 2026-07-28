package com.min01.crypticfoes.particle;

import com.min01.crypticfoes.CrypticFoes;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticParticles
{
	public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, CrypticFoes.MODID);

	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BRANCHER_EXPLOSION = PARTICLES.register("brancher_explosion", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BRANCHER_EXPLOSION_SEED = PARTICLES.register("brancher_explosion_seed", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SILENCING = PARTICLES.register("silencing", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HOWLER_SHOCKWAVE = PARTICLES.register("howler_shockwave", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> STUNNED = PARTICLES.register("stunned", () -> new SimpleParticleType(false));

	public static final DeferredHolder<ParticleType<?>, ParticleType<BlockParticleOption>> DUST_PILLAR = PARTICLES.register("dust_pillar", () -> new ParticleType<BlockParticleOption>(false)
	{
        @Override
        public MapCodec<BlockParticleOption> codec()
        {
            return BlockParticleOption.codec(DUST_PILLAR.get());
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, BlockParticleOption> streamCodec()
        {
            return BlockParticleOption.streamCodec(DUST_PILLAR.get());
        }
    });
}
