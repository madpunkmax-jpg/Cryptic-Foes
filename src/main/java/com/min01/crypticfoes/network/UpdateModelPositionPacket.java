package com.min01.crypticfoes.network;

import java.util.UUID;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.entity.IAnimatable;
import com.min01.crypticfoes.util.CrypticUtil;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateModelPositionPacket(UUID entityUUID, Vec3 pos, String partName) implements CustomPacketPayload
{
	public static final Type<UpdateModelPositionPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CrypticFoes.MODID, "update_model_position"));

	private static final StreamCodec<ByteBuf, Vec3> VEC3_STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.DOUBLE, Vec3::x,
			ByteBufCodecs.DOUBLE, Vec3::y,
			ByteBufCodecs.DOUBLE, Vec3::z,
			Vec3::new);

	public static final StreamCodec<ByteBuf, UpdateModelPositionPacket> STREAM_CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, UpdateModelPositionPacket::entityUUID,
			VEC3_STREAM_CODEC, UpdateModelPositionPacket::pos,
			ByteBufCodecs.STRING_UTF8, UpdateModelPositionPacket::partName,
			UpdateModelPositionPacket::new);

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

	public static void handle(UpdateModelPositionPacket message, IPayloadContext context)
	{
		context.enqueueWork(() ->
		{
			ServerPlayer sender = (ServerPlayer) context.player();
			Entity entity = CrypticUtil.getEntityByUUID(sender.level(), message.entityUUID);
			if(entity instanceof IAnimatable mob)
			{
				mob.getModelPositions().putModelPos(message.partName, message.pos);
			}
		});
	}
}
