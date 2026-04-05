/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.transfer.energy;

import com.google.common.primitives.Ints;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.ApiStatus;

/// A handler for the transfer and storage of energy.
///
/// This capability interface is used for NeoForge's energy system,
/// see the exposed capabilities in [Capabilities.EnergyHandler][Capabilities.EnergyHandler].
///
/// This interface can be also be used for other energy systems,
/// provided that they register a capability under a different name.
public interface EnergyHandler {
    /// Returns the amount of energy currently stored, as a `long`.
    ///
    /// In general, energy handlers can report `long` amounts.
    /// However, if the handler is known to only support amounts up to `Integer.MAX_VALUE`,
    /// or if the caller prefers to deal in `int`s only,
    /// the [int-returning overload][#getAmountAsInt] can be used instead.
    ///
    /// The returned amount must be **non-negative**.
    ///
    /// @return the amount as a long
    /// @see #getAmountAsInt()
    long getAmountAsLong();

    /// Returns the amount of energy currently stored, as an `int`.
    ///
    /// This is a convenience method to clamp the amount to an `int`,
    /// for the cases where the handler is known to only support amounts up to `Integer.MAX_VALUE`,
    /// or if the caller prefers to deal in `int`s only.
    ///
    /// The returned amount must be **non-negative**.
    ///
    /// @return the amount as an `int`
    /// @implNote This method should not be implemented. The default method will call [#getAmountAsLong()] and convert the result appropriately.
    /// @see #getAmountAsLong() the long-returning overload
    @ApiStatus.NonExtendable
    default int getAmountAsInt() {
        return Ints.saturatedCast(getAmountAsLong());
    }

    /// Returns the capacity of the handler, irrespective of the current amount, as a `long`.
    ///
    /// In general, energy handlers can report `long` capacities.
    /// However, if the handler is known to only support capacities up to `Integer.MAX_VALUE`,
    /// or if the caller prefers to deal in `int`s only,
    /// the [int-returning overload][#getCapacityAsInt] can be used instead.
    ///
    /// This function serves as a hint on the maximum [amount][#getAmountAsLong()] the energy handler might contain,
    /// for example the handler can be considered full if `amount >= capacity`.
    /// Note that the returned capacity may overestimate the actual allowed amount, and it might be smaller than the current amount.
    /// The only way to know if a handler will accept a resource, is to try to [`insert`][#insert] it.
    ///
    /// @return the capacity, as a long
    /// @see #getCapacityAsInt()
    long getCapacityAsLong();

    /// Returns the capacity of the handler, irrespective of the current amount, as an `int`.
    ///
    /// This is a convenience method to get the capacity clamped to an `int`,
    /// for the cases where the handler is known to only support capacities up to `Integer.MAX_VALUE`,
    /// or if the caller prefers to deal in `int`s only.
    ///
    /// This function serves as a hint on the maximum [amount][#getAmountAsInt()] the energy handler might contain,
    /// for example the handler can be considered full if `amount >= capacity`.
    /// Note that the returned capacity may overestimate the actual allowed amount, and it might be smaller than the current amount.
    /// The only way to know if a handler will accept a resource, is to try to [`insert`][#insert] it.
    ///
    /// @return the capacity, as an `int`
    /// @implNote This method should not be implemented. The default method will call [#getCapacityAsLong()] and convert the result appropriately.
    /// @see #getCapacityAsLong()
    @ApiStatus.NonExtendable
    default int getCapacityAsInt() {
        return Ints.saturatedCast(getCapacityAsLong());
    }

    /// Inserts up to the given amount of energy into the handler.
    ///
    /// Changes to the handler are made in the context of a [transaction][Transaction].
    ///
    /// @param amount      The maximum amount of energy to insert. **Must be non-negative.**
    /// @param transaction The transaction that this operation is part of.
    /// @return The amount that was inserted. Between `0` (inclusive, nothing was inserted) and `amount` (inclusive, everything was inserted).
    /// @throws IllegalArgumentException If the amount is negative. See also [TransferPreconditions#checkNonNegative] to help perform this check.
    /// @implSpec Implementations must properly support [transactions][Transaction].
    ///           Note that [SnapshotJournal] can serve as the base class for a transaction-aware energy handler.
    int insert(int amount, TransactionContext transaction);

    /// Extracts up to the given amount of energy from the handler.
    ///
    /// Changes to the handler are made in the context of a [transaction][Transaction].
    ///
    /// @param amount      The maximum amount of energy to extract. **Must be non-negative.**
    /// @param transaction The transaction that this operation is part of.
    /// @return The amount that was extracted. Between `0` (inclusive, nothing was extracted) and `amount` (inclusive, everything was extracted).
    /// @throws IllegalArgumentException If the amount is negative. See also [TransferPreconditions#checkNonNegative] to help perform this check.
    /// @implSpec Implementations must properly support [transactions][Transaction].
    ///           Note that [SnapshotJournal] can serve as the base class for a transaction-aware energy handler.
    int extract(int amount, TransactionContext transaction);
}
