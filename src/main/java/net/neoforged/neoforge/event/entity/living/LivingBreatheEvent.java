/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;

/// LivingBreatheEvent is fired whenever a living entity ticks.
///
/// This event is fired via [CommonHooks#onLivingBreathe(LivingEntity, int, int)].
///
/// This event is not [ICancellableEvent].
///
/// This event is fired on [NeoForge#EVENT\_BUS]
public class LivingBreatheEvent extends LivingEvent {
    private boolean canBreathe;
    private int consumeAirAmount;
    private int refillAirAmount;

    public LivingBreatheEvent(LivingEntity entity, boolean canBreathe, int consumeAirAmount, int refillAirAmount) {
        super(entity);
        this.canBreathe = canBreathe;
        this.consumeAirAmount = Math.max(consumeAirAmount, 0);
        this.refillAirAmount = Math.max(refillAirAmount, 0);
    }

    /// If the entity can breathe, their air value will be increased by [#getRefillAirAmount()].
    ///
    /// If the entity cannot breathe, their air value will be reduced by [#getConsumeAirAmount()].
    ///
    /// @return True if the entity can breathe
    public boolean canBreathe() {
        return canBreathe;
    }

    /// Sets if the entity can breathe or not.
    ///
    /// @param canBreathe The new value.
    public void setCanBreathe(boolean canBreathe) {
        this.canBreathe = canBreathe;
    }

    /// @return The amount the entity's [air supply][LivingEntity#getAirSupply()] will be reduced by if the entity [cannot breathe][#canBreathe()].
    public int getConsumeAirAmount() {
        return consumeAirAmount;
    }

    /// Sets the new consumed air amount.
    ///
    /// @param consumeAirAmount The new value.
    /// @see #getConsumeAirAmount()
    public void setConsumeAirAmount(int consumeAirAmount) {
        this.consumeAirAmount = Math.max(consumeAirAmount, 0);
    }

    /// @return The amount the entity's [air supply][LivingEntity#getAirSupply()] will be increased by if the entity [can breathe][#canBreathe()].
    public int getRefillAirAmount() {
        return refillAirAmount;
    }

    /// Sets the new refilled air amount.
    ///
    /// @param refillAirAmount The new value.
    /// @see #getRefillAirAmount()
    public void setRefillAirAmount(int refillAirAmount) {
        this.refillAirAmount = Math.max(refillAirAmount, 0);
    }
}
