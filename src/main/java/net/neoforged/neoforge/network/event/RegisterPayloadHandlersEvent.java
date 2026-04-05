/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network.event;

import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.ApiStatus;

/// Event fired when the [NetworkRegistry] is being set up.
///
/// This event is used to collect all the payload types and their handlers that should be used on the network.
///
/// There are a few base rules for custom payloads:
///
///   - Payloads should not write their ids within their [StreamCodec], as this will be done automatically.
///   - Payloads must be registered before they can be sent over the network.
///   - Payloads may only be sent over the [ConnectionProtocol] they were registered for.
///   - By default, [PayloadRegistrar] will wrap handlers so they execute on the main thread instead of the network thread.
///   - Payloads are always serialized, including for [`memory connections`][Connection#isMemoryConnection()] (singleplayer and LAN hosts).
public class RegisterPayloadHandlersEvent extends Event implements IModBusEvent {
    @ApiStatus.Internal
    public RegisterPayloadHandlersEvent() {}

    /// Creates a new [PayloadRegistrar], a utility for registering payloads using a builder-style format.
    ///
    /// @param version The network version. May not be empty
    public PayloadRegistrar registrar(String version) {
        return new PayloadRegistrar(version);
    }
}
