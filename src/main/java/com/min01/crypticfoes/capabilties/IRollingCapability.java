package com.min01.crypticfoes.capabilties;

import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

public interface IRollingCapability extends INBTSerializable<CompoundTag>
{
	void tick();
	
	void setRolling(boolean value);
	
	boolean isRolling();
	
	float getRollingYaw();
	
	void setRollingTick(int tick);
	
	int getRollingTick();
	
	void setRollingYaw(float yaw);
	
	void setRollingSpeed(float speed);
	
	float getRollingSpeed();
}
