/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus;

/// Fired when the HUD is rendered to the screen.
/// See the two subclasses for listening to the two possible phases.
///
/// @see Pre
/// @see Post
public abstract class RenderGuiEvent extends Event {
    private final GuiGraphicsExtractor guiGraphics;
    private final DeltaTracker partialTick;

    @ApiStatus.Internal
    protected RenderGuiEvent(GuiGraphicsExtractor guiGraphics, DeltaTracker partialTick) {
        this.guiGraphics = guiGraphics;
        this.partialTick = partialTick;
    }

    public GuiGraphicsExtractor getGuiGraphics() {
        return guiGraphics;
    }

    public DeltaTracker getPartialTick() {
        return partialTick;
    }

    /// Fired **before** the HUD is rendered to the screen.
    ///
    /// This event is [cancellable][ICancellableEvent], and does not [have a result][HasResult].
    /// If this event is cancelled, then the overlay will not be rendered, and the corresponding [Post] event will
    /// not be fired.
    ///
    /// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
    /// only on the [logical client][LogicalSide#CLIENT].
    ///
    /// @see Post
    public static class Pre extends RenderGuiEvent implements ICancellableEvent {
        @ApiStatus.Internal
        public Pre(GuiGraphicsExtractor guiGraphics, DeltaTracker partialTick) {
            super(guiGraphics, partialTick);
        }
    }

    /// Fired **after** the HUD is rendered to the screen, if the corresponding [Pre] is not cancelled.
    ///
    /// This event is not [cancellable][ICancellableEvent], and does not [have a result][HasResult].
    ///
    /// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
    /// only on the [logical client][LogicalSide#CLIENT].
    public static class Post extends RenderGuiEvent {
        @ApiStatus.Internal
        public Post(GuiGraphicsExtractor guiGraphics, DeltaTracker partialTick) {
            super(guiGraphics, partialTick);
        }
    }
}
