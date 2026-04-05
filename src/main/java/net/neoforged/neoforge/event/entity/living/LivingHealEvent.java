/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;

/// LivingHealEvent is fired when an Entity is set to be healed.
///
/// This event is fired whenever an Entity is healed in [LivingEntity#heal(float)]
///
/// This event is fired via the [EventHooks#onLivingHeal(LivingEntity, float)].
///
/// [#amount] contains the amount of healing done to the Entity that was healed.
///
/// This event is [net.neoforged.bus.api.ICancellableEvent].
///
/// If this event is canceled, the Entity is not healed.
///
/// This event is fired on the [NeoForge#EVENT\_BUS].
public class LivingHealEvent extends LivingEvent implements ICancellableEvent {
    private float amount;

    public LivingHealEvent(LivingEntity entity, float amount) {
        super(entity);
        this.setAmount(amount);
    }

    public float getAmount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }
}
