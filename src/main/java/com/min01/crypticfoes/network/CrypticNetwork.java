package com.min01.crypticfoes.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class CrypticNetwork
{
	public static final String PROTOCOL_VERSION = "1";

	public static void registerMessages(RegisterPayloadHandlersEvent event)
	{
		PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
		registrar.playToServer(UpdateModelPositionPacket.TYPE, UpdateModelPositionPacket.STREAM_CODEC, UpdateModelPositionPacket::handle);
		registrar.playToClient(AddSilencingParticlePacket.TYPE, AddSilencingParticlePacket.STREAM_CODEC, AddSilencingParticlePacket::handle);
		registrar.playToClient(UpdateSilencedBlocksPacket.TYPE, UpdateSilencedBlocksPacket.STREAM_CODEC, UpdateSilencedBlocksPacket::handle);
		registrar.playToClient(UpdateStunnedEffectPacket.TYPE, UpdateStunnedEffectPacket.STREAM_CODEC, UpdateStunnedEffectPacket::handle);
		registrar.playToClient(UpdateRollingCapabilityPacket.TYPE, UpdateRollingCapabilityPacket.STREAM_CODEC, UpdateRollingCapabilityPacket::handle);
		registrar.playToClient(UpdateRollingSpeedPacket.TYPE, UpdateRollingSpeedPacket.STREAM_CODEC, UpdateRollingSpeedPacket::handle);
	}

	public static void sendToServer(CustomPacketPayload payload)
	{
		PacketDistributor.sendToServer(payload);
	}

	public static void sendNonLocal(CustomPacketPayload payload, ServerPlayer player)
	{
		PacketDistributor.sendToPlayer(player, payload);
	}

	public static void sendToAll(CustomPacketPayload payload)
	{
		PacketDistributor.sendToAllPlayers(payload);
	}

	public static void sendToTrackingAndSelf(Entity entity, CustomPacketPayload payload)
	{
		PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, payload);
	}
}
