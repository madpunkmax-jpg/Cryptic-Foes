package com.min01.crypticfoes.block;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.blockentity.CrypticSkullBlockEntity;
import com.min01.crypticfoes.blockentity.ScreamerBlockEntity;
import com.min01.crypticfoes.misc.CrypticSkullTypes;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticBlocks
{
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CrypticFoes.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CrypticFoes.MODID);

    public static final DeferredBlock<Block> SCREAMER = BLOCKS.register("screamer", () -> new ScreamerBlock());

    public static final DeferredBlock<Block> SILENCING_BLEND_BLOCK = BLOCKS.register("silencing_blend_block", () -> new Block(BlockBehaviour.Properties.ofLegacyCopy(Blocks.HONEYCOMB_BLOCK)));
    public static final DeferredBlock<Block> HOWLER_MEMBRANE_BLOCK = BLOCKS.register("howler_membrane_block", () -> new Block(BlockBehaviour.Properties.ofLegacyCopy(Blocks.HONEYCOMB_BLOCK)));

    public static final DeferredBlock<Block> HOWLER_HEAD = BLOCKS.register("howler_head", () -> new CrypticSkullBlock(CrypticSkullTypes.HOWLER, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.CUSTOM_HEAD).strength(1.0F).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> HOWLER_WALL_HEAD = BLOCKS.register("howler_wall_head", () -> new CrypticWallSkullBlock(CrypticSkullTypes.HOWLER, BlockBehaviour.Properties.of().strength(1.0F).lootFrom(() -> HOWLER_HEAD.get()).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<Block> WEIGHT_BLOCK = BLOCKS.register("weight_block", () -> new WeightBlock(BlockBehaviour.Properties.ofLegacyCopy(Blocks.ANVIL).pushReaction(PushReaction.NORMAL).sound(SoundType.METAL)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrypticSkullBlockEntity>> CRYPTIC_SKULL_BLOCK_ENTITY = BLOCK_ENTITIES.register("cryptic_skull", () -> BlockEntityType.Builder.of(CrypticSkullBlockEntity::new, CrypticBlocks.HOWLER_HEAD.get(), CrypticBlocks.HOWLER_WALL_HEAD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ScreamerBlockEntity>> SCREAMER_BLOCK_ENTITY = BLOCK_ENTITIES.register("screamer", () -> BlockEntityType.Builder.of(ScreamerBlockEntity::new, CrypticBlocks.SCREAMER.get()).build(null));
}
