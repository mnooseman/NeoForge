/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.pipeline.MainTarget;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.event.IModBusEvent;

/// Fired when configuring the [main render target][MainTarget] during startup.
///
/// This event is not [cancellable][ICancellableEvent].
///
/// This event is fired on the mod-specific event bus, only on the [logical client][LogicalSide#CLIENT].
public class ConfigureMainRenderTargetEvent extends Event implements IModBusEvent {
    private boolean enableStencil;

    /// Returns whether enabling the stencil buffer on the main render target was requested.
    ///
    /// @return `true`, if the stencil buffer is enabled, or `false` otherwise.
    public boolean isStencilEnabled() {
        return this.enableStencil;
    }

    /// Enables the stencil buffer for the main render target.
    public void enableStencil() {
        this.enableStencil = true;
    }
}
