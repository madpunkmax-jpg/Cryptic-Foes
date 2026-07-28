package com.min01.crypticfoes.network;

import java.util.UUID;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.capabilties.CrypticCapabilities;
import com.min01.crypticfoes.capabilties.IRollingCapability;
import com.min01.crypticfoes.util.CrypticUtil;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateRollingCapabilityPacket(UUID entityUUID, boolean isRolling, int rollingTick, float rollingYaw) implements CustomPacketPayload
{
	public static final Type<UpdateRollingCapabilityPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CrypticFoes.MODID, "update_rolling_capability"));

	public static final StreamCodec<ByteBuf, UpdateRollingCapabilityPacket> STREAM_CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, UpdateRollingCapabilityPacket::entityUUID,
			ByteBufCodecs.BOOL, UpdateRollingCapabilityPacket::isRolling,
			ByteBufCodecs.VAR_INT, UpdateRollingCapabilityPacket::rollingTick,
			ByteBufCodecs.FLOAT, UpdateRollingCapabilityPacket::rollingYaw,
			UpdateRollingCapabilityPacket::new);

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

	public static void handle(UpdateRollingCapabilityPacket message, IPayloadContext context)
	{
		context.enqueueWork(() ->
		{
			CrypticUtil.getClientLevel(t ->
			{
				Entity entity = CrypticUtil.getEntityByUUID(t, message.entityUUID);
				IRollingCapability cap = entity.getData(CrypticCapabilities.ROLLING);
				cap.setRolling(message.isRolling);
				cap.setRollingTick(message.rollingTick);
				cap.setRollingYaw(message.rollingYaw);
			});
		});
	}
}
