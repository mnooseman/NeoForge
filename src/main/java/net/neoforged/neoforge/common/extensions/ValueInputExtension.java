/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.extensions;

import com.mojang.serialization.MapCodec;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

/// Extension class for [ValueInput]
public interface ValueInputExtension {
    private ValueInput self() {
        return (ValueInput) this;
    }

    /// {@return the top-level keys of this object}
    default Set<String> keySet() {
        //noinspection deprecation
        return self().read(MapCodec.assumeMapUnsafe(CompoundTag.CODEC)).orElseThrow().keySet();
    }

    /// Reads the `child` object from the given `key`.
    /// The object will read the child **ONLY** if it's present.
    ///
    /// @param key    the key to read the child from
    /// @param object the object to read from the given key
    default void readChild(String key, ValueIOSerializable object) {
        self().child(key).ifPresent(object::deserialize);
    }

    /// Reads the `child` object from the given `key`,
    /// or provides an empty [ValueInput] if the child does not exist.
    /// This function behaves differently than [ValueInput#childOrEmpty(String)]
    /// in the case where the child exists (as reported by [#keySet()]) but is empty.
    /// While [ValueInput#childOrEmpty(String)] will return an empty `ValueInput`
    /// from which nothing can ever be read with a codec, this function will instead return a
    /// a wrapper around the empty child, allowing values to be read with a codec,
    /// provided that the codec can deserialize empty map-like objects.
    ///
    /// If not implemented, defaults to [ValueInput#childOrEmpty(String)].
    ///
    /// @param key the key to read the child from
    /// @return the [ValueInput] of the child, or an empty input
    default ValueInput rawChildOrEmpty(String key) {
        return self().childOrEmpty(key);
    }
}
