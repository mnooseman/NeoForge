/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.registries.datamaps;

import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.ApiStatus;

/// Event fired on the [`game event bus`][net.neoforged.neoforge.common.NeoForge#EVENT\_BUS] when the data maps of
/// a registry have either been [synced to the client][UpdateCause#CLIENT\_SYNC] or [reloaded on the server][UpdateCause#SERVER\_RELOAD].
///
/// This event can be used to build caches (like weighed lists) or for post-processing the data map values.
///
/// Remember however that the data map values should **not** end up referencing their owner, as they're not copied when attached to tags.
public class DataMapsUpdatedEvent extends Event {
    private final RegistryAccess registryAccess;
    private final Registry<?> registry;
    private final UpdateCause cause;

    @ApiStatus.Internal
    public DataMapsUpdatedEvent(RegistryAccess registryAccess, Registry<?> registry, UpdateCause cause) {
        this.registryAccess = registryAccess;
        this.registry = registry;
        this.cause = cause;
    }

    /// {@return a registry access}
    public RegistryAccess getRegistries() {
        return registryAccess;
    }

    /// {@return the registry that had its data maps updated}
    public Registry<?> getRegistry() {
        return registry;
    }

    /// {@return the key of the registry that had its data maps updated}
    public ResourceKey<? extends Registry<?>> getRegistryKey() {
        return registry.key();
    }

    /// Runs the given `consumer` if the registry is of the given `type`.
    ///
    /// @param type     the registry key
    /// @param consumer the consumer
    /// @param <T>      the registry type
    @SuppressWarnings("unchecked")
    public <T> void ifRegistry(ResourceKey<Registry<T>> type, Consumer<Registry<T>> consumer) {
        if (getRegistryKey() == type) {
            consumer.accept((Registry<T>) registry);
        }
    }

    /// {@return the reason for the update}
    public UpdateCause getCause() {
        return cause;
    }

    public enum UpdateCause {
        /// The data maps have been synced to the client.
        ///
        /// @implNote An event with this cause is _not_ fired for the host of a single-player world, or for any [in-memory][Connection#isMemoryConnection()] connections.
        CLIENT_SYNC,
        /// The data maps have been reloaded on the server.
        ///
        /// @implNote Events with this cause are fired during the [apply phase][SimplePreparableReloadListener#apply(Object, ResourceManager, ProfilerFiller)]
        ///           of a reload listener, and **not** after the reload is complete.
        SERVER_RELOAD
    }
}
