/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.extensions;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.datamaps.IWithData;
import org.jspecify.annotations.Nullable;

/// Extension for [Holder]
public interface IHolderExtension<T> extends IWithData<T> {
    /// {@return the holder that this holder wraps}
    /// Used by [Registry#safeCastToReference] to resolve the underlying [Holder.Reference] for delegating holders.
    default Holder<T> getDelegate() {
        return (Holder<T>) this;
    }

    /// Attempts to resolve the underlying [HolderLookup.RegistryLookup] from a [Holder].
    ///
    /// This will only succeed if the underlying holder is a [Holder.Reference].
    default HolderLookup.@Nullable RegistryLookup<T> unwrapLookup() {
        return null;
    }

    /// Get the resource key held by this Holder, or null if none is present. This method will be overriden
    /// by Holder implementations to avoid allocation associated with [Holder#unwrapKey()]
    @Nullable
    default ResourceKey<T> getKey() {
        return ((Holder<T>) this).unwrapKey().orElse(null);
    }
}
