package com.min01.crypticfoes.misc;

import net.minecraft.world.level.block.SkullBlock;

public enum CrypticSkullTypes implements SkullBlock.Type
{
	HOWLER;

	@Override
	public String getSerializedName()
	{
		return this.name().toLowerCase();
	}
}
