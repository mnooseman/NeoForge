/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;

/// LivingKnockBackEvent is fired when a living entity is about to be knocked back.
///
/// This event is fired whenever an Entity is knocked back in
/// [LivingEntity#hurt(DamageSource, float)],
/// `LivingEntity#blockUsingShield(LivingEntity)`,
/// [Mob#doHurtTarget(Entity)] and
/// [Player#attack(Entity)]
///
/// This event is fired via [CommonHooks#onLivingKnockBack(LivingEntity, float, double, double)] .
///
/// [#strength] contains the strength of the knock back.
///
/// [#ratioX] contains the x ratio of the knock back.
///
/// [#ratioZ] contains the z ratio of the knock back.
///
/// This event is [ICancellableEvent].
///
/// If this event is canceled, the entity is not knocked back.
///
/// This event is fired on the [NeoForge#EVENT\_BUS].
public class LivingKnockBackEvent extends LivingEvent implements ICancellableEvent {
    protected float strength;
    protected double ratioX, ratioZ;
    protected final float originalStrength;
    protected final double originalRatioX, originalRatioZ;

    public LivingKnockBackEvent(LivingEntity target, float strength, double ratioX, double ratioZ) {
        super(target);
        this.strength = this.originalStrength = strength;
        this.ratioX = this.originalRatioX = ratioX;
        this.ratioZ = this.originalRatioZ = ratioZ;
    }

    public float getStrength() {
        return this.strength;
    }

    public double getRatioX() {
        return this.ratioX;
    }

    public double getRatioZ() {
        return this.ratioZ;
    }

    public float getOriginalStrength() {
        return this.originalStrength;
    }

    public double getOriginalRatioX() {
        return this.originalRatioX;
    }

    public double getOriginalRatioZ() {
        return this.originalRatioZ;
    }

    public void setStrength(float strength) {
        this.strength = strength;
    }

    public void setRatioX(double ratioX) {
        this.ratioX = ratioX;
    }

    public void setRatioZ(double ratioZ) {
        this.ratioZ = ratioZ;
    }
}
