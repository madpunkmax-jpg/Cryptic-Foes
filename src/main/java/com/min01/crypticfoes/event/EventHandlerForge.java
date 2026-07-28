package com.min01.crypticfoes.event;

import java.util.List;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.advancements.CrypticCriteriaTriggers;
import com.min01.crypticfoes.capabilties.CrypticCapabilities;
import com.min01.crypticfoes.effect.CrypticEffects;
import com.min01.crypticfoes.entity.AbstractAnimatableMonster;
import com.min01.crypticfoes.entity.living.BumpyEntity;
import com.min01.crypticfoes.entity.living.HowlerEntity;
import com.min01.crypticfoes.network.CrypticNetwork;
import com.min01.crypticfoes.network.UpdateStunnedEffectPacket;
import com.min01.crypticfoes.sound.CrypticSounds;
import com.min01.crypticfoes.util.CrypticUtil;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = CrypticFoes.MODID)
public class EventHandlerForge
{
	@SubscribeEvent
	public static void onPlayLevelSoundAtPosition(PlayLevelSoundEvent.AtPosition event)
	{
		Holder<SoundEvent> sound = event.getSound();
		Level level = event.getLevel();
		BlockPos blockPos = BlockPos.containing(event.getPosition());
		if(CrypticUtil.isBlockSilenced(level, blockPos))
		{
			event.setCanceled(true);
		}
		else if(sound != null);
		{
			for(Entity entity : CrypticUtil.getAllEntities(level))
			{
				if(sound.value() != SoundEvents.BELL_BLOCK || !blockPos.closerToCenterThan(entity.position(), 40) || !(entity instanceof HowlerEntity howler) || !howler.isHowlerSleeping() || howler.getAnimationState() != 1 || howler.level.dimension() != level.dimension())
				{
					continue;
				}
				if(!CrypticUtil.isBlockSilenced(level, blockPos))
				{
		    		howler.awake();
				}
			}
		}
	}

	@SubscribeEvent
	public static void onPlayLevelSoundAtEntity(PlayLevelSoundEvent.AtEntity event)
	{
		Holder<SoundEvent> sound = event.getSound();
		Level level = event.getLevel();
		BlockPos blockPos = event.getEntity().blockPosition();
		if(sound != null);
		{
			for(Entity entity : CrypticUtil.getAllEntities(level))
			{
				if(!sound.value().getLocation().toString().contains("goat_horn") || !blockPos.closerToCenterThan(entity.position(), 40) || !(entity instanceof HowlerEntity howler) || !howler.isHowlerSleeping() || howler.getAnimationState() != 1 || howler.level.dimension() != level.dimension())
				{
					continue;
				}
	    		howler.awake();
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onLivingDeath(LivingDeathEvent event)
	{
		LivingEntity living = event.getEntity();
		DamageSource source = event.getSource();
		Entity entity = source.getEntity();
		if(entity instanceof ServerPlayer player && living instanceof AbstractAnimatableMonster)
		{
			if(!CrypticUtil.isDone(player, "minecraft:adventure/kill_a_mob"))
			{
				CrypticUtil.awardAdvancement(player, "minecraft:adventure/kill_a_mob");
			}
		}
	}

	@SubscribeEvent
	public static void onShieldBlock(LivingShieldBlockEvent event)
	{
		DamageSource source = event.getDamageSource();
		Entity entity = source.getDirectEntity();
		if(entity instanceof BumpyEntity bumpy && event.getBlocked())
		{
			bumpy.stun();
		}
	}

	@SubscribeEvent
	public static void onLivingFall(LivingFallEvent event)
	{
		if(event.getEntity() instanceof Player player && !player.level().isClientSide)
		{
			if(event.getDistance() > 3.0F)
			{
				wakeNearbySleepingHowlers(player.level(), player.blockPosition(), 12.0D);
			}
			else if(!player.isDiscrete())
			{
				wakeNearbySleepingHowlers(player.level(), player.blockPosition(), 6.0D);
			}
		}
	}

	@SubscribeEvent
	public static void onBlockBreak(BlockEvent.BreakEvent event)
	{
		if(!event.getLevel().isClientSide())
		{
			wakeNearbySleepingHowlers((Level) event.getLevel(), event.getPos(), 12.0D);
		}
	}

	private static void wakeNearbySleepingHowlers(Level level, BlockPos pos, double radius)
	{
		List<HowlerEntity> howlers = level.getEntitiesOfClass(HowlerEntity.class, new AABB(pos).inflate(radius), HowlerEntity::isHowlerSleeping);
		howlers.forEach(HowlerEntity::awake);
	}

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event)
	{
		Player player = event.getEntity();
		if(player.level().isClientSide)
		{
			return;
		}
		player.getData(CrypticCapabilities.ROLLING).tick();
	}

	@SubscribeEvent
	public static void onLevelTick(LevelTickEvent.Post event)
	{
		CrypticUtil.removeSilencedBlocks(event.getLevel());
	}

	@SubscribeEvent
	public static void onLivingKnockback(LivingKnockBackEvent event)
	{
		LivingEntity entity = event.getEntity();
		if(entity.getData(CrypticCapabilities.ROLLING).isRolling())
		{
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onLivingDamage(LivingDamageEvent.Pre event)
	{
		LivingEntity entity = event.getEntity();
		if(entity.getData(CrypticCapabilities.ROLLING).isRolling())
		{
			event.setNewDamage(event.getNewDamage() * 0.7F);
		}
		if(entity.hasEffect(CrypticEffects.STUNNED))
		{
			entity.removeEffect(CrypticEffects.STUNNED);
			if(!entity.level.isClientSide)
	    	{
	    		CrypticNetwork.sendToAll(new UpdateStunnedEffectPacket(entity.getUUID(), 0, 0, true));
	    	}
		}
	}

    @SubscribeEvent
    public static void onMobEffectAdded(MobEffectEvent.Added event)
    {
    	LivingEntity living = event.getEntity();
    	MobEffectInstance instance = event.getEffectInstance();
    	if(instance != null && instance.getEffect() == CrypticEffects.STUNNED && !living.level.isClientSide)
    	{
    		CrypticNetwork.sendToAll(new UpdateStunnedEffectPacket(living.getUUID(), instance.getAmplifier(), instance.getDuration(), false));
    	}
    }

    @SubscribeEvent
    public static void onMobEffectRemove(MobEffectEvent.Remove event)
    {
    	LivingEntity living = event.getEntity();
    	MobEffectInstance instance = event.getEffectInstance();
    	if(instance != null && instance.getEffect() == CrypticEffects.STUNNED && !living.level.isClientSide)
    	{
    		CrypticNetwork.sendToAll(new UpdateStunnedEffectPacket(living.getUUID(), instance.getAmplifier(), instance.getDuration(), true));
    	}
    }

    @SubscribeEvent
    public static void onMobEffectExpired(MobEffectEvent.Expired event)
    {
    	LivingEntity living = event.getEntity();
    	MobEffectInstance instance = event.getEffectInstance();
    	if(instance != null && instance.getEffect() == CrypticEffects.STUNNED && !living.level.isClientSide)
    	{
    		CrypticNetwork.sendToAll(new UpdateStunnedEffectPacket(living.getUUID(), instance.getAmplifier(), instance.getDuration(), true));
    	}
    }

	@SubscribeEvent
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event)
	{
		LivingEntity entity = event.getEntity();
		if(entity.hasEffect(CrypticEffects.STUNNED))
		{
			event.setCanceled(true);
		}
		if(entity.getData(CrypticCapabilities.ROLLING).isRolling())
		{
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event)
	{
		Player player = event.getEntity();
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		ItemStack stack = event.getItemStack();
		if(player.hasEffect(CrypticEffects.STUNNED))
		{
			event.setCanceled(true);
		}
		if(player.getData(CrypticCapabilities.ROLLING).isRolling())
		{
			event.setCanceled(true);
		}
		if(CrypticUtil.isBlockSilenced(level, pos))
		{
			if(player instanceof ServerPlayer serverPlayer)
			{
				CrypticCriteriaTriggers.ITEM_USED_ON_SILENCED_BLOCK.get().trigger(serverPlayer, pos, stack);
			}
			if(stack.canPerformAction(ItemAbilities.AXE_WAX_OFF))
			{
				CrypticUtil.removeSilencedBlock(level, pos);
				BlockState state = level.getBlockState(pos);
				if(player instanceof ServerPlayer serverPlayer)
				{
					CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
				}
				level.playSound(player, pos, CrypticSounds.SILENCING_BLEND_OFF.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
				level.levelEvent(player, 3004, pos, 0);
				level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
				stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
				player.swing(event.getHand());
				event.setCanceled(true);
				event.setCancellationResult(InteractionResult.sidedSuccess(player.level.isClientSide));
			}
		}
	}
}
