package com.min01.crypticfoes.network;

import java.util.UUID;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.capabilties.CrypticCapabilities;
import com.min01.crypticfoes.util.CrypticUtil;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateRollingSpeedPacket(UUID entityUUID, float rollingSpeed) implements CustomPacketPayload
{
	public static final Type<UpdateRollingSpeedPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CrypticFoes.MODID, "update_rolling_speed"));

	public static final StreamCodec<ByteBuf, UpdateRollingSpeedPacket> STREAM_CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, UpdateRollingSpeedPacket::entityUUID,
			ByteBufCodecs.FLOAT, UpdateRollingSpeedPacket::rollingSpeed,
			UpdateRollingSpeedPacket::new);

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

	public static void handle(UpdateRollingSpeedPacket message, IPayloadContext context)
	{
		context.enqueueWork(() ->
		{
			CrypticUtil.getClientLevel(t ->
			{
				Entity entity = CrypticUtil.getEntityByUUID(t, message.entityUUID);
				entity.getData(CrypticCapabilities.ROLLING).setRollingSpeed(message.rollingSpeed);
			});
		});
	}
}
