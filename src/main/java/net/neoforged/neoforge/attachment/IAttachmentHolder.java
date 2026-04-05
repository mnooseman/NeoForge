/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.attachment;

import java.util.Optional;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

/// An object that can hold data attachments.
public interface IAttachmentHolder {
    /// Returns `true` if there is any data attachments, `false` otherwise.
    boolean hasAttachments();

    /// Returns `true` if there is a data attachment of the give type, `false` otherwise.
    boolean hasData(AttachmentType<?> type);

    /// Returns `true` if there is a data attachment of the give type, `false` otherwise.
    default <T> boolean hasData(Supplier<AttachmentType<T>> type) {
        //Note: The unused T generic is necessary so that DeferredHolders can be properly matched as a Supplier
        return hasData(type.get());
    }

    /// {@return the data attachment of the given type}
    ///
    /// If there is no data attachment of the given type, **the default value is stored in this holder and returned.**
    <T> T getData(AttachmentType<T> type);

    /// {@return the data attachment of the given type}
    ///
    /// If there is no data attachment of the given type, **the default value is stored in this holder and returned.**
    default <T> T getData(Supplier<AttachmentType<T>> type) {
        return getData(type.get());
    }

    /// {@return an optional possibly containing a data attachment value of the given type}
    ///
    /// If there is no data attachment of the given type, an empty optional is returned.
    default <T> Optional<T> getExistingData(AttachmentType<T> type) {
        return Optional.ofNullable(getExistingDataOrNull(type));
    }

    /// {@return an optional possibly containing a data attachment value of the given type}
    ///
    /// If there is no data attachment of the given type, an empty optional is returned.
    default <T> Optional<T> getExistingData(Supplier<AttachmentType<T>> type) {
        return getExistingData(type.get());
    }

    /// @return an existing data attachment value of the given type, or null if there is no data attachment of the given type
    @Nullable
    <T> T getExistingDataOrNull(AttachmentType<T> type);

    /// @return an existing data attachment value of the given type, or null if there is no data attachment of the given type
    @Nullable
    default <T> T getExistingDataOrNull(Supplier<AttachmentType<T>> type) {
        return getExistingDataOrNull(type.get());
    }

    /// Sets the data attachment of the given type.
    ///
    /// @return the previous value for that attachment type, if any, or `null` if there was none
    <T> @Nullable T setData(AttachmentType<T> type, T data);

    /// Sets the data attachment of the given type.
    ///
    /// @return the previous value for that attachment type, if any, or `null` if there was none
    default <T> @Nullable T setData(Supplier<AttachmentType<T>> type, T data) {
        return setData(type.get(), data);
    }

    /// Removes the data attachment of the given type.
    ///
    /// @return the previous value for that attachment type, if any, or `null` if there was none
    <T> @Nullable T removeData(AttachmentType<T> type);

    /// Removes the data attachment of the given type.
    ///
    /// @return the previous value for that attachment type, if any, or `null` if there was none
    default <T> @Nullable T removeData(Supplier<AttachmentType<T>> type) {
        return removeData(type.get());
    }

    /// Syncs a data attachment of the given type with all relevant clients.
    ///
    /// If there is currently no attachment of the given type,
    /// the removal of the attachment is synced to the client.
    ///
    /// @see AttachmentSyncHandler
    default void syncData(AttachmentType<?> type) {
        // Do nothing by default, implementers should override this method if needed.
    }

    /// Syncs a data attachment of the given type with all relevant clients.
    ///
    /// If there is currently no attachment of the given type,
    /// the removal of the attachment is synced to the client.
    ///
    /// @see AttachmentSyncHandler
    default void syncData(Supplier<? extends AttachmentType<?>> type) {
        syncData(type.get());
    }
}
