/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.settings;

import net.minecraft.client.KeyMapping;

/// Defines the context that a [KeyMapping] is used.
/// Key conflicts occur when a [KeyMapping] has the same [IKeyConflictContext] and has conflicting modifiers and keyCodes.
public interface IKeyConflictContext {
    /// @return true if conditions are met to activate [KeyMapping]s with this context
    boolean isActive();

    /// @return true if the other context can have [KeyMapping] conflicts with this one.
    ///         This will be called on both contexts to check for conflicts.
    boolean conflicts(IKeyConflictContext other);
}
