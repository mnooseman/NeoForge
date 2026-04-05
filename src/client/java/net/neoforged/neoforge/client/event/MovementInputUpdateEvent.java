/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.jetbrains.annotations.ApiStatus;

/// Fired after the player's movement inputs are updated.
///
/// This event is not [cancellable][ICancellableEvent], and does not [have a result][Event.HasResult].
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
/// only on the [logical client][LogicalSide#CLIENT].
public class MovementInputUpdateEvent extends PlayerEvent {
    private final ClientInput input;

    @ApiStatus.Internal
    public MovementInputUpdateEvent(Player player, ClientInput input) {
        super(player);
        this.input = input;
    }

    /// {@return the player's movement inputs}
    public ClientInput getInput() {
        return input;
    }
}
