/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.Options;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus;

/// Fired in [MouseHandler#turnPlayer()][MouseHandler#turnPlayer()] when retrieving the values of [mouse sensitivity][Options#sensitivity()] and [cinematic camera][Options#smoothCamera], prior to running calculations on these values.
///
/// This event is not [cancellable][ICancellableEvent], and does not [have a result][HasResult].
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
/// only on the [logical client][LogicalSide#CLIENT].
public class CalculatePlayerTurnEvent extends Event {
    private double mouseSensitivity;
    private boolean cinematicCameraEnabled;

    @ApiStatus.Internal
    public CalculatePlayerTurnEvent(double mouseSensitivity, boolean cinematicCameraEnabled) {
        setMouseSensitivity(mouseSensitivity);
        setCinematicCameraEnabled(cinematicCameraEnabled);
    }

    /// Returns the raw [mouse sensitivity][Options#sensitivity()] value
    public double getMouseSensitivity() {
        return mouseSensitivity;
    }

    /// Sets the [mouse sensitivity][Options#sensitivity()] value.
    ///
    /// @param mouseSensitivity the new [mouse sensitivity][Options#sensitivity()] value
    public void setMouseSensitivity(double mouseSensitivity) {
        this.mouseSensitivity = mouseSensitivity;
    }

    /// Returns the raw [cinematic camera][Options#smoothCamera] value
    public boolean getCinematicCameraEnabled() {
        return cinematicCameraEnabled;
    }

    /// Sets the [cinematic camera][Options#smoothCamera] value.
    ///
    /// @param cinematicCameraEnabled the new [cinematic camera][Options#smoothCamera] value
    public void setCinematicCameraEnabled(boolean cinematicCameraEnabled) {
        this.cinematicCameraEnabled = cinematicCameraEnabled;
    }
}
