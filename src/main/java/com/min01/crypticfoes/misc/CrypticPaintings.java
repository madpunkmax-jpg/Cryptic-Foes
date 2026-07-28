package com.min01.crypticfoes.misc;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.decoration.PaintingVariant;

/**
 * Painting variants became data-driven registry entries in 1.21 (JSON under
 * data/crypticfoes/painting_variant/). There's no compile-time PaintingVariant instance to
 * register anymore, only ResourceKeys to look the datapack-loaded Holder up by.
 */
public class CrypticPaintings
{
    public static final ResourceKey<PaintingVariant> MOUNTAIN_HOLDER_KEY = key("mountain_holder");
    public static final ResourceKey<PaintingVariant> DWELLERS_KEY = key("dwellers");
    public static final ResourceKey<PaintingVariant> RESIN_KEY = key("resin");

    private static ResourceKey<PaintingVariant> key(String name)
    {
        return ResourceKey.create(Registries.PAINTING_VARIANT, ResourceLocation.fromNamespaceAndPath(CrypticFoes.MODID, name));
    }
}
