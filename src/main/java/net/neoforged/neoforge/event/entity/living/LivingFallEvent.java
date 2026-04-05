/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;

/// LivingFallEvent is fired when an Entity is set to be falling.
///
/// This event is fired whenever an Entity is set to fall in
/// [LivingEntity#causeFallDamage(double, float, DamageSource)].
///
/// This event is fired via the [CommonHooks#onLivingFall(LivingEntity, double, float)].
///
/// [#distance] contains the distance the Entity is to fall. If this event is canceled, this value is set to 0.0F.
///
/// This event is [net.neoforged.bus.api.ICancellableEvent].
///
/// If this event is canceled, the Entity does not fall.
///
/// This event is fired on the [NeoForge#EVENT\_BUS].
public class LivingFallEvent extends LivingEvent implements ICancellableEvent {
    private double distance;
    private float damageMultiplier;

    public LivingFallEvent(LivingEntity entity, double distance, float damageMultiplier) {
        super(entity);
        this.setDistance(distance);
        this.setDamageMultiplier(damageMultiplier);
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public float getDamageMultiplier() {
        return damageMultiplier;
    }

    public void setDamageMultiplier(float damageMultiplier) {
        this.damageMultiplier = damageMultiplier;
    }
}
