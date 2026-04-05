/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.player;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.ItemAbilities;

/// The SweepAttackEvent is fired when a [Player] attacks a target, after the [CriticalHitEvent] has been fired.
///
/// This event can be used to force an attack to trigger a sweep, or to prevent a sweep from occurring.
///
/// This event is fired on both the logical client and logical server.
public class SweepAttackEvent extends PlayerEvent implements ICancellableEvent {
    private final Entity target;
    private final boolean isVanillaSweep;

    private boolean isSweeping;

    public SweepAttackEvent(Player player, Entity target, boolean isVanillaSweep) {
        super(player);
        this.target = target;
        this.isSweeping = this.isVanillaSweep = isVanillaSweep;
    }

    /// Returns the target of the attack, which is guaranteed to be a valid attack target.
    public Entity getTarget() {
        return this.target;
    }

    /// Returns true if the attack would cause a sweep by utilizing the vanilla rules.
    ///
    /// The vanilla rules are as follows. All of them must be true for a vanilla sweep to occur:
    ///
    ///   1. The player's attack strength is greater than 90%.
    ///   2. The attack is not a critical hit, or is a critical hit which does not [disable the sweep attack][CriticalHitEvent#disableSweep()].
    ///   3. The player is on the ground.
    ///   4. The distance the player has traveled this tick is less than their speed.
    ///   5. The player's weapon supports sweep attacks via [ItemAbilities#SWORD\_SWEEP].
    public boolean isVanillaSweep() {
        return this.isVanillaSweep;
    }

    /// Returns true if the attack will be trigger a sweep.
    public boolean isSweeping() {
        return this.isSweeping;
    }

    /// @param sweep Whether to enable a sweep for this attack.
    public void setSweeping(boolean sweep) {
        this.isSweeping = sweep;
    }

    /// Cancels the event, preventing further event handlers from acting. Canceling the event will use the current value of [#isSweeping()].
    ///
    /// If you intend to perform a custom sweep attack, you should cancel the event and [#setSweeping] to false before performing your handling.
    @Override
    public void setCanceled(boolean canceled) {
        ICancellableEvent.super.setCanceled(canceled);
    }
}
