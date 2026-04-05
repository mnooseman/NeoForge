/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import com.google.common.base.Strings;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus;

/// Fired when the client is about to send a chat message to the server.
///
/// This event is [cancellable][ICancellableEvent], and does not [have a result][HasResult].
/// If the event is cancelled, the chat message will not be sent to the server.
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
/// only on the [logical client][LogicalSide#CLIENT].
public class ClientChatEvent extends Event implements ICancellableEvent {
    private String message;
    private final String originalMessage;

    @ApiStatus.Internal
    public ClientChatEvent(String message) {
        this.setMessage(message);
        this.originalMessage = Strings.nullToEmpty(message);
        this.message = this.originalMessage;
    }

    /// {@return the message that will be sent to the server, if the event is not cancelled. This can be changed by mods}
    public String getMessage() {
        return this.message;
    }

    /// Sets the new message to be sent to the server, if the event is not cancelled.
    ///
    /// @param message the new message to be sent
    public void setMessage(String message) {
        this.message = Strings.nullToEmpty(message);
    }

    /// {@return the original message that was to be sent to the server. This cannot be changed by mods}
    public String getOriginalMessage() {
        return this.originalMessage;
    }
}
