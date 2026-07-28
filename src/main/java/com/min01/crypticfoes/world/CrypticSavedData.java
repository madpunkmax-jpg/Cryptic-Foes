package com.min01.crypticfoes.world;

import java.util.ArrayList;
import java.util.List;

import com.min01.crypticfoes.network.CrypticNetwork;
import com.min01.crypticfoes.network.UpdateSilencedBlocksPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

public class CrypticSavedData extends SavedData
{
	public static final String NAME = "cryptic_foes_data";
	
	private final List<BlockPos> blocks = new ArrayList<BlockPos>();
	
    public static CrypticSavedData get(Level level)
    {
        if(level instanceof ServerLevel serverLevel)
        {
            DimensionDataStorage storage = serverLevel.getDataStorage();
            SavedData.Factory<CrypticSavedData> factory = new SavedData.Factory<>(CrypticSavedData::new, (tag, provider) -> load(serverLevel, tag));
            CrypticSavedData data = storage.computeIfAbsent(factory, NAME);
            return data;
        }
        return null;
    }

    public static CrypticSavedData load(ServerLevel level, CompoundTag nbt) 
    {
    	CrypticSavedData data = new CrypticSavedData();
    	ListTag blocks = nbt.getList("Blocks", Tag.TAG_INT_ARRAY);
		for(int i = 0; i < blocks.size(); ++i)
		{
			int[] arr = ((IntArrayTag) blocks.get(i)).getAsIntArray();
			BlockPos pos = new BlockPos(arr[0], arr[1], arr[2]);
			BlockState state = level.getBlockState(pos);
			if(!state.isAir())
			{
				data.setBlockSilence(pos);
			}
		}
    	return data;
    }
	
	@Override
	public CompoundTag save(CompoundTag nbt, HolderLookup.Provider provider)
	{
		ListTag blocks = new ListTag();
		this.blocks.forEach(t -> 
		{
			blocks.add(NbtUtils.writeBlockPos(t));
		});
		nbt.put("Blocks", blocks);
		return nbt;
	}
	
	public void setBlockSilence(BlockPos pos)
	{
		this.blocks.add(pos);
		CrypticNetwork.sendToAll(new UpdateSilencedBlocksPacket(pos));
		this.setDirty();
	}
	
	public boolean isBlockSilenced(BlockPos pos)
	{
		return this.blocks.contains(pos);
	}
	
	public List<BlockPos> getSilencedBlocks()
	{
		return this.blocks;
	}
}
