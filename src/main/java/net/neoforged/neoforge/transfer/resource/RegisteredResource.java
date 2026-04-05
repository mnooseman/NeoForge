/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.transfer.resource;

import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.TypedInstance;
import org.jetbrains.annotations.ApiStatus;

/// Helper interface for resources backed by a [registry entry][#value].
///
/// @param <T> The type of the backing registry entry.
public interface RegisteredResource<T> extends Resource, TypedInstance<T> {
    /// {@return the backing instance of the resource}
    T value();

    /// @param predicate The predicate to perform the test.
    /// @return `true` if the predicate's test returns `true` for the holder from [#typeHolder()].
    @ApiStatus.NonExtendable
    default boolean is(Predicate<Holder<T>> predicate) {
        return predicate.test(typeHolder());
    }
}
