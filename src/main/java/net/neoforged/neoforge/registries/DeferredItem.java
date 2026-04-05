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

/// Special [DeferredHolder] for [`Items`][Item] that implements [ItemLike].
///
/// @param <T> The specific [Item] type.
public class DeferredItem<T extends Item> extends DeferredHolder<Item, T> implements ItemLike {
    /// Creates a new [ItemStack] with a default size of 1 from this [Item]
    public ItemStack toStack() {
        return toStack(1);
    }

    /// Creates a new [ItemStack] with the given size from this [Item]
    ///
    /// @param count The size of the stack to create
    public ItemStack toStack(int count) {
        ItemStack stack = asItem().getDefaultInstance();
        if (stack.isEmpty()) throw new IllegalStateException("Obtained empty item stack; incorrect getDefaultInstance() call?");
        stack.setCount(count);
        return stack;
    }

    /// Creates a new [DeferredHolder] targeting the [Item] with the specified name.
    ///
    /// @param <T> The type of the target [Item].
    /// @param key The name of the target [Item].
    public static <T extends Item> DeferredItem<T> createItem(Identifier key) {
        return createItem(ResourceKey.create(Registries.ITEM, key));
    }

    /// Creates a new [DeferredHolder] targeting the specified [Item].
    ///
    /// @param <T> The type of the target [Item].
    /// @param key The resource key of the target [Item].
    public static <T extends Item> DeferredItem<T> createItem(ResourceKey<Item> key) {
        return new DeferredItem<>(key);
    }

    protected DeferredItem(ResourceKey<Item> key) {
        super(key);
    }

    @Override
    public Item asItem() {
        return get();
    }
}
