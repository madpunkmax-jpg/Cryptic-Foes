package com.min01.crypticfoes.item;

import com.min01.crypticfoes.advancements.CrypticCriteriaTriggers;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.entity.projectile.HowlerScreamEntity;
import com.min01.crypticfoes.sound.CrypticSounds;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public class MonstrousHornItem extends Item
{
	public MonstrousHornItem()
	{
		super(new Item.Properties().stacksTo(1));
	}
	
	@Override
	public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand)
	{
		ItemStack stack = pPlayer.getItemInHand(pUsedHand);
		boolean isScream = isScream(stack);
		if(!isScream)
		{
			pPlayer.startUsingItem(pUsedHand);
			return InteractionResultHolder.consume(stack);
		}
		return InteractionResultHolder.pass(stack);
	}
	
	@Override
	public void onUseTick(Level pLevel, LivingEntity pLivingEntity, ItemStack pStack, int pRemainingUseDuration)
	{
		if(pRemainingUseDuration % 10 == 0)
		{
			int charge = getHornCharge(pStack);
			if(charge < 6)
			{
				setHornCharge(pStack, charge + 1);
				setCurrentHornCharge(pStack, charge + 1);
				pLivingEntity.playSound(CrypticSounds.MONSTROUS_HORN_INHALE.get(), 1.0F, charge / 2.0F);
			}
		}
	}
	
	@Override
	public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) 
	{
		if(pEntity instanceof LivingEntity living)
		{
			if(living.isHolding(this))
			{
				boolean isScream = isScream(pStack);
				if(isScream)
				{
					int stunCount = getStunCount(pStack);
					int charge = getHornCharge(pStack);
					int chargeTick = getHornChargeTick(pStack);
					int tick = getScreamTick(pStack);
					if(chargeTick < charge * 3)
					{
						setScreamTick(pStack, tick + 1);
						if(tick % 2 == 0)
						{
							HowlerScreamEntity scream = new HowlerScreamEntity(CrypticEntities.HOWLER_SCREAM.get(), pLevel);
							scream.setOwner(pEntity);
							scream.setPos(pEntity.getEyePosition());
							scream.shootFromRotation(pEntity, pEntity.getXRot(), pEntity.getYRot(), 0.0F, 0.5F + (charge * 0.25F), 1.0F);
							scream.setNoGravity(true);
							scream.setStunDuration(charge * 20);
							scream.setRange(0.06F - (charge * 0.0005F));
							pLevel.addFreshEntity(scream);
							setHornChargeTick(pStack, chargeTick + 1);
							if(Math.random() <= 0.5F)
							{
								pEntity.playSound(CrypticSounds.MONSTROUS_HORN_SCREAM.get());
							}
						}
						if(stunCount >= 10 && pEntity instanceof ServerPlayer serverPlayer)
						{
							CrypticCriteriaTriggers.STUNNING_SPEECH.get().trigger(serverPlayer);
						}
					}
					else
					{
						reset(pStack, pEntity);
					}
				}
			}
			else if(getHornCharge(pStack) > 0)
			{
				reset(pStack, pEntity);
			}
		}
	}
	
	public static void reset(ItemStack stack, Entity entity)
	{
		setScream(stack, false);
		setScreamTick(stack, 0);
		setHornCharge(stack, 0);
		setCurrentHornCharge(stack, 0);
		setHornChargeTick(stack, 0);
		setStunCount(stack, 0);
		if(entity instanceof Player player)
		{
			player.getCooldowns().addCooldown(stack.getItem(), 140);
		}
	}

	@Override
	public void releaseUsing(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity, int pTimeCharged) 
	{
		int charge = getHornCharge(pStack);
		if(charge > 0)
		{
			setScream(pStack, true);
		}
	}
	
	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) 
	{
		return newStack.getItem() != this;
	}
	
    public static boolean isScream(ItemStack stack)
    {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean("isScream");
    }

    public static void setScream(ItemStack stack, boolean scream)
    {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean("isScream", scream));
    }

    public static int getStunCount(ItemStack stack)
    {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("StunCount");
    }

    public static void setStunCount(ItemStack stack, int tick)
    {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("StunCount", tick));
    }

    public static int getScreamTick(ItemStack stack)
    {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("ScreamTick");
    }

    public static void setScreamTick(ItemStack stack, int tick)
    {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("ScreamTick", tick));
    }

    public static int getHornChargeTick(ItemStack stack)
    {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("HornChargeTick");
    }

    public static void setHornChargeTick(ItemStack stack, int tick)
    {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("HornChargeTick", tick));
        if(tick % 3 == 0)
        {
        	setCurrentHornCharge(stack, getCurrentHornCharge(stack) - 1);
        }
    }

    public static int getCurrentHornCharge(ItemStack stack)
    {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("CurrentHornCharge");
    }

    public static void setCurrentHornCharge(ItemStack stack, int charge)
    {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("CurrentHornCharge", charge));
    }

    public static int getHornCharge(ItemStack stack)
    {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("HornCharge");
    }

    public static void setHornCharge(ItemStack stack, int charge)
    {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("HornCharge", charge));
    }
	
	@Override
	public UseAnim getUseAnimation(ItemStack pStack)
	{
		return UseAnim.TOOT_HORN;
	}
	
	@Override
	public int getUseDuration(ItemStack pStack, LivingEntity pEntity)
	{
		return 72000;
	}
}