package com.min01.crypticfoes.network;

import java.util.UUID;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.effect.CrypticEffects;
import com.min01.crypticfoes.util.CrypticUtil;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateStunnedEffectPacket(UUID entityUUID, int amplifier, int duration, boolean remove) implements CustomPacketPayload
{
	public static final Type<UpdateStunnedEffectPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CrypticFoes.MODID, "update_stunned_effect"));

	public static final StreamCodec<ByteBuf, UpdateStunnedEffectPacket> STREAM_CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, UpdateStunnedEffectPacket::entityUUID,
			ByteBufCodecs.VAR_INT, UpdateStunnedEffectPacket::amplifier,
			ByteBufCodecs.VAR_INT, UpdateStunnedEffectPacket::duration,
			ByteBufCodecs.BOOL, UpdateStunnedEffectPacket::remove,
			UpdateStunnedEffectPacket::new);

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

	public static void handle(UpdateStunnedEffectPacket message, IPayloadContext context)
	{
		context.enqueueWork(() ->
		{
			CrypticUtil.getClientLevel(level ->
			{
				Entity entity = CrypticUtil.getEntityByUUID(level, message.entityUUID);
				if(entity instanceof LivingEntity living)
				{
					if(!message.remove)
					{
						living.addEffect(new MobEffectInstance(CrypticEffects.STUNNED, message.duration, message.amplifier));
					}
					else if(living.hasEffect(CrypticEffects.STUNNED))
					{
						living.removeEffect(CrypticEffects.STUNNED);
					}
				}
			});
		});
	}
}
