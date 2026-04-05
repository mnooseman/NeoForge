/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import net.minecraft.client.gui.components.toasts.Toast;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/// Fired when the client queues a [Toast] message to be shown onscreen.
/// Toasts are small popups that appear on the top right of the screen, for certain actions such as unlocking Advancements and Recipes.
///
/// This event is [cancellable][ICancellableEvent], and does not [have a result][HasResult].
/// Cancelling the event stops the toast from being queued, which means it never renders.
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
/// only on the [logical client][LogicalSide#CLIENT].
public class ToastAddEvent extends Event implements ICancellableEvent {
    private final Toast toast;

    public ToastAddEvent(Toast toast) {
        this.toast = toast;
    }

    public Toast getToast() {
        return toast;
    }
}
