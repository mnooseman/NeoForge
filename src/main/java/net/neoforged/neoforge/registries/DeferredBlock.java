/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/// Special [DeferredHolder] for [`Blocks`][Block] that implements [ItemLike].
///
/// @param <T> The specific [Block] type.
public class DeferredBlock<T extends Block> extends DeferredHolder<Block, T> implements ItemLike {
    /// Creates a new [ItemStack] with a default size of 1 from this [Block]
    public ItemStack toStack() {
        return toStack(1);
    }

    /// Creates a new [ItemStack] with the given size from this [Block]
    ///
    /// @param count The size of the stack to create
    public ItemStack toStack(int count) {
        ItemStack stack = asItem().getDefaultInstance();
        if (stack.isEmpty()) throw new IllegalStateException("Block does not have a corresponding item: " + this.key);
        stack.setCount(count);
        return stack;
    }

    /// Creates a new [DeferredHolder] targeting the [Block] with the specified name.
    ///
    /// @param <T> The type of the target [Block].
    /// @param key The name of the target [Block].
    public static <T extends Block> DeferredBlock<T> createBlock(Identifier key) {
        return createBlock(ResourceKey.create(Registries.BLOCK, key));
    }

    /// Creates a new [DeferredHolder] targeting the specified [Block].
    ///
    /// @param <T> The type of the target [Block].
    /// @param key The resource key of the target [Block].
    public static <T extends Block> DeferredBlock<T> createBlock(ResourceKey<Block> key) {
        return new DeferredBlock<>(key);
    }

    protected DeferredBlock(ResourceKey<Block> key) {
        super(key);
    }

    @Override
    public Item asItem() {
        return get().asItem();
    }
}
