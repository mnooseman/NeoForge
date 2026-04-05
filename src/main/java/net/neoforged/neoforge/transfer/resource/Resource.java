/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.transfer.resource;

/// Most general form of a resource that can be quantified and moved around.
///
/// Instances must all be immutable, comparable with [Object#equals(Object)]
/// and they must implement a suitable [Object#hashCode()].
///
/// Note, the amount is not encoded in the resource, for that you can use something like [ResourceStack].
public interface Resource {
    /// Returns `true` if this represents an empty resource.
    ///
    /// Examples include item resource with air as an item, or fluid resource with empty fluid.
    boolean isEmpty();
}
