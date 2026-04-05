/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus;

/// Fired for hooking into [AbstractContainerScreen] events.
/// See the subclasses to listen for specific events.
///
/// These events are fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
/// only on the [logical client][LogicalSide#CLIENT].
///
/// @see Render.Foreground
/// @see Render.Background
public abstract class ContainerScreenEvent extends Event {
    private final AbstractContainerScreen<?> containerScreen;

    @ApiStatus.Internal
    protected ContainerScreenEvent(AbstractContainerScreen<?> containerScreen) {
        this.containerScreen = containerScreen;
    }

    /// {@return the container screen}
    public AbstractContainerScreen<?> getContainerScreen() {
        return containerScreen;
    }

    /// Fired every time an [AbstractContainerScreen] renders.
    /// See the two subclasses to listen for foreground or background rendering.
    ///
    /// These events are fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
    /// only on the [logical client][LogicalSide#CLIENT].
    ///
    /// @see Foreground
    /// @see Background
    public static abstract class Render extends ContainerScreenEvent {
        private final GuiGraphicsExtractor guiGraphics;
        private final int mouseX;
        private final int mouseY;

        @ApiStatus.Internal
        protected Render(AbstractContainerScreen<?> guiContainer, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
            super(guiContainer);
            this.guiGraphics = guiGraphics;
            this.mouseX = mouseX;
            this.mouseY = mouseY;
        }

        /// {@return the gui graphics used for rendering}
        public GuiGraphicsExtractor getGuiGraphics() {
            return guiGraphics;
        }

        /// {@return the X coordinate of the mouse pointer}
        public int getMouseX() {
            return mouseX;
        }

        /// {@return the Y coordinate of the mouse pointer}
        public int getMouseY() {
            return mouseY;
        }

        /// Fired after the container screen's foreground layer and elements are drawn, but
        /// before rendering the tooltips and the item stack being dragged by the player.
        ///
        /// This can be used for rendering elements that must be above other screen elements, but
        /// below tooltips and the dragged stack, such as slot or item stack specific overlays.
        ///
        /// This event is not [cancellable][ICancellableEvent], and does not [have a result][HasResult].
        ///
        /// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
        /// only on the [logical client][LogicalSide#CLIENT].
        ///
        /// @see ScreenEvent.Render.Background ScreenEvent.Render.Background, for listening to the background being drawn
        public static class Foreground extends Render {
            @ApiStatus.Internal
            public Foreground(AbstractContainerScreen<?> guiContainer, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
                super(guiContainer, guiGraphics, mouseX, mouseY);
            }
        }
    }
}
