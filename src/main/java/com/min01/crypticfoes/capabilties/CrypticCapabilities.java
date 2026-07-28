package com.min01.crypticfoes.capabilties;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class CrypticCapabilities
{
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, CrypticFoes.MODID);

	public static final DeferredHolder<AttachmentType<?>, AttachmentType<RollingCapabilityImpl>> ROLLING = ATTACHMENT_TYPES.register("rolling",
			() -> AttachmentType.serializable((IAttachmentHolder holder) -> new RollingCapabilityImpl((Entity) holder)).build());
}
