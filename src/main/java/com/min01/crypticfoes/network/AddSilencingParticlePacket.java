package com.min01.crypticfoes.network;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.particle.CrypticParticles;
import com.min01.crypticfoes.util.CrypticUtil;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.valueproviders.UniformInt;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AddSilencingParticlePacket(BlockPos blockPos) implements CustomPacketPayload
{
	public static final Type<AddSilencingParticlePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CrypticFoes.MODID, "add_silencing_particle"));

	public static final StreamCodec<ByteBuf, AddSilencingParticlePacket> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, AddSilencingParticlePacket::blockPos,
			AddSilencingParticlePacket::new);

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

	public static void handle(AddSilencingParticlePacket message, IPayloadContext context)
	{
		context.enqueueWork(() ->
		{
			CrypticUtil.getClientLevel(t ->
			{
	            ParticleUtils.spawnParticlesOnBlockFaces(t, message.blockPos, CrypticParticles.SILENCING.get(), UniformInt.of(3, 5));
			});
		});
	}
}
