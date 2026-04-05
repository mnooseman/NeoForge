/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.transfer;

import com.google.common.primitives.Ints;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.ApiStatus;

/// A generic handler for the transfer and storage of [`resources`][Resource] whether it be inserting, extracting, querying some value, etc.
/// ## Indices
///
/// A resource handler is organized into indices, which are addressed using an int between `0` and `size() - 1`.
///
/// An index represents a "slot", "tank", "buffer", depending on the type of resource.
///
/// Out-of-bounds access using methods that accept an `index` will usually throw an exception,
/// so only indices between 0 (included) and the size (excluded) should be used.
/// If a storage has a dynamic size, it should be lenient to accommodate for callers
/// holding onto a previously returned size.
///
/// @param <T> The type of resource this handler manages.
public interface ResourceHandler<T extends Resource> {
    /// {@return the _current_ number of indices in this resource handler}
    ///
    /// This size provides a bound on the valid indices for this handler,
    /// see the documentation of [ResourceHandler].
    ///
    /// @return The size of the resource handler. Can be `0` if the handler currently has no indices.
    /// @apiNote The size of a resource handler can change.
    ///          In that case, the handler is expected to be lenient with its index checks,
    ///          in case the caller is holding onto a previously returned size.
    int size();

    /// {@return the resource at the given index, which may be empty}
    ///
    /// If the resource is empty, the [stored amount][#getAmountAsLong] must be 0.
    ///
    /// @param index The index to get the resource from.
    T getResource(int index);

    /// Returns the amount of the [currently stored resource][#getResource] at the given index, as a `long`.
    ///
    /// In general, resource handlers can report `long` amounts.
    /// However, if the handler is known to only support amounts up to `Integer.MAX_VALUE`,
    /// or if the caller prefers to deal in `int`s only,
    /// the [int-returning overload][#getAmountAsInt] can be used instead.
    ///
    /// The returned amount must be **non-negative**.
    /// If the [stored resource][#getResource] is empty, the amount must be 0.
    ///
    /// @param index The index to get the amount from.
    /// @return the amount at the given index, as a long
    /// @see #getAmountAsInt(int)
    long getAmountAsLong(int index);

    /// Returns the amount of the [currently stored resource][#getResource] at the given index, as an `int`.
    ///
    /// This is a convenience method to clamp the amount to an `int`,
    /// for the cases where the handler is known to only support amounts up to `Integer.MAX_VALUE`,
    /// or if the caller prefers to deal in `int`s only.
    ///
    /// The returned amount must be **non-negative**.
    /// If the [stored resource][#getResource] is empty, the amount must be 0.
    ///
    /// @param index The index to get the amount from.
    /// @return the amount at the given index, as an `int`
    /// @implNote This method should not be implemented. The default method will call [#getAmountAsLong(int)] and convert the result appropriately.
    /// @see #getAmountAsLong(int) the long-returning overload
    @ApiStatus.NonExtendable
    default int getAmountAsInt(int index) {
        return Ints.saturatedCast(getAmountAsLong(index));
    }

    /// Returns the capacity of the handler at the given index and for the given resource,
    /// irrespective of the current amount or resource currently at that index, as a `long`.
    ///
    /// In general, resource handlers can report `long` capacities.
    /// However, if the handler is known to only support capacities up to `Integer.MAX_VALUE`,
    /// or if the caller prefers to deal in `int`s only,
    /// the [int-returning overload][#getCapacityAsInt] can be used instead.
    ///
    /// This function serves as a hint on the maximum [amount][#getAmountAsLong(int)] the resource handler might contain,
    /// for example the handler can be considered full if `amount >= capacity`.
    /// Note that the returned capacity may overestimate the actual allowed amount, and it might be smaller than the current amount.
    /// The only way to know if a handler will accept a resource, is to try to [`insert`][#insert] it.
    ///
    /// @param index    The index to get the capacity for.
    /// @param resource The resource to get the capacity for. May be empty to get the general capacity at the index.
    /// @return the capacity at the given index, as a long
    /// @implSpec This method should return 0 for any resource for which [#isValid(int, Resource)] returns `false`.
    /// @see #getCapacityAsInt(int, Resource)
    long getCapacityAsLong(int index, T resource);

    /// Returns the capacity of the handler at the given index and for the given resource,
    /// irrespective of the current amount or resource currently at that index, as an `int`.
    ///
    /// This is a convenience method to get the capacity clamped to an `int`,
    /// for the cases where the handler is known to only support capacities up to `Integer.MAX_VALUE`,
    /// or if the caller prefers to deal in `int`s only.
    ///
    /// This function serves as a hint on the maximum [amount][#getAmountAsInt(int)] the resource handler might contain,
    /// for example the handler can be considered full if `amount >= capacity`.
    /// Note that the returned capacity may overestimate the actual allowed amount, and it might be smaller than the current amount.
    /// The only way to know if a handler will accept a resource, is to try to [`insert`][#insert] it.
    ///
    /// @param index    The index to get the limit for.
    /// @param resource The resource to get the limit for. May be empty to get the general capacity at the index.
    /// @return the capacity at the given index, as an `int`
    /// @implNote This method should not be implemented. The default method will call [#getCapacityAsLong(int, Resource)] and convert the result appropriately.
    /// @see #getCapacityAsLong(int, Resource)
    @ApiStatus.NonExtendable
    default int getCapacityAsInt(int index, T resource) {
        return Ints.saturatedCast(getCapacityAsLong(index, resource));
    }

    /// {@return whether the given resource is generally allowed to be contained at the given index,
    ///  irrespective of the current amount or resource currently at that index}
    ///
    /// This function serves as a hint on whether the resource handler can contain the resource or not.
    /// The only way to know if a handler will accept a resource, is to try to [`insert`][#insert] it.
    ///
    /// @param index    The index to check.
    /// @param resource The resource to check. **Must be non-empty.**
    boolean isValid(int index, T resource);

    /// Inserts up to the given amount of a resource into the handler at the given index.
    ///
    /// Changes to the handler are made in the context of a [transaction][Transaction].
    ///
    /// @param index       The index to insert the resource into.
    /// @param resource    The resource to insert. **Must be non-empty.**
    /// @param amount      The maximum amount of the resource to insert. **Must be non-negative.**
    /// @param transaction The transaction that this operation is part of.
    /// @return The amount that was inserted. Between `0` (inclusive, nothing was inserted) and `amount` (inclusive, everything was inserted).
    /// @throws IllegalArgumentException If the resource is empty or the amount is negative. See also [TransferPreconditions#checkNonEmptyNonNegative] to help perform this check.
    /// @implSpec Implementations must properly support [transactions][Transaction].
    ///           Note that [SnapshotJournal] can serve as the base class for a transaction-aware resource handler.
    /// @see #insert(Resource, int, TransactionContext) Inserting without a specific index, which can be more efficient.
    int insert(int index, T resource, int amount, TransactionContext transaction);

    /// Inserts up to the given amount of a resource into the handler.
    ///
    /// This function is preferred to the [index-specific overload][#insert(int, Resource, int, TransactionContext)]
    /// since it lets the handler decide how to distribute the resource.
    ///
    /// This method is expected to be more efficient than callers trying to find a suitable index for insertion themselves.
    ///
    /// Changes to the handler are made in the context of a [transaction][Transaction].
    ///
    /// @param resource    The resource to insert. **Must be non-empty.**
    /// @param amount      The maximum amount of the resource to insert. **Must be non-negative.**
    /// @param transaction The transaction that this operation is part of.
    /// @return The amount that was inserted. Between `0` (inclusive, nothing was inserted) and `amount` (inclusive, everything was inserted).
    /// @throws IllegalArgumentException If the resource is empty or the amount is negative. See also [TransferPreconditions#checkNonEmptyNonNegative] to help perform this check.
    /// @implSpec Implementations must properly support [transactions][Transaction].
    ///           Note that [SnapshotJournal] can serve as the base class for a transaction-aware resource handler.
    /// @see #insert(int, Resource, int, TransactionContext) Inserting into a specific index of the handler.
    default int insert(T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);

        int inserted = 0;
        int size = size();
        for (int index = 0; index < size; index++) {
            inserted += insert(index, resource, amount - inserted, transaction);
            if (inserted == amount) break;
        }
        return inserted;
    }

    /// Extracts up to the given amount of a resource from the handler at the given index.
    ///
    /// Changes to the handler are made in the context of a [transaction][Transaction].
    ///
    /// @param index       The index to extract the resource from.
    /// @param resource    The resource to extract. **Must be non-empty.**
    /// @param amount      The maximum amount of the resource to extract. **Must be non-negative.**
    /// @param transaction The transaction that this operation is part of.
    /// @return The amount that was extracted. Between `0` (inclusive, nothing was extracted) and `amount` (inclusive, everything was extracted).
    /// @throws IllegalArgumentException If the resource is empty or the amount is negative. See also [TransferPreconditions#checkNonEmptyNonNegative] to help perform this check.
    /// @implSpec Implementations must properly support [transactions][Transaction].
    ///           Note that [SnapshotJournal] can serve as the base class for a transaction-aware resource handler.
    /// @see #extract(Resource, int, TransactionContext) Extracting without a specific index, which can be more efficient.
    int extract(int index, T resource, int amount, TransactionContext transaction);

    /// Tries to extract up to the given amount of a resource from the handler.
    ///
    /// This function is preferred to the [index-specific overload][#extract(int, Resource, int, TransactionContext)]
    /// since it lets the handler decide how to find indices that contain the resource.
    ///
    /// This method is expected to be more efficient than callers trying to find indices that contain the resource themselves.
    ///
    /// Changes to the handler are made in the context of a [transaction][Transaction].
    ///
    /// @param resource    The resource to extract. **Must be non-empty.**
    /// @param amount      The maximum amount of the resource to extract. **Must be non-negative.**
    /// @param transaction The transaction that this operation is part of.
    /// @return The amount that was extracted. Between `0` (inclusive, nothing was extracted) and `amount` (inclusive, everything was extracted).
    /// @throws IllegalArgumentException If the resource is empty or the amount is negative. See also [TransferPreconditions#checkNonEmptyNonNegative] to help perform this check.
    /// @implSpec Implementations must properly support [transactions][Transaction].
    ///           Note that [SnapshotJournal] can serve as the base class for a transaction-aware resource handler.
    /// @see #extract(int, Resource, int, TransactionContext) Extracting from a specific index of the handler.
    default int extract(T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);

        int extracted = 0;
        int size = size();
        for (int index = 0; index < size; index++) {
            extracted += extract(index, resource, amount - extracted, transaction);
            if (extracted == amount) break;
        }
        return extracted;
    }

    /// Creates a class with the right generic type, such that it can be used to register a capability.
    @SuppressWarnings("unchecked")
    static <T extends Resource> Class<ResourceHandler<T>> asClass() {
        return (Class<ResourceHandler<T>>) (Object) ResourceHandler.class;
    }
}
