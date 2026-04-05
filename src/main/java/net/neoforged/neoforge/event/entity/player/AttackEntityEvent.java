/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.player;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.NeoForge;

/// AttackEntityEvent is fired when a player attacks an Entity.
///
/// This event is fired whenever a player attacks an Entity in
/// [Player#attack(Entity)].
///
/// [#target] contains the Entity that was damaged by the player.
///
/// This event is [ICancellableEvent].
///
/// If this event is canceled, the player does not attack the Entity.
///
/// This event is fired on the [NeoForge#EVENT\_BUS].
public class AttackEntityEvent extends PlayerEvent implements ICancellableEvent {
    private final Entity target;

    public AttackEntityEvent(Player player, Entity target) {
        super(player);
        this.target = target;
    }

    public Entity getTarget() {
        return target;
    }
}
