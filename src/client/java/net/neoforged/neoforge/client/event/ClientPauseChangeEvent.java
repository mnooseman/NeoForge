/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/// Fired when game pause state is about to change
///
/// These events are fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
/// only on the [logical client][LogicalSide#CLIENT].
public abstract class ClientPauseChangeEvent extends Event {
    private final boolean pause;

    public ClientPauseChangeEvent(boolean pause) {
        this.pause = pause;
    }

    /// Fired when [pause][Minecraft#pause] is going to change
    ///
    /// This event is [cancellable][ICancellableEvent], and does not [have a result][HasResult].
    ///
    /// Cancelling this event will prevent the game change pause state even if the conditions match
    ///
    /// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
    /// only on the [logical client][LogicalSide#CLIENT].
    public static class Pre extends ClientPauseChangeEvent implements ICancellableEvent {
        public Pre(boolean pause) {
            super(pause);
        }
    }

    /// Fired when [pause][Minecraft#pause] is already changed
    ///
    /// This event is not [cancellable][ICancellableEvent], and does not [have a result][HasResult].
    ///
    /// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
    /// only on the [logical client][LogicalSide#CLIENT].
    public static class Post extends ClientPauseChangeEvent {
        public Post(boolean pause) {
            super(pause);
        }
    }

    /// On [Pre][ClientPauseChangeEvent.Pre] it returns what is the upcoming pause state.
    ///
    /// Cancelling will not modify this value.
    ///
    /// On [Post][ClientPauseChangeEvent.Post] it returns the updated pause state
    ///
    /// {@return the pause state}
    public boolean isPaused() {
        return pause;
    }
}
