package com.min01.crypticfoes.network;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.util.CrypticUtil;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateSilencedBlocksPacket(BlockPos pos) implements CustomPacketPayload
{
	public static final Type<UpdateSilencedBlocksPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CrypticFoes.MODID, "update_silenced_blocks"));

	public static final StreamCodec<ByteBuf, UpdateSilencedBlocksPacket> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, UpdateSilencedBlocksPacket::pos,
			UpdateSilencedBlocksPacket::new);

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

	public static void handle(UpdateSilencedBlocksPacket message, IPayloadContext context)
	{
		context.enqueueWork(() ->
		{
			if(!CrypticUtil.SILENCED_BLOCKS.contains(message.pos))
			{
				CrypticUtil.SILENCED_BLOCKS.add(message.pos);
			}
		});
	}
}
