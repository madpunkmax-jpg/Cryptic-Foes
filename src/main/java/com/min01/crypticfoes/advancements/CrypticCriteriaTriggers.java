package com.min01.crypticfoes.advancements;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.advancements.criterion.ItemUsedOnSilencedLocationTrigger;
import com.min01.crypticfoes.advancements.criterion.SilencingBlendTrigger;
import com.min01.crypticfoes.advancements.criterion.StunningSpeechTrigger;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticCriteriaTriggers
{
	public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, CrypticFoes.MODID);

	public static final DeferredHolder<CriterionTrigger<?>, ItemUsedOnSilencedLocationTrigger> ITEM_USED_ON_SILENCED_BLOCK = TRIGGERS.register("item_used_on_silenced_block", ItemUsedOnSilencedLocationTrigger::new);
	public static final DeferredHolder<CriterionTrigger<?>, StunningSpeechTrigger> STUNNING_SPEECH = TRIGGERS.register("stunning_speech", StunningSpeechTrigger::new);
	public static final DeferredHolder<CriterionTrigger<?>, SilencingBlendTrigger> SILENCING_BLEND = TRIGGERS.register("silencing_blend", SilencingBlendTrigger::new);
}
