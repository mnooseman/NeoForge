/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.damagesource;

/// An [IReductionFunction] is used by [DamageContainer] instances.
///
/// This allows sequential modification of damage reduction values to be stored and
/// later invoked before actual reductions are applied to the damage sequence.
@FunctionalInterface
public interface IReductionFunction {
    /// Consumes an existing reduction value and produces a modified value.
    ///
    /// @param container   the [DamageContainer] representing the damage sequence
    ///                    values for the reduction being modified
    /// @param reductionIn the initial or preceding reduction value to this operation
    /// @return the new reduction value
    float modify(DamageContainer container, float reductionIn);
}
