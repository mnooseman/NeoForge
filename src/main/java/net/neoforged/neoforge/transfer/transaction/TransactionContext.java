/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.transfer.transaction;

/// A subset of a [Transaction] that lets journals properly record, manage their state,
/// or open inner transactions, but does not allow them to close the transaction they are passed.
///
/// Recording changes to a transaction can be done with an implementation of [SnapshotJournal] and calling
/// [`updateSnapshots(TransactionContext)`][SnapshotJournal#updateSnapshots(TransactionContext)] before having the state change.
///
/// @see SnapshotJournal#updateSnapshots(TransactionContext)
public sealed interface TransactionContext permits Transaction {
    /// Gets the current depth of the transaction.
    ///
    /// @return The depth of this transaction: 0 if it is the root and has no parent; 1 or more otherwise indicating how far away from the root the transaction is.
    /// @throws IllegalStateException If this function is not called on the thread this transaction was opened in.
    int depth();
}
